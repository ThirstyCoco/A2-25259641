# PROG2004 Assessment 2 — Theme Park Attraction and Visitor Management

A Java program that models a theme park: its staff, its visitors, the
attractions they queue for, the visits they make, and the way the park can be
saved, restored and run concurrently.

There is no user interface. The program is a scripted simulation: `main` builds
objects, calls their methods and prints what happens, so every rule in the
design can be observed in the console output.

## How to run

Open the project folder in VS Code and run `AssignmentTwo`, or from a terminal:

```
javac src/*.java -d bin
java -cp bin AssignmentTwo
```

The program writes two files while it runs, `park.txt` and `park-damaged.txt`,
which show the saved format and the recovery behaviour.

## Project structure

| File | Responsibility |
|---|---|
| `AssignmentTwo.java` | `main`, divided into eight sections, one per part |
| `Staff.java` | A staff member; can inspect anything inspectable |
| `Visitor.java` | A visitor; ordered by age, equal by id |
| `Inspectable.java` | The contract for anything that can be inspected |
| `Attraction.java` | Abstract base class for the park's attractions |
| `Ride.java` | An attraction that needs waiting visitors; can be inspected |
| `Show.java` | An attraction that performs even with no audience |
| `Toilet.java` | Inspectable, but not an attraction |
| `Park.java` | Holds the attractions and reports on the whole park |
| `ParkIO.java` | Saves the park to a text file and rebuilds it |
| `ParkLoadException.java` | Carries every problem found while loading |
| `ServedCounter.java` | Park-wide visitor total, safe for concurrent updates |
| `VisitorNameComparator.java` | Second ordering: name first, then age |

## How the code maps to the assessment parts

| Part | Where it lives |
|---|---|
| 1. Staff and visitors | `Staff`, `Visitor` (`Comparable`, `equals`, overloaded constructor) |
| 2. Attractions and capabilities | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `Staff.performInspection` |
| 3. Waiting line | `Attraction.addToQueue`, `removeNextVisitor`, `displayQueue` |
| 4. Visit history | `Attraction.recordServed`, `hasServed`, `displayHistory`, `displayHistoryByAge`, `displayHistoryByNameThenAge`, `VisitorNameComparator` |
| 5. Operating an attraction | `Attraction.runCycle`, `Ride.canRun`, `Show.canRun` |
| 6. Managing the park | `Park.registerAttraction`, `findAttraction`, `reportSeats`, `reportDistinctVisitors` |
| 7. Backup and restore | `ParkIO.save`, `ParkIO.load`, `ParkLoadException` |
| 8. Running concurrently | `Attraction.run`, `Park.openPark`, `ServedCounter` |

## Design notes

**Abstraction.** `Attraction` is abstract because the park has no such thing as
a generic attraction, only rides and shows. `Inspectable` is an interface
because `Ride` and `Toilet` need the same contract but have no common ancestor.

**Inheritance and polymorphism.** The queue, the history and the cycle logic are
written once in `Attraction`. `runCycle` is a template method: it runs the same
steps for every attraction and asks each subclass one question, `canRun`, so a
ride refuses to run with an empty line while a show performs to nobody.

**Encapsulation.** Fields are private, collections are handed out as copies, and
constructors reject unusable data with `IllegalArgumentException`, so an object
cannot exist in an invalid state.

**Collections.** The waiting line is a `Queue` backed by `ArrayDeque`, because
visitors leave from the front and join at the back. The history is an
`ArrayList` because the same visitor may be served more than once. Attractions
are found through a `HashMap` keyed by id, which avoids scanning a list. The
park's distinct visitor count builds a `HashSet` from all histories, so repeat
visits collapse into one.

**Persistence.** Each line starts with a tag, and objects are linked by id
rather than copied into the file. Loading runs in two passes: parse the lines,
then resolve operators, queues and histories. A damaged line is reported with
its line number and skipped, so the rest of the park can still be restored.

**Concurrency.** Each attraction is a `Runnable`. `Park.openPark` submits them
all to a fixed-size thread pool, waits for them to finish, and reports the total
from a `ServedCounter` whose methods are `synchronized` to prevent lost
updates.

## Known limitations

- Only `Ride` and `Toilet` can be inspected, as the brief asks; car parks and
  first aid stations are mentioned as future work but not implemented.
- An inspection in progress is not saved, because it is temporary state rather
  than part of the park's data.
- The console output from the concurrent section changes order between runs,
  which is expected; the totals do not change.