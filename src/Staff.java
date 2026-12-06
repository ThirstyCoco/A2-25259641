import java.util.Objects;

/* A member of staff who operates the park's attractions. */
public class Staff {

    private final String id;
    private final String name;
    private final int age;
    private final String position;

    /* Creates a staff member and rejects any value that cannot be used. */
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

    /* Read-only accessors for the details recorded about a staff member. */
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

    /*
       Inspects any item that can be inspected. The parameter type is the
       interface, so this one method works for rides and for toilets alike.
    */
    public String performInspection(Inspectable item) {
        if (item == null) {
            throw new IllegalArgumentException("There is nothing to inspect.");
        }
        item.startInspection();
        // The item is closed at this point, so its status shows the inspection
        System.out.println("  status while closed: " + item.getInspectionStatus());
        item.finishInspection("passed");
        return name + " completed the inspection. Now: " + item.getInspectionStatus();
    }

    /* Two staff members are the same person when they have the same id. */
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

    /* Uses the same field as equals so the two methods stay consistent. */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /* Returns a readable description used whenever a staff member is printed. */
    @Override
    public String toString() {
        return "Staff[" + id + ", " + name + ", age " + age + ", " + position + "]";
    }
}
