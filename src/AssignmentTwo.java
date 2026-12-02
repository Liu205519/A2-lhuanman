import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Assessment 2 - a theme park attraction and visitor management system.
 *
 * <p>This class is the entry point and the scripted demonstration the brief asks
 * for. There is no user interface, so {@link #main(String[])} plays the part of the
 * park's staff and visitors: it creates the objects, makes them work, and prints
 * what happened at every step. Because the console is the only window into the
 * running system, every operation that changes something reports itself.</p>
 *
 * <p>The main method is divided into eight commented sections, one per part of the
 * brief. Each section creates what it needs and can be read on its own.</p>
 *
 * <p>The classes work together like this:</p>
 * <ul>
 *   <li>{@link Person} holds what every person shares; {@link Staff} and
 *       {@link Visitor} add their own information.</li>
 *   <li>{@link Attraction} holds the machinery every attraction shares;
 *       {@link Ride} and {@link Show} supply their own rule for running a
 *       cycle.</li>
 *   <li>{@link Inspectable} is the contract shared by things that are not related
 *       by inheritance: a ride and a toilet.</li>
 *   <li>{@link Park} manages the attractions in a {@code HashMap} and counts
 *       distinct visitors with a {@code HashSet}.</li>
 *   <li>{@link ParkStorage} saves and restores the whole park.</li>
 *   <li>{@link AttractionRunner} turns an attraction into a task that a thread pool
 *       can run.</li>
 * </ul>
 *
 * @author Liu Huanman (25259078)
 * @version 1.0
 */
public class AssignmentTwo {

    /** A heavy separator used between the parts of the demonstration. */
    private static final String SEPARATOR =
            "================================================================================";

    /** A light separator used between steps inside a part. */
    private static final String THIN_SEPARATOR =
            "--------------------------------------------------------------------------------";

    /** The backup file written and read in Part 7. */
    private static final String BACKUP_FILE = "A2-park-backup.txt";

    /** A file deliberately written with broken records, to show error handling. */
    private static final String CORRUPT_FILE = "A2-park-corrupt.txt";

    /** A file that is never created, to show a missing backup being handled. */
    private static final String MISSING_FILE = "A2-park-missing.txt";

    /**
     * Runs the demonstration.
     *
     * @param args command line arguments; not used
     */
    public static void main(String[] args) {
        printBanner();

        // ------------------------------------------------------------------
        // Part 1 - the park's people
        // ------------------------------------------------------------------
        printPartHeading("PART 1 - MODELLING THE PARK'S PEOPLE");

        Staff alice = new Staff("101", "Alice Chen", 34, "Ride Operator", 6);
        Staff ben = new Staff("102", "Ben Torres", 41, "Show Operator", 12);
        Staff carla = new Staff("103", "Carla Ruiz", 29, "Safety Inspector", 3);

        Visitor jack = new Visitor("501", "Jack Lee", 22, "Day Pass");
        Visitor mia17 = new Visitor("502", "Mia Wong", 17, "Teen Pass");
        Visitor noah = new Visitor("503", "Noah Patel", 35, "Family Pass");
        // Constructed with the second constructor: no ticket given, so the
        // default Day Pass is used.
        Visitor emma = new Visitor("504", "Emma Stone", 9);
        Visitor liam = new Visitor("505", "Liam Chen", 28, "Day Pass");
        Visitor ava = new Visitor("506", "Ava Brooks", 31, "Day Pass");
        // Same name as Mia Wong 502 but a different age: this visitor makes the
        // "name, then age" ordering visible in Part 4.
        Visitor mia42 = new Visitor("507", "Mia Wong", 42, "Family Pass");

        System.out.println("Staff members:");
        System.out.println(indent(alice.toString(), "  "));
        System.out.println();
        System.out.println(indent(ben.toString(), "  "));
        System.out.println();
        System.out.println(indent(carla.toString(), "  "));

        printSubHeading("Visitors, printed in full");
        System.out.println(indent(jack.toString(), "  "));

        printSubHeading("Visitors ordered by age (Comparable)");
        ArrayList<Visitor> visitors = new ArrayList<>();
        visitors.add(jack);
        visitors.add(mia17);
        visitors.add(noah);
        visitors.add(emma);
        visitors.add(liam);
        visitors.add(ava);
        visitors.add(mia42);
        // No comparator is passed: Visitor implements Comparable, so its
        // compareTo decides the order.
        Collections.sort(visitors);
        for (Visitor visitor : visitors) {
            System.out.println("  age " + visitor.getAge() + "  " + visitor.getName()
                    + "  (ID " + visitor.getId() + ", " + visitor.getTicketType() + ")");
        }

        printSubHeading("Two objects that describe the same person");
        Visitor jackAgain = new Visitor("501", "Jack Lee", 22, "Day Pass");
        HashSet<Visitor> uniquePeople = new HashSet<>();
        uniquePeople.add(jack);
        uniquePeople.add(jackAgain);
        System.out.println("  jack.equals(jackAgain)          : " + jack.equals(jackAgain));
        System.out.println("  HashSet size after both added   : " + uniquePeople.size()
                + "  (equals/hashCode are keyed on the ID)");

        // ------------------------------------------------------------------
        // Part 2 - the park's attractions
        // ------------------------------------------------------------------
        printPartHeading("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Ride comet = new Ride("RIDE-01", "Iron Comet", 4, "Roller coaster");
        Ride carousel = new Ride("RIDE-02", "Golden Carousel", 8, "Merry-go-round");
        Show circus = new Show("SHOW-01", "Starlight Circus", 6, 45);
        Show magic = new Show("SHOW-02", "Magic Tent", 10, 30);
        Toilet toilets = new Toilet("TOILET-01", "Main plaza");

        System.out.println(indent(comet.toString(), "  "));
        System.out.println();
        System.out.println(indent(circus.toString(), "  "));
        System.out.println();
        System.out.println(indent(toilets.toString(), "  "));

        printSubHeading("Assigning and removing an operator");
        System.out.println("  " + comet.assignOperator(alice));
        System.out.println("  " + comet.removeOperator());
        System.out.println("  " + comet.removeOperator() + "   <- nothing left to remove");
        System.out.println("  " + comet.assignOperator(alice));

        printSubHeading("A ride can be inspected, and is closed while it is");
        System.out.println(indent(carla.performInspection(comet, "brake pads replaced"), "  "));
        System.out.println("  ride status now: " + comet.getInspectionStatus().replace(System.lineSeparator(), " / "));

        printSubHeading("A toilet can be inspected through the same contract");
        System.out.println(indent(carla.performInspection(toilets, "cleaned and restocked"), "  "));

        printSubHeading("A show is not inspectable, and that is the point");
        // isAssignableFrom is used rather than instanceof because the compiler
        // already knows a Show is not an Inspectable, and that is exactly the
        // fact being demonstrated.
        System.out.println("  can a Ride  be inspected?  "
                + Inspectable.class.isAssignableFrom(Ride.class));
        System.out.println("  can a Toilet be inspected? " 
                + Inspectable.class.isAssignableFrom(Toilet.class));
        System.out.println("  can a Show  be inspected?  "
                + Inspectable.class.isAssignableFrom(Show.class)
                + "   <- Show does not implement Inspectable");

        // ------------------------------------------------------------------
        // Part 3 - the waiting line
        // ------------------------------------------------------------------
        printPartHeading("PART 3 - THE WAITING LINE");

        System.out.println("  " + comet.joinLine(jack));
        System.out.println("  " + comet.joinLine(mia17));
        System.out.println("  " + comet.joinLine(noah));
        System.out.println();
        System.out.println(indent(comet.displayLine(), "  "));

        printSubHeading("The visitor at the front is served first");
        System.out.println("  " + comet.serveNext());
        System.out.println("  " + comet.serveNext());
        System.out.println();
        System.out.println(indent(comet.displayLine(), "  "));
        System.out.println("  " + comet.serveNext());
        System.out.println("  " + comet.serveNext() + "   <- line is empty now");

        // ------------------------------------------------------------------
        // Part 4 - the visit history
        // ------------------------------------------------------------------
        printPartHeading("PART 4 - THE VISIT HISTORY");

        System.out.println("  " + carousel.recordVisit(jack));
        System.out.println("  " + carousel.recordVisit(noah));
        System.out.println("  " + carousel.recordVisit(mia17));
        System.out.println("  " + carousel.recordVisit(mia42));
        System.out.println("  " + carousel.recordVisit(jack) + "   <- a repeat visit is allowed");
        System.out.println();
        System.out.println("  has Noah visited the carousel?   " + carousel.hasVisited(noah));
        System.out.println("  has Liam visited the carousel?   " + carousel.hasVisited(liam));
        System.out.println("  visits recorded                  " + carousel.visitCount());
        System.out.println();
        System.out.println(indent(carousel.displayHistory(), "  "));
        System.out.println();
        System.out.println(indent(carousel.displayHistoryByAge(), "  "));
        System.out.println();
        System.out.println(indent(carousel.displayHistoryByName(), "  "));

        // ------------------------------------------------------------------
        // Part 5 - operating an attraction
        // ------------------------------------------------------------------
        printPartHeading("PART 5 - OPERATING AN ATTRACTION");

        printSubHeading("A ride with no operator refuses to run");
        // Part 2 left Alice operating the comet, so the operator is removed here
        // to isolate the "no operator" case.
        System.out.println("  " + comet.removeOperator());
        System.out.println("  " + comet.runCycle());

        printSubHeading("A ride with an operator and a line runs one cycle");
        comet.assignOperator(alice);
        comet.joinLine(jack);
        comet.joinLine(mia17);
        comet.joinLine(noah);
        comet.joinLine(emma);
        System.out.println("  before: " + comet.getWaitingCount() + " waiting, "
                + comet.visitCount() + " served, " + comet.getCyclesRun() + " cycle(s)");
        System.out.println("  " + comet.runCycle());
        System.out.println("  after : " + comet.getWaitingCount() + " waiting, "
                + comet.visitCount() + " served, " + comet.getCyclesRun() + " cycle(s)");
        System.out.println("  " + comet.runCycle() + "   <- the line is empty, so a ride stops");
        System.out.println();
        System.out.println(indent(comet.displayLine(), "  "));
        System.out.println();
        System.out.println(indent(comet.displayHistory(), "  "));

        printSubHeading("A ride closed for inspection refuses to run");
        System.out.println("  " + comet.startInspection(carla));
        System.out.println("  " + comet.joinLine(ava));
        System.out.println("  closed for inspection? " + comet.isClosedForInspection());
        System.out.println("  " + comet.runCycle() + "   <- refuses while closed");
        System.out.println("  " + comet.finishInspection());
        System.out.println("  " + comet.runCycle() + "   <- runs again once reopened");

        printSubHeading("A show runs even to an empty house");
        printMessage(circus.assignOperator(ben));
        System.out.println("  waiting visitors: " + circus.getWaitingCount());
        System.out.println("  " + circus.runCycle() + "   <- an empty performance still counts");
        System.out.println("  " + circus.runCycle());
        System.out.println("  cycles run: " + circus.getCyclesRun());

        printSubHeading("A show still needs an operator");
        System.out.println("  " + magic.runCycle());

        // ------------------------------------------------------------------
        // Part 6 - managing the park
        // ------------------------------------------------------------------
        printPartHeading("PART 6 - MANAGING THE PARK");

        Park park = new Park("Sunnyvale Park");
        System.out.println("  " + park.register(comet));
        System.out.println("  " + park.register(carousel));
        System.out.println("  " + park.register(circus));
        System.out.println("  " + park.register(magic));
        System.out.println("  " + park.register(comet) + "   <- the identifier is already taken");

        printSubHeading("Looking an attraction up by its identifier");
        System.out.println("  " + park.describeLookup("RIDE-01"));
        System.out.println("  " + park.describeLookup("SHOW-01"));
        System.out.println("  " + park.describeLookup("RIDE-99"));

        printSubHeading("Seats served, per attraction");
        System.out.println(indent(park.seatsServedReport(), "  "));

        printSubHeading("Distinct visitors across the park");
        System.out.println(indent(park.distinctVisitorReport(), "  "));
        System.out.println();
        System.out.println("  The seats add up to more than the people: the same visitor at two");
        System.out.println("  attractions is two seats but only one distinct visitor - which is exactly");
        System.out.println("  why an attraction's history is a List and the park's total is a Set.");

        // ------------------------------------------------------------------
        // Part 7 - backing up and restoring the park
        // ------------------------------------------------------------------
        printPartHeading("PART 7 - BACKING UP AND RESTORING THE PARK");

        printSubHeading("Saving the park");
        System.out.println("  " + ParkStorage.save(park, BACKUP_FILE));

        printSubHeading("Loading it into a fresh park");
        Park restored = new Park("Restored Park");
        System.out.println(indent(ParkStorage.load(restored, BACKUP_FILE), "  "));

        printSubHeading("Comparing the two parks");
        System.out.println("  attractions : " + park.getAttractionCount() + " saved, "
                + restored.getAttractionCount() + " restored");
        for (Attraction original : park.getAttractions()) {
            Attraction copy = restored.findById(original.getAttractionId());
            if (copy == null) {
                System.out.println("  MISSING: " + original.getAttractionId());
                continue;
            }
            boolean matches = original.getWaitingCount() == copy.getWaitingCount()
                    && original.visitCount() == copy.visitCount()
                    && original.getCyclesRun() == copy.getCyclesRun()
                    && operatorName(original).equals(operatorName(copy));
            System.out.println("  " + original.getAttractionId()
                    + "  queue " + original.getWaitingCount() + "/" + copy.getWaitingCount()
                    + "  history " + original.visitCount() + "/" + copy.visitCount()
                    + "  cycles " + original.getCyclesRun() + "/" + copy.getCyclesRun()
                    + "  operator " + operatorName(original) + "/" + operatorName(copy)
                    + "  -> " + (matches ? "MATCH" : "DIFFERENT"));
        }

        printSubHeading("A backup file that does not exist");
        Park emptyPark = new Park("Park with no backup");
        System.out.println(indent(ParkStorage.load(emptyPark, MISSING_FILE), "  "));
        System.out.println("  attractions in that park: " + emptyPark.getAttractionCount());

        printSubHeading("A backup file with broken lines");
        writeCorruptFile(CORRUPT_FILE);
        Park brokenPark = new Park("Park from a damaged file");
        System.out.println(indent(ParkStorage.load(brokenPark, CORRUPT_FILE), "  "));
        Attraction survivor = brokenPark.findById("RIDE-01");
        if (survivor != null) {
            System.out.println("  the good record still loaded: " + survivor.getName()
                    + " with " + survivor.getWaitingCount() + " visitor(s) waiting, "
                    + visitorNames(survivor.getWaitingLine()));
        }

        // ------------------------------------------------------------------
        // Part 8 - running the park concurrently
        // ------------------------------------------------------------------
        printPartHeading("PART 8 - RUNNING THE PARK CONCURRENTLY");

        Park busyPark = new Park("Busy Park");
        Ride coaster = new Ride("RIDE-10", "Thunder Loop", 2, "Roller coaster");
        Ride wheel = new Ride("RIDE-11", "Sky Wheel", 3, "Ferris wheel");
        Show concert = new Show("SHOW-10", "Evening Concert", 3, 60);

        busyPark.register(coaster);
        busyPark.register(wheel);
        busyPark.register(concert);
        coaster.assignOperator(alice);
        wheel.assignOperator(alice);
        concert.assignOperator(ben);

        // Every visitor waits at each ride, and two of them wait for the show, so
        // the three attractions have plenty to do while they run side by side.
        for (Visitor visitor : visitors) {
            coaster.joinLine(visitor);
            wheel.joinLine(visitor);
        }
        concert.joinLine(jack);
        concert.joinLine(noah);

        System.out.println("  Queues: " + coaster.getName() + " " + coaster.getWaitingCount()
                + ", " + wheel.getName() + " " + wheel.getWaitingCount()
                + ", " + concert.getName() + " " + concert.getWaitingCount());

        printSubHeading("Three attractions running at the same time");
        // A pool of three worker threads, so the three attractions really do run
        // side by side rather than one after another.
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<AttractionRunner> tasks = new ArrayList<>();
        tasks.add(new AttractionRunner(coaster, 2));
        tasks.add(new AttractionRunner(wheel, 2));
        tasks.add(new AttractionRunner(concert, 2));

        long startNanos = System.nanoTime();
        for (AttractionRunner task : tasks) {
            pool.submit(task);
        }
        pool.shutdown();
        try {
            // The main thread waits here until every task has finished, which is
            // what makes the final total trustworthy.
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("  Warning: the attractions did not finish in time.");
            }
        } catch (InterruptedException error) {
            System.out.println("  Warning: the main thread was interrupted while waiting.");
            System.out.println("  " + error.getMessage());
            Thread.currentThread().interrupt();
        }
        double elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000.0;

        printSubHeading("After the concurrent run");
        System.out.println("  " + coaster.getName() + " : " + coaster.getCyclesRun()
                + " cycles, " + coaster.visitCount() + " served");
        System.out.println("  " + wheel.getName() + " : " + wheel.getCyclesRun()
                + " cycles, " + wheel.visitCount() + " served");
        System.out.println("  " + concert.getName() + " : " + concert.getCyclesRun()
                + " cycles, " + concert.visitCount() + " served");
        System.out.println("  elapsed: " + String.format("%.2f", elapsedMillis)
                + " ms for all three attractions together");

        int expected = coaster.visitCount() + wheel.visitCount() + concert.visitCount();
        System.out.println();
        System.out.println("  park-wide tally      : " + busyPark.getTally().getVisitorsServed());
        System.out.println("  sum of the histories : " + expected);
        System.out.println("  tally is correct     : "
                + (busyPark.getTally().getVisitorsServed() == expected)
                + "   <- AtomicInteger never loses an update");

        printFooter();
    }

    /**
     * Prints the opening banner.
     */
    private static void printBanner() {
        System.out.println(SEPARATOR);
        System.out.println(" PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println(" Theme Park Attraction and Visitor Management System");
        System.out.println(" Liu Huanman  |  Student ID 25259078");
        System.out.println();
        System.out.println(" A scripted demonstration in eight parts. There is no user interface:");
        System.out.println(" the main method plays the part of the park and prints what happens.");
        System.out.println(SEPARATOR);
    }

    /**
     * Prints the closing note.
     */
    private static void printFooter() {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println(" END OF DEMONSTRATION");
        System.out.println(" Parts 1-8 demonstrated: inheritance, interfaces, abstract classes,");
        System.out.println(" Queue, List, Comparator, HashMap, HashSet, file I/O and concurrency.");
        System.out.println(SEPARATOR);
    }

    /**
     * Prints the heading of one part.
     *
     * @param title the title of the part
     */
    private static void printPartHeading(String title) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println(" " + title);
        System.out.println(SEPARATOR);
    }

    /**
     * Prints the heading of one step inside a part.
     *
     * @param title the title of the step
     */
    private static void printSubHeading(String title) {
        System.out.println();
        System.out.println("  " + title);
        System.out.println("  " + THIN_SEPARATOR);
    }

    /**
     * Prints a message that is already a line of its own.
     *
     * @param message the message to print
     */
    private static void printMessage(String message) {
        System.out.println("  " + message);
    }

    /**
     * Puts a prefix in front of every line of a block of text.
     *
     * @param text   the text to indent
     * @param prefix the text to put in front of each line
     * @return the indented text
     */
    private static String indent(String text, String prefix) {
        String newLine = System.lineSeparator();
        StringBuilder indented = new StringBuilder();
        String[] lines = text.split(newLine);
        for (int i = 0; i < lines.length; i++) {
            indented.append(prefix).append(lines[i]);
            if (i < lines.length - 1) {
                indented.append(newLine);
            }
        }
        return indented.toString();
    }

    /**
     * Returns the operator's name, or a placeholder when there is none.
     *
     * @param attraction the attraction to inspect
     * @return the operator name
     */
    private static String operatorName(Attraction attraction) {
        return attraction.hasOperator() ? attraction.getOperator().getName() : "(none)";
    }

    /**
     * Returns the names of a group of visitors, for a one line summary.
     *
     * @param visitors the visitors to name
     * @return the names separated by commas
     */
    private static String visitorNames(Iterable<Visitor> visitors) {
        StringBuilder names = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(visitor.getName());
        }
        return "(" + names + ")";
    }

    /**
     * Writes a small backup file with two deliberately broken records, so the
     * demonstration can show how loading copes with damage.
     *
     * @param fileName the file to write
     */
    private static void writeCorruptFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("PARK|Broken Park");
            writer.newLine();
            writer.write("STAFF|101|Alice Chen|34|Ride Operator|6");
            writer.newLine();
            writer.write("VISITOR|501|Jack Lee|22|Day Pass");
            writer.newLine();
            writer.write("ATTRACTION|RIDE|RIDE-01|Broken Ride|4|101|0|Roller coaster");
            writer.newLine();
            // This line is broken: "four" is not a batch size.
            writer.write("ATTRACTION|RIDE|RIDE-99|Bad Batch|four||0|Roller coaster");
            writer.newLine();
            // Visitor 999 is not defined anywhere in the file.
            writer.write("QUEUE|RIDE-01|501;999");
            writer.newLine();
            // RIDE-99 never loaded, so this history line has no attraction.
            writer.write("HISTORY|RIDE-99|501");
            writer.newLine();
            System.out.println("  wrote \"" + fileName + "\" with two broken records");
        } catch (IOException error) {
            System.out.println("  Warning: the damaged file could not be written - "
                    + error.getMessage());
        }
    }
}
