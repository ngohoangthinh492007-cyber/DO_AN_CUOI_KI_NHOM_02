import model.Book;
import model.BorrowRecord;
import service.BookManager;
import service.BorrowManager;
import service.StatisticsService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;



private static final String BOOKS_FILE = "data/books.txt";
private static final String BORROWS_FILE = "data/borrows.txt";

public static void main(String[] args) {
    System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
    Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

    BookManager bookManager = new BookManager();
    BorrowManager borrowManager = new BorrowManager(bookManager.getBookTree(), bookManager.getTitleTrie());
    bookManager.setBorrowManager(borrowManager);

    bookManager.loadBooksFromFile(BOOKS_FILE);
    borrowManager.loadBorrowsFromFile(BORROWS_FILE);
    System.out.printf("Loaded %d book from %s and %d borrow record %s.%n",
            bookManager.getAllBooks().size(), BOOKS_FILE, borrowManager.getAllBorrowRecords().size(), BORROWS_FILE);

    boolean running = true;
    while (running) {
        printMainMenu();
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> handleBookManagement(scanner, bookManager);
            case "2" -> handleBookSearch(scanner, bookManager);
            case "3" -> handleBorrowReturn(scanner, bookManager, borrowManager);
            case "4" -> handleStatsAndBenchmark(scanner, bookManager);
            case "0" -> {
                bookManager.saveBooksToFile(BOOKS_FILE);
                borrowManager.saveBorrowsToFile(BORROWS_FILE);
                System.out.println("Saved");
                running = false;
            }
            default -> System.out.println("Invalid option input");
        }
    }
}

private static void printMainMenu() {
    System.out.println("\n================Library management system ================");
    System.out.println("1. Book management (ADD / EDIT / DEL / LIST)");
    System.out.println("2. Find Book (BookID / String)");
    System.out.println("3. Borrow/ Return Book & List Book in Borrow / Overdue");
    System.out.println("4. Top 10 & Benchmark");
    System.out.println("0. Save and Quit");
    System.out.print("Choose option: ");
}

// ========================================

