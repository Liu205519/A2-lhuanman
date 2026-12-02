import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Models an attraction in the park: something visitors queue for and are served
 * by in cycles.
 *
 * <p>Everything a {@link Ride} and a {@link Show} have in common lives here: the
 * identifier, the name, the waiting line, the record of who has been served, the
 * operator, how many visitors are served per cycle, and how many cycles have run.
 * The class is abstract because the park has no "generic attraction" — every real
 * attraction is either a ride or a show, and each of those decides for itself
 * whether a cycle may run.</p>
 *
 * <p>The waiting line is a {@link Queue} because visitors are served strictly in
 * the order they arrived. The served history is a {@link List} because the same
 * visitor may legitimately be served more than once, so it must not remove
 * duplicates.</p>
 */
public abstract class Attraction {

    /** The line separator of the current platform. */
    protected static final String NEW_LINE = System.lineSeparator();

    /** Width used to line up the labels in {@link #detail(String, Object)}. */
    private static final int LABEL_WIDTH = 14;

    /** The unique identifier used to look this attraction up in the park. */
    private final String attractionId;

    /** The name of the attraction. */
    private final String name;

    /** How many visitors are taken from the line in one cycle. */
    private final int batchSize;

    /** The visitors waiting for this attraction, in arrival order. */
    private final Queue<Visitor> waitingLine;

    /** The visitors this attraction has served, in the order they were served. */
    private final List<Visitor> servedHistory;

    /** The staff member operating the attraction, or {@code null} if there is none. */
    private Staff operator;

    /** How many cycles this attraction has run during the day. */
    private int cyclesRun;

    /** The park-wide counter this attraction updates as it serves visitors. */
    private ParkTally tally;

