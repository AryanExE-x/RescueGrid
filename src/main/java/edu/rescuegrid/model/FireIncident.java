package edu.rescuegrid.model;

/**
 * Represents a fire-related incident.
 * Demonstrates inheritance and method overriding.
 */
public class FireIncident extends Incident {

    private boolean isChemical;

    public FireIncident(String id, String description, String zone, int severityLevel) {
        super(id, description, zone, severityLevel);
        this.isChemical = false;
    }

    // Overloaded constructor – method overloading
    public FireIncident(String id, String description, String zone, int severityLevel, boolean isChemical) {
        super(id, description, zone, severityLevel);
        this.isChemical = isChemical;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public boolean isChemical()           { return isChemical; }
    public void setChemical(boolean chem) { this.isChemical = chem; }

    // ── Abstract implementations ──────────────────────────────────────────────
    @Override
    public String getType() { return "Fire"; }

    @Override
    public String getRequiredUnitType() { return "FireTruck"; }

    @Override
    public int estimatedResolutionMinutes() {
        return 10 + getSeverityLevel() * 8;
    }

    // ── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return super.toString() + String.format(" | Chemical: %s", isChemical ? "YES" : "No");
    }
}