private static void handleBookManagement(Scanner scanner, BookManager bookManager) {
    System.out.println("\n--- 1. QUẢN LÝ SÁCH ---");
    System.out.println("1. Thêm sách mới");
    System.out.println("2. Sửa thông tin sách");
    System.out.println("3. Xóa sách");
    System.out.println("4. Hiển thị tất cả sách");
    System.out.println("0. Quay lại");
    System.out.print("Chọn: ");
    String sub = scanner.nextLine().trim();

    switch (sub) {
        case "1" -> {
            System.out.print("Nhập mã sách: ");
            String id = scanner.nextLine().trim();
            System.out.print("Nhập tên sách: ");
            String title = scanner.nextLine().trim();
            System.out.print("Nhập tác giả: ");
            String author = scanner.nextLine().trim();
            int quantity = readNonNegativeInt(scanner, "Nhập số lượng tồn kho: ");

            if (id.isEmpty() || title.isEmpty()) {
                System.out.println("Mã sách và tên sách không được để trống.");
                return;
            }
            Book book = new Book(id, title, author, quantity);
            if (bookManager.addBook(book)) {
                bookManager.saveBooksToFile(BOOKS_FILE);
                System.out.println("Đã thêm sách thành công và cập nhật " + BOOKS_FILE);
            } else {
                System.out.println("Lỗi: Mã sách '" + id + "' đã tồn tại hoặc không hợp lệ.");
            }
        }
        case "2" -> {
            System.out.print("Nhập mã sách cần sửa: ");
            String id = scanner.nextLine().trim();
            Book existing = bookManager.findBookById(id);
            if (existing == null) {
                System.out.println("Không tìm thấy sách với mã: " + id);
                return;
            }
            System.out.println("Thông tin hiện tại: " + existing);
            System.out.print("Tên mới (bỏ trống để giữ nguyên): ");
            String newTitle = scanner.nextLine().trim();
            System.out.print("Tác giả mới (bỏ trống để giữ nguyên): ");
            String newAuthor = scanner.nextLine().trim();
            System.out.print("Số lượng mới (bỏ trống để giữ nguyên): ");
            String qtyText = scanner.nextLine().trim();
            int newQty = existing.getQuantity();
            if (!qtyText.isEmpty()) {
                try {
                    newQty = Integer.parseInt(qtyText);
                    if (newQty < 0) {
                        System.out.println("Số lượng không được âm.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Số lượng không hợp lệ.");
                    return;
                }
            }
            if (bookManager.updateBook(id, newTitle, newAuthor, newQty)) {
                bookManager.saveBooksToFile(BOOKS_FILE);
                System.out.println("Đã cập nhật thông tin sách và ghi " + BOOKS_FILE);
            } else {
                System.out.println("Cập nhật sách thất bại.");
            }
        }
        case "3" -> {
            System.out.print("Nhập mã sách cần xóa: ");
            String id = scanner.nextLine().trim();
            if (bookManager.findBookById(id) == null) {
                System.out.println("Không tìm thấy sách với mã: " + id);
                return;
            }
            if (bookManager.deleteBook(id)) {
                bookManager.saveBooksToFile(BOOKS_FILE);
                System.out.println("Đã xóa sách '" + id + "' và cập nhật " + BOOKS_FILE);
            }
        }
        case "4" -> printBookTable(bookManager.getAllBooks());
        case "0" -> {
        }
        default -> System.out.println("Lựa chọn không hợp lệ.");
    }
}

// ==================== 2. TÌM KIẾM SÁCH ====================

private static void handleBookSearch(Scanner scanner, BookManager bookManager) {
    System.out.println("\n--- 2. TÌM KIẾM SÁCH ---");
    System.out.println("1. Tìm sách theo mã (AVLTree - O(log n))");
    System.out.println("2. Tìm sách theo chuỗi bắt đầu của tên (Trie)");
    System.out.println("0. Quay lại");
    System.out.print("Chọn: ");
    String sub = scanner.nextLine().trim();

    switch (sub) {
        case "1" -> {
            System.out.print("Nhập mã sách cần tìm: ");
            String id = scanner.nextLine().trim();
            long start = System.nanoTime();
            Book found = bookManager.findBookById(id);
            long elapsed = System.nanoTime() - start;

            if (found != null) {
                printBookTable(List.of(found));
                System.out.printf("Thời gian tìm trên AVLTree: %,d ns%n", elapsed);
            } else {
                System.out.println("Không tìm thấy sách có mã '" + id + "'.");
            }
        }
        case "2" -> {
            System.out.print("Nhập chuỗi đầu tên sách: ");
            String prefix = scanner.nextLine().trim();
            List<Book> matches = bookManager.searchBooksByPrefix(prefix);
            matches.sort(Comparator.comparing(Book::getBookId));
            if (matches.isEmpty()) {
                System.out.println("Không tìm thấy sách nào có tên bắt đầu bằng \"" + prefix + "\".");
            } else {
                System.out.printf("Tìm thấy %d sách:%n", matches.size());
                printBookTable(matches);
            }
        }
        case "0" -> {
        }
        default -> System.out.println("Lựa chọn không hợp lệ.");
    }
}

// ==================== 3. MƯỢN / TRẢ SÁCH ====================

private static void handleBorrowReturn(Scanner scanner, BookManager bookManager, BorrowManager borrowManager) {
    System.out.println("\n--- 3. MƯỢN / TRẢ SÁCH ---");
    System.out.println("1. Mượn sách");
    System.out.println("2. Trả sách");
    System.out.println("3. Liệt kê sách đang được mượn");
    System.out.println("4. Liệt kê sách quá hạn");
    System.out.println("0. Quay lại");
    System.out.print("Chọn: ");
    String sub = scanner.nextLine().trim();

    switch (sub) {
        case "1" -> {
            System.out.print("Nhập mã sách muốn mượn: ");
            String bookId = scanner.nextLine().trim();
            System.out.print("Nhập tên người mượn: ");
            String borrower = scanner.nextLine().trim();
            System.out.print("Số ngày mượn (mặc định 14): ");
            String daysText = scanner.nextLine().trim();
            int days = 14;
            if (!daysText.isEmpty()) {
                try {
                    int parsed = Integer.parseInt(daysText);
                    if (parsed > 0) {
                        days = parsed;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Số ngày không hợp lệ, dùng mặc định 14 ngày.");
                }
            }
            LocalDate today = LocalDate.now();
            BorrowRecord record = borrowManager.borrowBook(bookId, borrower, today, today.plusDays(days));
            if (record != null) {
                bookManager.saveBooksToFile(BOOKS_FILE);
                borrowManager.saveBorrowsToFile(BORROWS_FILE);
                System.out.println("Mượn sách thành công! Mã phiếu mượn: " + record.getRecordId()
                        + " | Hạn trả: " + record.getDueDate());
            } else {
                System.out.println("Báo lỗi: " + borrowManager.getLastError());
            }
        }
        case "2" -> {
            System.out.print("Nhập mã phiếu mượn cần trả: ");
            String recordId = scanner.nextLine().trim();
            if (borrowManager.returnBook(recordId)) {
                bookManager.saveBooksToFile(BOOKS_FILE);
                borrowManager.saveBorrowsToFile(BORROWS_FILE);
                BorrowRecord returned = borrowManager.findRecordById(recordId);
                System.out.println("Trả sách thành công cho phiếu " + recordId
                        + (returned != null ? " (Mã sách: " + returned.getBookId() + ")." : "."));
            } else {
                System.out.println("Báo lỗi: " + borrowManager.getLastError());
            }
        }
        case "3" -> {
            List<BorrowRecord> active = borrowManager.getBorrowedBooks();
            active.sort(Comparator.comparing(BorrowRecord::getDueDate).thenComparing(BorrowRecord::getRecordId));
            System.out.println("\nDanh sách phiếu đang mượn (" + active.size() + "):");
            printBorrowTable(active, bookManager);
        }
        case "4" -> {
            LocalDate today = LocalDate.now();
            List<BorrowRecord> overdue = borrowManager.getOverdueBooks(today);
            overdue.sort(Comparator.comparing(BorrowRecord::getDueDate).thenComparing(BorrowRecord::getRecordId));
            System.out.println("\nDanh sách phiếu quá hạn tính đến " + today + " (" + overdue.size() + "):");
            printBorrowTable(overdue, bookManager);
        }
        case "0" -> {
        }
        default -> System.out.println("Lựa chọn không hợp lệ.");
    }
}

// ==================== 4. THỐNG KÊ & BENCHMARK ====================

private static void handleStatsAndBenchmark(Scanner scanner, BookManager bookManager) {
    System.out.println("\n--- 4. THỐNG KÊ & BENCHMARK ---");
    System.out.println("1. Top 10 sách được mượn nhiều nhất (MinHeap kích thước 10)");
    System.out.println("2. So sánh thời gian tìm theo mã: AVLTree vs Tìm tuần tự (100.000 sách)");
    System.out.println("0. Quay lại");
    System.out.print("Chọn: ");
    String sub = scanner.nextLine().trim();

    switch (sub) {
        case "1" -> {
            List<Book> top10 = StatisticsService.getTopBorrowedBooks(bookManager.getAllBooks(), 10);
            System.out.println("\nTOP 10 SÁCH ĐƯỢC MƯỢN NHIỀU NHẤT:");
            printBookTable(top10);
        }
        case "2" -> {
            int datasetSize = 100_000;
            int queryCount = 1_000;
            System.out.printf("Đang sinh %,d sách giả và chạy %,d lượt tìm kiếm ngẫu nhiên...%n",
                    datasetSize, queryCount);
            StatisticsService.BenchmarkResult r = StatisticsService.runSearchBenchmark(datasetSize, queryCount);

            System.out.println("\n================ KẾT QUẢ BENCHMARK ================");
            System.out.printf("Số lượng sách           : %,d%n", r.datasetSize());
            System.out.printf("Số truy vấn tìm kiếm    : %,d (khớp: AVL=%d, Tuần tự=%d)%n",
                    r.queryCount(), r.avlMatches(), r.linearMatches());
            System.out.printf("Chiều cao cây AVL       : %d%n", r.treeHeight());
            System.out.printf("Cây AVL O(log n)        : %.3f ms (trung bình %,d ns/lượt)%n",
                    r.avlMillis(), r.avlTotalNanos() / r.queryCount());
            System.out.printf("Tìm tuần tự O(n)        : %.3f ms (trung bình %,d ns/lượt)%n",
                    r.linearMillis(), r.linearTotalNanos() / r.queryCount());
            System.out.printf("Tốc độ AVL nhanh hơn    : %.1fx%n", r.speedup());
            System.out.println("===================================================");
        }
        case "0" -> {
        }
        default -> System.out.println("Lựa chọn không hợp lệ.");
    }
}

// ==================== TIỆN ÍCH HIỂN THỊ ====================

private static int readNonNegativeInt(Scanner scanner, String prompt) {
    while (true) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            int value = Integer.parseInt(input);
            if (value >= 0) {
                return value;
            }
            System.out.println("Vui lòng nhập số nguyên >= 0.");
        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập số nguyên hợp lệ.");
        }
    }
}

