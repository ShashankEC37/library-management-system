package library;

public class BookCopy {

    private final int id;
    private final Book book;
    private boolean isAvailable;

    public BookCopy(int id, Book book) {

        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }

        this.id = id;
        this.book = book;
        this.isAvailable = true;
    }

    public void borrow() {
        if (!isAvailable) {
            throw new IllegalStateException("Book is already borrowed");
        }

        isAvailable = false;
    }

    public void returnBook() {
        if (isAvailable) {
            throw new IllegalStateException("Book is already available");
        }

        isAvailable = true;
    }

    public int getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public boolean isAvailable() {
        return isAvailable;
    }
}