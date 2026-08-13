package medroute.model;

/**
 * Represents a weighted, directed edge in the hospital graph.
 *
 * An Edge connects a source Location to a destination Location
 * and carries a weight (distance in metres or travel time in seconds).
 *
 * Each edge also records whether the corridor is wheelchair accessible.
 * Corridors with stairs, narrow passages, or other physical barriers
 * are marked as NOT wheelchair accessible.
 *
 * The graph is built as undirected by adding two Edge objects
 * (one each way) inside HospitalGraph.
 */
public class Edge {

    // The Location this edge leads TO (the source is stored in the adjacency list)
    private final Location destination;

    // Weight represents the distance (in metres) between two locations
    private final int weight;

    // Whether this corridor can be used by wheelchair users
    private final boolean wheelchairAccessible;

    // Whether this corridor is currently blocked (e.g. maintenance, hazard, security closure)
    private boolean blocked;

    /**
     * Constructs a new Edge (defaults to wheelchair accessible and unblocked).
     *
     * @param destination The Location this edge points to.
     * @param weight      The cost/distance of travelling along this edge.
     */
    public Edge(Location destination, int weight) {
        this(destination, weight, true);   // default: accessible
    }

    /**
     * Constructs a new Edge with explicit wheelchair accessibility.
     *
     * @param destination          The Location this edge points to.
     * @param weight               The cost/distance of travelling along this edge.
     * @param wheelchairAccessible true if the corridor is wheelchair accessible.
     */
    public Edge(Location destination, int weight, boolean wheelchairAccessible) {
        this.destination          = destination;
        this.weight               = weight;
        this.wheelchairAccessible = wheelchairAccessible;
        this.blocked              = false;
    }

    // ── Getters & Setters ───────────────────────────────────────────────────

    public Location getDestination() {
        return destination;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isWheelchairAccessible() {
        return wheelchairAccessible;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    // ── Utility ──────────────────────────────────────────────────────────────

    /**
     * Example:  --> L02 - ICU (weight: 50m, accessible, BLOCKED)
     */
    @Override
    public String toString() {
        return "--> " + destination + " (weight: " + weight + "m"
                + (wheelchairAccessible ? "" : ", NOT wheelchair accessible")
                + (blocked ? ", BLOCKED" : "") + ")";
    }
}
