import java.util.Comparator;

/**
 * Orders attractions by their identifier.
 *
 * <p>{@link Park} stores its attractions in a {@code HashMap}, which has no
 * predictable order. Sorting a copy of the values with this comparator gives every
 * listing and every saved file a stable order, which makes two runs of the program
 * comparable and makes a saved file easy to read.</p>
 */
public class AttractionIdOrder implements Comparator<Attraction> {

    /**
     * Compares two attractions by identifier.
     *
     * @param first  the first attraction
     * @param second the second attraction
     * @return a negative number if the first comes first, zero if the identifiers
     *         are equal, or a positive number otherwise
     */
    @Override
    public int compare(Attraction first, Attraction second) {
        return first.getAttractionId().compareTo(second.getAttractionId());
    }
}
