/*
   A park attraction that visitors queue for and that a staff member operates.
   The rules for running a cycle are left to the concrete subclasses.
*/
public abstract class Attraction {

    private final int id;
    private final String name;
    private final int batchSize;
    private Staff operator;

    /* Creates an attraction that serves at most batchSize visitors per cycle. */
    protected Attraction(int id, String name, int batchSize) {
        if (id <= 0) {
            throw new IllegalArgumentException("Attraction id must be a positive number.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be empty.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle.");
        }
        this.id = id;
        this.name = name.trim();
        this.batchSize = batchSize;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public Staff getOperator() {
        return operator;
    }

    /* Gives this attraction a staff member to operate it. */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("An operator is required.");
        }
        this.operator = staff;
        System.out.println(staff.getName() + " is now operating " + name + ".");
    }

    /* Removes the current operator, leaving the attraction unstaffed. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println(name + " has no operator to remove.");
            return;
        }
        System.out.println(operator.getName() + " is no longer operating " + name + ".");
        this.operator = null;
    }

    /* The name of this kind of attraction, used when printing. */
    public abstract String getTypeName();

    /* Uses getTypeName() so every subclass prints its own type automatically. */
    @Override
    public String toString() {
        String operatorName = (operator == null) ? "none" : operator.getName();
        return getTypeName() + "[" + id + ", " + name + ", up to " + batchSize
                + " per cycle, operator: " + operatorName + "]";
    }
}
