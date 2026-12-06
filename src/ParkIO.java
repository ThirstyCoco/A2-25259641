import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            for (Visitor visitor : collectVisitors(park)) {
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
       Rebuilds a park from a saved file. A line that cannot be parsed is
       recorded and skipped so the remaining records can still be restored.
    */
    public static Park load(File file) throws ParkLoadException {
        if (file == null) {
            throw new IllegalArgumentException("A file is required.");
        }
        List<String> problems = new ArrayList<>();
        if (!file.exists()) {
            problems.add("File not found: " + file.getPath());
            throw new ParkLoadException(problems);
        }

        List<Staff> staff = new ArrayList<>();
        Map<Integer, Staff> staffById = new HashMap<>();
        Map<Integer, Visitor> visitorsById = new HashMap<>();
        List<Toilet> toilets = new ArrayList<>();
        List<Attraction> attractions = new ArrayList<>();
        Map<Integer, String> operatorIds = new HashMap<>();
        Map<Integer, List<Integer>> queueIds = new HashMap<>();
        Map<Integer, List<Integer>> historyIds = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    parseLine(line, staff, staffById, visitorsById, toilets, attractions,
                            operatorIds, queueIds, historyIds);
                } catch (RuntimeException e) {
                    problems.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            problems.add("File not found: " + file.getPath());
        } catch (IOException e) {
            problems.add("Could not read the file: " + e.getMessage());
        }

        // Second pass: link operators, queues and histories to real objects
        for (Attraction attraction : attractions) {
            String operatorId = operatorIds.get(attraction.getId());
            if (operatorId != null && !operatorId.isEmpty()) {
                Staff operator = staffById.get(Integer.parseInt(operatorId));
                if (operator == null) {
                    problems.add("Attraction " + attraction.getId()
                            + " refers to an unknown operator " + operatorId);
                } else {
                    attraction.assignOperator(operator);
                }
            }
            attraction.restoreLine(resolveVisitors(queueIds.get(attraction.getId()),
                    visitorsById, problems, "queue", attraction.getId()));
            attraction.restoreHistory(resolveVisitors(historyIds.get(attraction.getId()),
                    visitorsById, problems, "history", attraction.getId()));
        }

        Park park = new Park();
        for (Staff member : staff) {
            park.registerStaff(member);
        }
        for (Toilet toilet : toilets) {
            park.registerToilet(toilet);
        }
        for (Attraction attraction : attractions) {
            park.registerAttraction(attraction);
        }

        // Problems are reported, but whatever could still be read is kept
        if (!problems.isEmpty()) {
            System.out.println(problems.size() + " problem(s) found while loading:");
            for (String problem : problems) {
                System.out.println("  - " + problem);
            }
        }
        System.out.println("Restored " + park.getAttractionCount() + " attraction(s) and "
                + toilets.size() + " toilet(s).");
        return park;
    }

    /* Turns one saved line into objects, or throws when the line is unusable. */
    private static void parseLine(String line, List<Staff> staff, Map<Integer, Staff> staffById,
            Map<Integer, Visitor> visitorsById, List<Toilet> toilets, List<Attraction> attractions,
            Map<Integer, String> operatorIds, Map<Integer, List<Integer>> queueIds,
            Map<Integer, List<Integer>> historyIds) {

        String[] fields = line.split(SEP, -1);
        switch (fields[0]) {
            case TAG_STAFF:
                requireFields(fields, 5);
                Staff member = new Staff(fields[1], fields[2],
                        Integer.parseInt(fields[3]), fields[4]);
                staff.add(member);
                staffById.put(Integer.parseInt(member.getId()), member);
                break;
            case TAG_VISITOR:
                requireFields(fields, 5);
                Visitor visitor = new Visitor(fields[1], fields[2],
                        Integer.parseInt(fields[3]), fields[4]);
                visitorsById.put(Integer.parseInt(visitor.getId()), visitor);
                break;
            case TAG_TOILET:
                requireFields(fields, 3);
                toilets.add(new Toilet(fields[1], fields[2]));
                break;
            case TAG_ATTRACTION:
                requireFields(fields, 7);
                int id = Integer.parseInt(fields[1]);
                int batchSize = Integer.parseInt(fields[4]);
                Attraction attraction;
                if ("Ride".equals(fields[2])) {
                    attraction = new Ride(id, fields[3], batchSize);
                } else if ("Show".equals(fields[2])) {
                    attraction = new Show(id, fields[3], batchSize);
                } else {
                    throw new IllegalArgumentException("Unknown attraction type: " + fields[2]);
                }
                attraction.setCyclesRun(Integer.parseInt(fields[6]));
                attractions.add(attraction);
                operatorIds.put(id, fields[5]);
                break;
            case TAG_QUEUE:
                requireFields(fields, 3);
                queueIds.put(Integer.parseInt(fields[1]), splitIds(fields[2]));
                break;
            case TAG_HISTORY:
                requireFields(fields, 3);
                historyIds.put(Integer.parseInt(fields[1]), splitIds(fields[2]));
                break;
            default:
                throw new IllegalArgumentException("Unknown line tag: " + fields[0]);
        }
    }

    /* Checks that a line has exactly the number of fields its tag needs. */
    private static void requireFields(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException(
                    "expected " + expected + " fields but found " + fields.length);
        }
    }

    /* Splits "1;2;3" into a list of ids. An empty field gives an empty list. */
    private static List<Integer> splitIds(String field) {
        List<Integer> ids = new ArrayList<>();
        if (field == null || field.trim().isEmpty()) {
            return ids;
        }
        for (String part : field.split(LIST_SEP)) {
            ids.add(Integer.parseInt(part));
        }
        return ids;
    }

    /* Turns saved ids into the visitors they refer to, reporting unknown ids. */
    private static List<Visitor> resolveVisitors(List<Integer> ids,
            Map<Integer, Visitor> visitorsById, List<String> problems,
            String what, int attractionId) {
        List<Visitor> resolved = new ArrayList<>();
        if (ids == null) {
            return resolved;
        }
        for (Integer id : ids) {
            Visitor visitor = visitorsById.get(id);
            if (visitor == null) {
                problems.add("Attraction " + attractionId + " " + what
                        + " refers to an unknown visitor " + id);
            } else {
                resolved.add(visitor);
            }
        }
        return resolved;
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
