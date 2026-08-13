package medroute.model;

/**
 * Represents a node in the hospital graph.
 * A Location is any physical place inside (or around) the hospital,
 * such as an entrance, ward, ICU, pharmacy, or emergency department.
 */
public class Location {

    // Unique identifier for this location (e.g., "L01", "L02")
    private final String id;

    // Human-readable name shown on the map / GUI
    private final String name;

    // Flag indicating if this location is a critical emergency unit (e.g. ICU, Emergency Dept, Surgery)
    private final boolean emergencyUnit;

    /**
     * Constructs a new Location (defaults to non-emergency unit).
     *
     * @param id   A short unique code for the location (e.g., "L01").
     * @param name A descriptive name           (e.g., "Main Entrance").
     */
    public Location(String id, String name) {
        this(id, name, false);
    }

    /**
     * Constructs a new Location with explicit emergency unit flag.
     *
     * @param id            A short unique code for the location (e.g., "L02").
     * @param name          A descriptive name           (e.g., "Emergency Department").
     * @param emergencyUnit True if this location is a critical care emergency unit.
     */
    public Location(String id, String name, boolean emergencyUnit) {
        this.id            = id;
        this.name          = name;
        this.emergencyUnit = emergencyUnit;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isEmergencyUnit() {
        return emergencyUnit;
    }

    // ── Equality & Hashing ───────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return java.util.Objects.equals(id, location.id);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }

    // ── Utility ──────────────────────────────────────────────────────────────

    /**
     * Returns a concise string used when printing the graph or in UI dropdowns.
     * Example:  L01 - Main Entrance
     */
    @Override
    public String toString() {
        return id + " - " + name;
    }
}
