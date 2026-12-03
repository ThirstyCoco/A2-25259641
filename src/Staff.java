import java.util.Objects;

/* A member of staff who operates the park's attractions. */
public class Staff {

    private final String id;
    private final String name;
    private final int age;
    private final String position;

    /*
     * Creates a staff member. Every value is required and is checked here so
     * that a Staff object can never exist in an invalid state.
     *
     * @param id       the staff id, digits only
     * @param name     the staff member's name
     * @param age      the staff member's age
     * @param position the job this person does, for example "Ride Operator"
     * @throws IllegalArgumentException when any value is missing or not usable
     */
    public Staff(String id, String name, int age, String position) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Staff id must contain digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff name must not be empty.");
        }
        // Park staff must be at least 16 to operate an attraction
        if (age < 16 || age > 70) {
            throw new IllegalArgumentException("Staff age must be between 16 and 70.");
        }
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff position must not be empty.");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.position = position.trim();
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

    public String getPosition() {
        return position;
    }

    /** Two staff members are the same person when they have the same id. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Staff other = (Staff) o;
        return Objects.equals(id, other.id);
    }

    /** Uses the same field as equals so the two methods stay consistent. */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** Returns a readable description used whenever a staff member is printed. */
    @Override
    public String toString() {
        return "Staff[" + id + ", " + name + ", age " + age + ", " + position + "]";
    }
}
