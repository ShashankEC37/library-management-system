package library;

import java.util.List;
import java.util.Optional;

public class Library {

    private final Inventory inventory;
    private final PatronRegistry patronRegistry;
    private final LendingService lendingService;

    public Library() {
        this.inventory = new Inventory();
        this.patronRegistry = new PatronRegistry();
        this.lendingService = new LendingService(inventory, patronRegistry);
    }

    // Books and copies

    public void addBook(Book book) {
        inventory.addBook(book);
    }

    public BookCopy addCopy(String isbn) {
        return inventory.addCopy(isbn);
    }

    public void updateBook(String isbn, String title, String author, int year) {
        inventory.updateBook(isbn, title, author, year);
    }

    public void removeBook(String isbn) {
        inventory.removeBook(isbn);
    }

    public List<Book> search(SearchStrategy strategy, String query) {
        return inventory.search(strategy, query);
    }

    public List<BookCopy> getAvailableCopies() {
        return inventory.getAvailableCopies();
    }

    public List<BookCopy> getBorrowedCopies() {
        return inventory.getBorrowedCopies();
    }

    // Patrons

    public Patron registerPatron(
            String name,
            String email,
            String phoneNumber) {

        return patronRegistry.registerPatron(name, email, phoneNumber);
    }

    public void updatePatron(
            int id,
            String name,
            String email,
            String phoneNumber) {

        patronRegistry.updatePatron(id, name, email, phoneNumber);
    }

    public Optional<Patron> findPatron(int id) {
        return patronRegistry.findPatron(id);
    }

    public List<Patron> getAllPatrons() {
        return patronRegistry.getAllPatrons();
    }

    // Lending

    public BorrowRecord checkout(String isbn, int patronId) {
        return lendingService.checkout(isbn, patronId);
    }

    public void returnCopy(int copyId) {
        lendingService.returnCopy(copyId);
    }

    public List<BorrowRecord> getHistory(int patronId) {
        return lendingService.getHistory(patronId);
    }
}
