package medroute.graph;

import medroute.model.Edge;
import medroute.model.Location;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HospitalGraph models the hospital layout as a weighted, undirected graph
 * using an adjacency list representation.
 *
 * Data structure used:
 *   LinkedHashMap<Location, List<Edge>>
 *     - Key   → a Location node (vertex)
 *     - Value → a list of edges (neighbours and their weights)
 *
 * Why adjacency list?
 *   Hospital maps are sparse: most locations connect to only a few others.
 *   An adjacency list is memory-efficient for sparse graphs compared to
 *   an adjacency matrix.
 */
public class HospitalGraph {

    // The core adjacency list: maps each Location to its list of edges
    // Using LinkedHashMap ensures deterministic and clean ordering in GUI dropdowns and prints.
    private final Map<Location, List<Edge>> adjacencyList = new LinkedHashMap<>();

    /**
     * Creates an empty HospitalGraph.
     */
    public HospitalGraph() {
    }

    // ── Graph-building methods ────────────────────────────────────────────────

    /**
     * Adds a Location (vertex) to the graph.
     * If the location already exists, this is a no-op.
     *
     * @param location The Location to add.
     */
    public void addLocation(Location location) {
        // putIfAbsent only inserts if the key is not already present
        adjacencyList.putIfAbsent(location, new ArrayList<>());
    }

    /**
     * Adds an undirected, weighted edge between two locations.
     * Both directions are marked as wheelchair accessible by default.
     *
     * @param from   Source location.
     * @param to     Destination location.
     * @param weight Distance in metres between the two locations.
     * @throws IllegalArgumentException if either location is not in the graph.
     */
    public void addEdge(Location from, Location to, int weight) {
        addEdge(from, to, weight, true);   // default: accessible
    }

    /**
     * Adds an undirected, weighted edge between two locations
     * with explicit wheelchair accessibility.
     *
     * @param from                 Source location.
     * @param to                   Destination location.
     * @param weight               Distance in metres between the two locations.
     * @param wheelchairAccessible true if the corridor is wheelchair accessible.
     * @throws IllegalArgumentException if either location is not in the graph.
     */
    public void addEdge(Location from, Location to, int weight, boolean wheelchairAccessible) {
        validateLocation(from);
        validateLocation(to);

        // Fix #4: corridor distance must be strictly positive
        if (weight <= 0) {
            throw new IllegalArgumentException(
                "Corridor weight must be greater than zero, but was: " + weight
                + " (" + from.getId() + " <-> " + to.getId() + ")."
            );
        }

        // from -> to
        adjacencyList.get(from).add(new Edge(to, weight, wheelchairAccessible));

        // to -> from  (makes the edge undirected)
        adjacencyList.get(to).add(new Edge(from, weight, wheelchairAccessible));
    }

    // ── Query methods ─────────────────────────────────────────────────────────

    /**
     * Returns the list of edges (neighbours) for a given location.
     *
     * @param location The location whose neighbours we want.
     * @return List of Edge objects; empty list if the location has no neighbours.
     */
    public List<Edge> getNeighbours(Location location) {
        return adjacencyList.getOrDefault(location, new ArrayList<>());
    }

    /**
     * Returns all Location nodes currently in the graph.
     */
    public Iterable<Location> getAllLocations() {
        return adjacencyList.keySet();
    }

    /**
     * Returns a list of all Location nodes in the graph in insertion order.
     * Ideal for populating UI combo boxes.
     */
    public List<Location> getAllLocationsList() {
        return new ArrayList<>(adjacencyList.keySet());
    }

    /**
     * Looks up a Location by its unique ID string (e.g. "L05").
     * Replaces fragile hard-coded list-index accesses such as {@code get(4)}.
     *
     * @param id The unique location identifier.
     * @return The matching Location, or {@code null} if not found.
     */
    public Location getLocationById(String id) {
        for (Location loc : adjacencyList.keySet()) {
            if (loc.getId().equals(id)) {
                return loc;
            }
        }
        return null;
    }

    /**
     * Returns all emergency unit locations (e.g., Emergency Dept, ICU, Operating Theatre).
     */
    public List<Location> getEmergencyLocations() {
        List<Location> emergencyList = new ArrayList<>();
        for (Location loc : adjacencyList.keySet()) {
            if (loc.isEmergencyUnit()) {
                emergencyList.add(loc);
            }
        }
        return emergencyList;
    }

    /**
     * Dynamically sets whether a corridor between two locations is blocked.
     * Updates both directions of the undirected edge.
     *
     * @param from    First location.
     * @param to      Second location.
     * @param blocked True to block corridor (maintenance/hazard), false to unblock.
     */
    public void setCorridorBlocked(Location from, Location to, boolean blocked) {
        validateLocation(from);
        validateLocation(to);

        // from -> to
        for (Edge edge : adjacencyList.get(from)) {
            if (edge.getDestination().equals(to)) {
                edge.setBlocked(blocked);
            }
        }

        // to -> from
        for (Edge edge : adjacencyList.get(to)) {
            if (edge.getDestination().equals(from)) {
                edge.setBlocked(blocked);
            }
        }
    }

    /**
     * Checks if the corridor between two locations is currently blocked.
     */
    public boolean isCorridorBlocked(Location from, Location to) {
        if (!adjacencyList.containsKey(from)) return false;
        for (Edge edge : adjacencyList.get(from)) {
            if (edge.getDestination().equals(to)) {
                return edge.isBlocked();
            }
        }
        return false;
    }

    /**
     * Returns the underlying adjacency list map for inspecting network topology.
     */
    public Map<Location, List<Edge>> getAdjacencyList() {
        return adjacencyList;
    }

    // ── Display ───────────────────────────────────────────────────────────────

    /**
     * Prints the entire adjacency list to standard output.
     * Useful for verifying the graph structure before adding algorithms.
     *
     * Example output:
     *   [L01 - Main Entrance]
     *       --> [L02 - Emergency Dept] (weight: 80m)
     *       --> [L03 - Reception]      (weight: 30m)
     */
    public void printGraph() {
        System.out.println("=================================================");
        System.out.println("       MedRoute – Hospital Graph (Adjacency List)");
        System.out.println("=================================================");

        for (Map.Entry<Location, List<Edge>> entry : adjacencyList.entrySet()) {
            System.out.println(entry.getKey());              // print the Location node
            for (Edge edge : entry.getValue()) {
                System.out.println("    " + edge);          // print each neighbour edge
            }
        }

        System.out.println("=================================================");
        System.out.println("Total locations : " + adjacencyList.size());

        int totalEdges = adjacencyList.values().stream()
                                      .mapToInt(List::size)
                                      .sum();
        // Each undirected edge is stored twice, so divide by 2
        System.out.println("Total corridors : " + totalEdges / 2);
        System.out.println("=================================================");
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Checks that a Location exists in the graph before adding an edge.
     */
    private void validateLocation(Location location) {
        if (!adjacencyList.containsKey(location)) {
            throw new IllegalArgumentException(
                "Location not found in graph: " + location
                + "\nPlease call addLocation() before addEdge()."
            );
        }
    }
}
