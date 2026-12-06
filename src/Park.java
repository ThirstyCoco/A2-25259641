import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
   The park owns every attraction, toilet and staff member. Attractions are
   kept in a map keyed by id so one can be found without scanning a list.
*/
public class Park {

    private final Map<Integer, Attraction> attractions = new HashMap<>();
    private final List<Toilet> toilets = new ArrayList<>();
    private final List<Staff> staff = new ArrayList<>();

    /* Adds an attraction, replacing any existing attraction with the same id. */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required.");
        }
        attractions.put(attraction.getId(), attraction);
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
}