    /**
     * Creates an attraction.
     *
     * @param attractionId the unique identifier
     * @param name         the name of the attraction
     * @param batchSize    how many visitors are served per cycle; one or more
     * @throws IllegalArgumentException if a value is missing or out of range
     */
    protected Attraction(String attractionId, String name, int batchSize) {
        this.attractionId = requireText(attractionId, "Attraction ID");
        this.name = requireText(name, "Attraction name");
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be at least 1, but was: " + batchSize);
        }
        this.batchSize = batchSize;
        // A LinkedList implements Queue, which is exactly the first-in-first-out
        // behaviour a waiting line needs.
        this.waitingLine = new LinkedList<>();
        // An ArrayList keeps duplicates, which the history must.
        this.servedHistory = new ArrayList<>();
        this.cyclesRun = 0;
    }

    /**
     * Returns the unique identifier of the attraction.
     *
     * @return the identifier
     */
    public String getAttractionId() {
        return attractionId;
    }

    /**
     * Returns the name of the attraction.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns how many visitors are served in one cycle.
     *
     * @return the batch size
     */
    public int getBatchSize() {
        return batchSize;
    }

    /**
     * Returns the staff member operating this attraction.
     *
     * @return the operator, or {@code null} if nobody is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Reports whether an operator is assigned.
     *
     * @return {@code true} if an operator is assigned
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Returns how many cycles this attraction has run.
     *
     * @return the number of completed cycles
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Restores the cycle count of an attraction that has been loaded from a backup
     * file.
     *
     * <p>This is the one piece of state a restored attraction cannot discover for
     * itself: the file remembers how busy the attraction was, so the counter is set
     * from it rather than starting again at zero.</p>
     *
     * @param cycles the number of cycles already run; zero or more
     * @throws IllegalArgumentException if the count is negative
     */
    public void restoreCycles(int cycles) {
        if (cycles < 0) {
            throw new IllegalArgumentException("Cycle count cannot be negative.");
        }
        this.cyclesRun = cycles;
    }

    /**
     * Returns how many visitors are waiting.
     *
     * @return the size of the waiting line
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Reports whether anybody is waiting.
     *
     * @return {@code true} if at least one visitor is in the line
     */
    public boolean hasWaitingVisitors() {
        return !waitingLine.isEmpty();
    }

    /**
     * Returns a copy of the waiting line, in arrival order.
     *
     * @return a copy of the waiting visitors
     */
    public Queue<Visitor> getWaitingLine() {
        return new LinkedList<>(waitingLine);
    }

    /**
     * Returns how many visitors this attraction has served.
     *
     * @return the size of the served history
     */
    public int visitCount() {
        return servedHistory.size();
    }

    /**
     * Returns a copy of the served history.
     *
     * @return a copy of the visitors this attraction has served
     */
    public List<Visitor> getServedHistory() {
        return new ArrayList<>(servedHistory);
    }

    /**
     * Links this attraction to the park-wide counter.
     *
     * <p>Called when the attraction is registered with a park, so that every cycle
     * it runs updates the shared total.</p>
     *
     * @param tally the counter to update
     */
    public void setTally(ParkTally tally) {
        this.tally = tally;
    }

    // ------------------------------------------------------------------
    // Part 3: the waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor joining the line
     * @return a message describing what happened
     */
    public String joinLine(Visitor visitor) {
        if (visitor == null) {
            return "Warning: there is no visitor to add to the line.";
        }
        waitingLine.add(visitor);
        return "Joined the line for " + name + ": " + visitor.getName()
                + " (position " + waitingLine.size() + ").";
    }

    /**
     * Removes the visitor at the front of the line, who is the one to be served
     * next.
     *
     * <p>This is the raw queue operation used by the demonstration in Part 3. A
     * full serving cycle, which also records the visitor in the history, is
     * {@link #runCycle()}.</p>
     *
     * @return a message naming the visitor who left the line
     */
    public String serveNext() {
        if (waitingLine.isEmpty()) {
            return "Warning: nobody is waiting for " + name + ".";
        }
        Visitor next = waitingLine.poll();
        return "Next to be served at " + name + ": " + next.getName()
                + " (" + waitingLine.size() + " still waiting).";
    }

    /**
     * Returns the waiting line as a readable, numbered list.
     *
     * @return the waiting visitors in the order they joined
     */
    public String displayLine() {
        StringBuilder text = new StringBuilder();
        text.append("Waiting line for ").append(name).append(" (").append(waitingLine.size())
                .append(" waiting):");
        if (waitingLine.isEmpty()) {
            text.append(NEW_LINE).append("  (nobody is waiting)");
            return text.toString();
        }
        int position = 1;
        // A for-each over a LinkedList-backed Queue walks it from head to tail,
        // which is exactly the order the visitors joined in.
        for (Visitor visitor : waitingLine) {
            text.append(NEW_LINE).append("  ").append(position).append(". ")
                    .append(visitor.getName()).append(" (ID ").append(visitor.getId())
                    .append(", age ").append(visitor.getAge()).append(")");
            position++;
        }
        return text.toString();
    }

    // ------------------------------------------------------------------
    // Part 4: the visit history
    // ------------------------------------------------------------------

    /**
     * Records that this attraction has served a visitor.
     *
     * @param visitor the visitor who was served
     * @return a message describing what happened
     */
    public String recordVisit(Visitor visitor) {
        if (visitor == null) {
            return "Warning: there is no visitor to record.";
        }
        servedHistory.add(visitor);
        return "Recorded in the history of " + name + ": " + visitor.getName()
                + " (history now holds " + servedHistory.size() + " visit(s)).";
    }

    /**
     * Reports whether a visitor already appears in the history.
     *
     * <p>The check uses {@link Visitor#equals(Object)}, so it compares visitors by
     * their ID rather than by object identity: the same person is recognised even
     * if the park is holding a different object that describes them.</p>
     *
     * @param visitor the visitor to look for
     * @return {@code true} if the visitor appears at least once
     */
    public boolean hasVisited(Visitor visitor) {
        // List.contains uses equals, which is why Visitor defines it.
        return servedHistory.contains(visitor);
    }

    /**
     * Returns the history in the order the visitors were served.
     *
     * @return the served visitors, oldest first
     */
    public String displayHistory() {
        return formatHistory("History of " + name + " (in service order)", servedHistory);
    }

    /**
     * Returns the history ordered by the visitors' age.
     *
     * <p>This ordering uses {@link Visitor#compareTo}, the natural ordering the
     * visitor class already provides.</p>
     *
     * @return the served visitors, youngest first
     */
    public String displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted);
        return formatHistory("History of " + name + " (ordered by age)", sorted);
    }

    /**
     * Returns the history ordered by name, then by age for visitors who share a
     * name.
     *
     * <p>This ordering uses a {@link VisitorNameOrder} comparator, which is
     * independent of the natural ordering by age.</p>
     *
     * @return the served visitors in name order
     */
    public String displayHistoryByName() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted, new VisitorNameOrder());
        return formatHistory("History of " + name + " (ordered by name, then age)", sorted);
    }

    /**
     * Formats a list of visitors as a numbered block under a heading.
     *
     * @param heading  the heading line
     * @param visitors the visitors to show
     * @return the formatted block
     */
    private String formatHistory(String heading, List<Visitor> visitors) {
        StringBuilder text = new StringBuilder(heading);
        text.append(" (").append(visitors.size()).append(" visit(s)):");
        if (visitors.isEmpty()) {
            text.append(NEW_LINE).append("  (nobody has been served yet)");
            return text.toString();
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            text.append(NEW_LINE).append("  ").append(position).append(". ")
                    .append(visitor.getName()).append(" (ID ").append(visitor.getId())
                    .append(", age ").append(visitor.getAge()).append(", ")
                    .append(visitor.getTicketType()).append(")");
            position++;
        }
        return text.toString();
    }

    // ------------------------------------------------------------------
    // Operator
    // ------------------------------------------------------------------

    /**
     * Assigns a staff member to operate this attraction.
     *
     * @param staff the staff member, or {@code null} to report a warning
     * @return a message describing what happened
     */
    public String assignOperator(Staff staff) {
        if (staff == null) {
            return "Warning: no staff member was given for " + name + ".";
        }
        operator = staff;
        return staff.getName() + " now operates " + name + ".";
    }

    /**
     * Removes the operator, so the attraction can no longer run.
     *
     * @return a message describing what happened
     */
    public String removeOperator() {
        if (operator == null) {
            return "Warning: " + name + " has no operator to remove.";
        }
        String previous = operator.getName();
        operator = null;
        return previous + " no longer operates " + name + ".";
    }

    // ------------------------------------------------------------------
    // Part 5: running a cycle
    // ------------------------------------------------------------------

    /**
     * Reports whether this attraction may run a cycle right now.
     *
     * <p>Each kind of attraction answers this for itself, which is the whole point
     * of the shared machinery living in this class.</p>
     *
     * @return {@code true} if a cycle may run
     */
    public abstract boolean canRun();

    /**
     * Explains why a cycle cannot run, for the message shown when it is refused.
     *
     * @return the reason the attraction will not run
     */
    protected abstract String getRefusalReason();

    /**
     * Runs one cycle: takes the next visitors from the line, records them in the
     * history and counts the cycle.
     *
     * <p>The steps are the same for every attraction, so they are written once
     * here. Only {@link #canRun()} and {@link #getRefusalReason()} differ between
     * kinds, and those are supplied by the subclasses. The method is
     * {@code synchronized} because a cycle changes the queue, the history and the
     * cycle count together: two threads must not interleave inside it.</p>
     *
     * @return a message describing what happened, or why nothing did
     */
    public synchronized String runCycle() {
        if (!canRun()) {
            return "Warning: " + name + " did not run - " + getRefusalReason() + ".";
        }
        int servedThisCycle = 0;
        while (servedThisCycle < batchSize && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            servedHistory.add(visitor);
            servedThisCycle++;
        }
        cyclesRun++;
        if (tally != null) {
            // The shared counter is updated as the attraction runs, which is what
            // Part 8 relies on when several attractions run at the same time.
            tally.add(servedThisCycle);
        }
        String summary = name + " ran cycle " + cyclesRun + ": served " + servedThisCycle
                + " visitor(s), " + waitingLine.size() + " still waiting.";
        if (servedThisCycle == 0) {
            // A show is allowed to run to an empty house; the cycle still counts.
            summary = summary + " (ran to an empty house)";
        }
        return summary;
    }

    /**
     * Returns the kind of attraction, for display and for saving to a file.
     *
     * @return the attraction type, for example "Ride"
     */
    public abstract String getAttractionType();

    /**
     * Builds one line of a detail block, aligning every label in the same column.
     *
     * @param label the label shown on the left
     * @param value the value shown on the right
     * @return one formatted line, without a line separator
     */
    protected String detail(String label, Object value) {
        return String.format("| %-" + LABEL_WIDTH + "s | %s", label, value);
    }

    /**
     * Returns the details every attraction has, in a readable block.
     *
     * @return the details of the attraction
     */
    @Override
    public String toString() {
        return detail("Type", getAttractionType()) + NEW_LINE
                + detail("ID", attractionId) + NEW_LINE
                + detail("Name", name) + NEW_LINE
                + detail("Batch size", batchSize) + NEW_LINE
                + detail("Operator", hasOperator() ? operator.getName() : "(none)") + NEW_LINE
                + detail("Waiting", getWaitingCount()) + NEW_LINE
                + detail("Served", visitCount()) + NEW_LINE
                + detail("Cycles run", cyclesRun);
    }

    /**
     * Validates that a text value has been supplied.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field, used in the error message
     * @return the trimmed value
     * @throws IllegalArgumentException if the value is null or blank
     */
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
