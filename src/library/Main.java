package library;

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
    }
}