import java.util.Comparator;

/**
 * Orders visitors by name, and uses age to decide between visitors who share a
 * name.
 *
 * <p>This is the second ordering the park needs. It cannot live in
 * {@link Visitor#compareTo} because that method already means "by age"; Java
 * allows only one natural ordering per class. A {@code Comparator} is the
 * mechanism for any additional ordering, and it is completely independent of
 * {@code compareTo}, so the two can never interfere with each other.</p>
 */
public class VisitorNameOrder implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then by age.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number if the first visitor comes first, zero if they are
     *         equal by both keys, or a positive number otherwise
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        // Case-insensitive so "alice" and "Alice" sort together instead of being
        // split into two blocks by the ASCII values of their first letters.
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        return Integer.compare(first.getAge(), second.getAge());
    }
}
