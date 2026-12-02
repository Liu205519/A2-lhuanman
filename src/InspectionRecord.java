/**
 * Holds the state that every inspection goes through: closed while the inspection
 * runs, reopened when it finishes, and the last result recorded.
 *
 * <p>{@link Ride} and {@link Toilet} both need exactly this behaviour, but they
 * cannot share it through inheritance: {@code Ride} already extends
 * {@link Attraction}, and {@code Toilet} is not an attraction at all. Instead both
 * classes <em>contain</em> one of these records and delegate to it. This is
 * composition rather than inheritance, and it is the right tool when the class
 * hierarchy cannot express the relationship.</p>
 */
public class InspectionRecord {

    /** The line separator of the current platform. */
    private static final String NEW_LINE = System.lineSeparator();

    /** Whether the item is closed while an inspection is under way. */
    private boolean closed;

    /** The result of the most recent inspection. */
    private String lastResult = "not inspected yet";

    /** The name of the staff member who carried out the most recent inspection. */
    private String lastInspector = "nobody";

    /**
     * Starts an inspection, closing the item.
     *
     * @param inspectorName the name of the staff member inspecting the item
     * @return a message describing what happened
     */
    public String start(String inspectorName) {
        if (closed) {
            // Refusing a second inspection keeps the state machine honest: one
            // inspection at a time, so a result can never overwrite another.
            return "Warning: an inspection is already under way - wait for it to finish.";
        }
        closed = true;
        lastInspector = inspectorName;
        return "Inspection started by " + inspectorName + " - the item is now CLOSED and cannot be used.";
    }

    /**
     * Records the result of the inspection that is under way.
     *
     * @param result the result of the inspection
     * @return a message describing what happened
     */
    public String record(String result) {
        if (!closed) {
            return "Warning: no inspection is under way, so there is nothing to record.";
        }
        lastResult = result;
        return "Inspection result recorded: " + result;
    }

    /**
     * Finishes the inspection and reopens the item.
     *
     * @return a message describing what happened
     */
    public String finish() {
        if (!closed) {
            return "Warning: no inspection is under way.";
        }
        closed = false;
        return "Inspection finished - the item is OPEN again. Result: " + lastResult;
    }

    /**
     * Reports whether the item is closed for an inspection.
     *
     * @return {@code true} while an inspection is under way
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Returns a one line description of the inspection state.
     *
     * @return the state, the last result and who recorded it
     */
    public String describe() {
        return (closed ? "CLOSED for inspection" : "open")
                + " | last inspection: " + lastResult + " (by " + lastInspector + ")";
    }
}
