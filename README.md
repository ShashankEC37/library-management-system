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
    class SearchStrategy {
        <<interface>>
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
