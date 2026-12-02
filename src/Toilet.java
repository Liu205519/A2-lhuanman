/**
 * Models a toilet block: a park facility that staff must inspect, but which is
 * not an attraction.
 *
 * <p>This class exists to prove the point of the {@link Inspectable} interface. A
 * toilet has no identifier in the attraction series, no waiting line, no operator
 * and no cycles, so it cannot sensibly extend {@link Attraction} — and it shares
 * no ancestor with {@link Ride}. What it does share is the need to be inspected,
 * so it implements the same contract, and {@code Staff.performInspection} works on
 * it without knowing what it is.</p>
 */
public final class Toilet implements Inspectable {

    /** The line separator of the current platform. */
    private static final String NEW_LINE = System.lineSeparator();

    /** The identifier of the facility, for example "TOILET-01". */
    private final String facilityId;

    /** Where the facility is in the park. */
    private final String location;

    /** The inspection state shared by every inspectable item. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Creates a toilet block.
     *
     * @param facilityId the identifier of the facility
     * @param location   where it is in the park
     * @throws IllegalArgumentException if a value is missing
     */
    public Toilet(String facilityId, String location) {
        if (facilityId == null || facilityId.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility ID is required.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("A location is required.");
        }
        this.facilityId = facilityId.trim();
        this.location = location.trim();
    }

    /**
     * Returns the identifier of the facility.
     *
     * @return the facility ID
     */
    public String getFacilityId() {
        return facilityId;
    }

    /**
     * Returns where the facility is.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Starts an inspection, closing the facility while it runs.
     *
     * @param inspector the member of staff carrying out the inspection
     * @return a message describing what happened
     */
    @Override
    public String startInspection(Staff inspector) {
        if (inspector == null) {
            return "Warning: an inspector is required.";
        }
        return inspection.start(inspector.getName())
                + " (" + location + " toilets are closed to visitors.)";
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
     * Finishes the inspection and reopens the facility.
     *
     * @return a message describing what happened
     */
    @Override
    public String finishInspection() {
        return inspection.finish();
    }

    /**
     * Reports whether the facility is closed for an inspection.
     *
     * @return {@code true} while an inspection is under way
     */
    @Override
    public boolean isClosedForInspection() {
        return inspection.isClosed();
    }

    /**
     * Returns a one line inspection status for the facility.
     *
     * @return the inspection status
     */
    @Override
    public String getInspectionStatus() {
        return inspection.describe();
    }

    /**
     * Returns the details of the facility.
     *
     * @return the details of the facility
     */
    @Override
    public String toString() {
        return "| Facility      | " + facilityId + NEW_LINE
                + "| Location      | " + location + NEW_LINE
                + "| State         | " + (inspection.isClosed() ? "CLOSED for inspection" : "open");
    }
}
