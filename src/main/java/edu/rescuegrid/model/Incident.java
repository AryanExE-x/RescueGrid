package edu.rescuegrid.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for all incident types in the RescueGrid system.
 * Demonstrates abstract classes, encapsulation, and constructors.
 */
public abstract class Incident {

    // Encapsulated private fields
    private final String id;
    private String description;
    private String zone;
    private int severityLevel;          // 1–5
    private IncidentStatus status;
    private final LocalDateTime reportedTime;
    private String assignedUnitId;
    private int progress;               // 0–100

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // ── Constructor ──────────────────────────────────────────────────────────
    public Incident(String id, String description, String zone, int severityLevel) {
        this.id            = id;
        this.description   = description;
        this.zone          = zone;
        this.severityLevel = Math.max(1, Math.min(5, severityLevel));
        this.status        = IncidentStatus.REPORTED;
        this.reportedTime  = LocalDateTime.now();
        this.assignedUnitId = "—";
        this.progress      = 0;
    }

    // ── Abstract methods (polymorphism) ──────────────────────────────────────
    public abstract String getType();
    public abstract String getRequiredUnitType();
    public abstract int estimatedResolutionMinutes();

    // ── Business methods ─────────────────────────────────────────────────────
    /** Assigns a unit to this incident and marks it DISPATCHED. */
    public void assign(String unitId) {
        this.assignedUnitId = unitId;
        this.status = IncidentStatus.DISPATCHED;
    }

    /** Marks the incident as fully RESOLVED. */
    public void resolve() {
        this.status   = IncidentStatus.RESOLVED;
        this.progress = 100;
    }

    /**
     * Sets progress with validation (0–100).
     * Auto-advances status to RESPONDING once work has started.
     */
    public void setProgress(int progress) {
        this.progress = Math.max(0, Math.min(100, progress));
        if (this.progress > 0 && this.progress < 100
                && this.status == IncidentStatus.DISPATCHED) {
            this.status = IncidentStatus.RESPONDING;
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getId()              { return id; }
    public String getDescription()     { return description; }
    public String getZone()            { return zone; }
    public int getSeverityLevel()      { return severityLevel; }
    public IncidentStatus getStatus()  { return status; }
    public LocalDateTime getReportedTime() { return reportedTime; }
    public String getAssignedUnitId()  { return assignedUnitId; }
    public int getProgress()           { return progress; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setDescription(String description) { this.description = description; }
    public void setZone(String zone)               { this.zone = zone; }
    public void setSeverityLevel(int lvl)          { this.severityLevel = Math.max(1, Math.min(5, lvl)); }
    public void setStatus(IncidentStatus status)   { this.status = status; }
    public void setAssignedUnitId(String uid)      { this.assignedUnitId = uid; }

    // ── toString ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[%s] %s | Zone: %s | Severity: %d | Status: %s | Unit: %s | Progress: %d%%",
                id, getType(), zone, severityLevel, status, assignedUnitId, progress);
    }
}
