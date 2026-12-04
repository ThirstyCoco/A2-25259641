/*
   Anything in the park that a staff member can inspect: currently rides and
   toilets. An item is closed while its inspection is underway and reopens
   once the inspection finishes.
*/
public interface Inspectable {

    /* Closes the item and marks an inspection as underway. */
    void startInspection();

    /* Records the inspection outcome and reopens the item. */
    void finishInspection(String result);

    /* True while the item is closed for an inspection. */
    boolean isUnderInspection();

    /* The result of the most recent inspection, or null if never inspected. */
    String getLastInspectionResult();

    /* A short description of the inspection state, used for printing. */
    String getInspectionStatus();
}
