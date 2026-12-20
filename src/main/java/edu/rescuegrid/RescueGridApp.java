package edu.rescuegrid;

import edu.rescuegrid.exception.RescueGridException;
import edu.rescuegrid.model.*;
import edu.rescuegrid.service.DispatchCenter;
import edu.rescuegrid.service.SimulationService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Main JavaFX Application for RescueGrid — Emergency Response and Disaster Management Simulator.
 *
 * <p>Demonstrates JavaFX UI construction, event handling, multithreading with Platform.runLater,
 * and integration of all OOP concepts from the model and service layers.</p>
 */
public class RescueGridApp extends Application {

    // ── Style Constants ───────────────────────────────────────────────────────
    private static final String BG     = "#0b1220";
    private static final String PANEL  = "#121d2e";
    private static final String CARD   = "#1a2744";
    private static final String ACCENT = "#38bdf8";
    private static final String GREEN  = "#4ade80";
    private static final String RED    = "#f87171";
    private static final String ORANGE = "#fb923c";
    private static final String MUTED  = "#9aa9bd";
    private static final String BORDER = "#1e3a5f";

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // ── Core services ─────────────────────────────────────────────────────────
    private final DispatchCenter   center     = new DispatchCenter();
    private SimulationService      simulation;

    // ── UI state ──────────────────────────────────────────────────────────────
    private final ObservableList<Incident>      incidentList = FXCollections.observableArrayList();
    private final ObservableList<EmergencyUnit> unitList     = FXCollections.observableArrayList();

    // Stat labels
    private Label lblTotalVal;
    private Label lblActiveVal;
    private Label lblUnitsVal;
    private Label lblResolvedVal;

    // Tables
    private TableView<Incident>      incidentTable;
    private TableView<EmergencyUnit> unitTable;

    // Chart
    private BarChart<String, Number> typeChart;
    private XYChart.Series<String, Number> chartSeries;

    // Log area
    private TextArea logArea;

    // Header widgets
    private Label  statusLabel;
    private Button simToggleBtn;
    private Label  liveIndicator;

    // ── Application entry point ───────────────────────────────────────────────
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("RescueGrid — Emergency Response Simulator");

        // Build root layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setTop(buildHeader());
        root.setCenter(buildCenter());
        root.setBottom(buildLogPanel());

        // SimulationService already schedules the callback on the JavaFX thread.
        simulation = new SimulationService(center, this::refresh);

        // Seed data
        seedData();
        refresh();

        Scene scene = new Scene(root, 1280, 820);
        scene.setFill(Color.web(BG));
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();

        // Shutdown simulation on window close
        primaryStage.setOnCloseRequest(e -> simulation.shutdown());

        addLog("SYSTEM", "RescueGrid initialized successfully.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UI BUILDERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Builds the dark header bar with title, live indicator and sim toggle. */
    private HBox buildHeader() {
        // Title
        Label title = new Label("⬡  RESCUEGRID");
        title.setFont(Font.font("Monospace", FontWeight.BOLD, 22));
        title.setTextFill(Color.web(ACCENT));

        Label subtitle = new Label("Emergency Response & Disaster Management");
        subtitle.setTextFill(Color.web(MUTED));
        subtitle.setFont(Font.font(11));

        VBox titleBox = new VBox(2, title, subtitle);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        // Live indicator (pulsing dot)
        liveIndicator = new Label("● OFFLINE");
        liveIndicator.setTextFill(Color.web(MUTED));
        liveIndicator.setFont(Font.font("Monospace", 12));

        statusLabel = new Label("Simulation stopped");
        statusLabel.setTextFill(Color.web(MUTED));
        statusLabel.setFont(Font.font(11));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        simToggleBtn = new Button("▶  START SIMULATION");
        styleButton(simToggleBtn, ACCENT);
        simToggleBtn.setOnAction(e -> toggleSimulation());

        HBox header = new HBox(16, titleBox, spacer, liveIndicator, statusLabel, simToggleBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setStyle("-fx-background-color:" + PANEL + ";"
                + "-fx-border-color:" + BORDER + ";"
                + "-fx-border-width:0 0 1 0;");
        return header;
    }

    /** Builds the main center area: TabPane with Dashboard, Incidents, Units tabs. */
    private TabPane buildCenter() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color:" + BG + ";"
                + "-fx-tab-min-width:120;");

        Tab dashTab      = new Tab("📊  Dashboard",  buildDashboard());
        Tab incidentTab  = new Tab("🚨  Incidents",  buildIncidentsTab());
        Tab unitTab      = new Tab("🚑  Units",       buildUnitsTab());

        styleTab(dashTab);
        styleTab(incidentTab);
        styleTab(unitTab);

        tabs.getTabs().addAll(dashTab, incidentTab, unitTab);
        return tabs;
    }

