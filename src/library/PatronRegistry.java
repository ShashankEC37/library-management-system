package library;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;

public class PatronRegistry {

    private static final Logger LOGGER =
        Logger.getLogger(PatronRegistry.class.getName());

    private final Map<Integer, Patron> patrons = new HashMap<>();

    private int nextPatronId = 1;

    public Patron registerPatron(
            String name,
            String email,
            String phoneNumber) {

        Patron patron = new Patron(
            nextPatronId++,
            name,
            email,
            phoneNumber
        );

        patrons.put(patron.getId(), patron);

        LOGGER.info("Patron registered: patron " + patron.getId());

        return patron;
    }

    public void updatePatron(
            int id,
            String name,
            String email,
            String phoneNumber) {

        Patron patron = patrons.get(id);

        if (patron == null) {
            throw new IllegalArgumentException("Patron does not exist");
        }

        patron.setName(name);
        patron.setEmail(email);
        patron.setPhoneNumber(phoneNumber);

        LOGGER.info("Patron updated: patron " + id);
    }

    public Optional<Patron> findPatron(int id) {
        return Optional.ofNullable(patrons.get(id));
    }

    public List<Patron> getAllPatrons() {
        return new ArrayList<>(patrons.values());
    }
}