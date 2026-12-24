package service;

import datastructure.AVLTree;
import datastructure.Trie;
import model.Book;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class BookManager {
    private final AVLTree bookTree;
    private final Trie titleTrie;
    private BorrowManager borrowManager;

    public BookManager() {
        this.bookTree = new AVLTree();
        this.titleTrie = new Trie();
    }

    public AVLTree getBookTree() {
        return bookTree;
    }

    public Trie getTitleTrie() {
        return titleTrie;
    }

    public void setBorrowManager(BorrowManager borrowManager) {
        this.borrowManager = borrowManager;
    }

    public boolean addBook(Book book) {
        if (book == null || book.getBookId() == null || book.getBookId().trim().isEmpty()) {
            return false;
        }
        String normalizedId = book.getBookId().trim();
        if (bookTree.search(normalizedId) != null) {
            return false;
        }
        book.setBookId(normalizedId);
        bookTree.insert(book);
        titleTrie.insert(book);
        return true;
    }

    public boolean updateBook(String bookId, String newTitle, String newAuthor, int newQuantity) {
        if (bookId == null || newQuantity < 0) {
            return false;
        }
        Book existing = bookTree.search(bookId.trim());
        if (existing == null) {
            return false;
        }
        String oldTitle = existing.getTitle();
        titleTrie.remove(oldTitle, existing.getBookId());
        if (newTitle != null && !newTitle.trim().isEmpty()) {
            existing.setTitle(newTitle.trim());
        }
        if (newAuthor != null && !newAuthor.trim().isEmpty()) {
            existing.setAuthor(newAuthor.trim());
        }
        existing.setQuantity(newQuantity);

        titleTrie.insert(existing);
        return true;
    }

    public boolean deleteBook(String bookId) {
        if (bookId == null) {
            return false;
        }
        String normalizedId = bookId.trim();
        Book existing = bookTree.search(normalizedId);
        if (existing == null) {
            return false;
        }
        if (borrowManager != null && borrowManager.isBookCurrentlyBorrowed(normalizedId)) {
            System.out.println("Khong the xoa sach " + normalizedId + " vi dang co nguoi muon!");
            return false;
        }
        titleTrie.remove(existing.getTitle(), existing.getBookId());
        bookTree.delete(normalizedId);
        return true;
    }

    public Book findBookById(String bookId) {
        if (bookId == null) {
            return null;
        }
        return bookTree.search(bookId.trim());
    }

    public List<Book> getAllBooks() {
        return bookTree.getAllBooks();
    }

    public List<Book> searchBooksByPrefix(String prefix) {
        return titleTrie.searchByPrefix(prefix);
    }

    public void loadBooksFromFile(String filePath) {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            return;
        }
        bookTree.clear();
        titleTrie.clear();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                Book book = Book.fromFileString(line);
                if (book != null) {
                    bookTree.insert(book);
                    titleTrie.insert(book);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Loi doc file sach: " + e.getMessage());
        }
    }

    public void saveBooksToFile(String filePath) {
        Path path = Path.of(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                for (Book book : bookTree.getAllBooks()) {
                    writer.write(book.toFileString());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Loi ghi file sach: " + e.getMessage());
        }
    }
}
