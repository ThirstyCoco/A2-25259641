import java.util.Objects;

/** A person who visits the park and queues for its attractions. */
public class Visitor implements Comparable<Visitor> {

    private final String id;
    private final String name;
    private final int age;
    private final String ticketType;

    /**
     * Creates a visitor. Every value is checked here so that a Visitor can
     * never be created in an invalid state.
     *
     * @param id         the visitor id, digits only
     * @param name       the visitor's name
     * @param age        the visitor's age
     * @param ticketType the ticket the visitor holds, for example "Standard"
     * @throws IllegalArgumentException when any value is missing or not usable
     */
    public Visitor(String id, String name, int age, String ticketType) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Visitor id must contain digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name must not be empty.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Visitor age must be between 0 and 120.");
        }
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor ticket type must not be empty.");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.ticketType = ticketType.trim();
    }

    /**
     * Creates a visitor with the default ticket type, for the common case
     * where the caller does not care about the ticket.
     *
     * @param id   the visitor id, digits only
     * @param name the visitor's name
     * @param age  the visitor's age
     * @throws IllegalArgumentException when any value is missing or not usable
     */
    public Visitor(String id, String name, int age) {
        // Delegate so the validation rules are written only once
        this(id, name, age, "Standard");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getTicketType() {
        return ticketType;
    }

    /** Visitors are ordered by age, youngest first. */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    /** Two visitors are the same person when they have the same id. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Visitor other = (Visitor) o;
        return Objects.equals(id, other.id);
    }

    /** Uses the same field as equals so the two methods stay consistent. */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** Returns a readable description used whenever a visitor is printed. */
    @Override
    public String toString() {
        return "Visitor[" + id + ", " + name + ", age " + age + ", " + ticketType + "]";
    }
}
