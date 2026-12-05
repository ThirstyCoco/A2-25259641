/*
   A show that runs on a fixed schedule. Unlike a ride it still performs when
   nobody is waiting, which is why it does not implement Inspectable either:
   shows are not inspected in this system.
*/
public class Show extends Attraction {

    /* Creates a show that admits at most batchSize visitors per cycle. */
    public Show(int id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    public String getTypeName() {
        return "Show";
    }

    /* A show only needs an operator: it performs even with no audience. */
    @Override
    protected boolean canRun() {
        return getOperator() != null;
    }

    @Override
    protected String getRefusalReason() {
        return "no operator assigned";
    }
}