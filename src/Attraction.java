import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/*
   A park attraction that visitors queue for and that a staff member operates.
   The rules for running a cycle are left to the concrete subclasses.
*/
public abstract class Attraction implements Runnable {

    /* Pause between cycles so concurrent attractions visibly interleave. */
    private static final int CYCLE_DELAY_MS = 500;

    private final int id;
    private final String name;
    private final int batchSize;
    private final Queue<Visitor> line = new ArrayDeque<>();
    private final List<Visitor> history = new ArrayList<>();
    private Staff operator;
    private int cyclesRun;
    private int cyclesToRun = 1;
    private ServedCounter counter;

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

    /* Read-only accessors for the details every attraction shares. */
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

    /* True when this attraction is allowed to run a cycle right now. */
    protected abstract boolean canRun();

    /* The reason a cycle cannot run, shown in the refusal message. */
    protected abstract String getRefusalReason();

    /* True when at least one visitor is waiting for this attraction. */
    protected boolean hasWaitingVisitors() {
        return !line.isEmpty();
    }

    /* How many cycles this attraction has completed so far. */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /* Restores the cycle count when a saved park is loaded. */
    public void setCyclesRun(int cycles) {
        this.cyclesRun = cycles;
    }

    /* Restores a saved waiting line, keeping its original order. */
    public void restoreLine(List<Visitor> visitors) {
        line.clear();
        line.addAll(visitors);
    }

    /* Restores a saved visit history, keeping repeats and their order. */
    public void restoreHistory(List<Visitor> visitors) {
        history.clear();
        history.addAll(visitors);
    }

    /*
       Runs one cycle. The shared steps are written once here and the rule for
       whether the cycle may run is supplied by each subclass through canRun().
       It is final so no subclass can change the order of these steps.
    */
    public final void runCycle() {
        if (!canRun()) {
            System.out.println(name + " cannot run: " + getRefusalReason() + ".");
            return;
        }
        int seats = Math.min(batchSize, line.size());
        for (int i = 0; i < seats; i++) {
            recordServed(line.poll());
        }
        cyclesRun++;
        if (counter != null) {
            counter.add(seats);
        }
        System.out.println(name + " completed cycle #" + cyclesRun
                + " with " + seats + " visitor(s).");
    }

    /* Sets how many cycles this attraction runs when started as a task. */
    public void setCyclesToRun(int cycles) {
        if (cycles < 1) {
            throw new IllegalArgumentException("At least one cycle is required.");
        }
        this.cyclesToRun = cycles;
    }

    /* Gives this attraction the park-wide counter it should update. */
    public void setCounter(ServedCounter counter) {
        this.counter = counter;
    }

    /*
       Runs this attraction as a task. The delay between cycles gives other
       threads a chance to run, so several attractions can be seen working at
       the same time.
    */
    @Override
    public void run() {
        for (int i = 0; i < cyclesToRun; i++) {
            runCycle();
            try {
                Thread.sleep(CYCLE_DELAY_MS);
            } catch (InterruptedException e) {
                System.out.println(name + " was interrupted and stopped early.");
                return;
            }
        }
    }

    /* Adds a visitor to the back of the waiting line. */
    public void addToQueue(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required to join the line.");
        }
        line.offer(visitor);
        System.out.println(visitor.getName() + " joined the line for " + name
                + " (" + line.size() + " waiting).");
    }

    /* Removes and returns the visitor who has waited longest, or null. */
    public Visitor removeNextVisitor() {
        Visitor next = line.poll();
        if (next == null) {
            System.out.println("Nobody is waiting for " + name + ".");
            return null;
        }
        System.out.println(next.getName() + " was removed from the line for " + name + ".");
        return next;
    }

    /* Prints the waiting line in the order the visitors joined it. */
    public void displayQueue() {
        System.out.println("Waiting line for " + name + ":");
        if (line.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : line) {
            System.out.println("  " + position + ". " + visitor.getName());
            position++;
        }
    }

    /* Returns a copy of the line so callers cannot change it from outside. */
    public List<Visitor> getLineSnapshot() {
        return new ArrayList<>(line);
    }

    /*
       Records that a visitor has been served. A visitor may appear more than
       once because the same person can come back to the same attraction.
    */
    public void recordServed(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required to record a visit.");
        }
        history.add(visitor);
        System.out.println(visitor.getName() + " was recorded as served by " + name
                + " (" + history.size() + " recorded so far).");
    }

    /* True when this visitor appears anywhere in the history. */
    public boolean hasServed(Visitor visitor) {
        return history.contains(visitor);
    }

    /* The number of visits recorded, counting repeat visitors each time. */
    public int getServedCount() {
        return history.size();
    }

    /* Prints the history in the order the visits happened. */
    public void displayHistory() {
        System.out.println("Visits recorded for " + name + ":");
        if (history.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        int position = 1;
        for (Visitor visitor : history) {
            System.out.println("  " + position + ". " + visitor.getName());
            position++;
        }
    }

    /* Returns a copy of the history so callers cannot change it from outside. */
    public List<Visitor> getHistorySnapshot() {
        return new ArrayList<>(history);
    }

    /* Prints the history youngest first, using the visitor's natural order. */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("Visits recorded for " + name + " sorted by age:");
        printVisitorsWithAge(sorted);
    }

    /* Prints the history by name, then age, using a separate Comparator. */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted, new VisitorNameComparator());
        System.out.println("Visits recorded for " + name + " sorted by name then age:");
        printVisitorsWithAge(sorted);
    }

    /* Shared printing for the sorted views, showing age so the order is visible. */
    private void printVisitorsWithAge(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor.getName() + " (age " + visitor.getAge() + ")");
        }
    }

    /* Uses getTypeName() so every subclass prints its own type automatically. */
    @Override
    public String toString() {
        String operatorName = (operator == null) ? "none" : operator.getName();
        return getTypeName() + "[" + id + ", " + name + ", up to " + batchSize
                + " per cycle, operator: " + operatorName + "]";
    }
}
