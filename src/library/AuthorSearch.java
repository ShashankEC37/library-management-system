package library;

import java.util.Locale;

public class AuthorSearch implements SearchStrategy {

    @Override
    public boolean matches(Book book, String query) {
        return book.getAuthor().toLowerCase(Locale.ROOT)
            .contains(query.toLowerCase(Locale.ROOT));
    }
}
