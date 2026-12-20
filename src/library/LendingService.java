package library;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class LendingService {

    private static final Logger LOGGER =
        Logger.getLogger(LendingService.class.getName());

    private final Inventory inventory;
    private final PatronRegistry patronRegistry;
    private final List<BorrowRecord> borrowingRecords = new ArrayList<>();

    public LendingService(Inventory inventory, PatronRegistry patronRegistry) {

        if (inventory == null || patronRegistry == null) {
            throw new IllegalArgumentException(
                "Inventory and PatronRegistry cannot be null"
            );
        }

        this.inventory = inventory;
        this.patronRegistry = patronRegistry;
    }

    public BorrowRecord checkout(String isbn, int patronId) {

        // Phase 1: Do everything that can fail before changing any state.
        Patron patron = patronRegistry.findPatron(patronId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Patron does not exist"
            ));

        if (inventory.findBook(isbn).isEmpty()) {
            throw new IllegalArgumentException("Book does not exist");
        }

        BookCopy copy = inventory.findAvailableCopy(isbn)
            .orElseThrow(() -> {
                LOGGER.warning(
                    "Checkout rejected, no free copy: ISBN " + isbn
                    + ", patron " + patronId
                );

                return new IllegalStateException(
                    "No available copy of this book"
                );
            });

        BorrowRecord record = new BorrowRecord(copy, patron);

        // Phase 2: Update the copy and the log.
        copy.borrow();
        borrowingRecords.add(record);

        LOGGER.info(
            "Checkout: copy " + copy.getId() + ", ISBN " + isbn
            + ", patron " + patronId
        );

        return record;
    }

    public void returnCopy(int copyId) {

        BorrowRecord record = findOpenRecord(copyId);

        // returnBook() can still throw, so it runs before the record is
        // closed. closeBorrowing() cannot: the record is known to be open.
        record.getBookCopy().returnBook();
        record.closeBorrowing();

        LOGGER.info(
            "Return: copy " + copyId
            + ", patron " + record.getPatron().getId()
        );
    }

    public List<BorrowRecord> getHistory(int patronId) {

        List<BorrowRecord> history = new ArrayList<>();

        for (BorrowRecord record : borrowingRecords) {

            if (record.getPatron().getId() == patronId) {
                history.add(record);
            }
        }

        return history;
    }

    private BorrowRecord findOpenRecord(int copyId) {

        for (BorrowRecord record : borrowingRecords) {

            if (record.getBookCopy().getId() == copyId
                    && !record.isReturned()) {

                return record;
            }
        }

        throw new IllegalStateException("This copy is not on loan");
    }
}
