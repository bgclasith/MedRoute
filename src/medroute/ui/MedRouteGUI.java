package medroute.ui;

import medroute.algorithm.Dijkstra;
import medroute.algorithm.PathResult;
import medroute.graph.HospitalGraph;
import medroute.model.Edge;
import medroute.model.Location;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * MedRoute Swing Graphical User Interface.
 *
 * Provides an interactive hospital navigation interface allowing users to:
 * 1. Select starting and destination locations via JComboBox.
 * 2. Compute the shortest path using Dijkstra's algorithm.
 * 3. View total distance, estimated walking time, and step-by-step directions.
 * 4. Inspect the underlying Hospital Graph adjacency list and algorithm
 * details.
 */
public class MedRouteGUI extends JFrame {

    // ── Color Palette (Medical / Clean Academic Theme) ────────────────────────
    private static final Color PRIMARY_COLOR = new Color(14, 116, 144); // Deep Teal
    private static final Color PRIMARY_HOVER = new Color(8, 145, 178); // Cyan Hover
    private static final Color HEADER_BG = new Color(15, 23, 42); // Dark Slate
    private static final Color BACKGROUND_COLOR = new Color(248, 250, 252); // Light Grayish Canvas
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(226, 232, 240); // Slate-200
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59); // Slate-800
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139); // Slate-500
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129); // Emerald Green
    private static final Color DANGER_COLOR = new Color(239, 68, 68); // Rose Red

    // ── Core References ──────────────────────────────────────────────────────
    private final HospitalGraph hospitalGraph;

    // ── UI Components ────────────────────────────────────────────────────────
    private JComboBox<Location> comboStartLocation;
    private JComboBox<Location> comboDestination;
    private JCheckBox chkWheelchairMode;
    private JCheckBox chkEmergencyMode;
    private JButton btnFindRoute;
    private JButton btnSwap;
    private JButton btnReset;

    // Result Metric Labels
    private JLabel lblDistanceValue;
    private JLabel lblWalkingTimeValue;
    private JLabel lblStopsValue;
    private JLabel lblStatusBadge;
    private JLabel lblRouteVisualPath;

    // Direction & Details Tabs
    private JTable tblDirections;
    private DefaultTableModel directionsTableModel;
    private JTable tblCorridors;
    private DefaultTableModel corridorsTableModel;
    private JTextArea txtGraphAdjacency;

    /**
     * Constructs the MedRoute GUI with the provided HospitalGraph.
     *
     * @param graph The populated hospital graph data structure.
     */
    public MedRouteGUI(HospitalGraph graph) {
        this.hospitalGraph = graph;

        initializeLookAndFeel();
        initializeWindow();
        buildUI();
        populateLocationDropdowns();
        populateCorridorsTable();
        populateGraphStructureView();

        // Perform initial calculation between default selections
        calculateRoute();
    }

    // ── Look & Feel Setup ────────────────────────────────────────────────────

    private void initializeLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to default Swing Look & Feel
        }
    }

    private void initializeWindow() {
        setTitle("MedRoute - Smart Hospital Navigation & Emergency Route Planning");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 720);
        setMinimumSize(new Dimension(860, 620));
        setLocationRelativeTo(null); // Center on screen
    }

    // ── Layout Construction ──────────────────────────────────────────────────

    private void buildUI() {
        JPanel rootPanel = new JPanel(new BorderLayout(0, 0));
        rootPanel.setBackground(BACKGROUND_COLOR);

        // 1. Header Banner (North)
        rootPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // 2. Center Content Area (Split between Controls/Metrics and Detailed Tabs)
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(15, 20, 20, 20));

        // Top Control + Metric Dashboard
        JPanel topDashboardPanel = new JPanel(new BorderLayout(15, 15));
        topDashboardPanel.setOpaque(false);
        topDashboardPanel.add(createPlannerCard(), BorderLayout.WEST);
        topDashboardPanel.add(createMetricsDashboardCard(), BorderLayout.CENTER);

        contentPanel.add(topDashboardPanel, BorderLayout.NORTH);

        // Center / Bottom Detailed View (Tabbed Pane)
        contentPanel.add(createDetailsTabbedPane(), BorderLayout.CENTER);

        rootPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    // ── Header Component ─────────────────────────────────────────────────────

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(15, 5));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left title & branding
        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        titleGroup.setOpaque(false);

        JLabel lblTitle = new JLabel("[+] MedRoute - Smart Hospital Navigation System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        titleGroup.add(lblTitle);

        // Right algorithm badge
        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        badgePanel.setOpaque(false);

        JLabel lblBadge = new JLabel("  Dijkstra's Algorithm  |  Min-Heap PriorityQueue  ");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(new Color(224, 242, 254));
        lblBadge.setBackground(new Color(3, 105, 161));
        lblBadge.setOpaque(true);
        lblBadge.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(56, 189, 248), 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        badgePanel.add(lblBadge);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(badgePanel, BorderLayout.EAST);

        return header;
    }

    // ── Planner Control Card ─────────────────────────────────────────────────

    private JPanel createPlannerCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(360, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)));

        // Section Title
        JLabel lblSection = new JLabel("Route Selection");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSection.setForeground(TEXT_PRIMARY);
        lblSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSection);
        card.add(Box.createVerticalStrut(10));

        // Start Location Dropdown
        JLabel lblStart = new JLabel("Current Location (Start):");
        lblStart.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStart.setForeground(TEXT_SECONDARY);
        lblStart.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblStart);
        card.add(Box.createVerticalStrut(3));

        comboStartLocation = new JComboBox<>();
        comboStartLocation.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboStartLocation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        comboStartLocation.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(comboStartLocation);

        card.add(Box.createVerticalStrut(8));

        // Destination Dropdown with Swap Button
        JPanel destHeaderPanel = new JPanel(new BorderLayout());
        destHeaderPanel.setOpaque(false);
        destHeaderPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        destHeaderPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDest = new JLabel("Target Destination:");
        lblDest.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDest.setForeground(TEXT_SECONDARY);
        destHeaderPanel.add(lblDest, BorderLayout.WEST);

        btnSwap = new JButton("<-> Swap");
        btnSwap.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnSwap.setMargin(new Insets(1, 5, 1, 5));
        btnSwap.setFocusPainted(false);
        btnSwap.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSwap.addActionListener(e -> swapSelections());
        destHeaderPanel.add(btnSwap, BorderLayout.EAST);

        card.add(destHeaderPanel);
        card.add(Box.createVerticalStrut(3));

        comboDestination = new JComboBox<>();
        comboDestination.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboDestination.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        comboDestination.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(comboDestination);

        card.add(Box.createVerticalStrut(8));

        // Options Panel: Wheelchair & Emergency Mode Checkboxes
        JPanel optionsPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        optionsPanel.setOpaque(false);
        optionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        chkWheelchairMode = new JCheckBox("Wheelchair Accessible Route");
        chkWheelchairMode.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkWheelchairMode.setForeground(new Color(5, 150, 105));
        chkWheelchairMode.setBackground(CARD_BG);
        chkWheelchairMode.setFocusPainted(false);
        chkWheelchairMode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkWheelchairMode.setToolTipText("Only use corridors that are wheelchair accessible (ramps, elevators).");
        chkWheelchairMode.addActionListener(e -> calculateRoute());

        chkEmergencyMode = new JCheckBox("Emergency Route Mode");
        chkEmergencyMode.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkEmergencyMode.setForeground(DANGER_COLOR);
        chkEmergencyMode.setBackground(CARD_BG);
        chkEmergencyMode.setFocusPainted(false); // fix #1: single, correctly placed call
        chkEmergencyMode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkEmergencyMode
                .setToolTipText("Filter destination to critical emergency units (ICU, Emergency Dept, Surgery).");
        chkEmergencyMode.addActionListener(e -> onEmergencyModeToggled());

        optionsPanel.add(chkWheelchairMode);
        optionsPanel.add(chkEmergencyMode);

        card.add(optionsPanel);

        card.add(Box.createVerticalStrut(10));

        // Action Buttons Row
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnFindRoute = new JButton("Find Shortest Route");
        btnFindRoute.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnFindRoute.setBackground(PRIMARY_COLOR);
        btnFindRoute.setForeground(Color.WHITE);
        btnFindRoute.setOpaque(true); // required on Windows L&F to paint custom background
        btnFindRoute.setBorderPainted(false); // cleaner look without the native border
        btnFindRoute.setFocusPainted(false);
        btnFindRoute.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFindRoute.addActionListener(e -> calculateRoute());

        btnReset = new JButton("Reset");
        btnReset.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnReset.setFocusPainted(false);
        btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReset.addActionListener(e -> resetSelections());

        btnRow.add(btnFindRoute);
        btnRow.add(btnReset);

        card.add(btnRow);

        return card;
    }

    // ── Metrics Dashboard Card ───────────────────────────────────────────────

    private JPanel createMetricsDashboardCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(480, 210));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)));

        // Card Header
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel lblTitle = new JLabel("Navigation Metrics");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(TEXT_PRIMARY);

        lblStatusBadge = new JLabel(" Optimal Path Found ");
        lblStatusBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStatusBadge.setForeground(SUCCESS_COLOR);
        lblStatusBadge.setBorder(new LineBorder(SUCCESS_COLOR, 1, true));

        headerRow.add(lblTitle, BorderLayout.WEST);
        headerRow.add(lblStatusBadge, BorderLayout.EAST);

        card.add(headerRow, BorderLayout.NORTH);

        // Center: 3 Metric Sub-Cards Grid
        JPanel metricsGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        metricsGrid.setOpaque(false);

        lblDistanceValue = new JLabel("0 m", SwingConstants.CENTER);
        lblWalkingTimeValue = new JLabel("0 sec", SwingConstants.CENTER);
        lblStopsValue = new JLabel("0 stops", SwingConstants.CENTER);

        metricsGrid
                .add(createMetricSubBox("TOTAL DISTANCE", lblDistanceValue, "Optimal corridor length", PRIMARY_COLOR));
        metricsGrid.add(
                createMetricSubBox("WALKING TIME", lblWalkingTimeValue, "Avg 1.3 m/s pace", new Color(16, 149, 193)));
        metricsGrid
                .add(createMetricSubBox("LOCATIONS", lblStopsValue, "Locations traversed", new Color(100, 116, 139)));

        card.add(metricsGrid, BorderLayout.CENTER);

        // Bottom: Visual Breadcrumb Route Path
        JPanel visualRoutePanel = new JPanel(new BorderLayout(5, 5));
        visualRoutePanel.setOpaque(false);
        visualRoutePanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(241, 245, 249), 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        visualRoutePanel.setBackground(new Color(248, 250, 252));

        JLabel lblRouteTitle = new JLabel("Route: ");
        lblRouteTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRouteTitle.setForeground(TEXT_SECONDARY);

        lblRouteVisualPath = new JLabel("Select locations and click Find Route");
        lblRouteVisualPath.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRouteVisualPath.setForeground(PRIMARY_COLOR);

        visualRoutePanel.add(lblRouteTitle, BorderLayout.WEST);
        visualRoutePanel.add(lblRouteVisualPath, BorderLayout.CENTER);

        card.add(visualRoutePanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createMetricSubBox(String title, JLabel valueLabel, String subtext, Color accent) {
        JPanel box = new JPanel(new BorderLayout(2, 4));
        box.setBackground(new Color(248, 250, 252));
        box.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(8, 8, 8, 8)));

        JLabel lblHeading = new JLabel(title, SwingConstants.CENTER);
        lblHeading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblHeading.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(accent);

        JLabel lblSub = new JLabel(subtext, SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblSub.setForeground(new Color(148, 163, 184));

        box.add(lblHeading, BorderLayout.NORTH);
        box.add(valueLabel, BorderLayout.CENTER);
        box.add(lblSub, BorderLayout.SOUTH);

        return box;
    }

    // ── Detailed Tabbed Pane ─────────────────────────────────────────────────

    private JTabbedPane createDetailsTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Tab 1: Step-by-Step Directions
        tabbedPane.addTab("Step-by-Step Directions", createDirectionsTablePanel());

        // Tab 2: Admin Corridor Maintenance (Block / Unblock Corridors)
        tabbedPane.addTab("Admin Corridor Maintenance", createAdminCorridorPanel());

        // Tab 3: Graph Adjacency List (Live Network Topology for Viva)
        tabbedPane.addTab("Hospital Graph Adjacency List", createGraphStructurePanel());

        // Tab 4: DSA & Algorithm Architecture (Academic Coursework Notes)
        tabbedPane.addTab("DSA & Dijkstra Technical Overview", createDsaInfoPanel());

        return tabbedPane;
    }

    private JPanel createDirectionsTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] columns = { "Step #", "Location Code", "Location Name", "Segment Distance", "Cumulative Distance",
                "Accessible" };
        directionsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only
            }
        };

        tblDirections = new JTable(directionsTableModel);
        tblDirections.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblDirections.setRowHeight(26);
        tblDirections.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblDirections.getTableHeader().setBackground(new Color(241, 245, 249));
        tblDirections.setSelectionBackground(new Color(224, 242, 254));
        tblDirections.setGridColor(new Color(241, 245, 249));

        // Center align Step # and Distance columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblDirections.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblDirections.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblDirections.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tblDirections.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        tblDirections.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        tblDirections.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblDirections.getColumnModel().getColumn(1).setPreferredWidth(90);
        tblDirections.getColumnModel().getColumn(2).setPreferredWidth(220);
        tblDirections.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblDirections.getColumnModel().getColumn(4).setPreferredWidth(120);
        tblDirections.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(tblDirections);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAdminCorridorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] columns = { "Corridor #", "From Location", "To Location", "Distance", "Wheelchair Access", "Status" };
        corridorsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblCorridors = new JTable(corridorsTableModel);
        tblCorridors.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblCorridors.setRowHeight(26);
        tblCorridors.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblCorridors.getTableHeader().setBackground(new Color(241, 245, 249));
        tblCorridors.setSelectionBackground(new Color(254, 226, 226)); // Soft red selection

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblCorridors.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblCorridors.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tblCorridors.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        tblCorridors.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        tblCorridors.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblCorridors.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblCorridors.getColumnModel().getColumn(2).setPreferredWidth(180);
        tblCorridors.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblCorridors.getColumnModel().getColumn(4).setPreferredWidth(120);
        tblCorridors.getColumnModel().getColumn(5).setPreferredWidth(130);

        JScrollPane scrollPane = new JScrollPane(tblCorridors);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Control Panel at Bottom
        JPanel ctrlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        ctrlBar.setOpaque(false);

        JButton btnToggleSelected = new JButton("Toggle Selected Corridor Block/Open");
        btnToggleSelected.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnToggleSelected.setBackground(DANGER_COLOR);
        btnToggleSelected.setForeground(Color.WHITE);
        btnToggleSelected.setOpaque(true); // required on Windows L&F to paint custom background
        btnToggleSelected.setBorderPainted(false); // cleaner look without the native border
        btnToggleSelected.setFocusPainted(false);
        btnToggleSelected.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleSelected.addActionListener(e -> toggleSelectedCorridor());

        JButton btnBlockReception = new JButton("Block Reception Shortcut (L01-L03)");
        btnBlockReception.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnBlockReception.setFocusPainted(false);
        btnBlockReception.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBlockReception.addActionListener(e -> blockSpecificCorridor("L01", "L03", true));

        JButton btnBlockEmergency = new JButton("Block Emergency Hallway (L01-L02)");
        btnBlockEmergency.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnBlockEmergency.setFocusPainted(false);
        btnBlockEmergency.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBlockEmergency.addActionListener(e -> blockSpecificCorridor("L01", "L02", true));

        JButton btnUnblockAll = new JButton("Reopen All Corridors");
        btnUnblockAll.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnUnblockAll.setFocusPainted(false);
        btnUnblockAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnUnblockAll.addActionListener(e -> unblockAllCorridors());

        ctrlBar.add(btnToggleSelected);
        ctrlBar.add(btnBlockReception);
        ctrlBar.add(btnBlockEmergency);
        ctrlBar.add(btnUnblockAll);

        panel.add(ctrlBar, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createGraphStructurePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        txtGraphAdjacency = new JTextArea();
        txtGraphAdjacency.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtGraphAdjacency.setEditable(false);
        txtGraphAdjacency.setBackground(new Color(248, 250, 252));
        txtGraphAdjacency.setForeground(new Color(30, 41, 59));
        txtGraphAdjacency.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(txtGraphAdjacency);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDsaInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(12, 16, 12, 16));

        JTextArea txtInfo = new JTextArea();
        txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtInfo.setEditable(false);
        txtInfo.setLineWrap(true);
        txtInfo.setWrapStyleWord(true);
        txtInfo.setBackground(CARD_BG);
        txtInfo.setText(
                "=========================================================================\n" +
                        "  MEDROUTE - DATA STRUCTURES & ALGORITHMS (PDSA) SPECIFICATION\n" +
                        "=========================================================================\n\n" +
                        "1. DATA STRUCTURE: WEIGHTED UNDIRECTED GRAPH (ADJACENCY LIST)\n" +
                        "   * Implementation: LinkedHashMap<Location, List<Edge>>\n" +
                        "   * Vertex (Location): Represents a room, ward, or corridor junction with unique ID & name.\n"
                        +
                        "   * Edge: Directed weighted connection between locations with distance in metres.\n" +
                        "   * Undirected Property: Bidirectional corridors are modeled by adding two directed Edge instances.\n"
                        +
                        "   * Space Complexity: O(V + E) where V is total locations and E is corridors.\n" +
                        "   * Memory Efficiency: Highly optimized for sparse hospital floor plans compared to an adjacency matrix O(V^2).\n\n"
                        +
                        "2. ALGORITHM: DIJKSTRA'S SHORTEST PATH ALGORITHM\n" +
                        "   * Selection Strategy: Min-Heap PriorityQueue<Node> sorted by smallest known cumulative distance.\n"
                        +
                        "   * Relaxation: For each neighbor, checks if dist(u) + weight(u, v) < dist(v). Updates dist(v) and cameFrom(v).\n"
                        +
                        "   * Path Reconstruction: Backtracks from destination node through cameFrom map and reverses the list.\n"
                        +
                        "   * Time Complexity: O((V + E) log V) with Min-Heap PriorityQueue.\n" +
                        "   * Space Complexity: O(V) auxiliary memory for distanceTo, cameFrom, and visited structures.\n"
                        +
                        "   * Optimality Guarantee: Always finds the globally minimal path for non-negative edge weights.\n");

        JScrollPane scrollPane = new JScrollPane(txtInfo);
        scrollPane.setBorder(null);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ── Data Binding & Population ────────────────────────────────────────────

    private void populateLocationDropdowns() {
        comboStartLocation.removeAllItems();
        comboDestination.removeAllItems();

        List<Location> locations = hospitalGraph.getAllLocationsList();
        for (Location loc : locations) {
            comboStartLocation.addItem(loc);
            comboDestination.addItem(loc);
        }

        // Set default demo selections: Main Entrance (0) -> ICU (4)
        if (locations.size() >= 5) {
            comboStartLocation.setSelectedIndex(0); // Main Entrance
            comboDestination.setSelectedIndex(4); // ICU
        }
    }

    private void populateCorridorsTable() {
        if (corridorsTableModel == null)
            return;
        corridorsTableModel.setRowCount(0);
        int count = 1;
        java.util.Set<String> processedPairs = new java.util.HashSet<>();

        for (Map.Entry<Location, List<Edge>> entry : hospitalGraph.getAdjacencyList().entrySet()) {
            Location from = entry.getKey();
            for (Edge edge : entry.getValue()) {
                Location to = edge.getDestination();
                String pairKey = from.getId().compareTo(to.getId()) < 0 ? from.getId() + "-" + to.getId()
                        : to.getId() + "-" + from.getId();

                if (processedPairs.contains(pairKey)) {
                    continue;
                }
                processedPairs.add(pairKey);

                corridorsTableModel.addRow(new Object[] {
                        count++,
                        from.getName() + " [" + from.getId() + "]",
                        to.getName() + " [" + to.getId() + "]",
                        edge.getWeight() + " m",
                        (edge.isWheelchairAccessible() ? "Yes" : "No"),
                        (edge.isBlocked() ? "BLOCKED (Hazard)" : "Open (Active)")
                });
            }
        }
    }

    private void populateGraphStructureView() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================================\n");
        sb.append("                 MEDROUTE HOSPITAL NETWORK TOPOLOGY (ADJACENCY LIST)\n");
        sb.append("====================================================================================\n\n");

        Map<Location, List<Edge>> adjList = hospitalGraph.getAdjacencyList();
        for (Map.Entry<Location, List<Edge>> entry : adjList.entrySet()) {
            Location loc = entry.getKey();
            List<Edge> edges = entry.getValue();

            sb.append(String.format("NODE [%s] %-25s  --> %d connected corridor(s)\n", loc.getId(), loc.getName(),
                    edges.size()));
            for (Edge edge : edges) {
                String accessLabel = edge.isWheelchairAccessible() ? "Accessible" : "NOT Accessible";
                String blockedLabel = edge.isBlocked() ? " | [BLOCKED]" : "";
                sb.append(String.format("     |--> [%s] %-25s | Distance: %3d metres | %s%s\n",
                        edge.getDestination().getId(), edge.getDestination().getName(), edge.getWeight(), accessLabel,
                        blockedLabel));
            }
            sb.append("\n");
        }

        int totalEdges = adjList.values().stream().mapToInt(List::size).sum();
        sb.append("------------------------------------------------------------------------------------\n");
        sb.append(String.format("Total Locations (Vertices): %d   |   Total Corridors (Undirected Edges): %d\n",
                adjList.size(), totalEdges / 2));
        sb.append("====================================================================================\n");

        txtGraphAdjacency.setText(sb.toString());
        txtGraphAdjacency.setCaretPosition(0);
    }

    // ── Business Actions ─────────────────────────────────────────────────────

    /**
     * Executes Dijkstra's algorithm using selected start and destination
     * and updates all UI displays.
     */
    private void calculateRoute() {
        Location start = (Location) comboStartLocation.getSelectedItem();
        boolean wheelchairMode = chkWheelchairMode.isSelected();
        boolean emergencyMode = chkEmergencyMode != null && chkEmergencyMode.isSelected();

        if (start == null) {
            JOptionPane.showMessageDialog(this, "Please select a start location.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PathResult result;

        // 1. Invoke Dijkstra Shortest Path Algorithm or Nearest Emergency Facility
        // Search
        if (emergencyMode) {
            result = Dijkstra.findNearestEmergencyFacility(hospitalGraph, start, wheelchairMode);
            if (result.isRouteFound()) {
                List<Location> path = result.getPath();
                Location nearestEmergency = path.get(path.size() - 1);
                // Update comboDestination to show the auto-selected nearest emergency unit
                comboDestination.removeAllItems();
                comboDestination.addItem(nearestEmergency);
                comboDestination.setSelectedItem(nearestEmergency);
            }
        } else {
            Location destination = (Location) comboDestination.getSelectedItem();
            if (destination == null) {
                JOptionPane.showMessageDialog(this, "Please select a destination.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            result = Dijkstra.findShortestPath(hospitalGraph, start, destination, wheelchairMode);
        }

        // 2. Clear previous table rows
        directionsTableModel.setRowCount(0);

        if (!result.isRouteFound()) {
            lblDistanceValue.setText("N/A");
            lblWalkingTimeValue.setText("N/A");
            lblStopsValue.setText("0 locations");
            String failBadge = emergencyMode ? " ✘ No Reachable Emergency Facility "
                    : " ✘ Route Blocked / Unreachable ";
            lblStatusBadge.setText(failBadge);
            lblStatusBadge.setForeground(DANGER_COLOR);
            lblStatusBadge.setBorder(new LineBorder(DANGER_COLOR, 1, true));
            String failMsg = emergencyMode
                    ? "NO EMERGENCY FACILITY REACHABLE: All corridors to emergency care units are blocked or inaccessible."
                    : "NO ROUTE AVAILABLE: All paths to destination are blocked or inaccessible.";
            lblRouteVisualPath.setText(failMsg);
            lblRouteVisualPath.setForeground(DANGER_COLOR);
            return;
        }

        // 3. Update Metric Display
        lblDistanceValue.setText(result.getTotalDistance() + " m");
        lblWalkingTimeValue.setText(result.getFormattedWalkingTime());
        List<Location> path = result.getPath();
        lblStopsValue.setText(path.size() + (path.size() == 1 ? " location" : " locations"));

        boolean routeAffectedByBlock = routeUsesBlockedCorridor(path);
        String modeLabel;
        Color badgeColor;
        if (emergencyMode) {
            Location targetEmergency = path.get(path.size() - 1);
            if (start.equals(targetEmergency)) {
                modeLabel = " [!] EMERGENCY MODE: Currently at Emergency Unit (" + targetEmergency.getName() + ") ";
            } else {
                modeLabel = " [!] EMERGENCY DISPATCH: Nearest Facility -> " + targetEmergency.getName() + " ("
                        + result.getTotalDistance() + "m) ";
            }
            badgeColor = DANGER_COLOR;
        } else if (routeAffectedByBlock) {
            modeLabel = " [!] Alternative Route Computed (Corridor Blocked) ";
            badgeColor = new Color(217, 119, 6); // Amber
        } else if (wheelchairMode) {
            modeLabel = " Wheelchair Accessible Path ";
            badgeColor = new Color(5, 150, 105);
        } else {
            modeLabel = " Shortest Path Computed ";
            badgeColor = SUCCESS_COLOR;
        }
        lblStatusBadge.setText(modeLabel);
        lblStatusBadge.setForeground(badgeColor);
        lblStatusBadge.setBorder(new LineBorder(badgeColor, 1, true));

        // 4. Update Visual Route Path Banner
        StringBuilder pathVisual = new StringBuilder();
        if (emergencyMode) {
            pathVisual.append("[EMERGENCY DISPATCH] ");
            Location targetEmergency = path.get(path.size() - 1);
            if (start.equals(targetEmergency)) {
                pathVisual.append("YOU ARE ALREADY AT AN EMERGENCY FACILITY: ").append(start.getName());
            } else {
                pathVisual.append("Nearest Unit: ").append(targetEmergency.getName()).append(" | Path: ");
                for (int i = 0; i < path.size(); i++) {
                    pathVisual.append(path.get(i).getName());
                    if (i < path.size() - 1) {
                        pathVisual.append("  ->  ");
                    }
                }
            }
        } else {
            for (int i = 0; i < path.size(); i++) {
                pathVisual.append(path.get(i).getName());
                if (i < path.size() - 1) {
                    pathVisual.append("  ->  ");
                }
            }
        }
        lblRouteVisualPath.setText(pathVisual.toString());
        lblRouteVisualPath
                .setForeground(
                        emergencyMode ? DANGER_COLOR : (routeAffectedByBlock ? new Color(217, 119, 6) : PRIMARY_COLOR));

        // 5. Populate Step-by-Step Directions Table
        int cumulativeDistance = 0;
        for (int i = 0; i < path.size(); i++) {
            Location current = path.get(i);
            int segmentDistance = 0;

            boolean segmentAccessible = true;

            if (i > 0) {
                Location previous = path.get(i - 1);
                // Find edge weight between previous and current
                for (Edge edge : hospitalGraph.getNeighbours(previous)) {
                    if (edge.getDestination().equals(current)) {
                        segmentDistance = edge.getWeight();
                        segmentAccessible = edge.isWheelchairAccessible();
                        break;
                    }
                }
                cumulativeDistance += segmentDistance;
            }

            String locationTag;
            if (i == 0) {
                locationTag = current.getName() + " (Start Point)";
            } else if (i == path.size() - 1) {
                locationTag = current.getName() + (emergencyMode ? " (EMERGENCY UNIT)" : " (Destination)");
            } else {
                locationTag = current.getName();
            }

            directionsTableModel.addRow(new Object[] {
                    (i + 1),
                    current.getId(),
                    locationTag,
                    (i == 0 ? "-" : segmentDistance + " m"),
                    cumulativeDistance + " m",
                    (i == 0 ? "-" : (segmentAccessible ? "Yes" : "No"))
            });
        }
    }

    private void toggleSelectedCorridor() {
        int row = tblCorridors.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a corridor from the Admin table to toggle.",
                    "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String fromText = (String) corridorsTableModel.getValueAt(row, 1);
        String toText = (String) corridorsTableModel.getValueAt(row, 2);

        Location from = findLocationByTableText(fromText);
        Location to = findLocationByTableText(toText);

        if (from != null && to != null) {
            boolean currentlyBlocked = hospitalGraph.isCorridorBlocked(from, to);
            hospitalGraph.setCorridorBlocked(from, to, !currentlyBlocked);
            refreshAllViews();
        }
    }

    private void blockSpecificCorridor(String idA, String idB, boolean block) {
        Location a = findLocationById(idA);
        Location b = findLocationById(idB);
        if (a != null && b != null) {
            hospitalGraph.setCorridorBlocked(a, b, block);
            refreshAllViews();
        }
    }

    private void unblockAllCorridors() {
        for (Location loc : hospitalGraph.getAllLocations()) {
            for (Edge edge : hospitalGraph.getNeighbours(loc)) {
                edge.setBlocked(false);
            }
        }
        refreshAllViews();
    }

    private void refreshAllViews() {
        populateCorridorsTable();
        populateGraphStructureView();
        calculateRoute();
    }

    private Location findLocationById(String id) {
        for (Location loc : hospitalGraph.getAllLocations()) {
            if (loc.getId().equals(id))
                return loc;
        }
        return null;
    }

    private Location findLocationByTableText(String text) {
        for (Location loc : hospitalGraph.getAllLocations()) {
            if (text.contains("[" + loc.getId() + "]"))
                return loc;
        }
        return null;
    }

    /**
     * Fix #3: Returns true only when at least one blocked corridor lies directly
     * on the given computed path (consecutive location pair in the path list).
     * An unrelated blocked corridor elsewhere in the hospital is ignored.
     */
    private boolean routeUsesBlockedCorridor(List<Location> path) {
        for (int i = 0; i < path.size() - 1; i++) {
            Location from = path.get(i);
            Location to = path.get(i + 1);
            if (hospitalGraph.isCorridorBlocked(from, to)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @deprecated Replaced by {@link #routeUsesBlockedCorridor(List)} – kept only
     *             as a fallback reference; no longer called from calculateRoute().
     */
    @Deprecated
    private boolean hasAnyBlockedCorridors() {
        for (Location loc : hospitalGraph.getAllLocations()) {
            for (Edge edge : hospitalGraph.getNeighbours(loc)) {
                if (edge.isBlocked())
                    return true;
            }
        }
        return false;
    }

    private void onEmergencyModeToggled() {
        boolean emergencyActive = chkEmergencyMode.isSelected();
        comboDestination.setEnabled(!emergencyActive);
        btnSwap.setEnabled(!emergencyActive);

        if (!emergencyActive) {
            // Restore normal destination dropdown list
            Location selected = (Location) comboDestination.getSelectedItem();
            comboDestination.removeAllItems();
            List<Location> allLocations = hospitalGraph.getAllLocationsList();
            for (Location loc : allLocations) {
                comboDestination.addItem(loc);
            }
            if (selected != null && allLocations.contains(selected)) {
                comboDestination.setSelectedItem(selected);
            } else if (comboDestination.getItemCount() > 1) {
                comboDestination.setSelectedIndex(Math.min(4, comboDestination.getItemCount() - 1));
            }
        }
        calculateRoute();
    }

    private void swapSelections() {
        int startIndex = comboStartLocation.getSelectedIndex();
        int destIndex = comboDestination.getSelectedIndex();

        comboStartLocation.setSelectedIndex(destIndex);
        comboDestination.setSelectedIndex(startIndex);

        calculateRoute();
    }

    private void resetSelections() {
        if (chkEmergencyMode != null && chkEmergencyMode.isSelected()) {
            chkEmergencyMode.setSelected(false);
        }
        if (chkWheelchairMode != null && chkWheelchairMode.isSelected()) {
            chkWheelchairMode.setSelected(false);
        }
        onEmergencyModeToggled();
        if (comboStartLocation.getItemCount() > 0) {
            comboStartLocation.setSelectedIndex(0);
        }
        if (comboDestination.getItemCount() > 1) {
            comboDestination.setSelectedIndex(Math.min(4, comboDestination.getItemCount() - 1));
        }
        calculateRoute();
    }
}
