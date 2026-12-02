/**
 * Models a show: an attraction that runs whether or not anybody is waiting.
 *
 * <p>This is the one behaviour that separates a show from a ride. The performance
 * goes ahead to an empty house, and that empty performance still counts as a
 * cycle, so the park's records stay honest about how many shows ran.</p>
 *
 * <p>A show is <em>not</em> inspectable: it is performers on a stage, not
 * machinery, so it does not implement {@link Inspectable}.</p>
 */
public final class Show extends Attraction {

    /** How long one performance lasts, in minutes. */
    private final int performanceMinutes;

    /**
     * Creates a show.
     *
     * @param attractionId       the unique identifier
     * @param name               the name of the show
     * @param batchSize          how many visitors are admitted per performance
     * @param performanceMinutes how long one performance lasts, in minutes
     * @throws IllegalArgumentException if a value is missing or out of range
     */
    public Show(String attractionId, String name, int batchSize, int performanceMinutes) {
        super(attractionId, name, batchSize);
        if (performanceMinutes <= 0) {
            throw new IllegalArgumentException(
                    "A performance must last at least 1 minute, but was: " + performanceMinutes);
        }
        this.performanceMinutes = performanceMinutes;
    }

    /**
     * Returns how long one performance lasts.
     *
     * @return the length in minutes
     */
    public int getPerformanceMinutes() {
        return performanceMinutes;
    }

    /**
     * Reports whether the show may run a cycle.
     *
     * <p>A show needs an operator and nothing else: the house may be empty.</p>
     *
     * @return {@code true} if an operator is assigned
     */
    @Override
    public boolean canRun() {
        return hasOperator();
    }

    /**
     * Explains why the show will not run.
     *
     * @return the reason the show will not run
     */
    @Override
    protected String getRefusalReason() {
        return "no operator is assigned";
    }

    /**
     * Returns the attraction type used for display and for saving.
     *
     * @return "Show"
     */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /**
     * Returns the details of the show, adding its length.
     *
     * @return the details of the show
     */
    @Override
    public String toString() {
        return super.toString() + NEW_LINE
                + detail("Performance", performanceMinutes + " minutes");
    }
}
