/*
   A toilet is not an attraction: nobody queues for it and no staff member
   operates it. It is only inspected, so it implements Inspectable without
   extending Attraction at all.
*/
public class Toilet implements Inspectable {

    private final String id;
    private final String location;
    private boolean underInspection;
    private String lastResult;

    /* Creates a toilet at the given location. */
    public Toilet(String id, String location) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet id must not be empty.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet location must not be empty.");
        }
        this.id = id.trim();
        this.location = location.trim();
    }

    /* Read-only accessors for the toilet's identity and location. */
    public String getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public void startInspection() {
        if (underInspection) {
            System.out.println("Toilet " + id + " is already under inspection.");
            return;
        }
        underInspection = true;
        System.out.println("Toilet " + id + " (" + location + ") is closed for inspection.");
    }

    @Override
    public void finishInspection(String result) {
        if (!underInspection) {
            System.out.println("Toilet " + id + " is not under inspection.");
            return;
        }
        underInspection = false;
        lastResult = result;
        System.out.println("Toilet " + id + " has reopened. Inspection result: " + result);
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

    @Override
    public String toString() {
        return "Toilet[" + id + ", " + location + ", " + getInspectionStatus() + "]";
    }
}
