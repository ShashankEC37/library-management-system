# Library Management System

A small in-memory library system in plain Java.

## Features

- Add, update, remove and search books (by title, author or ISBN)
- Register and update patrons
- Check out and return copies, with borrowing history

## Run

```sh
javac -d out src/library/*.java
java -cp out library.Main
```

## Class diagram

```mermaid
classDiagram
    class Library {
        +addBook(book)
        +search(strategy, query) List~Book~
        +registerPatron(name, email, phoneNumber) Patron
        +checkout(isbn, patronId) BorrowRecord
        +returnCopy(copyId)
    }

    class Inventory {
        -Map~String, Book~ books
        -Map~Integer, BookCopy~ copies
        +addBook(book)
        +addCopy(isbn) BookCopy
        +removeBook(isbn)
        +search(strategy, query) List~Book~
        +findAvailableCopy(isbn) Optional~BookCopy~
    }

    class PatronRegistry {
        -Map~Integer, Patron~ patrons
        +registerPatron(name, email, phoneNumber) Patron
        +updatePatron(id, name, email, phoneNumber)
        +findPatron(id) Optional~Patron~
    }

    class LendingService {
        -List~BorrowRecord~ borrowingRecords
        +checkout(isbn, patronId) BorrowRecord
        +returnCopy(copyId)
        +getHistory(patronId) List~BorrowRecord~
    }

    class Book {
        -String isbn
        -String title
        -String author
        -int year
        +updateDetails(title, author, year)
    }

    class BookCopy {
        -int id
        -boolean isAvailable
        +borrow()
        +returnBook()
    }

    class Patron {
        -int id
        -String name
        -String email
        -String phoneNumber
    }

    class BorrowRecord {
        -LocalDate borrowDate
        -LocalDate returnDate
        +isReturned() boolean
        +closeBorrowing()
    }

    class SearchStrategy {
        <<interface>>
        +matches(book, query) boolean
    }

    Library *-- Inventory : owns
    Library *-- PatronRegistry : owns
    Library *-- LendingService : owns

    LendingService --> Inventory : uses
    LendingService --> PatronRegistry : uses
    LendingService *-- BorrowRecord : owns

    Inventory o-- Book : stores
    Inventory *-- BookCopy : owns
    Inventory ..> SearchStrategy : uses
    PatronRegistry *-- Patron : owns

    BookCopy --> Book : uses
    BorrowRecord --> BookCopy : uses
    BorrowRecord --> Patron : uses

    TitleSearch ..|> SearchStrategy : implements
    AuthorSearch ..|> SearchStrategy : implements
    IsbnSearch ..|> SearchStrategy : implements
```

## Design notes

### Facade

`Library` is the single entry point. It creates the other parts and passes
calls on to them.

### Strategy

`Inventory.search` takes a `SearchStrategy`, so a new kind of search needs only
a new class.

### Dependency injection

`LendingService` receives its `Inventory` and `PatronRegistry` through its
constructor instead of creating them. Every part of the program therefore works
with the same books and patrons. If `LendingService` created its own
`Inventory`, it would get a separate, empty one.

### SOLID

- **Single responsibility:** `Inventory` handles books and copies,
  `PatronRegistry` handles patrons, and `LendingService` handles loans.
- **Open/closed:** a new search is a new `SearchStrategy` class, and
  `Inventory` stays as it is.
- **Liskov substitution:** `Inventory.search` works the same way whether it is
  given a `TitleSearch`, an `AuthorSearch` or an `IsbnSearch`.
- **Interface segregation:** `SearchStrategy` has only one method, so a search
  class never has to implement something it doesn't need.
- **Dependency inversion:** `Inventory` depends on the `SearchStrategy`
  interface, not on a specific search class.

### Logging

Completed changes, such as a checkout or a new book, are logged as `INFO`.
Checkouts with no free copy and removals of a book on loan are logged as
`WARNING`. Messages use ids, not personal data.

## Known limitations

- `returnBook()` is public, so a caller can free a copy directly and leave its
  borrow record open.
- Finding a free copy loops through every copy in the library.
- Data is kept in memory, so it is lost when the program exits.
