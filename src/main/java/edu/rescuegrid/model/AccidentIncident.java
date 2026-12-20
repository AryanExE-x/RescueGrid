package edu.rescuegrid.model;

/**
 * Represents a vehicle accident incident.
 */
public class AccidentIncident extends Incident {

    private int vehicleCount;

    public AccidentIncident(String id, String description, String zone, int severityLevel) {
        super(id, description, zone, severityLevel);
        this.vehicleCount = 1;
    }

    public AccidentIncident(String id, String description, String zone, int severityLevel, int vehicleCount) {
        super(id, description, zone, severityLevel);
        this.vehicleCount = Math.max(1, vehicleCount);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public int getVehicleCount()            { return vehicleCount; }
    public void setVehicleCount(int count)  { this.vehicleCount = Math.max(1, count); }

    // ── Abstract implementations ──────────────────────────────────────────────
    @Override
    public String getType() { return "Accident"; }

    @Override
    public String getRequiredUnitType() {
        return getSeverityLevel() >= 3 ? "Ambulance" : "RescueDrone";
    }

    @Override
    public int estimatedResolutionMinutes() {
        return 8 + getSeverityLevel() * 6;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Vehicles: %d", vehicleCount);
    }
}
