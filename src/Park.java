import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
   The park owns every attraction, toilet and staff member. Attractions are
   kept in a map keyed by id so one can be found without scanning a list.
*/
public class Park {

    private final Map<Integer, Attraction> attractions = new HashMap<>();
    private final List<Toilet> toilets = new ArrayList<>();
    private final List<Staff> staff = new ArrayList<>();
    private final ServedCounter servedCounter = new ServedCounter();

    /* Adds an attraction, replacing any existing attraction with the same id. */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required.");
        }
        attractions.put(attraction.getId(), attraction);
        attraction.setCounter(servedCounter);
        System.out.println("Registered " + attraction.getTypeName() + ": " + attraction.getName() + ".");
    }

    /* Returns the attraction with this id, or null when there is no such id. */
    public Attraction findAttraction(int id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("No attraction found with id " + id + ".");
        }
        return found;
    }

    /* Adds a toilet to the park. */
    public void registerToilet(Toilet toilet) {
        if (toilet == null) {
            throw new IllegalArgumentException("A toilet is required.");
        }
        toilets.add(toilet);
        System.out.println("Registered toilet " + toilet.getId() + " at " + toilet.getLocation() + ".");
    }

    /* Adds a staff member to the park. */
    public void registerStaff(Staff member) {
        if (member == null) {
            throw new IllegalArgumentException("A staff member is required.");
        }
        staff.add(member);
        System.out.println("Registered staff: " + member.getName() + ".");
    }

    /* The number of attractions currently registered. */
    public int getAttractionCount() {
        return attractions.size();
    }

    /*
       Returns the attractions ordered by id. A HashMap has no order of its
       own, so the ids are sorted first to keep the output stable.
    */
    public List<Attraction> getAttractions() {
        List<Integer> ids = new ArrayList<>(attractions.keySet());
        Collections.sort(ids);
        List<Attraction> ordered = new ArrayList<>();
        for (Integer id : ids) {
            ordered.add(attractions.get(id));
        }
        return ordered;
    }

    /* Visits recorded by one attraction, counting the same visitor each time. */
    public int getSeatsServed(int attractionId) {
        Attraction attraction = attractions.get(attractionId);
        if (attraction == null) {
            System.out.println("No attraction found with id " + attractionId + ".");
            return 0;
        }
        return attraction.getServedCount();
    }

    /* Prints the number of seats each attraction has served. */
    public void reportSeats() {
        System.out.println("Seats served by each attraction:");
        for (Attraction attraction : getAttractions()) {
            System.out.println("  " + attraction.getName() + ": " + attraction.getServedCount());
        }
    }

    /*
       Counts the different people the park has served. Every history is added
       to a Set, so a visitor who came back several times is counted once.
    */
    public int getDistinctVisitorCount() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : getAttractions()) {
            distinct.addAll(attraction.getHistorySnapshot());
        }
        return distinct.size();
    }

    /* Prints how many different visitors the park has served in total. */
    public void reportDistinctVisitors() {
        System.out.println("Distinct visitors served across the park: " + getDistinctVisitorCount());
    }

    /* Returns a copy of the toilets so callers cannot change the list. */
    public List<Toilet> getToilets() {
        return new ArrayList<>(toilets);
    }

    /* Returns a copy of the staff so callers cannot change the list. */
    public List<Staff> getStaff() {
        return new ArrayList<>(staff);
    }

    /*
       Runs every attraction at the same time. A fixed-size thread pool does
       the scheduling, and the counter is updated from several threads.
    */
    public void openPark(int cyclesPerAttraction) {
        List<Attraction> all = getAttractions();
        if (all.isEmpty()) {
            System.out.println("There are no attractions to open.");
            return;
        }
        System.out.println("Opening the park with " + all.size() + " attraction(s).");

        ExecutorService pool = Executors.newFixedThreadPool(all.size());
        for (Attraction attraction : all) {
            attraction.setCyclesToRun(cyclesPerAttraction);
            pool.execute(attraction);
        }
        pool.shutdown();

        try {
            // Wait here until every attraction has finished its cycles
            pool.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            System.out.println("Stopped waiting for the attractions early.");
        }

        System.out.println("All attractions have finished.");
        System.out.println("Total visitors served across the park: " + servedCounter.getTotal());
    }
}
