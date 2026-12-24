package model;

import java.util.Objects;


public class Book {
    private String bookId;
    private String title;
    private String author;
    private int quantity;
    private int borrowCount;

    public Book() {
    }

    public Book(String bookId, String title, String author, int quantity) {
        this(bookId, title, author, quantity, 0);
    }

    public Book(String bookId, String title, String author, int quantity, int borrowCount) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.quantity = Math.max(0, quantity);
        this.borrowCount = Math.max(0, borrowCount);
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public void setBorrowCount(int borrowCount) {
        this.borrowCount = Math.max(0, borrowCount);
    }

    public void incrementBorrowCount() {
        this.borrowCount++;
    }

    public String toFileString() {
        return sanitize(bookId) + "|" + sanitize(title) + "|" + sanitize(author)
                + "|" + quantity + "|" + borrowCount;
    }

    public static Book fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) {
            return null;
        }
        String id = parts[0].trim();
        String title = parts[1].trim();
        String author = parts[2].trim();
        int quantity = Integer.parseInt(parts[3].trim());
        int borrowCount = Integer.parseInt(parts[4].trim());
        if (id.isEmpty()) {
            return null;
        }
        return new Book(id, title, author, quantity, borrowCount);
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        return Objects.equals(bookId, book.bookId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookId);
    }

    @Override
    public String toString() {
        return String.format(
                "Book{bookId='%s', title='%s', author='%s', quantity=%d, borrowCount=%d}",
                bookId, title, author, quantity, borrowCount
        );
    }
}
