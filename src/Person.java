/**
 * Models anybody the park keeps a record of: the staff who operate its
 * attractions and the visitors who come to enjoy them.
 *
 * <p>Both kinds of person need the same three pieces of information - an
 * identification number made of digits only, a name, and an age - so that
 * information lives here once and is inherited by {@link Staff} and
 * {@link Visitor}. The class is abstract because a "generic person" with no role
 * in the park is not something the system ever needs.</p>
 *
 * <p>Every field is {@code private final} and is validated in the constructor, so
 * an object can never be created in an invalid state and can never be changed
 * afterwards. Two people are the same person when they have the same ID
 * <em>and</em> the same kind of role, which is what lets a {@code HashSet} count
 * a visitor only once.</p>
 */
public abstract class Person {

    /** The line separator of the current platform. */
    protected static final String NEW_LINE = System.lineSeparator();

    /** Width used to line up the labels in {@link #detail(String, Object)}. */
    private static final int LABEL_WIDTH = 12;

    /** The identification number of the person; digits only. */
    private final String id;

    /** The full name of the person. */
    private final String name;

    /** The age of the person, in years. */
    private final int age;

    /**
     * Creates a person.
     *
     * @param id   the identification number, digits only
     * @param name the full name
     * @param age  the age in years, from 0 to 120
     * @throws IllegalArgumentException if any value is missing or out of range
     */
    protected Person(String id, String name, int age) {
        this.id = requireId(id);
        this.name = requireText(name, "Name");
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120, but was: " + age);
        }
        this.age = age;
    }

    /**
     * Returns the identification number of the person.
     *
     * @return the ID, digits only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the full name of the person.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the age of the person.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns a short description of what this person does in the park, for
     * example "Visitor (Day Pass)" or "Ride Operator".
     *
     * @return the role of the person
     */
    public abstract String getRoleDescription();

    /**
     * Builds one line of a detail block, aligning every label in the same column.
     *
     * @param label the label shown on the left
     * @param value the value shown on the right
     * @return one formatted line, without a line separator
     */
    protected String detail(String label, Object value) {
        return String.format("| %-" + LABEL_WIDTH + "s | %s", label, value);
    }

    /**
     * Returns the details every person has, in a readable block.
     *
     * <p>Subclasses override this, call {@code super.toString()} and add their own
     * lines, so the shared details are never repeated.</p>
     *
     * @return the details of the person
     */
    @Override
    public String toString() {
        return detail("ID", id) + NEW_LINE
                + detail("Name", name) + NEW_LINE
                + detail("Age", age) + NEW_LINE
                + detail("Role", getRoleDescription());
    }

    /**
     * Compares this person with another object.
     *
     * <p>Two objects describe the same person when they are the same kind of person
     * and share the same ID. Comparing the class as well stops a staff member and a
     * visitor who happen to have the same number from being treated as one
     * person.</p>
     *
     * @param other the object to compare with
     * @return {@code true} if both objects are the same kind of person with the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Person otherPerson = (Person) other;
        return id.equals(otherPerson.id);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return a hash code based on the ID
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * Validates a person ID and returns it without surrounding spaces.
     *
     * @param id the value to validate
     * @return the trimmed ID
     * @throws IllegalArgumentException if the value is null, blank or not digits only
     */
    private static String requireId(String id) {
        if (id == null) {
            throw new IllegalArgumentException("An ID is required.");
        }
        String trimmed = id.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("An ID is required.");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                throw new IllegalArgumentException(
                        "An ID must be numbers only, but was: \"" + id + "\"");
            }
        }
        return trimmed;
    }

    /**
     * Validates that a text value has been supplied.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field, used in the error message
     * @return the trimmed value
     * @throws IllegalArgumentException if the value is null or blank
     */
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
