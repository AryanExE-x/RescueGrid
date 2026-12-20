package edu.rescuegrid.model;

/**
 * Interface for any unit that can be dispatched to handle incidents.
 */
public interface Dispatchable {
    boolean canHandle(String incidentType);
    int estimateResponseMinutes(Incident incident);
    String getType();
}
