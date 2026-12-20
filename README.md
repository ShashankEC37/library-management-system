# Library Management System

## Design notes

### Dependency injection

`LendingService` receives its `Inventory` and `PatronRegistry` through its
constructor instead of creating them. Every part of the program therefore works
with the same books and patrons. If `LendingService` created its own
`Inventory`, it would get a separate, empty one.
