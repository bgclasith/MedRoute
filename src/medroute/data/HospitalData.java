package medroute.data;

import medroute.graph.HospitalGraph;
import medroute.model.Location;

/**
 * Provides sample hospital layout data for MedRoute.
 *
 * Sample Hospital Layout (distances in metres):
 *   [L01] Main Entrance      -- 80m --  [L02] Emergency Department   (accessible)
 *   [L01] Main Entrance      -- 30m --  [L03] Reception              (accessible)
 *   [L03] Reception          -- 50m --  [L04] Pharmacy               (accessible)
 *   [L03] Reception          -- 70m --  [L05] ICU                    (NOT accessible - stairs)
 *   [L02] Emergency Dept     -- 40m --  [L05] ICU                    (NOT accessible - narrow corridor)
 *   [L05] ICU                -- 60m --  [L06] Operating Theatre      (accessible)
 *   [L04] Pharmacy           -- 90m --  [L06] Operating Theatre      (accessible)
 *   [L04] Pharmacy           -- 45m --  [L07] Ward A                 (accessible)
 *
 * Wheelchair routing test:
 *   Normal route   Main Entrance -> ICU = 100m (via Reception, stairs shortcut)
 *   Wheelchair     Main Entrance -> ICU = 230m (via Reception -> Pharmacy -> OT -> ICU)
 */
public class HospitalData {

    public static HospitalGraph createSampleHospital() {
        HospitalGraph graph = new HospitalGraph();

        // ── Create Location Nodes ────────────────────────────────────────────
        // 3rd parameter: true = critical emergency care unit
        Location mainEntrance     = new Location("L01", "Main Entrance", false);
        Location emergencyDept    = new Location("L02", "Emergency Department", true);
        Location reception        = new Location("L03", "Reception", false);
        Location pharmacy         = new Location("L04", "Pharmacy", false);
        Location icu              = new Location("L05", "ICU", true);
        Location operatingTheatre = new Location("L06", "Operating Theatre (Surgery)", true);
        Location wardA            = new Location("L07", "Ward A", false);

        // ── Register Nodes in Graph ──────────────────────────────────────────
        graph.addLocation(mainEntrance);
        graph.addLocation(emergencyDept);
        graph.addLocation(reception);
        graph.addLocation(pharmacy);
        graph.addLocation(icu);
        graph.addLocation(operatingTheatre);
        graph.addLocation(wardA);

        // ── Add Weighted Corridors (Undirected) ──────────────────────────────
        // 4th parameter: true = wheelchair accessible, false = NOT accessible

        graph.addEdge(mainEntrance,     emergencyDept,    80, true);   // flat corridor with ramp
        graph.addEdge(mainEntrance,     reception,        30, true);   // ground floor, accessible
        graph.addEdge(reception,        pharmacy,         50, true);   // wide corridor, accessible
        graph.addEdge(reception,        icu,              70, false);  // stairs only – NOT accessible
        graph.addEdge(emergencyDept,    icu,              40, false);  // narrow corridor – NOT accessible
        graph.addEdge(icu,              operatingTheatre, 60, true);   // elevator available, accessible
        graph.addEdge(pharmacy,         operatingTheatre, 90, true);   // wide corridor, accessible
        graph.addEdge(pharmacy,         wardA,            45, true);   // flat corridor, accessible

        return graph;
    }
}

