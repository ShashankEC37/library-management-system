package library;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.logging.Logger;

public class Inventory {

    private static final Logger LOGGER =
        Logger.getLogger(Inventory.class.getName());

    private final Map<String, Book> books = new HashMap<>();
    private final Map<Integer, BookCopy> copies = new HashMap<>();

    private int nextCopyId = 1;

    public void addBook(Book book) {

        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }

        if (books.containsKey(book.getIsbn())) {
            throw new IllegalStateException("Book already exists");
        }

        books.put(book.getIsbn(), book);

        LOGGER.info("Book added: ISBN " + book.getIsbn());
    }

    public BookCopy addCopy(String isbn) {

        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Book does not exist");
        }

        BookCopy copy = new BookCopy(nextCopyId++, book);
        copies.put(copy.getId(), copy);

        LOGGER.info("Copy added: copy " + copy.getId() + ", ISBN " + isbn);

        return copy;
    }

    public void updateBook(String isbn, String title, String author, int year) {

        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Book does not exist");
        }

        book.updateDetails(title, author, year);

        LOGGER.info("Book updated: ISBN " + isbn);
    }

    public void removeBook(String isbn) {

        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Book does not exist");
        }

        // Phase 1: Validate all matching copies before deleting anything.
        for (BookCopy copy : copies.values()) {

            if (copy.getBook().getIsbn().equals(isbn)
                    && !copy.isAvailable()) {

                LOGGER.warning(
                    "Removal rejected, copy on loan: ISBN " + isbn
                    + ", copy " + copy.getId()
                );

                throw new IllegalStateException(
                    "Cannot remove book while copies are borrowed"
                );
            }
        }

        // Phase 2: Remove all matching copies.
        copies.values().removeIf(
            copy -> copy.getBook().getIsbn().equals(isbn)
        );

        books.remove(isbn);

        LOGGER.info("Book removed: ISBN " + isbn);
    }

    public Optional<Book> findBook(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> search(SearchStrategy strategy, String query) {

        if (strategy == null) {
            throw new IllegalArgumentException(
                "Search strategy cannot be null"
            );
        }

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                "Search query cannot be null or blank"
            );
        }

        List<Book> results = new ArrayList<>();

        for (Book book : books.values()) {

            if (strategy.matches(book, query)) {
                results.add(book);
            }
        }

        return results;
    }

    public Optional<BookCopy> findAvailableCopy(String isbn) {

        for (BookCopy copy : copies.values()) {

            if (copy.getBook().getIsbn().equals(isbn)
                    && copy.isAvailable()) {

                return Optional.of(copy);
            }
        }

        return Optional.empty();
    }

    public List<BookCopy> getAvailableCopies() {

        List<BookCopy> available = new ArrayList<>();

        for (BookCopy copy : copies.values()) {

            if (copy.isAvailable()) {
                available.add(copy);
            }
        }

        return available;
    }

    public List<BookCopy> getBorrowedCopies() {

        List<BookCopy> borrowed = new ArrayList<>();

        for (BookCopy copy : copies.values()) {

            if (!copy.isAvailable()) {
                borrowed.add(copy);
            }
        }

        return borrowed;
    }
}
