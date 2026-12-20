package edu.rescuegrid.model;

/**
 * Fire Truck emergency unit.
 * Handles Fire incidents.
 */
public class FireTruck extends EmergencyUnit {

    private int waterCapacityLiters;

    // ── Constructors (overloading) ────────────────────────────────────────────
    public FireTruck(String id, String baseName, String location) {
        super(id, baseName, location);
        this.waterCapacityLiters = 5000;
    }

    public FireTruck(String id, String baseName, String location, int waterCapacityLiters) {
        super(id, baseName, location);
        this.waterCapacityLiters = Math.max(1000, waterCapacityLiters);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public int getWaterCapacityLiters()              { return waterCapacityLiters; }
    public void setWaterCapacityLiters(int capacity) { this.waterCapacityLiters = Math.max(0, capacity); }

    // ── Dispatchable implementation ───────────────────────────────────────────
    @Override
    public String getType() { return "FireTruck"; }

    @Override
    public boolean canHandle(String incidentType) {
        return "Fire".equals(incidentType);
    }

    /** Fire trucks are slightly slower due to their size. */
    @Override
    public int estimateResponseMinutes(Incident incident) {
        return super.estimateResponseMinutes(incident) + 1;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Water: %dL", waterCapacityLiters);
    }
}