    // ── Dashboard tab ─────────────────────────────────────────────────────────
    private VBox buildDashboard() {
        // Stat cards row
        lblTotalVal    = bigLabel("0", ACCENT);
        lblActiveVal   = bigLabel("0", ORANGE);
        lblUnitsVal    = bigLabel("0", GREEN);
        lblResolvedVal = bigLabel("0", MUTED);

        HBox cards = new HBox(16,
            buildStatCard("Total Incidents",    lblTotalVal,    ACCENT,  "All incidents ever reported"),
            buildStatCard("Active Incidents",   lblActiveVal,   ORANGE,  "Currently open incidents"),
            buildStatCard("Units Available",    lblUnitsVal,    GREEN,   "Ready-to-deploy units"),
            buildStatCard("Resolved",           lblResolvedVal, MUTED,   "Successfully closed")
        );
        cards.setPadding(new Insets(16));
        HBox.setHgrow(cards, Priority.ALWAYS);
        for (javafx.scene.Node n : cards.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        // Bar chart
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Incident Type");
        xAxis.setTickLabelFill(Color.web(MUTED));
        xAxis.setStyle("-fx-tick-label-fill:" + MUTED + ";");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setTickLabelFill(Color.web(MUTED));
        yAxis.setStyle("-fx-tick-label-fill:" + MUTED + ";");

        typeChart = new BarChart<>(xAxis, yAxis);
        typeChart.setTitle("Incidents by Type");
        typeChart.setLegendVisible(false);
        typeChart.setAnimated(false);
        typeChart.setStyle("-fx-background-color:" + CARD + ";"
                + "-fx-background-radius:12;"
                + "-fx-plot-background-color:" + CARD + ";"
                + "-fx-text-fill:white;");

        chartSeries = new XYChart.Series<>();
        typeChart.getData().add(chartSeries);
        VBox.setVgrow(typeChart, Priority.ALWAYS);

        VBox dash = new VBox(12, cards, typeChart);
        dash.setPadding(new Insets(8, 16, 16, 16));
        dash.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(typeChart, Priority.ALWAYS);
        return dash;
    }

    private VBox buildStatCard(String title, Label valueLabel, String color, String subtitle) {
        Label titleLbl = new Label(title);
        titleLbl.setTextFill(Color.web(color));
        titleLbl.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 12));

        Label subLbl = new Label(subtitle);
        subLbl.setTextFill(Color.web(MUTED));
        subLbl.setFont(Font.font(10));

