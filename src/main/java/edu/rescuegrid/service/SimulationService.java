package edu.rescuegrid.service;

import edu.rescuegrid.exception.InvalidIncidentException;
import edu.rescuegrid.model.*;
import javafx.application.Platform;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simulation service that drives the real-time tick loop and auto-generates incidents.
 * Demonstrates multithreading with ScheduledExecutorService and Platform.runLater.
 */
public class SimulationService {

    private final DispatchCenter center;
    private final Runnable       onUpdate;   // called on FX thread after each tick

    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(2, r -> {
        Thread t = new Thread(r, "RescueGrid-Sim");
        t.setDaemon(true);
        return t;
    });
    private ScheduledFuture<?>       tickFuture;
    private ScheduledFuture<?>       genFuture;

    private final AtomicBoolean running = new AtomicBoolean(false);

    private final Random random = new Random();

    // Incident pool for random generation
    private static final String[][] INCIDENT_TEMPLATES = {
        {"Fire",     "Building fire reported",           "Alpha"},
        {"Fire",     "Vehicle fire on highway",          "Beta"},
        {"Medical",  "Cardiac emergency",                "Gamma"},
        {"Medical",  "Multi-vehicle injury",             "Delta"},
        {"Accident", "Road collision at intersection",   "Alpha"},
        {"Accident", "Pedestrian struck",                "Echo"},
        {"Flood",    "Basement flooding",                "Zeta"},
        {"Flood",    "River overflow threatening homes", "Beta"},
    };

    private static final String[] ZONES =
        {"Alpha", "Beta", "Gamma", "Delta", "Echo", "Zeta", "Eta"};

    // ── Constructor ──────────────────────────────────────────────────────────
    public SimulationService(DispatchCenter center, Runnable onUpdate) {
        this.center   = center;
        this.onUpdate = onUpdate;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────
    /**
     * Starts the simulation:
     * - Tick task fires every 1 second → advances incident progress
     * - Generator task fires every 8 seconds → 40% chance of a new incident
     */
    public void start() {
        if (running.compareAndSet(false, true)) {
            // ── Tick task ────────────────────────────────────────────────────
            tickFuture = executor.scheduleAtFixedRate(() -> {
                try {
                    center.tick();
                    // Notify JavaFX thread to refresh the UI
                    Platform.runLater(onUpdate);
                } catch (Exception e) {
                    System.err.println("[SimulationService] Tick error: " + e.getMessage());
                }
            }, 0, 1, TimeUnit.SECONDS);

            // ── Incident generator task ───────────────────────────────────────
            genFuture = executor.scheduleAtFixedRate(() -> {
                try {
                    if (random.nextDouble() < 0.40) {   // 40% chance each cycle
                        generateRandomIncident();
                        Platform.runLater(onUpdate);
                    }
                } catch (Exception e) {
                    System.err.println("[SimulationService] Generator error: " + e.getMessage());
                }
            }, 8, 8, TimeUnit.SECONDS);
        }
    }

    /** Stops the simulation gracefully (does not destroy the executor). */
    public void stop() {
        if (running.compareAndSet(true, false)) {
            if (tickFuture != null) tickFuture.cancel(false);
            if (genFuture  != null) genFuture.cancel(false);
        }
    }

    /** Fully shuts down the executor — call on application exit. */
    public void shutdown() {
        stop();
        executor.shutdownNow();
    }

    public boolean isRunning() {
        return running.get();
    }

    // ── Random incident generation ─────────────────────────────────────────────
    private void generateRandomIncident() {
        try {
            String[] template = INCIDENT_TEMPLATES[random.nextInt(INCIDENT_TEMPLATES.length)];
            String type        = template[0];
            String description = template[1];
            String zone        = ZONES[random.nextInt(ZONES.length)];
            int    severity    = 1 + random.nextInt(5); // 1-5

            Incident incident = center.createIncident(type, description, zone, severity);
            center.addIncident(incident);

            System.out.printf("[SIM] Auto-generated: %s — %s in zone %s (sev %d)%n",
                    type, description, zone, severity);
        } catch (InvalidIncidentException e) {
            System.err.println("[SimulationService] Failed to generate incident: " + e.getMessage());
        }
    }
}
