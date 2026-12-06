import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/*
   Reads and writes a whole park as one tagged text file. Every line starts
   with a tag so the loader knows what kind of record it is, and objects are
   linked by id rather than by copying whole objects into the file.
*/
public class ParkIO {

    private static final String SEP = ",";
    private static final String LIST_SEP = ";";

    private static final String TAG_STAFF = "STAFF";
    private static final String TAG_VISITOR = "VISITOR";
    private static final String TAG_TOILET = "TOILET";
    private static final String TAG_ATTRACTION = "ATTRACTION";
    private static final String TAG_QUEUE = "QUEUE";
    private static final String TAG_HISTORY = "HISTORY";

    /* Writes the park to a text file and returns true when the save worked. */
    public static boolean save(Park park, File file) {
        if (park == null || file == null) {
            throw new IllegalArgumentException("A park and a file are required.");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // Staff first, because attractions refer to an operator by id
            for (Staff member : park.getStaff()) {
                writer.write(String.join(SEP, TAG_STAFF, member.getId(), member.getName(),
                        String.valueOf(member.getAge()), member.getPosition()));
                writer.newLine();
            }

            // Then every visitor that appears in a queue or a history
            List<Visitor> visitors = collectVisitors(park);
            for (Visitor visitor : visitors) {
                writer.write(String.join(SEP, TAG_VISITOR, visitor.getId(), visitor.getName(),
                        String.valueOf(visitor.getAge()), visitor.getTicketType()));
                writer.newLine();
            }

            for (Toilet toilet : park.getToilets()) {
                writer.write(String.join(SEP, TAG_TOILET, toilet.getId(), toilet.getLocation()));
                writer.newLine();
            }

            // Then the attractions themselves
            for (Attraction attraction : park.getAttractions()) {
                Staff operator = attraction.getOperator();
                String operatorId = (operator == null) ? "" : operator.getId();
                writer.write(String.join(SEP, TAG_ATTRACTION,
                        String.valueOf(attraction.getId()),
                        attraction.getTypeName(),
                        attraction.getName(),
                        String.valueOf(attraction.getBatchSize()),
                        operatorId,
                        String.valueOf(attraction.getCyclesRun())));
                writer.newLine();
            }

            // Finally the queue and the history of each attraction
            for (Attraction attraction : park.getAttractions()) {
                writer.write(TAG_QUEUE + SEP + attraction.getId() + SEP
                        + joinVisitorIds(attraction.getLineSnapshot()));
                writer.newLine();
            }
            for (Attraction attraction : park.getAttractions()) {
                writer.write(TAG_HISTORY + SEP + attraction.getId() + SEP
                        + joinVisitorIds(attraction.getHistorySnapshot()));
                writer.newLine();
            }

            System.out.println("Saved the park to " + file.getPath() + ".");
            return true;
        } catch (IOException e) {
            System.out.println("Could not save the park: " + e.getMessage());
            return false;
        }
    }

    /*
       Collects each visitor once. A plain list is used with contains() so the
       order stays the same every time the park is saved.
    */
    private static List<Visitor> collectVisitors(Park park) {
        List<Visitor> visitors = new ArrayList<>();
        for (Attraction attraction : park.getAttractions()) {
            for (Visitor visitor : attraction.getLineSnapshot()) {
                if (!visitors.contains(visitor)) {
                    visitors.add(visitor);
                }
            }
            for (Visitor visitor : attraction.getHistorySnapshot()) {
                if (!visitors.contains(visitor)) {
                    visitors.add(visitor);
                }
            }
        }
        return visitors;
    }

    /* Joins visitor ids into one field, leaving it empty when there are none. */
    private static String joinVisitorIds(List<Visitor> visitors) {
        List<String> ids = new ArrayList<>();
        for (Visitor visitor : visitors) {
            ids.add(visitor.getId());
        }
        return String.join(LIST_SEP, ids);
    }
}
