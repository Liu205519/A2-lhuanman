import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Manages the whole park: every attraction in it, and the totals management wants
 * to see.
 *
 * <p>The attractions are held in a {@link HashMap} keyed by identifier, so looking
 * one up after a visitor asks about it is a single step rather than a walk through
 * every attraction. The park-wide count of <em>distinct</em> visitors is computed
 * with a {@link HashSet}: adding the same visitor twice leaves one entry, which is
 * exactly the "counted once" rule the park needs. Note the difference from an
 * attraction's history, which is a list because the same visitor may legitimately
 * be served several times.</p>
 */
public class Park {

    /** The line separator of the current platform. */
    private static final String NEW_LINE = System.lineSeparator();

    /** The name of the park. */
    private final String parkName;

    /** Every attraction in the park, keyed by its identifier. */
    private final HashMap<String, Attraction> attractions;

    /** The park-wide total of visitors served. */
    private final ParkTally tally;

    /**
     * Creates an empty park.
     *
     * @param parkName the name of the park
     * @throws IllegalArgumentException if the name is missing
     */
    public Park(String parkName) {
        if (parkName == null || parkName.trim().isEmpty()) {
            throw new IllegalArgumentException("A park name is required.");
        }
        this.parkName = parkName.trim();
        this.attractions = new HashMap<>();
        this.tally = new ParkTally();
    }

    /**
     * Returns the name of the park.
     *
     * @return the park name
     */
    public String getParkName() {
        return parkName;
    }

    /**
     * Returns the park-wide counter.
     *
     * @return the tally every attraction updates as it serves visitors
     */
    public ParkTally getTally() {
        return tally;
    }

    /**
     * Registers an attraction with the park.
     *
     * <p>Registering also links the attraction to the park-wide counter, so every
     * cycle it runs from then on updates the shared total.</p>
     *
     * @param attraction the attraction to add
     * @return a message describing what happened
     */
    public String register(Attraction attraction) {
        if (attraction == null) {
            return "Warning: there is no attraction to register.";
        }
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            // The identifier is the key, so a duplicate would silently replace the
            // existing attraction. Refusing is safer and visible on the console.
            return "Warning: an attraction with ID " + id + " is already registered.";
        }
        attraction.setTally(tally);
        attractions.put(id, attraction);
        return "Registered " + attraction.getAttractionType() + " " + id
                + " (" + attraction.getName() + ").";
    }

    /**
     * Finds an attraction by its identifier.
     *
     * @param attractionId the identifier to look for
     * @return the attraction, or {@code null} if the park has none with that ID
     */
    public Attraction findById(String attractionId) {
        if (attractionId == null) {
            return null;
        }
        return attractions.get(attractionId.trim());
    }

    /**
     * Looks an attraction up and describes the result, for the console.
     *
     * @param attractionId the identifier to look for
     * @return a message describing what was found
     */
    public String describeLookup(String attractionId) {
        Attraction found = findById(attractionId);
        if (found == null) {
            return "Warning: no attraction with ID " + attractionId + " is registered.";
        }
        return "Found by ID " + attractionId + ": " + found.getAttractionType()
                + " \"" + found.getName() + "\" with " + found.visitCount()
                + " visit(s) recorded and " + found.getWaitingCount() + " waiting.";
    }

    /**
     * Returns every attraction, sorted by identifier.
     *
     * <p>The map itself has no order, so a sorted copy is returned for display and
     * saving; the park's own map is untouched.</p>
     *
     * @return the attractions in identifier order
     */
    public ArrayList<Attraction> getAttractions() {
        ArrayList<Attraction> list = new ArrayList<>(attractions.values());
        Collections.sort(list, new AttractionIdOrder());
        return list;
    }

    /**
     * Returns how many attractions are registered.
     *
     * @return the number of attractions
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Reports how many seats each attraction has served so far.
     *
     * @return one line per attraction, plus the park total
     */
    public String seatsServedReport() {
        StringBuilder report = new StringBuilder("Seats served, per attraction:");
        int totalSeats = 0;
        for (Attraction attraction : getAttractions()) {
            int seats = attraction.visitCount();
            totalSeats += seats;
            report.append(NEW_LINE).append("  ").append(attraction.getAttractionId())
                    .append("  ").append(attraction.getName())
                    .append(": ").append(seats).append(" seat(s)");
        }
        report.append(NEW_LINE).append("  total seats (a repeat visit counts again): ").append(totalSeats);
        return report.toString();
    }

    /**
     * Collects the visitors the park has served, once each.
     *
     * <p>The set is built in one place so that the count and the printed report can
     * never disagree: both read the same collection rather than each building its
     * own copy of the logic.</p>
     *
     * @return the distinct visitors served anywhere in the park
     */
    private HashSet<Visitor> collectDistinctVisitors() {
        HashSet<Visitor> unique = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            unique.addAll(attraction.getServedHistory());
        }
        return unique;
    }

    /**
     * Counts the distinct visitors the park has admitted today.
     *
     * <p>A {@code HashSet} is used because it holds each visitor once, however many
     * attractions they visited. This works only because {@code Visitor} defines
     * {@code equals} and {@code hashCode} by ID.</p>
     *
     * @return the number of different visitors served anywhere in the park
     */
    public int distinctVisitorCount() {
        return collectDistinctVisitors().size();
    }

    /**
     * Reports the distinct visitor total together with the underlying collection,
     * so the console shows the non-duplicated set rather than only a number.
     *
     * @return a message describing the distinct visitors
     */
    public String distinctVisitorReport() {
        HashSet<Visitor> unique = collectDistinctVisitors();
        StringBuilder report = new StringBuilder();
        report.append("Distinct visitors across ").append(parkName).append(": ")
                .append(unique.size());
        report.append(NEW_LINE).append("  (HashSet holds: ");
        boolean first = true;
        for (Visitor visitor : unique) {
            if (!first) {
                report.append(", ");
            }
            report.append(visitor.getName()).append(" [").append(visitor.getId()).append("]");
            first = false;
        }
        report.append(")");
        return report.toString();
    }

    /**
     * Removes every attraction, leaving an empty park.
     *
     * <p>Used when a saved park is loaded into a fresh one, so a failed load cannot
     * leave a half-restored park beside the old data.</p>
     */
    public void clear() {
        attractions.clear();
        tally.reset();
    }

    /**
     * Returns a read-only view of the registered attractions, for the storage class.
     *
     * @return the attractions by identifier
     */
    public Collection<Attraction> getAttractionValues() {
        return Collections.unmodifiableCollection(attractions.values());
    }

    /**
     * Returns the details of the park.
     *
     * @return the park name and how many attractions it holds
     */
    @Override
    public String toString() {
        return parkName + " (" + attractions.size() + " attraction(s), "
                + distinctVisitorCount() + " distinct visitor(s))";
    }
}
