package medroute;

import medroute.algorithm.Dijkstra;
import medroute.algorithm.PathResult;
import medroute.data.HospitalData;
import medroute.graph.HospitalGraph;
import medroute.model.Location;
import medroute.ui.MedRouteGUI;

import javax.swing.SwingUtilities;

/**
 * Entry point for the MedRoute application.
 *
 * Phase 1 – Weighted Graph (Adjacency List)
 * Phase 2 – Dijkstra's Shortest Path Algorithm
 * Phase 3 – Java Swing Graphical User Interface
 * Phase 4 – Novel Feature: Wheelchair Accessible Routing
 */
public class Main {

    public static void main(String[] args) {

        // ── 1. Initialize Hospital Network Graph ──────────────────────────────
        HospitalGraph graph = HospitalData.createSampleHospital();

        // ── 2. Console Graph Structure Verification ───────────────────────────
        graph.printGraph();

        // ── 3. Normal Route Test (Main Entrance -> ICU) ────────────────────────
        Location mainEntrance  = graph.getLocationById("L01"); // Main Entrance
        Location icu           = graph.getLocationById("L05"); // ICU
        Location wardA         = graph.getLocationById("L07"); // Ward A
        Location emergencyDept = graph.getLocationById("L02"); // Emergency Department
        Location reception     = graph.getLocationById("L03"); // Reception

        System.out.println();
        System.out.println("=================================================");
        System.out.println("  1. Normal Mode Test: Main Entrance -> ICU");
        System.out.println("=================================================");

        PathResult normalResult = Dijkstra.findShortestPath(graph, mainEntrance, icu, false);
        normalResult.printResult();

        // ── 4. Emergency Mode Test (Nearest Emergency Facility) ───────────────
        System.out.println();
        System.out.println("=================================================");
        System.out.println("  2. Emergency Mode Test: Nearest Facility from Main Entrance");
        System.out.println("=================================================");

        PathResult nearestEmergResult = Dijkstra.findNearestEmergencyFacility(graph, mainEntrance, false);
        nearestEmergResult.printResult();

        // ── 5. Emergency + Wheelchair Mode Test ───────────────────────────────
        System.out.println();
        System.out.println("=================================================");
        System.out.println("  3. Emergency + Wheelchair Mode: Nearest Facility from Ward A");
        System.out.println("=================================================");

        PathResult emergWheelchairResult = Dijkstra.findNearestEmergencyFacility(graph, wardA, true);
        emergWheelchairResult.printResult();

        // ── 6. Emergency Mode with Blocked Corridors Test ──────────────────────
        System.out.println();
        System.out.println("=================================================");
        System.out.println("  4. Emergency Mode (Blocked Corridor L01 <-> L02)");
        System.out.println("=================================================");

        // Block direct corridor to Emergency Dept (80m)
        graph.setCorridorBlocked(mainEntrance, emergencyDept, true);

        PathResult emergBlockedResult = Dijkstra.findNearestEmergencyFacility(graph, mainEntrance, false);
        emergBlockedResult.printResult(); // Should select ICU (100m via Reception)

        // ── 7. Emergency Mode when No Facility is Reachable Test ──────────────
        System.out.println();
        System.out.println("=================================================");
        System.out.println("  5. Emergency Mode (All Exits Blocked L01<->L02 & L01<->L03)");
        System.out.println("=================================================");

        // Block both exits from Main Entrance
        graph.setCorridorBlocked(mainEntrance, reception, true);

        PathResult emergNoFacilityResult = Dijkstra.findNearestEmergencyFacility(graph, mainEntrance, false);
        emergNoFacilityResult.printResult(); // Should report "No route found"

        // Restore corridors to open state
        graph.setCorridorBlocked(mainEntrance, emergencyDept, false);
        graph.setCorridorBlocked(mainEntrance, reception, false);

        // ── 8. Emergency Mode when Start Location itself is Emergency Facility ─
        System.out.println();
        System.out.println("=================================================");
        System.out.println("  6. Emergency Mode (Start is Emergency Unit: L02 Emergency Dept)");
        System.out.println("=================================================");

        PathResult startAtEmergResult = Dijkstra.findNearestEmergencyFacility(graph, emergencyDept, false);
        startAtEmergResult.printResult(); // Distance 0m to itself

        // ── 7. Launch MedRoute Swing GUI ───────────────────────────────────────
        System.out.println();
        System.out.println("Launching MedRoute Java Swing GUI...");

        SwingUtilities.invokeLater(() -> {
            MedRouteGUI gui = new MedRouteGUI(graph);
            gui.setVisible(true);
        });
    }
}

