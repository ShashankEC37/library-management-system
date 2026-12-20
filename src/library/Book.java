package library;

public class Book {

    private String title;
    private String author;
    private final String isbn;
    private int year;

    public Book(String title, String author, String isbn, int year) {

        requireText(isbn, "ISBN");
        requireText(title, "Title");
        requireText(author, "Author");

        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getYear() {
        return year;
    }

    public void updateDetails(String title, String author, int year) {

        // Validate everything first, so a bad author can't leave a new title.
        requireText(title, "Title");
        requireText(author, "Author");

        this.title = title;
        this.author = author;
        this.year = year;
    }

    private static void requireText(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                fieldName + " cannot be null or blank"
            );
        }
    }
}
