/**
 * Models a visitor to the park.
 *
 * <p>A visitor adds a ticket type to what a {@link Person} already holds, and can
 * be ordered by age. The ordering is expressed by implementing
 * {@link Comparable}, so a list of visitors can be sorted with
 * {@code Collections.sort} without any help from the caller.</p>
 */
public final class Visitor extends Person implements Comparable<Visitor> {

    /** The ticket the visitor holds, for example "Day Pass" or "Family". */
    private final String ticketType;

    /**
     * Creates a visitor with a ticket type.
     *
     * @param id         the identification number, digits only
     * @param name       the full name
     * @param age        the age in years
     * @param ticketType the ticket the visitor holds
     * @throws IllegalArgumentException if any value is missing or invalid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = requireText(ticketType, "Ticket type");
    }

    /**
     * Creates a visitor who holds the default day pass.
     *
     * <p>Most visitors buy a day pass, so the caller does not have to supply the
     * ticket every time. This is the second way of constructing a visitor.</p>
     *
     * @param id   the identification number, digits only
     * @param name the full name
     * @param age  the age in years
     * @throws IllegalArgumentException if any value is missing or invalid
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Day Pass");
    }

    /**
     * Returns the ticket the visitor holds.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, youngest first.
     *
     * <p>Visitors of the same age are ordered by ID only so that the printed list
     * is stable from run to run.</p>
     *
     * @param other the visitor to compare with
     * @return a negative number if this visitor is younger, zero if the same age,
     *         or a positive number if older
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Returns the role description used in the detail block.
     *
     * @return "Visitor (ticket type)"
     */
    @Override
    public String getRoleDescription() {
        return "Visitor (" + ticketType + ")";
    }

    /**
     * Returns the details of the visitor, adding the ticket to the person details.
     *
     * @return the details of the visitor
     */
    @Override
    public String toString() {
        return super.toString() + NEW_LINE + detail("Ticket", ticketType);
    }
}
