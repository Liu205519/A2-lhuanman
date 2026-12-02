/**
 * A contract for anything in the park that a member of staff can inspect.
 *
 * <p>This interface exists because the things that need inspecting do not share a
 * common ancestor: a {@code Ride} is an attraction, but a {@code Toilet} is a
 * facility and is not an attraction at all. Java allows a class to implement an
 * interface without being related to the other implementors, so one method on
 * {@link Staff} can inspect both of them.</p>
 *
 * <p>Only what every inspectable thing must be able to do belongs here: start an
 * inspection, record its result, finish it, and report whether the thing is
 * currently closed. Anything about running an attraction is deliberately left
 * out, because a toilet has no queue and no cycles.</p>
 */
public interface Inspectable {

    /**
     * Starts an inspection and closes the item while the inspection runs.
     *
     * @param inspector the member of staff carrying out the inspection
     * @return a message describing what happened
     */
    String startInspection(Staff inspector);

    /**
     * Records the outcome of the inspection that is under way.
     *
     * @param result the result, for example "passed" or "brake pads replaced"
     * @return a message describing what happened
     */
    String recordInspectionResult(String result);

    /**
     * Finishes the inspection and reopens the item, so it can be used again.
     *
     * @return a message describing what happened
     */
    String finishInspection();

    /**
     * Reports whether the item is closed because an inspection is under way.
     *
     * @return {@code true} while an inspection has started but not finished
     */
    boolean isClosedForInspection();

    /**
     * Returns a one line status report, including the last recorded result.
     *
     * @return the current inspection status
     */
    String getInspectionStatus();
}
