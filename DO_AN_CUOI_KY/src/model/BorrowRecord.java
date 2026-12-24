package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


public class BorrowRecord {
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private String recordId;
    private String bookId;
    private String borrowerName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private boolean isReturned;

    public BorrowRecord() {
    }

    public BorrowRecord(String recordId, String bookId, String borrowerName,
                        LocalDate borrowDate, LocalDate dueDate) {
        this(recordId, bookId, borrowerName, borrowDate, dueDate, false);
    }

    public BorrowRecord(String recordId, String bookId, String borrowerName,
                        LocalDate borrowDate, LocalDate dueDate, boolean isReturned) {
        this.recordId = recordId;
        this.bookId = bookId;
        this.borrowerName = borrowerName;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.isReturned = isReturned;
    }

    public BorrowRecord(String recordId, String bookId, String borrowerName,
                        String borrowDate, String dueDate, boolean isReturned) {
        this(
                recordId,
                bookId,
                borrowerName,
                LocalDate.parse(borrowDate, DATE_FORMATTER),
                LocalDate.parse(dueDate, DATE_FORMATTER),
                isReturned
        );
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isReturned() {
        return isReturned;
    }

    public void setReturned(boolean returned) {
        isReturned = returned;
    }

    public boolean isOverdue(LocalDate currentDate) {
        return !isReturned && currentDate != null && dueDate != null && currentDate.isAfter(dueDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BorrowRecord that)) return false;
        return Objects.equals(recordId, that.recordId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordId);
    }

    @Override
    public String toString() {
        return String.format(
                "BorrowRecord{recordId='%s', bookId='%s', borrowerName='%s', borrowDate=%s, dueDate=%s, isReturned=%s}",
                recordId,
                bookId,
                borrowerName,
                borrowDate != null ? borrowDate.format(DATE_FORMATTER) : "null",
                dueDate != null ? dueDate.format(DATE_FORMATTER) : "null",
                isReturned
        );
    }
}
