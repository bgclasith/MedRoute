package medroute.algorithm;

import medroute.model.Location;

import java.util.List;

/**
 * Holds the result produced by Dijkstra's algorithm.
 *
 * Fields:
 *   routeFound    – false when no path exists between the two locations
 *   path          – ordered list of Locations from start → destination
 *   totalDistance – sum of all edge weights along the shortest path (in metres)
 */
public class PathResult {

    private final boolean      routeFound;
    private final List<Location> path;
    private final int          totalDistance;

    /**
     * @param routeFound    true if Dijkstra reached the destination.
     * @param path          the ordered Location list (start → destination).
     * @param totalDistance total metres of the shortest path.
     */
    public PathResult(boolean routeFound, List<Location> path, int totalDistance) {
        this.routeFound    = routeFound;
        this.path          = path;
        this.totalDistance = totalDistance;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public boolean isRouteFound() {
        return routeFound;
    }

    public List<Location> getPath() {
        return path;
    }

    public int getTotalDistance() {
        return totalDistance;
    }

    /**
     * Calculates the estimated walking time in seconds based on an average
     * hospital walking speed of 1.3 metres per second (~80 m/min).
     */
    public int getEstimatedWalkingTimeSeconds() {
        if (!routeFound || totalDistance <= 0) {
            return 0;
        }
        return (int) Math.round(totalDistance / 1.3);
    }

    /**
     * Returns a human-friendly walking time string, e.g. "1 min 17 sec" or "< 1 min".
     */
    public String getFormattedWalkingTime() {
        if (!routeFound) {
            return "N/A";
        }
        int totalSeconds = getEstimatedWalkingTimeSeconds();
        if (totalSeconds == 0) {
            return "0 sec";
        }
        int mins = totalSeconds / 60;
        int secs = totalSeconds % 60;
        if (mins == 0) {
            return secs + " sec";
        } else if (secs == 0) {
            return mins + " min" + (mins > 1 ? "s" : "");
        } else {
            return mins + " min " + secs + " sec";
        }
    }

    // ── Display ───────────────────────────────────────────────────────────────

    /**
     * Prints a formatted result to standard output.
     *
     * Example (route found):
     *   ✔ Shortest distance : 120 m
     *   ✔ Route (3 stops)   : Main Entrance  →  Emergency Department  →  ICU
     *
     * Example (no route):
     *   ✘ No route found between the selected locations.
     */
    public void printResult() {
        System.out.println("─────────────────────────────────────────────────");

        if (!routeFound) {
            System.out.println("  ✘ No route found between the selected locations.");
            System.out.println("─────────────────────────────────────────────────");
            return;
        }

        System.out.println("  ✔ Shortest distance : " + totalDistance + " m");
        System.out.print  ("  ✔ Route (" + path.size() + " stops)   : ");

        for (int i = 0; i < path.size(); i++) {
            System.out.print(path.get(i).getName());
            if (i < path.size() - 1) {
                System.out.print("  →  ");
            }
        }

        System.out.println();
        System.out.println("─────────────────────────────────────────────────");
    }
}
