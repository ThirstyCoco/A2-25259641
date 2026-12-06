import java.util.ArrayList;
import java.util.List;

/*
   Thrown when a saved park cannot be read back. It carries every problem
   found rather than stopping at the first one, so one bad line does not hide
   the rest of the damage.
*/
public class ParkLoadException extends Exception {

    private final List<String> problems;

    /* Creates the exception from the list of problems that were found. */
    public ParkLoadException(List<String> problems) {
        super(problems.size() + " problem(s) while loading the park");
        this.problems = new ArrayList<>(problems);
    }

    /* Returns every problem found, in the order they appeared. */
    public List<String> getProblems() {
        return new ArrayList<>(problems);
    }
}
