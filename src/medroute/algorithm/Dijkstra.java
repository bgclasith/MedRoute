package medroute.algorithm;

import medroute.graph.HospitalGraph;
import medroute.model.Edge;
import medroute.model.Location;

import java.util.*;

/**
 * Dijkstra's Shortest Path Algorithm for MedRoute.
 *
 * ── How it works (step by step) ──────────────────────────────────────────────
 *
 * Imagine you are standing at the hospital Main Entrance with a piece of paper.
 * Write "0 metres" next to the entrance and "∞ metres" next to every other
 * room.
 *
 * 1. PICK the unvisited room with the smallest known distance (start with 0).
 * 2. LOOK at every neighbour of that room (connected corridors).
 * 3. CALCULATE: current room's distance + corridor length.
 * 4. If that total is LESS than what is written for the neighbour → UPDATE it.
 * Also remember "I came from room X" (used to reconstruct the path later).
 * 5. Mark the current room as VISITED (never revisit it).
 * 6. REPEAT from step 1 until you reach the destination or run out of rooms.
 *
 * Why a PriorityQueue?
 * Step 1 ("pick smallest") is done efficiently by a min-heap PriorityQueue.
 * Without it we would have to scan ALL rooms each time – very slow for large
 * hospital maps.
 *
 * Time complexity : O((V + E) log V) V = locations, E = corridors
 * Space complexity: O(V)
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class Dijkstra {

    // ── Inner helper class ────────────────────────────────────────────────────

    /**
     * A lightweight entry stored inside the PriorityQueue.
     * It pairs a Location with the best distance found so far.
     *
     * Implements Comparable so the PriorityQueue always pops
     * the entry with the SMALLEST distance first (min-heap behaviour).
     */
    private static class Node implements Comparable<Node> {
        final Location location;
        final int distance;

        Node(Location location, int distance) {
            this.location = location;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            // Natural ordering by distance → smallest distance out first
            return Integer.compare(this.distance, other.distance);
        }
    }

    // ── Main algorithm ────────────────────────────────────────────────────────

    /**
     * Finds the shortest path between two hospital locations.
     * All edges are considered (normal routing mode).
     *
     * @param graph       The hospital graph (adjacency list).
     * @param start       The starting location.
     * @param destination The target location.
     * @return A PathResult containing the route and total distance,
     *         or a "not found" result if no path exists.
     */
    public static PathResult findShortestPath(HospitalGraph graph,
            Location start,
            Location destination) {
        return findShortestPath(graph, start, destination, false);
    }

    /**
     * Finds the shortest path from a start location to the NEAREST reachable
     * emergency facility in the hospital network.
     *
     * Algorithm (Emergency Route Mode):
     * 1. Fetches all emergency units in the hospital graph (isEmergencyUnit() == true).
     * 2. Executes the existing Dijkstra.findShortestPath() algorithm from the start
     *    location to each emergency unit (respecting wheelchair constraints & blocked corridors).
     * 3. Compares all reachable paths and selects the emergency facility with the minimal distance.
     * 4. Returns the optimal PathResult, or an unreachable result if no emergency unit is accessible.
     *
     * @param graph          The hospital graph (adjacency list).
     * @param start          The current/starting location.
     * @param wheelchairOnly True to restrict paths to wheelchair-accessible corridors.
     * @return PathResult corresponding to the nearest reachable emergency facility.
     */
    public static PathResult findNearestEmergencyFacility(HospitalGraph graph,
            Location start,
            boolean wheelchairOnly) {

        if (graph == null || start == null) {
            return new PathResult(false, Collections.emptyList(), -1);
        }

        List<Location> emergencyLocations = graph.getEmergencyLocations();
        PathResult nearestResult = null;
        int minDistance = Integer.MAX_VALUE;

        // Iterate through all registered emergency care facilities
        for (Location emergencyLoc : emergencyLocations) {
            PathResult result = findShortestPath(graph, start, emergencyLoc, wheelchairOnly);
            // Select the facility with the shortest valid route distance
            if (result.isRouteFound() && result.getTotalDistance() < minDistance) {
                minDistance = result.getTotalDistance();
                nearestResult = result;
            }
        }

        if (nearestResult == null) {
            return new PathResult(false, Collections.emptyList(), -1);
        }

        return nearestResult;
    }

    /**
     * Finds the shortest path between two hospital locations.
     *
     * When wheelchairOnly is TRUE, edges that are NOT wheelchair accessible
     * are skipped during neighbour relaxation. This forces Dijkstra to find
     * the shortest path using only accessible corridors (ramps, elevators, etc.).
     *
     * IMPORTANT: This is the SAME Dijkstra algorithm — no second algorithm is
     * created.
     * The only difference is a single conditional check inside the relaxation loop.
     *
     * @param graph          The hospital graph (adjacency list).
     * @param start          The starting location.
     * @param destination    The target location.
     * @param wheelchairOnly true to exclude non-wheelchair-accessible edges.
     * @return A PathResult containing the route and total distance,
     *         or a "not found" result if no path exists.
     */
    public static PathResult findShortestPath(HospitalGraph graph,
            Location start,
            Location destination,
            boolean wheelchairOnly) {

        if (graph == null || start == null || destination == null) {
            return new PathResult(false, Collections.emptyList(), -1);
        }

        // ── Data structures ───────────────────────────────────────────────────

        // Stores the shortest known distance to every location.
        // Initially every location is "infinitely far away."
        Map<Location, Integer> distanceTo = new HashMap<>();

        // Stores "how did I get here?" – used to rebuild the route at the end.
        Map<Location, Location> cameFrom = new HashMap<>();

        // Tracks locations we have already finalised so we never revisit them.
        Set<Location> visited = new HashSet<>();

        // Min-heap priority queue – always gives us the closest unvisited location.
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>();

        // ── Initialisation ────────────────────────────────────────────────────

        // Set every location's distance to "infinity" (MAX_VALUE = unreachable)
        for (Location loc : graph.getAllLocations()) {
            distanceTo.put(loc, Integer.MAX_VALUE);
        }

        // The start location costs 0 metres to reach (we are already there)
        distanceTo.put(start, 0);

        // Seed the queue with the start location
        priorityQueue.add(new Node(start, 0));

        // ── Main loop ─────────────────────────────────────────────────────────

        while (!priorityQueue.isEmpty()) {

            // Step 1: Pop the location with the smallest current distance
            Node current = priorityQueue.poll();
            Location currentLocation = current.location;

            // Skip if we already found a better path to this location earlier
            if (visited.contains(currentLocation)) {
                continue;
            }

            // Step 5: Mark as visited (finalised)
            visited.add(currentLocation);

            // Early exit: once the destination is finalised, we are done
            if (currentLocation.equals(destination)) {
                break;
            }

            // Steps 2-4: Relax each outgoing edge (explore neighbours)
            for (Edge edge : graph.getNeighbours(currentLocation)) {

                // ── Novel Feature: Dynamic Blocked-Route Handling ─────────
                // If a corridor is marked as BLOCKED (maintenance/hazard/closure), skip it.
                if (edge.isBlocked()) {
                    continue; // skip blocked corridors
                }

                // ── Novel Feature: Wheelchair Accessible Routing ──────────
                // If wheelchair mode is ON, skip any edge that is not accessible.
                // This prunes the graph on-the-fly without modifying the data structure.
                if (wheelchairOnly && !edge.isWheelchairAccessible()) {
                    continue; // skip stairs-only or narrow corridors
                }

                Location neighbour = edge.getDestination();

                // No need to process already-finalised neighbours
                if (visited.contains(neighbour)) {
                    continue;
                }

                // Calculate the distance if we travel via currentLocation
                int newDistance = distanceTo.get(currentLocation) + edge.getWeight();

                // If this new path is shorter, update the record
                if (newDistance < distanceTo.get(neighbour)) {
                    distanceTo.put(neighbour, newDistance);
                    cameFrom.put(neighbour, currentLocation); // remember the route

                    // Add the neighbour to the queue with its updated distance
                    priorityQueue.add(new Node(neighbour, newDistance));
                }
            }
        }

        // ── Check result ──────────────────────────────────────────────────────

        // If the destination still has "infinity" distance, it is unreachable
        if (distanceTo.get(destination) == Integer.MAX_VALUE) {
            return new PathResult(false, Collections.emptyList(), -1);
        }

        // ── Reconstruct the path ──────────────────────────────────────────────
        // Walk backwards from destination → start using the cameFrom map,
        // then reverse the list to get start → destination order.

        List<Location> path = new ArrayList<>();
        Location step = destination;

        while (step != null) {
            path.add(step);
            step = cameFrom.get(step); // move to the previous location
        }

        Collections.reverse(path); // flip: start → ... → destination

        return new PathResult(true, path, distanceTo.get(destination));
    }
}
