package library;

import java.util.Locale;

public class AuthorSearch implements SearchStrategy {

    @Override
    public boolean matches(Book book, String query) {

        String author = book.getAuthor();

        return author != null
            && author.toLowerCase(Locale.ROOT)
                .contains(query.toLowerCase(Locale.ROOT));
    }
}
