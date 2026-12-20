package library;

import java.time.LocalDate;

public class BorrowRecord {

    private final BookCopy bookCopy;
    private final Patron patron;
    private final LocalDate borrowDate;
    private LocalDate returnDate;

    public BorrowRecord(BookCopy bookCopy, Patron patron) {

        if (bookCopy == null || patron == null) {
            throw new IllegalArgumentException(
                "BookCopy and Patron cannot be null"
            );
        }

        this.bookCopy = bookCopy;
        this.patron = patron;
        this.borrowDate = LocalDate.now();
        this.returnDate = null;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public void closeBorrowing() {
        if (isReturned()) {
            throw new IllegalStateException(
                "This borrowing record is already closed"
            );
        }

        this.returnDate = LocalDate.now();
    }

    public BookCopy getBookCopy() {
        return bookCopy;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}