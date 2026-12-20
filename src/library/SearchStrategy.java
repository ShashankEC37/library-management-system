package library;

public interface SearchStrategy {

    boolean matches(Book book, String query);
}
