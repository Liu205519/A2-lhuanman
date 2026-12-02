import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves a park to a text file and loads it back again.
 *
 * <p>The file holds one record per line, with the values separated by a pipe
 * character. A pipe is used rather than a comma because names are free text and a
 * visitor called "Lee, Anna" would otherwise break every line it appeared in.</p>
 *
 * <p>Every record starts with a word that says what it is, so the reader can
 * recognise a line it understands and skip one it does not:</p>
 * <pre>
 * PARK|Sunnyvale Park
 * STAFF|101|Alice Chen|34|Ride Operator|6
 * VISITOR|501|Jack Lee|22|Day Pass
 * ATTRACTION|RIDE|RIDE-01|Iron Comet|4|101|2|Roller coaster
 * QUEUE|RIDE-01|501;503
 * HISTORY|RIDE-01|502
 * </pre>
 *
 * <p>Reading is deliberately forgiving. A missing file, an unreadable file, a line
 * with the wrong number of values, a number that will not parse, or a reference to
 * an attraction that was never defined are all reported and skipped, because one
 * bad line must not cost the park the rest of its data.</p>
 */
public class ParkStorage {

    /** The line separator of the current platform. */
    private static final String NEW_LINE = System.lineSeparator();

    /** Separates the values within one record. */
    private static final String FIELD_SEPARATOR = "|";

    /** Separates the visitor IDs inside a queue or history record. */
    private static final String ID_SEPARATOR = ";";

    /** The split pattern for one record; -1 keeps empty trailing values. */
    private static final String FIELD_SPLIT = "\\|";

    /** The split pattern for the visitor IDs inside one record. */
    private static final String ID_SPLIT = ";";

    /**
     * Prevents this utility class from being instantiated.
     */
    private ParkStorage() {
    }

    /**
     * Writes the whole park to a text file.
     *
     * <p>The staff who operate attractions, and every visitor who is waiting or has
     * been served, are written once each and then referred to by ID, so the file
     * stays readable and small.</p>
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return a message describing what happened
     */
    public static String save(Park park, String fileName) {
        if (park == null) {
            return "Warning: there is no park to save.";
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            return "Warning: a file name is required to save the park.";
        }

        // LinkedHashMap keeps the order the objects were met in, so the file reads
        // in a predictable order rather than in hash order.
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorsById = new LinkedHashMap<>();
        for (Attraction attraction : park.getAttractions()) {
            if (attraction.hasOperator()) {
                staffById.put(attraction.getOperator().getId(), attraction.getOperator());
            }
            for (Visitor visitor : attraction.getWaitingLine()) {
                visitorsById.put(visitor.getId(), visitor);
            }
            for (Visitor visitor : attraction.getServedHistory()) {
                visitorsById.put(visitor.getId(), visitor);
            }
        }

        // try-with-resources closes the writer even if writing fails part way
        // through, which is the guarantee the brief asks for.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("PARK" + FIELD_SEPARATOR + park.getParkName());
            writer.newLine();
            for (Staff staff : staffById.values()) {
                writer.write("STAFF" + FIELD_SEPARATOR + staff.getId()
                        + FIELD_SEPARATOR + staff.getName()
                        + FIELD_SEPARATOR + staff.getAge()
                        + FIELD_SEPARATOR + staff.getRole()
                        + FIELD_SEPARATOR + staff.getYearsOfService());
                writer.newLine();
            }
            for (Visitor visitor : visitorsById.values()) {
                writer.write("VISITOR" + FIELD_SEPARATOR + visitor.getId()
                        + FIELD_SEPARATOR + visitor.getName()
                        + FIELD_SEPARATOR + visitor.getAge()
                        + FIELD_SEPARATOR + visitor.getTicketType());
                writer.newLine();
            }
            for (Attraction attraction : park.getAttractions()) {
                writer.write("ATTRACTION" + FIELD_SEPARATOR + recordKindOf(attraction)
                        + FIELD_SEPARATOR + attraction.getAttractionId()
                        + FIELD_SEPARATOR + attraction.getName()
                        + FIELD_SEPARATOR + attraction.getBatchSize()
                        + FIELD_SEPARATOR + (attraction.hasOperator()
                                ? attraction.getOperator().getId() : "")
                        + FIELD_SEPARATOR + attraction.getCyclesRun()
                        + FIELD_SEPARATOR + extraFieldOf(attraction));
                writer.newLine();
            }
            for (Attraction attraction : park.getAttractions()) {
                writer.write("QUEUE" + FIELD_SEPARATOR + attraction.getAttractionId()
                        + FIELD_SEPARATOR + joinIds(attraction.getWaitingLine()));
                writer.newLine();
            }
            for (Attraction attraction : park.getAttractions()) {
                writer.write("HISTORY" + FIELD_SEPARATOR + attraction.getAttractionId()
                        + FIELD_SEPARATOR + joinIds(attraction.getServedHistory()));
                writer.newLine();
            }
        } catch (IOException error) {
            return "Warning: the park could not be saved to \"" + fileName + "\" - "
                    + error.getMessage();
        }

