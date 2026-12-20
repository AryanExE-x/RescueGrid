package edu.rescuegrid.service;

import edu.rescuegrid.exception.*;
import edu.rescuegrid.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Central dispatch controller managing all incidents and emergency units.
 * Demonstrates ArrayList of objects, exception handling, and method design.
 */
public class DispatchCenter {

    private final ArrayList<Incident>      incidents;
    private final ArrayList<EmergencyUnit> units;
    private final AtomicInteger            incidentCounter;

    // ── Constructor ──────────────────────────────────────────────────────────
    public DispatchCenter() {
        this.incidents       = new ArrayList<>();
        this.units           = new ArrayList<>();
        this.incidentCounter = new AtomicInteger(1000);
    }

    // ── Unit management ──────────────────────────────────────────────────────
    public synchronized void addUnit(EmergencyUnit unit) {
        if (unit == null) return;
        units.add(unit);
    }

    // ── Incident management ───────────────────────────────────────────────────
    /**
     * Validates and adds an incident to the system.
     *
     * @throws InvalidIncidentException if id is null/blank or severity out of range
     */
    public synchronized void addIncident(Incident incident) throws InvalidIncidentException {
        if (incident == null) {
            throw new InvalidIncidentException("Incident cannot be null.");
        }
        if (incident.getId() == null || incident.getId().isBlank()) {
            throw new InvalidIncidentException("Incident ID cannot be null or empty.");
        }
        if (incident.getSeverityLevel() < 1 || incident.getSeverityLevel() > 5) {
            throw new InvalidIncidentException(
                "Severity must be between 1 and 5. Got: " + incident.getSeverityLevel());
        }
        // Check for duplicate id
        for (Incident existing : incidents) {
            if (existing.getId().equals(incident.getId())) {
                throw new InvalidIncidentException("Duplicate incident ID: " + incident.getId());
            }
        }
        incidents.add(incident);
    }

    /**
     * Finds an incident by id.
     *
     * @throws IncidentNotFoundException if not found
     */
    public synchronized Incident findIncident(String id) throws IncidentNotFoundException {
        for (Incident i : incidents) {
            if (i.getId().equals(id)) return i;
        }
        throw new IncidentNotFoundException("Incident not found: " + id);
    }

    /**
     * Finds a unit by id.
     *
     * @throws IncidentNotFoundException (reused) if not found
     */
    public synchronized EmergencyUnit findUnit(String unitId) throws IncidentNotFoundException {
        for (EmergencyUnit u : units) {
            if (u.getId().equals(unitId)) return u;
        }
        throw new IncidentNotFoundException("Unit not found: " + unitId);
    }

    // ── Query helpers ─────────────────────────────────────────────────────────
    public synchronized List<Incident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    public synchronized List<EmergencyUnit> getAllUnits() {
        return new ArrayList<>(units);
    }

    public synchronized List<EmergencyUnit> getAvailableCompatibleUnits(Incident incident) {
        return units.stream()
                .filter(u -> u.getStatus() == UnitStatus.AVAILABLE)
                .filter(u -> u.canHandle(incident.getType()))
                .collect(Collectors.toList());
    }

    // ── Dispatch operations ───────────────────────────────────────────────────
    /**
     * Manually dispatches a specific unit to a specific incident.
     *
     * @throws RescueGridException on validation failure
     */
    public synchronized void dispatch(String incidentId, String unitId) throws RescueGridException {
        Incident incident = findIncident(incidentId);
        EmergencyUnit unit = findUnit(unitId);

        if (incident.getStatus() == IncidentStatus.DISPATCHED
                || incident.getStatus() == IncidentStatus.RESPONDING
                || incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new InvalidIncidentException(
                "Incident " + incidentId + " already has status: " + incident.getStatus());
        }
        if (unit.getStatus() != UnitStatus.AVAILABLE) {
            throw new UnitUnavailableException(
                "Unit " + unitId + " is not available. Current status: " + unit.getStatus());
        }
        if (!compatible(unit, incident)) {
            throw new IncompatibleUnitException(
                "Unit " + unitId + " (" + unit.getType() + ") cannot handle "
                + incident.getType() + " incidents.");
        }

        incident.assign(unitId);
        unit.setStatus(UnitStatus.DISPATCHED);
        unit.updateLocation(incident.getZone());
    }

