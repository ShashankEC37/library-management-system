package library;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        Inventory inventory = new Inventory();

        Book cleanCode = new Book(
            "Clean Code",
            "Robert C. Martin",
            "111",
            2008
        );

        Book dune = new Book(
            "Dune",
            "Frank Herbert",
            "222",
            1965
        );

        inventory.addBook(cleanCode);
        inventory.addBook(dune);

        BookCopy cleanCode1 = inventory.addCopy("111");
        BookCopy cleanCode2 = inventory.addCopy("111");

        BookCopy dune1 = inventory.addCopy("222");

        cleanCode2.borrow();

        // Test 1: Removing Dune should work.
        inventory.removeBook("222");

        System.out.println("Test 1 passed: Dune removed");

        // Test 2: Removing Clean Code should fail.
        try {

            inventory.removeBook("111");

            System.out.println(
                "Test 2 FAILED: Book was removed while borrowed"
            );

        } catch (IllegalStateException e) {

            System.out.println(
                "Test 2 passed: " + e.getMessage()
            );
        }

        // Check copies after failed removal.
        int copiesAfterFailedRemoval =
            inventory.getAvailableCopies().size()
            + inventory.getBorrowedCopies().size();

        System.out.println(
            "Copies remaining after failed removal: "
            + copiesAfterFailedRemoval
        );

        // Test 3: Return the borrowed copy and remove Clean Code.
        cleanCode2.returnBook();

        inventory.removeBook("111");

        System.out.println("Test 3 passed: Clean Code removed");

        int copiesAfterSuccessfulRemoval =
            inventory.getAvailableCopies().size()
            + inventory.getBorrowedCopies().size();

        System.out.println(
            "Copies remaining after successful removal: "
            + copiesAfterSuccessfulRemoval
        );

        // Lending demo: one copy of one book, shared by two patrons.
        PatronRegistry patronRegistry = new PatronRegistry();
        LendingService lendingService =
            new LendingService(inventory, patronRegistry);

        Patron alice = patronRegistry.registerPatron(
            "Alice", "alice@example.com", "555-0001"
        );
        Patron bob = patronRegistry.registerPatron(
            "Bob", "bob@example.com", "555-0002"
        );

        inventory.addBook(
            new Book("The Hobbit", "J.R.R. Tolkien", "333", 1937)
        );
        inventory.addCopy("333");

        // Test 4: Checkout should work.
        BorrowRecord loan = lendingService.checkout("333", alice.getId());

        System.out.println(
            "Test 4 passed: " + loan.getPatron().getName()
            + " borrowed " + loan.getBookCopy().getBook().getTitle()
        );

        // Test 5: Checkout should fail, because the only copy is on loan.
        try {

            lendingService.checkout("333", bob.getId());

            System.out.println(
                "Test 5 FAILED: A borrowed copy was checked out again"
            );

        } catch (IllegalStateException e) {

            System.out.println("Test 5 passed: " + e.getMessage());
        }

        System.out.println(
            "Bob's records after failed checkout: "
            + lendingService.getHistory(bob.getId()).size()
        );

        // Test 6: Return should close the record and free the copy.
        lendingService.returnCopy(loan.getBookCopy().getId());

        if (loan.isReturned() && loan.getBookCopy().isAvailable()) {
            System.out.println("Test 6 passed: Copy returned");
        } else {
            System.out.println("Test 6 FAILED: Return was incomplete");
        }

        System.out.println(
            "Alice's records after return: "
            + lendingService.getHistory(alice.getId()).size()
        );

        // Search demo: the same method, with a different strategy each time.
        inventory.addBook(cleanCode);
        inventory.addBook(dune);

        printSearch(inventory, "Title", new TitleSearch(), "clean");
        printSearch(inventory, "Author", new AuthorSearch(), "TOLKIEN");
        printSearch(inventory, "ISBN", new IsbnSearch(), "222");
        printSearch(inventory, "Title", new TitleSearch(), "cooking");
    }

    private static void printSearch(
            Inventory inventory,
            String label,
            SearchStrategy strategy,
            String query) {

        List<Book> results = inventory.search(strategy, query);

        System.out.println(
            label + " search for \"" + query + "\": "
            + results.size() + " found"
        );

        for (Book book : results) {
            System.out.println(
                "  " + book.getTitle() + " by " + book.getAuthor()
            );
        }
    }
}
