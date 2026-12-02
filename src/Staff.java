/**
 * Models a member of the park's staff.
 *
 * <p>Staff differ from visitors in what they can do: they can be assigned to
 * operate an attraction, and they can carry out inspections on anything that
 * implements {@link Inspectable}. Putting the inspection method here, rather than
 * on each inspectable item, means the park has one way of inspecting things, no
 * matter what is being inspected.</p>
 */
public final class Staff extends Person {

    /** The job the staff member does, for example "Ride Operator". */
    private final String role;

    /** How many years the staff member has worked at the park. */
    private final int yearsOfService;

    /**
     * Creates a staff member.
     *
     * @param id              the identification number, digits only
     * @param name            the full name
     * @param age             the age in years
     * @param role            the job the staff member does
     * @param yearsOfService  how many years they have worked at the park; zero or more
     * @throws IllegalArgumentException if any value is missing or invalid
     */
    public Staff(String id, String name, int age, String role, int yearsOfService) {
        super(id, name, age);
        this.role = requireText(role, "Role");
        if (yearsOfService < 0) {
            throw new IllegalArgumentException("Years of service cannot be negative.");
        }
        this.yearsOfService = yearsOfService;
    }

    /**
     * Creates a staff member who has just started at the park.
     *
     * @param id   the identification number, digits only
     * @param name the full name
     * @param age  the age in years
     * @param role the job the staff member does
     * @throws IllegalArgumentException if any value is missing or invalid
     */
    public Staff(String id, String name, int age, String role) {
        this(id, name, age, role, 0);
    }

    /**
     * Returns the job the staff member does.
     *
     * @return the role
     */
    public String getRole() {
        return role;
    }

    /**
     * Returns how many years the staff member has worked at the park.
     *
     * @return the years of service
     */
    public int getYearsOfService() {
        return yearsOfService;
    }

    /**
     * Carries out an inspection on anything that can be inspected.
     *
     * <p>The parameter is the interface, not a ride or a toilet, so this one method
     * works for both — and for any inspectable thing added to the park later.</p>
     *
     * @param target the item to inspect
     * @param result the result to record
     * @return a log of the inspection, one step per line
     */
    public String performInspection(Inspectable target, String result) {
        if (target == null) {
            return "Warning: there is nothing to inspect.";
        }
        StringBuilder log = new StringBuilder();
        log.append(target.startInspection(this)).append(NEW_LINE);
        // The item must really be closed while the inspection runs, so this is
        // reported rather than assumed.
        log.append("  item closed during inspection: ")
                .append(target.isClosedForInspection()).append(NEW_LINE);
        log.append("  ").append(target.recordInspectionResult(result)).append(NEW_LINE);
        log.append("  ").append(target.finishInspection());
        return log.toString();
    }

    /**
     * Returns the role description used in the detail block.
     *
     * @return the role, followed by "(staff)"
     */
    @Override
    public String getRoleDescription() {
        return role + " (staff)";
    }

    /**
     * Returns the details of the staff member.
     *
     * @return the details of the staff member
     */
    @Override
    public String toString() {
        return super.toString() + NEW_LINE
                + detail("Experience", yearsOfService + " years");
    }
}