    /**
     * Auto-selects the fastest compatible available unit for the incident.
     *
     * @throws RescueGridException if no compatible unit is available
     */
    public synchronized EmergencyUnit autoDispatch(String incidentId) throws RescueGridException {
        Incident incident = findIncident(incidentId);

        if (incident.getStatus() != IncidentStatus.REPORTED) {
            throw new InvalidIncidentException(
                "Incident " + incidentId + " is already " + incident.getStatus() + ". Cannot auto-dispatch.");
        }

        List<EmergencyUnit> candidates = getAvailableCompatibleUnits(incident);
        if (candidates.isEmpty()) {
            throw new UnitUnavailableException(
                "No available compatible unit found for incident " + incidentId
                + " (type: " + incident.getType() + ").");
        }

        // Pick the fastest (lowest estimated response time)
        EmergencyUnit best = candidates.stream()
                .min(Comparator.comparingInt(u -> u.estimateResponseMinutes(incident)))
                .orElseThrow(() -> new UnitUnavailableException("No suitable unit found."));

        dispatch(incidentId, best.getId());
        return best;
    }

    /**
     * Marks an incident as resolved and releases its assigned unit.
     *
     * @throws RescueGridException if not in a resolvable state
     */
    public synchronized void resolveIncident(String incidentId) throws RescueGridException {
        Incident incident = findIncident(incidentId);

        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new InvalidIncidentException("Incident " + incidentId + " is already resolved.");
        }
        if (incident.getStatus() == IncidentStatus.REPORTED) {
            throw new InvalidIncidentException(
                "Incident " + incidentId + " must be dispatched before it can be resolved.");
        }

        releaseUnit(incident);
        incident.resolve();
    }

    /** Removes an incident (only if resolved). */
    public synchronized void removeIncident(String incidentId) throws RescueGridException {
        Incident incident = findIncident(incidentId);
        incidents.remove(incident);
    }

    /** Releases the unit assigned to the given incident back to AVAILABLE status. */
    private void releaseUnit(Incident incident) {
        String assignedId = incident.getAssignedUnitId();
        if (assignedId == null || "—".equals(assignedId)) return;

        for (EmergencyUnit u : units) {
            if (u.getId().equals(assignedId)) {
                u.setStatus(UnitStatus.AVAILABLE);
                u.incrementMissions();
                u.updateLocation(u.getBaseName()); // return to base
                break;
            }
        }
    }

    // ── Factory method ────────────────────────────────────────────────────────
    /**
     * Creates a typed Incident from a string type descriptor.
     * Demonstrates the Factory design pattern.
     *
     * @throws InvalidIncidentException if the type is unknown
     */
    public Incident createIncident(String type, String description, String zone, int severity)
            throws InvalidIncidentException {
        String id = "INC-" + incidentCounter.getAndIncrement();
        return switch (type) {
            case "Fire"     -> new FireIncident(id, description, zone, severity);
            case "Medical"  -> new MedicalIncident(id, description, zone, severity);
            case "Accident" -> new AccidentIncident(id, description, zone, severity);
            case "Flood"    -> new FloodIncident(id, description, zone, severity);
            default -> throw new InvalidIncidentException("Unknown incident type: " + type);
        };
    }

    // ── Simulation tick ───────────────────────────────────────────────────────
    /**
     * Called every simulation tick.
     * Advances progress on active incidents and auto-resolves when complete.
     * Synchronized for thread safety (called from background thread).
     */
    public synchronized void tick() {
        for (Incident incident : new ArrayList<>(incidents)) {
            if (incident.getStatus() == IncidentStatus.DISPATCHED
                    || incident.getStatus() == IncidentStatus.RESPONDING) {

                int newProgress = incident.getProgress() + 10;
                if (newProgress >= 100) {
                    try {
                        resolveIncident(incident.getId());
                    } catch (RescueGridException e) {
                        // incident may already be resolved; safe to ignore
                        incident.resolve();
                    }
                } else {
                    incident.setProgress(newProgress);
                }
            }
        }
    }

    // ── Statistics ─────────────────────────────────────────────────────────────
    public synchronized int getActiveIncidentCount() {
        return (int) incidents.stream()
                .filter(i -> i.getStatus() != IncidentStatus.RESOLVED)
                .count();
    }

    public synchronized int getAvailableUnitCount() {
        return (int) units.stream()
                .filter(u -> u.getStatus() == UnitStatus.AVAILABLE)
                .count();
    }

    public synchronized int getResolvedCount() {
        return (int) incidents.stream()
                .filter(i -> i.getStatus() == IncidentStatus.RESOLVED)
                .count();
    }

    public synchronized int countByType(String type) {
        return (int) incidents.stream()
                .filter(i -> type.equals(i.getType()))
                .count();
    }

    public synchronized int getTotalIncidentCount() {
        return incidents.size();
    }

    // ── Compatibility helper ───────────────────────────────────────────────────
    public boolean compatible(EmergencyUnit unit, Incident incident) {
        return unit.canHandle(incident.getType());
    }
}
