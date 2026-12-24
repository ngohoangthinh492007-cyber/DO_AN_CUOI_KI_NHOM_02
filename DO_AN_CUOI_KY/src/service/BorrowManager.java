package service;

import datastructure.AVLTree;
import datastructure.CustomHashMap;
import datastructure.Trie;
import model.Book;
import model.BorrowRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BorrowManager {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd
    private static final String FILE_HEADER = "recordId|bookId|borrowerName|borrowDate|dueDate|isReturned";

    private AVLTree bookTree;
    private Trie titleTrie;
    private final CustomHashMap<String, BorrowRecord> recordsById;
    private final CustomHashMap<String, BorrowRecord> activeRecordsById;
    private final CustomHashMap<String, Integer> activeCountByBookId;
    private final List<BorrowRecord> allRecords;

    private int nextRecordNumber;
    private String lastError;

    public BorrowManager() {
        this(null, new Trie());
    }

    public BorrowManager(AVLTree bookTree) {
        this(bookTree, new Trie());
    }

    public BorrowManager(AVLTree bookTree, Trie titleTrie) {
        this.bookTree = bookTree;
        this.titleTrie = (titleTrie != null) ? titleTrie : new Trie();
        this.recordsById = new CustomHashMap<>();
        this.activeRecordsById = new CustomHashMap<>();
        this.activeCountByBookId = new CustomHashMap<>();
        this.allRecords = new ArrayList<>();
        this.nextRecordNumber = 1;
        this.lastError = "";
    }

    public void setBookTree(AVLTree bookTree) {
        this.bookTree = bookTree;
    }

    public Trie getTitleTrie() {
        return titleTrie;
    }

    public void setTitleTrie(Trie titleTrie) {
        this.titleTrie = (titleTrie != null) ? titleTrie : new Trie();
    }

    public String getLastError() {
        return lastError;
    }

    public void rebuildTitleIndex() {
        if (bookTree == null) {
            titleTrie.clear();
            return;
        }
        rebuildTitleIndex(bookTree.getAllBooks());
    }

    public void rebuildTitleIndex(List<Book> books) {
        titleTrie.clear();
        if (books == null) {
            return;
        }
        for (Book book : books) {
            titleTrie.insert(book);
        }
    }

    public void indexBook(Book book) {
        titleTrie.insert(book);
    }

    public void removeBookFromIndex(Book book) {
        titleTrie.remove(book);
    }

    public void updateBookInIndex(String oldTitle, Book updatedBook) {
        titleTrie.update(oldTitle, updatedBook);
    }

    public List<Book> searchBooksByPrefix(String prefix) {
        return titleTrie.searchByPrefix(prefix);
    }

    public BorrowRecord borrowBook(String bookId, String borrowerName, LocalDate borrowDate, LocalDate dueDate) {
        if (bookTree == null) {
            lastError = "Chua lien ket cay AVL sach voi BorrowManager.";
            return null;
        }
        if (bookId == null || bookId.trim().isEmpty()) {
            lastError = "Ma sach khong duoc de trong.";
            return null;
        }
        if (borrowerName == null || borrowerName.trim().isEmpty()) {
            lastError = "Ten nguoi muon khong duoc de trong.";
            return null;
        }
        if (borrowDate == null || dueDate == null) {
            lastError = "Ngay muon va han tra khong duoc de trong.";
            return null;
        }
        if (dueDate.isBefore(borrowDate)) {
            lastError = "Han tra khong duoc truoc ngay muon.";
            return null;
        }

        String normalizedBookId = bookId.trim();
        Book book = bookTree.search(normalizedBookId); // O(log n)
        if (book == null) {
            lastError = "Khong tim thay sach co ma: " + normalizedBookId;
            return null;
        }
        if (book.getQuantity() <= 0) {
            lastError = "Sach \"" + book.getTitle() + "\" hien da het trong kho.";
            return null;
        }

        String recordId = generateRecordId();
        BorrowRecord record = new BorrowRecord(
                recordId,
                book.getBookId(),
                borrowerName.trim(),
                borrowDate,
                dueDate,
                false
        );

        book.setQuantity(book.getQuantity() - 1);
        book.setBorrowCount(book.getBorrowCount() + 1);

        addRecordInternal(record);
        lastError = "";
        return record;
    }

    public boolean returnBook(String recordId) {
        if (recordId == null || recordId.trim().isEmpty()) {
            lastError = "Ma phieu muon khong duoc de trong.";
            return false;
        }

        String normalizedRecordId = recordId.trim();
        BorrowRecord record = recordsById.get(normalizedRecordId); // O(1)
        if (record == null) {
            lastError = "Khong tim thay phieu muon co ma: " + normalizedRecordId;
            return false;
        }
        if (record.isReturned()) {
            lastError = "Phieu muon " + normalizedRecordId + " da duoc tra truoc do.";
            return false;
        }

        record.setReturned(true);
        activeRecordsById.remove(record.getRecordId());
        decrementActiveCount(record.getBookId());

        if (bookTree != null) {
            Book book = bookTree.search(record.getBookId());
            if (book != null) {
                book.setQuantity(book.getQuantity() + 1);
            }
        }

        lastError = "";
        return true;
    }

    public List<BorrowRecord> getBorrowedBooks() {
        return activeRecordsById.values();
    }

    public List<BorrowRecord> getOverdueBooks(LocalDate currentDate) {
        LocalDate checkDate = (currentDate != null) ? currentDate : LocalDate.now();
        List<BorrowRecord> overdue = new ArrayList<>();
        for (BorrowRecord record : activeRecordsById.values()) {
            if (!record.isReturned()
                    && record.getDueDate() != null
                    && checkDate.isAfter(record.getDueDate())) {
                overdue.add(record);
            }
        }
        return overdue;
    }

    public boolean isBookCurrentlyBorrowed(String bookId) {
        if (bookId == null || bookId.trim().isEmpty()) {
            return false;
        }
        return activeCountByBookId.getOrDefault(bookId.trim(), 0) > 0;
    }

    public BorrowRecord findRecordById(String recordId) {
        if (recordId == null || recordId.trim().isEmpty()) {
            return null;
        }
        return recordsById.get(recordId.trim());
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return new ArrayList<>(allRecords);
    }

    public void loadBorrowsFromFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            lastError = "Duong dan file khong hop le.";
            return;
        }

        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            lastError = "";
            return;
        }

        List<BorrowRecord> loadedRecords = new ArrayList<>();
        CustomHashMap<String, BorrowRecord> loadedById = new CustomHashMap<>();
        int loadedNextNumber = 1;
        int lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && !line.isEmpty() && line.charAt(0) == '\uFEFF') {
                    line = line.substring(1);
                }

                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.equalsIgnoreCase(FILE_HEADER)) {
                    continue;
                }

                List<String> parts = splitEscaped(line);
                if (parts.size() != 6) {
                    System.err.println("[Canh bao] Bo qua dong " + lineNumber + " sai dinh dang: " + line);
                    continue;
                }

                String recordId = parts.get(0).trim();
                String bookId = parts.get(1).trim();
                String borrowerName = parts.get(2).trim();
                String borrowDateStr = parts.get(3).trim();
                String dueDateStr = parts.get(4).trim();
                String isReturnedStr = parts.get(5).trim();

                if (recordId.isEmpty() || bookId.isEmpty() || borrowerName.isEmpty()) {
                    System.err.println("[Canh bao] Bo qua dong " + lineNumber + " thieu thong tin bat buoc.");
                    continue;
                }
                if (loadedById.containsKey(recordId)) {
                    System.err.println("[Canh bao] Bo qua dong " + lineNumber + " trung ma phieu: " + recordId);
                    continue;
                }
                if (!isReturnedStr.equalsIgnoreCase("true") && !isReturnedStr.equalsIgnoreCase("false")) {
                    System.err.println("[Canh bao] Bo qua dong " + lineNumber + " trang thai khong hop le: " + isReturnedStr);
                    continue;
                }

                try {
                    LocalDate borrowDate = LocalDate.parse(borrowDateStr, DATE_FORMATTER);
                    LocalDate dueDate = LocalDate.parse(dueDateStr, DATE_FORMATTER);
                    if (dueDate.isBefore(borrowDate)) {
                        System.err.println("[Canh bao] Bo qua dong " + lineNumber + " han tra truoc ngay muon.");
                        continue;
                    }
                    boolean isReturned = Boolean.parseBoolean(isReturnedStr);

                    BorrowRecord record = new BorrowRecord(
                            recordId, bookId, borrowerName, borrowDate, dueDate, isReturned
                    );
                    loadedRecords.add(record);
                    loadedById.put(recordId, record);
                    loadedNextNumber = computeNextRecordNumber(recordId, loadedNextNumber);
                } catch (DateTimeParseException ex) {
                    System.err.println("[Canh bao] Bo qua dong " + lineNumber + " ngay sai chuan yyyy-MM-dd.");
                }
            }

            clearRecords();
            for (BorrowRecord record : loadedRecords) {
                addRecordInternal(record);
            }
            this.nextRecordNumber = loadedNextNumber;
            lastError = "";
        } catch (IOException ex) {
            lastError = "Loi khi doc file phieu muon: " + ex.getMessage();
            System.err.println(lastError);
        }
    }

    public void saveBorrowsToFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            lastError = "Duong dan file khong hop le.";
            return;
        }

        Path path = Paths.get(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write(FILE_HEADER);
                writer.newLine();
                for (BorrowRecord record : allRecords) {
                    String borrowDateStr = record.getBorrowDate() != null
                            ? record.getBorrowDate().format(DATE_FORMATTER) : "";
                    String dueDateStr = record.getDueDate() != null
                            ? record.getDueDate().format(DATE_FORMATTER) : "";

                    writer.write(escapeField(record.getRecordId()));
                    writer.write('|');
                    writer.write(escapeField(record.getBookId()));
                    writer.write('|');
                    writer.write(escapeField(record.getBorrowerName()));
                    writer.write('|');
                    writer.write(borrowDateStr);
                    writer.write('|');
                    writer.write(dueDateStr);
                    writer.write('|');
                    writer.write(Boolean.toString(record.isReturned()));
                    writer.newLine();
                }
            }
            lastError = "";
        } catch (IOException ex) {
            lastError = "Loi khi ghi file phieu muon: " + ex.getMessage();
            System.err.println(lastError);
        }
    }

    private void clearRecords() {
        recordsById.clear();
        activeRecordsById.clear();
        activeCountByBookId.clear();
        allRecords.clear();
        nextRecordNumber = 1;
    }

    private void addRecordInternal(BorrowRecord record) {
        recordsById.put(record.getRecordId(), record);
        allRecords.add(record);
        if (!record.isReturned()) {
            activeRecordsById.put(record.getRecordId(), record);
            int currentCount = activeCountByBookId.getOrDefault(record.getBookId(), 0);
            activeCountByBookId.put(record.getBookId(), currentCount + 1);
        }
    }

    private void decrementActiveCount(String bookId) {
        int updated = activeCountByBookId.getOrDefault(bookId, 0) - 1;
        if (updated <= 0) {
            activeCountByBookId.remove(bookId);
        } else {
            activeCountByBookId.put(bookId, updated);
        }
    }

    private String generateRecordId() {
        String id;
        do {
            id = String.format("R%04d", nextRecordNumber++);
        } while (recordsById.containsKey(id));
        return id;
    }

    private int computeNextRecordNumber(String recordId, int currentNext) {
        if (recordId.length() > 1 && recordId.charAt(0) == 'R') {
            try {
                int num = Integer.parseInt(recordId.substring(1));
                if (num > 0 && num < Integer.MAX_VALUE && num >= currentNext) {
                    return num + 1;
                }
            } catch (NumberFormatException ignored) {
                // Bo qua neu ma phieu khong theo dang Rxxxx
            }
        }
        return currentNext;
    }

    private static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\\' || ch == '|') {
                sb.append('\\').append(ch);
            } else if (ch == '\n' || ch == '\r') {
                sb.append(' ');
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static List<String> splitEscaped(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escaping) {
                current.append(ch);
                escaping = false;
            } else if (ch == '\\') {
                escaping = true;
            } else if (ch == '|') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        if (escaping) {
            current.append('\\');
        }
        fields.add(current.toString());
        return fields;
    }
}
