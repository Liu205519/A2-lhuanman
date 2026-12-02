import java.util.concurrent.atomic.AtomicInteger;

/**
 * Holds a single park-wide total of how many visitors have been served.
 *
 * <p>Every attraction updates this counter as it runs, and in Part 8 several
 * attractions update it at the same time. A plain {@code int} would be unsafe
 * there: two threads could read the same value, add one each, and write back, so
 * one increment would be lost. {@link AtomicInteger} performs the
 * read-add-write as one indivisible operation, so no update is ever lost and no
 * {@code synchronized} block is needed at the call site.</p>
 */
public class ParkTally {

    /** The number of visitors served across the whole park. */
    private final AtomicInteger visitorsServed = new AtomicInteger();

    /**
     * Adds to the park-wide total.
     *
     * @param count how many visitors were just served; zero or more
     */
    public void add(int count) {
        if (count > 0) {
            visitorsServed.addAndGet(count);
        }
    }

    /**
     * Returns the park-wide total.
     *
     * @return how many visitors have been served across all attractions
     */
    public int getVisitorsServed() {
        return visitorsServed.get();
    }

    /**
     * Resets the total, used when a fresh day begins.
     */
    public void reset() {
        visitorsServed.set(0);
    }
}
