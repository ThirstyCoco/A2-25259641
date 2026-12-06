import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssignmentTwo {

    public static void main(String[] args) throws ParkLoadException {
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

        // ----- Part 2: attractions and their capabilities -----

        // Created here as well so this section runs even if Part 1 is commented out
        Staff coasterOperator = new Staff("3", "Nina Park", 34, "Ride Operator");

        Ride coaster = new Ride(1, "Roller Coaster", 20);
        Ride carousel = new Ride(2, "Carousel", 12);

        System.out.println();
        System.out.println("Attractions before an operator is assigned:");
        System.out.println(coaster);
        System.out.println(carousel);

        coaster.assignOperator(coasterOperator);
        System.out.println();
        System.out.println("After assigning an operator:");
        System.out.println(coaster);

        coaster.removeOperator();
        System.out.println();
        System.out.println("After removing the operator:");
        System.out.println(coaster);

        // A show is an attraction too, but it is not inspected and it can run
        // with an empty audience. Those differences arrive in Part 5.
        Show seaLionShow = new Show(3, "Sea Lion Show", 100);

        System.out.println();
        System.out.println("Second type of attraction:");
        System.out.println(seaLionShow);

        // A toilet is inspectable but is not an attraction: no queue, no operator
        Toilet toilet = new Toilet("T1", "Near the main entrance");

        System.out.println();
        System.out.println("Third kind of inspectable item:");
        System.out.println(toilet);

        // The same Staff method inspects a ride and a toilet. A show cannot be
        // passed in, because Show does not implement Inspectable.
        System.out.println();
        System.out.println("Inspections by staff:");
        System.out.println(coasterOperator.performInspection(coaster));
        System.out.println(coasterOperator.performInspection(toilet));

        // ----- Part 3: the waiting line -----

        Staff queueOperator = new Staff("4", "Ravi Menon", 29, "Ride Operator");
        Ride ferrisWheel = new Ride(4, "Ferris Wheel", 6);
        ferrisWheel.assignOperator(queueOperator);

        Visitor ivy = new Visitor("201", "Ivy Tan", 22);
        Visitor jack = new Visitor("202", "Jack Ma", 35);
        Visitor kim = new Visitor("203", "Kim Lee", 28);

        System.out.println();
        System.out.println("Visitors join the line:");
        ferrisWheel.addToQueue(ivy);
        ferrisWheel.addToQueue(jack);
        ferrisWheel.addToQueue(kim);

        System.out.println();
        ferrisWheel.displayQueue();

        System.out.println();
        System.out.println("Serve the next visitor:");
        ferrisWheel.removeNextVisitor();

        System.out.println();
        ferrisWheel.displayQueue();

        System.out.println();
        System.out.println("Serve the remaining visitors:");
        ferrisWheel.removeNextVisitor();
        ferrisWheel.removeNextVisitor();
        // One extra call shows what happens when the line is already empty
        ferrisWheel.removeNextVisitor();

        System.out.println();
        ferrisWheel.displayQueue();

        // ----- Part 4: the visit history -----

        Staff historyOperator = new Staff("5", "Priya Shah", 31, "Ride Operator");
        Ride dropTower = new Ride(5, "Drop Tower", 2);
        dropTower.assignOperator(historyOperator);

        Visitor wendy = new Visitor("301", "Wendy Zhou", 27);
        Visitor aaron = new Visitor("302", "Aaron Bell", 41);
        Visitor mia = new Visitor("303", "Mia Chen", 19);

        System.out.println();
        System.out.println("Recording visits:");
        dropTower.recordServed(wendy);
        dropTower.recordServed(aaron);
        dropTower.recordServed(mia);
        // The same visitor comes back, so this history allows a repeat
        dropTower.recordServed(mia);

        System.out.println();
        System.out.println("Has Aaron been served? " + dropTower.hasServed(aaron));
        System.out.println("Has a brand new visitor been served? "
                + dropTower.hasServed(new Visitor("399", "Victor Lam", 33)));
        System.out.println("Total visits recorded: " + dropTower.getServedCount());

        System.out.println();
        dropTower.displayHistory();

        System.out.println();
        dropTower.displayHistoryByAge();

        System.out.println();
        dropTower.displayHistoryByNameThenAge();

        // ----- Part 5: operating an attraction -----

        Staff runOperator = new Staff("6", "Owen Blake", 33, "Ride Operator");
        Ride swing = new Ride(6, "Swing Ride", 2);
        Show dolphinShow = new Show(7, "Dolphin Show", 50);

        swing.assignOperator(runOperator);
        dolphinShow.assignOperator(runOperator);

        Visitor nora = new Visitor("401", "Nora Kim", 24);
        Visitor li = new Visitor("402", "Li Wei", 30);
        Visitor omar = new Visitor("403", "Omar Diaz", 21);

        swing.addToQueue(nora);
        swing.addToQueue(li);

        System.out.println();
        System.out.println("Case 1: a ride with visitors waiting");
        swing.runCycle();
        System.out.println("Visitors still waiting: " + swing.getLineSnapshot().size());
        System.out.println("Visits recorded: " + swing.getServedCount());

        System.out.println();
        System.out.println("Case 2: the same ride with an empty line");
        swing.runCycle();

        System.out.println();
        System.out.println("Case 3: the ride closed for inspection");
        // Someone is waiting, so the refusal can only be the inspection
        swing.addToQueue(omar);
        swing.startInspection();
        swing.runCycle();
        swing.finishInspection("passed");
        swing.runCycle();

        System.out.println();
        System.out.println("Case 4: a show with no audience");
        dolphinShow.runCycle();
        System.out.println("Show cycles run: " + dolphinShow.getCyclesRun());

        System.out.println();
        System.out.println("Ride cycles run: " + swing.getCyclesRun());
        System.out.println("Ride visits recorded: " + swing.getServedCount());

        // ----- Part 6: managing the park -----

        Park park = new Park();
        Staff manager = new Staff("7", "Grace Ortiz", 38, "Park Manager");
        park.registerStaff(manager);

        Ride bigCoaster = new Ride(10, "Roller Coaster", 20);
        Ride miniCarousel = new Ride(11, "Carousel", 12);
        Show oceanShow = new Show(12, "Ocean Show", 80);
        Toilet secondToilet = new Toilet("T2", "Near the carousel");

        park.registerAttraction(bigCoaster);
        park.registerAttraction(miniCarousel);
        park.registerAttraction(oceanShow);
        park.registerToilet(secondToilet);

        Visitor maya = new Visitor("501", "Maya Chen", 19);
        Visitor nate = new Visitor("502", "Nate Bell", 27);
        Visitor zara = new Visitor("503", "Zara Park", 34);

        System.out.println();
        System.out.println("Recording visits across the park:");
        bigCoaster.recordServed(maya);
        bigCoaster.recordServed(nate);
        // Maya comes back to the same ride, so she is served twice here
        bigCoaster.recordServed(maya);
        miniCarousel.recordServed(maya);
        oceanShow.recordServed(nate);
        oceanShow.recordServed(zara);

        System.out.println();
        System.out.println("Looking up attraction 12:");
        System.out.println("  Found: " + park.findAttraction(12));
        System.out.println("Looking up attraction 99:");
        park.findAttraction(99);

        System.out.println();
        park.reportSeats();

        System.out.println();
        park.reportDistinctVisitors();
        System.out.println("Attractions registered: " + park.getAttractionCount());

        // ----- Part 7: backup and restore -----

        Staff backupOperator = new Staff("8", "Liam Fox", 29, "Ride Operator");
        Ride twister = new Ride(20, "Twister", 10);
        twister.assignOperator(backupOperator);

        Visitor yuki = new Visitor("701", "Yuki Sato", 26);
        Visitor adam = new Visitor("702", "Adam Reed", 31);

        twister.addToQueue(adam);
        twister.recordServed(yuki);
        twister.setCyclesRun(1);

        Park original = new Park();
        original.registerStaff(backupOperator);
        original.registerAttraction(twister);

        File backupFile = new File("park.txt");
        System.out.println();
        ParkIO.save(original, backupFile);

        System.out.println();
        System.out.println("Contents of " + backupFile.getName() + ":");
        printFile(backupFile);

        System.out.println();
        System.out.println("Restoring into a new park:");
        Park restored = ParkIO.load(backupFile);
        Attraction restoredTwister = restored.findAttraction(20);

        System.out.println();
        System.out.println("Attractions restored: " + restored.getAttractionCount());
        System.out.println("Operator restored: "
                + (restoredTwister.getOperator() == null ? "none" : restoredTwister.getOperator().getName()));
        System.out.println("Waiting after restore: " + restoredTwister.getLineSnapshot().size());
        System.out.println("History after restore: " + restoredTwister.getServedCount());
        System.out.println("Cycles after restore: " + restoredTwister.getCyclesRun());

        // A damaged line should be reported without losing the rest of the file
        System.out.println();
        System.out.println("Damaged file recovery:");
        File damagedFile = new File("park-damaged.txt");
        writeDamagedFile(damagedFile);
        Park partial = ParkIO.load(damagedFile);
        System.out.println("Attractions recovered from the damaged file: "
                + partial.getAttractionCount());

        // ----- Part 8: running the park concurrently -----

        Staff shiftOperator = new Staff("9", "Ivy Chan", 26, "Ride Operator");
        Ride spaceDrop = new Ride(30, "Space Drop", 2);
        Show lightShow = new Show(31, "Light Show", 10);
        spaceDrop.assignOperator(shiftOperator);
        lightShow.assignOperator(shiftOperator);

        // Six visitors for the ride, which serves two per cycle
        String[] rideNames = {"Ana Ruiz", "Ben Cole", "Cara Diaz", "Dev Patel",
                "Eli Wong", "Fay Ong"};
        for (int i = 0; i < rideNames.length; i++) {
            spaceDrop.addToQueue(new Visitor(String.valueOf(801 + i), rideNames[i], 20 + i));
        }

        // Five visitors for the show, which admits up to ten per cycle
        String[] showNames = {"Gus Hale", "Hana Ito", "Ivan Petrov", "Jo Kim", "Kai Brown"};
        for (int i = 0; i < showNames.length; i++) {
            lightShow.addToQueue(new Visitor(String.valueOf(811 + i), showNames[i], 25 + i));
        }

        Park runningPark = new Park();
        runningPark.registerAttraction(spaceDrop);
        runningPark.registerAttraction(lightShow);

        System.out.println();
        System.out.println("Starting both attractions at the same time:");
        runningPark.openPark(3);
        System.out.println("(The order of the lines above changes between runs.)");
    }

    /* Prints a text file line by line so the saved format can be inspected. */
    private static void printFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("  " + line);
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file.getName() + ": " + e.getMessage());
        }
    }

    /* Writes a small file with one broken visitor line and a dangling reference. */
    private static void writeDamagedFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("STAFF,8,Liam Fox,29,Ride Operator");
            writer.newLine();
            writer.write("ATTRACTION,20,Ride,Twister,10,8,0");
            writer.newLine();
            writer.write("VISITOR,701,Broken Line");
            writer.newLine();
            writer.write("HISTORY,20,701");
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Could not create " + file.getName() + ": " + e.getMessage());
        }
    }
}
