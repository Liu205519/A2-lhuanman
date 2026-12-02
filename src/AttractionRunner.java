/**
 * A task object that runs a number of cycles on one attraction.
 *
 * <p>The brief asks for the park's attractions to run at the same time. Rather
 * than making {@link Attraction} itself implement {@code Runnable}, which would mix
 * "what an attraction is" with "how a thread runs it", this small class adapts an
 * attraction into a task. Several of these can then be handed to a thread pool at
 * once, each with its own attraction and its own number of cycles.</p>
 */
public class AttractionRunner implements Runnable {

    /** The attraction this task runs cycles on. */
    private final Attraction attraction;

    /** How many cycles the task should run. */
    private final int cycles;

    /**
     * Creates a task that runs cycles on one attraction.
     *
     * @param attraction the attraction to operate
     * @param cycles     how many cycles to run; one or more
     * @throws IllegalArgumentException if a value is missing or out of range
     */
    public AttractionRunner(Attraction attraction, int cycles) {
        if (attraction == null) {
            throw new IllegalArgumentException("A runner needs an attraction.");
        }
        if (cycles <= 0) {
            throw new IllegalArgumentException("A runner must run at least one cycle.");
        }
        this.attraction = attraction;
        this.cycles = cycles;
    }

    /**
     * Runs the requested number of cycles.
     *
     * <p>Each cycle prints its own message, so the interleaving of several
     * attractions running at once is visible in the console output.</p>
     */
    @Override
    public void run() {
        for (int cycle = 1; cycle <= cycles; cycle++) {
            String message = attraction.runCycle();
            System.out.println("  [" + Thread.currentThread().getName() + "] " + message);
        }
    }
}
