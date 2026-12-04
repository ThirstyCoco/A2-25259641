import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssignmentTwo {

    public static void main(String[] args) {
        System.out.println("=== PROG2004 Assessment 2 ===");

        // ----- Part 1: the park's people -----

        Staff rideOperator = new Staff("1", "Tom Reed", 30, "Ride Operator");
        Staff showOperator = new Staff("2", "Lena Vos", 27, "Show Operator");

        System.out.println(rideOperator);
        System.out.println(showOperator);

        Visitor alice = new Visitor("101", "Alice Chen", 25, "Premium");
        Visitor bob = new Visitor("102", "Bob Lee", 32, "Standard");
        Visitor cara = new Visitor("103", "Cara Ng", 19, "Standard");
        Visitor dan = new Visitor("104", "Dan Wu", 41);

        List<Visitor> visitors = new ArrayList<>();
        // Added out of order so the sort has something to do
        visitors.add(cara);
        visitors.add(dan);
        visitors.add(alice);
        visitors.add(bob);

        System.out.println();
        System.out.println("Visitors as they arrived:");
        for (Visitor visitor : visitors) {
            System.out.println(visitor);
        }

        Collections.sort(visitors);

        System.out.println();
        System.out.println("Visitors sorted by age:");
        for (Visitor visitor : visitors) {
            System.out.println(visitor);
        }
    }
}
