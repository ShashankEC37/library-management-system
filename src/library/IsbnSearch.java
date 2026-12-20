package library;

public class IsbnSearch implements SearchStrategy {

    @Override
    public boolean matches(Book book, String query) {
        return book.getIsbn().equals(query);
    }
}
