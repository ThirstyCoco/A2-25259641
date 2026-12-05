import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /* Returns a copy of the attractions so callers cannot change the map. */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }
}