        return "Saved " + park.getAttractionCount() + " attraction(s), " + staffById.size()
                + " staff member(s) and " + visitorsById.size() + " visitor(s) to \""
                + fileName + "\".";
    }

    /**
     * Loads a park from a text file into the park object supplied.
     *
     * <p>The target park is cleared first, so a failed load leaves it empty rather
     * than half restored.</p>
     *
     * @param park     the park to load into
     * @param fileName the file to read
     * @return a message describing what was loaded, and anything that was skipped
     */
    public static String load(Park park, String fileName) {
        if (park == null) {
            return "Warning: there is no park to load into.";
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            return "Warning: a file name is required to load the park.";
        }
        park.clear();

        Map<String, Staff> staffById = new HashMap<>();
        Map<String, Visitor> visitorsById = new HashMap<>();
        List<String> warnings = new ArrayList<>();
        int lineNumber = 0;
        int attractionCount = 0;
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split(FIELD_SPLIT, -1);
                String recordType = parts[0];
                try {
                    if ("PARK".equals(recordType)) {
                        // The park name is in the file for readability; the target
                        // park already has its own name.
                        continue;
                    } else if ("STAFF".equals(recordType)) {
                        requireFields(parts, 6, "STAFF");
                        Staff staff = new Staff(parts[1], parts[2], parseInt(parts[3], "age"),
                                parts[4], parseInt(parts[5], "years of service"));
                        staffById.put(staff.getId(), staff);
                    } else if ("VISITOR".equals(recordType)) {
                        requireFields(parts, 5, "VISITOR");
                        Visitor visitor = new Visitor(parts[1], parts[2],
                                parseInt(parts[3], "age"), parts[4]);
                        visitorsById.put(visitor.getId(), visitor);
                    } else if ("ATTRACTION".equals(recordType)) {
                        Attraction attraction = readAttraction(parts, staffById);
                        park.register(attraction);
                        attractionCount++;
                    } else if ("QUEUE".equals(recordType) || "HISTORY".equals(recordType)) {
                        skipped += readVisitors(parts, recordType, lineNumber, park, visitorsById,
                                warnings);
                    } else {
                        skipped++;
                        warnings.add("line " + lineNumber + " skipped: unknown record type \""
                                + recordType + "\"");
                    }
                } catch (RuntimeException error) {
                    skipped++;
                    warnings.add("line " + lineNumber + " skipped: " + error.getMessage());
                }
            }
        } catch (FileNotFoundException error) {
            return "Warning: there is no backup file called \"" + fileName
                    + "\" - the park was left empty.";
        } catch (IOException error) {
            return "Warning: \"" + fileName + "\" could not be read - " + error.getMessage();
        }

        StringBuilder summary = new StringBuilder();
        summary.append("Loaded park \"").append(park.getParkName()).append("\": ")
                .append(attractionCount).append(" attraction(s), ")
                .append(staffById.size()).append(" staff member(s), ")
                .append(visitorsById.size()).append(" visitor(s) from \"")
                .append(fileName).append("\".");
        if (skipped > 0) {
            summary.append(NEW_LINE).append("  ").append(skipped)
                    .append(" line(s) skipped, ").append(warnings.size())
                    .append(" problem(s) reported:");
            for (String warning : warnings) {
                summary.append(NEW_LINE).append("    - ").append(warning);
            }
        }
        return summary.toString();
    }

    /**
     * Adds the visitors named in a QUEUE or HISTORY record to their attraction.
     *
     * @param parts        the split record
     * @param recordType   QUEUE or HISTORY
     * @param lineNumber   the line being read
     * @param park         the park the attraction belongs to
     * @param visitorsById the visitors already read
     * @param warnings     the list of warnings to add to
     * @return one if the record could not be applied at all, otherwise zero
     */
    private static int readVisitors(String[] parts, String recordType, int lineNumber, Park park,
                                    Map<String, Visitor> visitorsById, List<String> warnings) {
        // A queue or history record has three values: the record type, the
        // attraction identifier, and the visitor identifiers.
        requireFields(parts, 3, recordType);
        String attractionId = parts[1].trim();
        Attraction target = park.findById(attractionId);
        if (target == null) {
            warnings.add("line " + lineNumber + " skipped: no attraction with ID \""
                    + attractionId + "\"");
            return 1;
        }
        if (parts[2].isEmpty()) {
            return 0;
        }
        for (String rawId : parts[2].split(ID_SPLIT, -1)) {
            String visitorId = rawId.trim();
            if (visitorId.isEmpty()) {
                continue;
            }
            Visitor visitor = visitorsById.get(visitorId);
            if (visitor == null) {
                // A queue entry for a visitor the file never defined is dropped,
                // but the rest of the line still applies.
                warnings.add("line " + lineNumber + ": visitor " + visitorId
                        + " is not defined in the file");
                continue;
            }
            if ("QUEUE".equals(recordType)) {
                target.joinLine(visitor);
            } else {
                target.recordVisit(visitor);
            }
        }
        return 0;
    }

    /**
     * Builds one attraction from an ATTRACTION record.
     *
     * @param parts     the split record
     * @param staffById the staff already read, used to restore the operator
     * @return the attraction, with its cycles and operator restored
     */
    private static Attraction readAttraction(String[] parts, Map<String, Staff> staffById) {
        requireFields(parts, 8, "ATTRACTION");
        String kind = parts[1];
        String id = parts[2];
        String name = parts[3];
        int batchSize = parseInt(parts[4], "batch size");
        String operatorId = parts[5].trim();
        int cycles = parseInt(parts[6], "cycle count");
        String extra = parts[7];

        Attraction attraction;
        if ("RIDE".equals(kind)) {
            attraction = new Ride(id, name, batchSize, extra);
        } else if ("SHOW".equals(kind)) {
            attraction = new Show(id, name, batchSize, parseInt(extra, "performance minutes"));
        } else {
            throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
        }
        attraction.restoreCycles(cycles);
        if (!operatorId.isEmpty()) {
            Staff operator = staffById.get(operatorId);
            if (operator != null) {
                attraction.assignOperator(operator);
            }
            // An operator that is missing from the file is not fatal: the
            // attraction comes back without one and cannot run until staff are
            // assigned again.
        }
        return attraction;
    }

    /**
     * Joins the identifiers of a collection of visitors.
     *
     * @param visitors the visitors to list
     * @return the identifiers separated by semicolons
     */
    private static String joinIds(Iterable<Visitor> visitors) {
        StringBuilder ids = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (ids.length() > 0) {
                ids.append(ID_SEPARATOR);
            }
            ids.append(visitor.getId());
        }
        return ids.toString();
    }

    /**
     * Returns the short kind name used in the file, which is how a saved record
     * says what kind of attraction it describes.
     *
     * <p>The display name of an attraction is meant for people, so it is not used
     * in the file: the reader needs a stable code that does not change when a
     * message is reworded.</p>
     *
     * @param attraction the attraction to describe
     * @return "RIDE" or "SHOW"
     */
    private static String recordKindOf(Attraction attraction) {
        if (attraction instanceof Ride) {
            return "RIDE";
        }
        return "SHOW";
    }

    /**
     * Returns the extra value that only one kind of attraction has.
     *
     * @param attraction the attraction
     * @return the ride type, or the show length in minutes
     */
    private static String extraFieldOf(Attraction attraction) {
        if (attraction instanceof Ride) {
            return ((Ride) attraction).getRideType();
        }
        return String.valueOf(((Show) attraction).getPerformanceMinutes());
    }

    /**
     * Checks that a record has the expected number of values.
     *
     * @param parts      the split record
     * @param expected   how many values the record should have
     * @param recordType the record type, used in the message
     * @throws IllegalArgumentException if the count does not match
     */
    private static void requireFields(String[] parts, int expected, String recordType) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(recordType + " needs " + expected
                    + " values but had " + parts.length);
        }
    }

    /**
     * Parses a whole number from a record value.
     *
     * @param value the text to parse
     * @param field the field name, used in the message
     * @return the parsed number
     * @throws IllegalArgumentException if the value is not a whole number
     */
    private static int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(field + " is not a number: \"" + value + "\"");
        }
    }
}
