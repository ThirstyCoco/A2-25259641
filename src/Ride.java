/*
   A ride that only runs when visitors are waiting, and that can be inspected
   by a staff member. A ride is closed while its inspection is underway.
*/
public class Ride extends Attraction implements Inspectable {

    private boolean underInspection;
    private String lastResult;

    /* Creates a ride that serves at most batchSize visitors per cycle. */
    public Ride(int id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    public String getTypeName() {
        return "Ride";
    }

    /* A ride needs an operator, at least one visitor and an open attraction. */
    @Override
    protected boolean canRun() {
        return getOperator() != null && hasWaitingVisitors() && !underInspection;
    }

    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        if (underInspection) {
            return "closed for inspection";
        }
        return "no visitors waiting";
    }

    @Override
    public void startInspection() {
        if (underInspection) {
            System.out.println(getName() + " is already under inspection.");
            return;
        }
        underInspection = true;
        System.out.println(getName() + " is closed for inspection.");
    }

    @Override
    public void finishInspection(String result) {
        if (!underInspection) {
            System.out.println(getName() + " is not under inspection.");
            return;
        }
        underInspection = false;
        lastResult = result;
        System.out.println(getName() + " has reopened. Inspection result: " + result);
    }

    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    @Override
    public String getLastInspectionResult() {
        return lastResult;
    }

    @Override
    public String getInspectionStatus() {
        if (underInspection) {
            return "under inspection";
        }
        if (lastResult == null) {
            return "never inspected";
        }
        return "last inspection: " + lastResult;
    }
}
