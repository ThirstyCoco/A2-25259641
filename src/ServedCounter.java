/*
   A park-wide count of visitors served. The methods are synchronized because
   several attractions update the same total at the same time, and an
   unsynchronised read-modify-write would lose updates.
*/
public class ServedCounter {

    private int total;

    /* Adds served visitors to the running total. */
    public synchronized void add(int visitors) {
        total += visitors;
    }

    /* Returns the total served so far. */
    public synchronized int getTotal() {
        return total;
    }
}
