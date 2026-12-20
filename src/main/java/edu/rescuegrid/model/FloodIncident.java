package edu.rescuegrid.model;

/**
 * Represents a flood-related incident.
 */
public class FloodIncident extends Incident {

    private String floodLevel; // LOW / MEDIUM / HIGH

    public FloodIncident(String id, String description, String zone, int severityLevel) {
        super(id, description, zone, severityLevel);
        this.floodLevel = severityLevel <= 2 ? "LOW" : (severityLevel <= 4 ? "MEDIUM" : "HIGH");
    }

    public FloodIncident(String id, String description, String zone, int severityLevel, String floodLevel) {
        super(id, description, zone, severityLevel);
        this.floodLevel = floodLevel != null ? floodLevel.toUpperCase() : "MEDIUM";
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public String getFloodLevel()           { return floodLevel; }
    public void setFloodLevel(String level) { this.floodLevel = level; }

    // ── Abstract implementations ──────────────────────────────────────────────
    @Override
    public String getType() { return "Flood"; }

    @Override
    public String getRequiredUnitType() { return "RescueDrone"; }

    @Override
    public int estimatedResolutionMinutes() {
        return 15 + getSeverityLevel() * 10;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Flood Level: %s", floodLevel);
    }
}
