/**
 * Models a ride: an attraction that only runs when somebody is waiting.
 *
 * <p>A ride adds the kind of ride it is (a roller coaster and a merry-go-round
 * have nothing in common except being rides) and the ability to be inspected.
 * Because it extends {@link Attraction}, it inherits the waiting line, the history
 * and the cycle machinery; all it contributes is its own rule for when a cycle may
 * run.</p>
 */
public final class Ride extends Attraction implements Inspectable {

    /** The kind of ride, for example "Roller coaster". */
    private final String rideType;

    /** The inspection state shared by every inspectable item. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Creates a ride.
     *
     * @param attractionId the unique identifier
     * @param name         the name of the ride
     * @param batchSize    how many visitors ride per cycle; one or more
     * @param rideType     the kind of ride
     * @throws IllegalArgumentException if a value is missing or out of range
     */
    public Ride(String attractionId, String name, int batchSize, String rideType) {
        super(attractionId, name, batchSize);
        this.rideType = requireText(rideType, "Ride type");
    }

    /**
     * Returns the kind of ride.
     *
     * @return the ride type
     */
    public String getRideType() {
        return rideType;
    }

    /**
     * Reports whether the ride may run a cycle.
     *
     * <p>A ride needs all three: an operator, at least one visitor waiting, and no
     * inspection under way. A ride with an empty line does nothing at all.</p>
     *
     * @return {@code true} if a cycle may run
     */
    @Override
    public boolean canRun() {
        return hasOperator() && hasWaitingVisitors() && !inspection.isClosed();
    }

    /**
     * Explains why the ride will not run, checked in the order a reader would
     * expect.
     *
     * @return the reason the ride will not run
     */
    @Override
    protected String getRefusalReason() {
        if (!hasOperator()) {
            return "no operator is assigned";
        }
        if (inspection.isClosed()) {
            return "it is closed for inspection";
        }
        return "nobody is waiting in the line";
    }

    /**
     * Returns the attraction type used for display and for saving.
     *
     * @return "Ride"
     */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    // ------------------------------------------------------------------
    // Inspectable: the ride delegates to its inspection record
    // ------------------------------------------------------------------

    /**
     * Starts an inspection, closing the ride while it runs.
     *
     * @param inspector the member of staff carrying out the inspection
     * @return a message describing what happened
     */
    @Override
    public String startInspection(Staff inspector) {
        if (inspector == null) {
            return "Warning: an inspector is required.";
        }
        return inspection.start(inspector.getName()) + " (" + getName()
                + " halts rides until it reopens.)";
    }

    /**
     * Records the result of the inspection that is under way.
     *
     * @param result the result of the inspection
     * @return a message describing what happened
     */
    @Override
    public String recordInspectionResult(String result) {
        return inspection.record(result);
    }

    /**
     * Finishes the inspection and reopens the ride.
     *
     * @return a message describing what happened
     */
    @Override
    public String finishInspection() {
        return inspection.finish();
    }

    /**
     * Reports whether the ride is closed for an inspection.
     *
     * @return {@code true} while an inspection is under way
     */
    @Override
    public boolean isClosedForInspection() {
        return inspection.isClosed();
    }

    /**
     * Returns a one line inspection status for the ride.
     *
     * @return the inspection status
     */
    @Override
    public String getInspectionStatus() {
        return inspection.describe();
    }

    /**
     * Returns the details of the ride, adding the ride type and inspection state.
     *
     * @return the details of the ride
     */
    @Override
    public String toString() {
        return super.toString() + NEW_LINE
                + detail("Ride type", rideType) + NEW_LINE
                + detail("Inspection", inspection.isClosed() ? "CLOSED for inspection" : "open");
    }
}
