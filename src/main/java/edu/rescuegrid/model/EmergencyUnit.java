package edu.rescuegrid.model;

/**
 * Abstract base class for all emergency response units.
 * Implements Trackable and Dispatchable interfaces.
 * Demonstrates abstract classes, interface implementation, and encapsulation.
 */
public abstract class EmergencyUnit implements Trackable, Dispatchable {

    // Encapsulated private fields
    private final String id;
    private final String baseName;
    private String currentLocation;
    private UnitStatus status;
    private int totalMissionsCompleted;
    private double operationalHours;

    // ── Constructor ──────────────────────────────────────────────────────────
    public EmergencyUnit(String id, String baseName, String location) {
        this.id                     = id;
        this.baseName               = baseName;
        this.currentLocation        = location;
        this.status                 = UnitStatus.AVAILABLE;
        this.totalMissionsCompleted = 0;
        this.operationalHours       = 0.0;
    }

    // ── Trackable implementation ─────────────────────────────────────────────
    @Override
    public String getCurrentLocation() { return currentLocation; }

    @Override
    public void updateLocation(String newLocation) {
        this.currentLocation = newLocation;
    }

    @Override
    public String getTrackingId() { return id; }

    // ── Dispatchable – base estimateResponseMinutes ──────────────────────────
    /**
     * Base response time estimation using a hash-based distance heuristic.
     * Subclasses override to add type-specific adjustments.
     */
    @Override
    public int estimateResponseMinutes(Incident incident) {
        int locationHash  = Math.abs(currentLocation.hashCode());
        int zoneHash      = Math.abs(incident.getZone().hashCode());
        return (Math.abs(locationHash - zoneHash) % 10) + 3;
    }

    // ── Abstract methods ─────────────────────────────────────────────────────
    @Override
    public abstract String getType();

    @Override
    public abstract boolean canHandle(String incidentType);

    // ── Business methods ─────────────────────────────────────────────────────
    public void incrementMissions() {
        totalMissionsCompleted++;
        operationalHours += 0.5; // each mission adds 30 min of operational time
    }

    public void addOperationalHours(double hours) {
        this.operationalHours += hours;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getId()                      { return id; }
    public String getBaseName()                { return baseName; }
    public UnitStatus getStatus()              { return status; }
    public int getTotalMissionsCompleted()     { return totalMissionsCompleted; }
    public double getOperationalHours()        { return operationalHours; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setStatus(UnitStatus status)   { this.status = status; }

    // ── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[%s] %s | Base: %s | Location: %s | Status: %s | Missions: %d",
                id, getType(), baseName, currentLocation, status, totalMissionsCompleted);
    }
}
