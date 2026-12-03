
public class AssignmentTwo {

    
    public static void main(String[] args) {
        System.out.println("=== PROG2004 Assessment 2 ===");

        // -----Part 1: the park's people 

        // Staff members who run the park
        Staff rideOperator = new Staff("1", "Tom Reed", 30, "Ride Operator");
        Staff showOperator = new Staff("2", "Lena Vos", 27, "Show Operator");

        System.out.println(rideOperator);
        System.out.println(showOperator);

        // Visitors who come to the park
        Visitor alice = new Visitor("101", "Alice Chen", 25, "Premium");
        Visitor bob = new Visitor("102", "Bob Lee", 32, "Standard");
        Visitor cara = new Visitor("103", "Cara Ng", 19, "Standard");
        // This visitor uses the short constructor, so the ticket defaults to Standard
        Visitor dan = new Visitor("104", "Dan Wu", 41);

        System.out.println(alice);
        System.out.println(bob);
        System.out.println(cara);
        System.out.println(dan);
    }
}
