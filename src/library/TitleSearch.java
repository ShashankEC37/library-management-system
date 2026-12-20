package library;

import java.util.Locale;

public class TitleSearch implements SearchStrategy {

    @Override
    public boolean matches(Book book, String query) {

        String title = book.getTitle();

        return title != null
            && title.toLowerCase(Locale.ROOT)
                .contains(query.toLowerCase(Locale.ROOT));
    }
}
