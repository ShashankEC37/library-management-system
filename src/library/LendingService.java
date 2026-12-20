package library;

import java.util.ArrayList;
import java.util.List;

public class LendingService {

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
            .orElseThrow(() -> new IllegalStateException(
                "No available copy of this book"
            ));

        BorrowRecord record = new BorrowRecord(copy, patron);

        // Phase 2: Update the copy and the log.
        copy.borrow();
        borrowingRecords.add(record);

        return record;
    }

    public void returnCopy(int copyId) {

        BorrowRecord record = findOpenRecord(copyId);

        // returnBook() can still throw, so it runs before the record is
        // closed. closeBorrowing() cannot: the record is known to be open.
        record.getBookCopy().returnBook();
        record.closeBorrowing();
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