private static void printBookTable(List<Book> books) {
    if (books.isEmpty()) {
        System.out.println("(Danh sách trống)");
        return;
    }
    System.out.printf("%-10s | %-38s | %-24s | %8s | %10s%n",
            "Mã sách", "Tên sách", "Tác giả", "Tồn kho", "Lượt mượn");
    System.out.println("-".repeat(102));
    for (Book b : books) {
        System.out.printf("%-10s | %-38s | %-24s | %8d | %10d%n",
                b.getBookId(),
                truncate(b.getTitle(), 38),
                truncate(b.getAuthor(), 24),
                b.getQuantity(),
                b.getBorrowCount());
    }
}

private static void printBorrowTable(List<BorrowRecord> records, BookManager bookManager) {
    if (records.isEmpty()) {
        System.out.println("(Danh sách trống)");
        return;
    }
    System.out.printf("%-8s | %-10s | %-28s | %-20s | %-10s | %-10s%n",
            "Mã phiếu", "Mã sách", "Tên sách", "Người mượn", "Ngày mượn", "Hạn trả");
    System.out.println("-".repeat(100));
    for (BorrowRecord r : records) {
        Book b = bookManager.findBookById(r.getBookId());
        String title = b != null ? b.getTitle() : "(Đã xóa)";
        System.out.printf("%-8s | %-10s | %-28s | %-20s | %-10s | %-10s%n",
                r.getRecordId(),
                r.getBookId(),
                truncate(title, 28),
                truncate(r.getBorrowerName(), 20),
                r.getBorrowDate().format(BorrowRecord.DATE_FORMATTER),
                r.getDueDate().format(BorrowRecord.DATE_FORMATTER));
    }
}

private static String truncate(String text, int maxLen) {
    if (text == null) return "";
    if (text.length() <= maxLen) return text;
    return text.substring(0, maxLen - 3) + "...";
}
