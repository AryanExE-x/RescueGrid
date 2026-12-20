package edu.rescuegrid.model;

/**
 * Represents a medical emergency incident.
 */
public class MedicalIncident extends Incident {

    private int victimCount;

    public MedicalIncident(String id, String description, String zone, int severityLevel) {
        super(id, description, zone, severityLevel);
        this.victimCount = 1;
    }

    public MedicalIncident(String id, String description, String zone, int severityLevel, int victimCount) {
        super(id, description, zone, severityLevel);
        this.victimCount = Math.max(1, victimCount);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public int getVictimCount()           { return victimCount; }
    public void setVictimCount(int count) { this.victimCount = Math.max(1, count); }

    // ── Abstract implementations ──────────────────────────────────────────────
    @Override
    public String getType() { return "Medical"; }

    @Override
    public String getRequiredUnitType() { return "Ambulance"; }

    @Override
    public int estimatedResolutionMinutes() {
        return 5 + getSeverityLevel() * 5;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Victims: %d", victimCount);
    }
}