        VBox card = new VBox(6, titleLbl, valueLabel, subLbl);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color:" + CARD + ";"
                + "-fx-background-radius:12;"
                + "-fx-border-color:" + BORDER + ";"
                + "-fx-border-radius:12;"
                + "-fx-border-width:1;");
        VBox.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    // ── Incidents tab ─────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildIncidentsTab() {
        incidentTable = new TableView<>(incidentList);
        incidentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        incidentTable.setStyle(tableStyle());
        incidentTable.setPlaceholder(styledLabel("No incidents on record.", MUTED));

        TableColumn<Incident, String> colId   = strCol("ID",          200, i -> i.getId());
        TableColumn<Incident, String> colType = strCol("Type",        100, i -> i.getType());
        TableColumn<Incident, String> colDesc = strCol("Description", 280, i -> i.getDescription());
        TableColumn<Incident, String> colZone = strCol("Zone",        90,  i -> i.getZone());
        TableColumn<Incident, String> colSev  = strCol("Sev",         50,  i -> String.valueOf(i.getSeverityLevel()));
        TableColumn<Incident, String> colStat = strCol("Status",      110, i -> i.getStatus().name());
        TableColumn<Incident, String> colUnit = strCol("Unit",        110, i -> i.getAssignedUnitId());
        TableColumn<Incident, String> colProg = strCol("Progress",    80,  i -> i.getProgress() + "%");

        incidentTable.getColumns().addAll(colId, colType, colDesc, colZone, colSev, colStat, colUnit, colProg);

        // Row color based on status
        incidentTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Incident item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    String color = switch (item.getStatus()) {
                        case REPORTED   -> PANEL;
                        case DISPATCHED -> "#1a2a44";
                        case RESPONDING -> "#1a3020";
                        case RESOLVED   -> "#202820";
                    };
                    setStyle("-fx-background-color:" + color + ";");
                }
            }
        });

        // Action buttons
        Button btnReport   = actionBtn("🆕 Report New",     ACCENT);
        Button btnDispatch = actionBtn("🚀 Auto-Dispatch",  GREEN);
        Button btnResolve  = actionBtn("✅ Resolve",         ORANGE);
        Button btnRemove   = actionBtn("🗑  Remove",         RED);

        btnReport.setOnAction(e   -> showReportDialog());
        btnDispatch.setOnAction(e -> showAutoDispatchDialog());
        btnResolve.setOnAction(e  -> showResolveDialog());
        btnRemove.setOnAction(e   -> showRemoveDialog());

        HBox toolbar = new HBox(10, btnReport, btnDispatch, btnResolve, btnRemove);
        toolbar.setPadding(new Insets(10, 16, 6, 16));
        toolbar.setStyle("-fx-background-color:" + PANEL + ";");

        VBox.setVgrow(incidentTable, Priority.ALWAYS);
        VBox tab = new VBox(toolbar, incidentTable);
        tab.setStyle("-fx-background-color:" + BG + ";");
        return tab;
    }

    // ── Units tab ─────────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildUnitsTab() {
        unitTable = new TableView<>(unitList);
        unitTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        unitTable.setStyle(tableStyle());
        unitTable.setPlaceholder(styledLabel("No units registered.", MUTED));

        TableColumn<EmergencyUnit, String> colId   = strCol("ID",       160, u -> u.getId());
        TableColumn<EmergencyUnit, String> colType = strCol("Type",     120, u -> u.getType());
        TableColumn<EmergencyUnit, String> colBase = strCol("Base",     150, u -> u.getBaseName());
        TableColumn<EmergencyUnit, String> colLoc  = strCol("Location", 150, u -> u.getCurrentLocation());
        TableColumn<EmergencyUnit, String> colStat = strCol("Status",   110, u -> u.getStatus().name());
        TableColumn<EmergencyUnit, String> colMiss = strCol("Missions", 80,  u -> String.valueOf(u.getTotalMissionsCompleted()));

        unitTable.getColumns().addAll(colId, colType, colBase, colLoc, colStat, colMiss);

        unitTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(EmergencyUnit item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    String color = switch (item.getStatus()) {
                        case AVAILABLE  -> "#1a3020";
                        case DISPATCHED -> "#1a2a44";
                        case BUSY       -> "#2a2020";
                        case OFFLINE    -> "#1e1e1e";
                    };
                    setStyle("-fx-background-color:" + color + ";");
                }
            }
        });

        Button btnAddUnit = actionBtn("➕ Add Unit", ACCENT);
        btnAddUnit.setOnAction(e -> showAddUnitDialog());

        HBox toolbar = new HBox(10, btnAddUnit);
        toolbar.setPadding(new Insets(10, 16, 6, 16));
        toolbar.setStyle("-fx-background-color:" + PANEL + ";");

        VBox.setVgrow(unitTable, Priority.ALWAYS);
        VBox tab = new VBox(toolbar, unitTable);
        tab.setStyle("-fx-background-color:" + BG + ";");
        return tab;
    }

    // ── Log panel ─────────────────────────────────────────────────────────────
    private VBox buildLogPanel() {
        Label logTitle = new Label("▸ Activity Log");
        logTitle.setTextFill(Color.web(ACCENT));
        logTitle.setFont(Font.font("Monospace", FontWeight.BOLD, 11));

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(5);
        logArea.setMaxHeight(130);
        logArea.setStyle("-fx-background-color:#070e1a;"
                + "-fx-text-fill:#a0c4d8;"
                + "-fx-font-family:Monospace;"
                + "-fx-font-size:11;"
                + "-fx-border-color:" + BORDER + ";"
                + "-fx-border-width:1 0 0 0;");

        VBox panel = new VBox(4, logTitle, logArea);
        panel.setPadding(new Insets(8, 16, 10, 16));
        panel.setStyle("-fx-background-color:" + PANEL + ";"
                + "-fx-border-color:" + BORDER + ";"
                + "-fx-border-width:1 0 0 0;");
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  DATA / REFRESH
    // ══════════════════════════════════════════════════════════════════════════

    /** Seeds initial units and incidents into the DispatchCenter. */
    private void seedData() {
        // Add 6 units: 2 Ambulance, 2 FireTruck, 2 RescueDrone
        center.addUnit(new Ambulance  ("AMB-01", "City Hospital Base", "Alpha"));
        center.addUnit(new Ambulance  ("AMB-02", "Eastside Medical",   "Delta"));
        center.addUnit(new FireTruck  ("FT-01",  "Central Fire Station","Beta"));
        center.addUnit(new FireTruck  ("FT-02",  "North Fire Station",  "Gamma"));
        center.addUnit(new RescueDrone("DR-01",  "Drone Hub Alpha",    "Alpha"));
        center.addUnit(new RescueDrone("DR-02",  "Drone Hub Beta",     "Echo"));

        // Add 4 initial incidents
        try {
            Incident med  = new MedicalIncident ("INC-0001", "Cardiac arrest at residence", "Alpha", 4);
            Incident fire = new FireIncident    ("INC-0002", "Apartment building fire",      "Beta",  3);
            Incident acc  = new AccidentIncident("INC-0003", "Highway pile-up, 3 vehicles",  "Gamma", 3);
            Incident fld  = new FloodIncident   ("INC-0004", "River embankment overflow",    "Zeta",  2);

            center.addIncident(med);
            center.addIncident(fire);
            center.addIncident(acc);
            center.addIncident(fld);

            // Pre-dispatch 2 of them
            center.dispatch("INC-0001", "AMB-01");
            center.dispatch("INC-0002", "FT-01");

            addLog("SEED", "6 units and 4 incidents loaded. 2 units dispatched.");
        } catch (RescueGridException e) {
            addLog("ERROR", "Seed error: " + e.getMessage());
        }
    }

    /** Refreshes all UI components from current DispatchCenter state (must be called on FX thread). */
    private void refresh() {
        // Update observable lists
        List<Incident>      allIncidents = center.getAllIncidents();
        List<EmergencyUnit> allUnits     = center.getAllUnits();

        incidentList.setAll(allIncidents);
        unitList.setAll(allUnits);

        // Refresh table views
        incidentTable.refresh();
        unitTable.refresh();

        // Update stat cards
        lblTotalVal.setText(String.valueOf(center.getTotalIncidentCount()));
        lblActiveVal.setText(String.valueOf(center.getActiveIncidentCount()));
        lblUnitsVal.setText(String.valueOf(center.getAvailableUnitCount()));
        lblResolvedVal.setText(String.valueOf(center.getResolvedCount()));

        // Refresh bar chart
        refreshChart();
    }

    private void refreshChart() {
        chartSeries.getData().clear();
        String[] types = {"Fire", "Medical", "Accident", "Flood"};
        for (String t : types) {
            XYChart.Data<String, Number> d = new XYChart.Data<>(t, center.countByType(t));
            chartSeries.getData().add(d);
        }
        // Style bars after adding
        for (XYChart.Data<String, Number> d : chartSeries.getData()) {
            if (d.getNode() != null) {
                String color = switch (d.getXValue()) {
                    case "Fire"     -> RED;
                    case "Medical"  -> GREEN;
                    case "Accident" -> ORANGE;
                    case "Flood"    -> ACCENT;
                    default         -> MUTED;
                };
                d.getNode().setStyle("-fx-bar-fill:" + color + ";");
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  DIALOGS / EVENT HANDLERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Opens the "Report New Incident" dialog. */
    private void showReportDialog() {
        Dialog<ButtonType> dialog = styledDialog("Report New Incident", "🚨");

        ComboBox<String> typeBox = new ComboBox<>(
                FXCollections.observableArrayList("Fire", "Medical", "Accident", "Flood"));
        typeBox.setValue("Medical");
        styleControl(typeBox);

        TextField descField = new TextField();
        descField.setPromptText("Brief description…");
        styleControl(descField);

        ComboBox<String> zoneBox = new ComboBox<>(
                FXCollections.observableArrayList("Alpha", "Beta", "Gamma", "Delta", "Echo", "Zeta", "Eta"));
        zoneBox.setValue("Alpha");
        styleControl(zoneBox);

        Spinner<Integer> severitySpinner = new Spinner<>(1, 5, 3);
        severitySpinner.setEditable(true);
        styleControl(severitySpinner);

        GridPane grid = formGrid(
            new String[]{"Type:", "Description:", "Zone:", "Severity (1-5):"},
            new javafx.scene.Node[]{typeBox, descField, zoneBox, severitySpinner}
        );

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        styleDialogPane(dialog.getDialogPane());

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                String type    = typeBox.getValue();
                String desc    = descField.getText().isBlank() ? "No description" : descField.getText();
                String zone    = zoneBox.getValue();
                int    sev     = severitySpinner.getValue();

                Incident inc = center.createIncident(type, desc, zone, sev);
                center.addIncident(inc);
                addLog("INCIDENT", "Reported: " + inc.getId() + " — " + type + " in zone " + zone);
                refresh();
            } catch (RescueGridException e) {
                showError("Cannot Report Incident", e.getMessage());
            }
        }
    }

    /** Shows a ChoiceDialog to pick a REPORTED incident and auto-dispatch. */
    private void showAutoDispatchDialog() {
        List<Incident> reportedList = center.getAllIncidents().stream()
                .filter(i -> i.getStatus() == IncidentStatus.REPORTED)
                .toList();

        if (reportedList.isEmpty()) {
            showInfo("No Incidents", "There are no REPORTED incidents available for dispatch.");
            return;
        }

        ChoiceDialog<Incident> dialog = new ChoiceDialog<>(reportedList.get(0), reportedList);
        dialog.setTitle("Auto-Dispatch Unit");
        dialog.setHeaderText("Select a REPORTED incident to auto-dispatch:");
        dialog.setContentText("Incident:");
        styleDialogPane(dialog.getDialogPane());

        Optional<Incident> result = dialog.showAndWait();
        result.ifPresent(inc -> {
            try {
                EmergencyUnit unit = center.autoDispatch(inc.getId());
                addLog("DISPATCH", "Auto-dispatched " + unit.getId() + " → " + inc.getId()
                        + " (" + inc.getType() + " in zone " + inc.getZone() + ")");
                refresh();
            } catch (RescueGridException e) {
                showError("Dispatch Failed", e.getMessage());
            }
        });
    }

    /** Shows a ChoiceDialog to pick an active incident and resolve it. */
    private void showResolveDialog() {
        List<Incident> active = center.getAllIncidents().stream()
                .filter(i -> i.getStatus() == IncidentStatus.DISPATCHED
                          || i.getStatus() == IncidentStatus.RESPONDING)
                .toList();

        if (active.isEmpty()) {
            showInfo("No Active Incidents", "There are no dispatched incidents to resolve.");
            return;
        }

        ChoiceDialog<Incident> dialog = new ChoiceDialog<>(active.get(0), active);
        dialog.setTitle("Resolve Incident");
        dialog.setHeaderText("Select an incident to mark as RESOLVED:");
        dialog.setContentText("Incident:");
        styleDialogPane(dialog.getDialogPane());

        Optional<Incident> result = dialog.showAndWait();
        result.ifPresent(inc -> {
            try {
                center.resolveIncident(inc.getId());
                addLog("RESOLVED", "Incident " + inc.getId() + " resolved. Unit returned to base.");
                refresh();
            } catch (RescueGridException e) {
                showError("Resolve Failed", e.getMessage());
            }
        });
    }

    /** Shows a ChoiceDialog to remove an incident from the list. */
    private void showRemoveDialog() {
        List<Incident> all = center.getAllIncidents();
        if (all.isEmpty()) {
            showInfo("No Incidents", "There are no incidents to remove.");
            return;
        }

        ChoiceDialog<Incident> dialog = new ChoiceDialog<>(all.get(0), all);
        dialog.setTitle("Remove Incident");
        dialog.setHeaderText("Select an incident to remove:");
        dialog.setContentText("Incident:");
        styleDialogPane(dialog.getDialogPane());

        Optional<Incident> result = dialog.showAndWait();
        result.ifPresent(inc -> {
            try {
                center.removeIncident(inc.getId());
                addLog("REMOVED", "Incident " + inc.getId() + " removed from records.");
                refresh();
            } catch (RescueGridException e) {
                showError("Remove Failed", e.getMessage());
            }
        });
    }

    /** Shows a dialog to register a new emergency unit. */
    private void showAddUnitDialog() {
        Dialog<ButtonType> dialog = styledDialog("Add Emergency Unit", "🚑");

        ComboBox<String> typeBox = new ComboBox<>(
                FXCollections.observableArrayList("Ambulance", "FireTruck", "RescueDrone"));
        typeBox.setValue("Ambulance");
        styleControl(typeBox);

        TextField idField   = new TextField();
        idField.setPromptText("e.g. AMB-03");
        styleControl(idField);

        TextField baseField = new TextField();
        baseField.setPromptText("e.g. South Hospital");
        styleControl(baseField);

        ComboBox<String> locBox = new ComboBox<>(
                FXCollections.observableArrayList("Alpha", "Beta", "Gamma", "Delta", "Echo", "Zeta", "Eta"));
        locBox.setValue("Alpha");
        styleControl(locBox);

        GridPane grid = formGrid(
            new String[]{"Type:", "Unit ID:", "Base Name:", "Location:"},
            new javafx.scene.Node[]{typeBox, idField, baseField, locBox}
        );

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        styleDialogPane(dialog.getDialogPane());

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                String type = typeBox.getValue();
                String id   = idField.getText().isBlank()   ? "UNIT-?" : idField.getText().trim();
                String base = baseField.getText().isBlank() ? "Unknown Base" : baseField.getText().trim();
                String loc  = locBox.getValue();

                EmergencyUnit unit = switch (type) {
                    case "Ambulance"   -> new Ambulance(id, base, loc);
                    case "FireTruck"   -> new FireTruck(id, base, loc);
                    case "RescueDrone" -> new RescueDrone(id, base, loc);
                    default            -> throw new IllegalArgumentException("Unknown type: " + type);
                };

                center.addUnit(unit);
                addLog("UNIT", "Added: " + id + " (" + type + ") at " + base);
                refresh();
            } catch (Exception e) {
                showError("Add Unit Failed", e.getMessage());
            }
        }
    }

    /** Toggles the simulation on/off. */
    private void toggleSimulation() {
        if (simulation.isRunning()) {
            simulation.stop();
            simToggleBtn.setText("▶  START SIMULATION");
            styleButton(simToggleBtn, ACCENT);
            liveIndicator.setText("● OFFLINE");
            liveIndicator.setTextFill(Color.web(MUTED));
            statusLabel.setText("Simulation stopped");
            addLog("SIM", "Simulation paused.");
        } else {
            simulation.start();
            simToggleBtn.setText("⏹  STOP SIMULATION");
            styleButton(simToggleBtn, RED);
            liveIndicator.setText("● LIVE");
            liveIndicator.setTextFill(Color.web(GREEN));
            statusLabel.setText("Simulation running");
            addLog("SIM", "Simulation started — incidents will auto-progress.");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  LOGGING
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Prepends a timestamped log entry to the activity log TextArea.
     * Thread-safe — can be called from any thread.
     */
    public void addLog(String category, String message) {
        String time  = LocalTime.now().format(TIME_FMT);
        String entry = String.format("[%s] %-10s %s%n", time, category, message);
        Platform.runLater(() -> logArea.insertText(0, entry));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER METHODS — Style / UI utilities
    // ══════════════════════════════════════════════════════════════════════════

    private Label bigLabel(String text, String color) {
        Label l = new Label(text);
        l.setFont(Font.font("Monospace", FontWeight.BOLD, 36));
        l.setTextFill(Color.web(color));
        return l;
    }

    private Label styledLabel(String text, String color) {
        Label l = new Label(text);
        l.setTextFill(Color.web(color));
        return l;
    }

    private void styleButton(Button btn, String color) {
        btn.setStyle("-fx-background-color:" + color + ";"
                + "-fx-text-fill:#0b1220;"
                + "-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:7 16 7 16;"
                + "-fx-cursor:hand;");
    }

    private Button actionBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + color + ";"
                + "-fx-text-fill:#0b1220;"
                + "-fx-font-weight:bold;"
                + "-fx-background-radius:7;"
                + "-fx-padding:6 14 6 14;"
                + "-fx-cursor:hand;");
        return b;
    }

    private void styleTab(Tab tab) {
        // JavaFX tabs styling is CSS-driven; using inline on the content pane
    }

    private String tableStyle() {
        return "-fx-background-color:" + PANEL + ";"
                + "-fx-text-fill:white;"
                + "-fx-table-cell-border-color:transparent;"
                + "-fx-selection-bar:" + BORDER + ";"
                + "-fx-selection-bar-non-focused:" + BORDER + ";";
    }

    private <T> TableColumn<T, String> strCol(String title, int minWidth,
            java.util.function.Function<T, String> extractor) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setMinWidth(minWidth);
        col.setCellValueFactory(cd -> new SimpleStringProperty(extractor.apply(cd.getValue())));
        col.setStyle("-fx-text-fill:white; -fx-alignment:CENTER-LEFT;");
        return col;
    }

    private void styleControl(javafx.scene.control.Control ctrl) {
        ctrl.setStyle("-fx-background-color:#0d1a2e;"
                + "-fx-text-fill:white;"
                + "-fx-prompt-text-fill:" + MUTED + ";"
                + "-fx-border-color:" + BORDER + ";"
                + "-fx-border-radius:6;"
                + "-fx-background-radius:6;");
        ctrl.setMaxWidth(Double.MAX_VALUE);
    }

    private Dialog<ButtonType> styledDialog(String title, String icon) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(icon + "  " + title);
        d.setHeaderText(title);
        d.getDialogPane().setStyle("-fx-background-color:" + PANEL + "; -fx-text-fill:white;");
        return d;
    }

    private void styleDialogPane(DialogPane pane) {
        pane.setStyle("-fx-background-color:" + PANEL + "; -fx-text-fill:white;");
        if (pane.getScene() != null && pane.getScene().getWindow() != null) {
            // style the stage if accessible
        }
    }

    private GridPane formGrid(String[] labels, javafx.scene.Node[] controls) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setStyle("-fx-background-color:" + PANEL + ";");

        for (int i = 0; i < labels.length; i++) {
            Label lbl = new Label(labels[i]);
            lbl.setTextFill(Color.web(MUTED));
            lbl.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 12));
            GridPane.setConstraints(lbl,       0, i);
            GridPane.setConstraints(controls[i], 1, i);
            GridPane.setHgrow(controls[i], Priority.ALWAYS);
            grid.getChildren().addAll(lbl, controls[i]);
        }
        ColumnConstraints c0 = new ColumnConstraints(130);
        ColumnConstraints c1 = new ColumnConstraints(240);
        c1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c0, c1);
        return grid;
    }

    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.getDialogPane().setStyle("-fx-background-color:" + PANEL + "; -fx-text-fill:white;");
        a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.getDialogPane().setStyle("-fx-background-color:" + PANEL + "; -fx-text-fill:white;");
        a.showAndWait();
    }
}
