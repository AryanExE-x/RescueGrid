package edu.rescuegrid.model;

/**
 * Ambulance emergency unit.
 * Handles Medical and Accident incidents, responds 2 minutes faster than base.
 */
public class Ambulance extends EmergencyUnit {

    private int paramedicsOnBoard;

    // ── Constructors (overloading) ────────────────────────────────────────────
    public Ambulance(String id, String baseName, String location) {
        super(id, baseName, location);
        this.paramedicsOnBoard = 2;
    }

    public Ambulance(String id, String baseName, String location, int paramedics) {
        super(id, baseName, location);
        this.paramedicsOnBoard = Math.max(1, paramedics);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public int getParamedicsOnBoard()              { return paramedicsOnBoard; }
    public void setParamedicsOnBoard(int count)    { this.paramedicsOnBoard = Math.max(1, count); }

    // ── Dispatchable implementation ───────────────────────────────────────────
    @Override
    public String getType() { return "Ambulance"; }

    @Override
    public boolean canHandle(String incidentType) {
        return "Medical".equals(incidentType) || "Accident".equals(incidentType);
    }

    /** Ambulances respond 2 minutes faster due to medical priority routes. */
    @Override
    public int estimateResponseMinutes(Incident incident) {
        int base = super.estimateResponseMinutes(incident);
        return Math.max(1, base - 2);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Paramedics: %d", paramedicsOnBoard);
    }
}
