package library;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;

public class PatronRegistry {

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
    }

    public Optional<Patron> findPatron(int id) {
        return Optional.ofNullable(patrons.get(id));
    }

    public List<Patron> getAllPatrons() {
        return new ArrayList<>(patrons.values());
    }
}