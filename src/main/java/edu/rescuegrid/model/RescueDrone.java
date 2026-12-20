package edu.rescuegrid.model;

/**
 * Rescue Drone emergency unit.
 * Handles Flood, Accident, and Fire incidents. Fastest response unit.
 */
public class RescueDrone extends EmergencyUnit {

    private double batteryPercent;
    private int altitudeMeters;

    // ── Constructors (overloading) ────────────────────────────────────────────
    public RescueDrone(String id, String baseName, String location) {
        super(id, baseName, location);
        this.batteryPercent = 100.0;
        this.altitudeMeters = 0;
    }

    public RescueDrone(String id, String baseName, String location, double batteryPercent, int altitudeMeters) {
        super(id, baseName, location);
        this.batteryPercent = Math.max(0.0, Math.min(100.0, batteryPercent));
        this.altitudeMeters = Math.max(0, altitudeMeters);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public double getBatteryPercent()              { return batteryPercent; }
    public void setBatteryPercent(double pct)      { this.batteryPercent = Math.max(0.0, Math.min(100.0, pct)); }
    public int getAltitudeMeters()                 { return altitudeMeters; }
    public void setAltitudeMeters(int altitude)    { this.altitudeMeters = Math.max(0, altitude); }

    // ── Dispatchable implementation ───────────────────────────────────────────
    @Override
    public String getType() { return "RescueDrone"; }

    @Override
    public boolean canHandle(String incidentType) {
        return "Flood".equals(incidentType)
            || "Accident".equals(incidentType)
            || "Fire".equals(incidentType);
    }

    /** Drones are the fastest — respond 1 minute faster than base. */
    @Override
    public int estimateResponseMinutes(Incident incident) {
        int base = super.estimateResponseMinutes(incident);
        return Math.max(1, base - 1);
    }

    @Override
    public String toString() {
        return super.toString()
                + String.format(" | Battery: %.0f%% | Altitude: %dm", batteryPercent, altitudeMeters);
    }
}
