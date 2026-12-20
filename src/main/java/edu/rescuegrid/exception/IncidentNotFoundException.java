package edu.rescuegrid.exception;

/**
 * Thrown when a requested incident or unit cannot be found by its ID.
 */
public class IncidentNotFoundException extends RescueGridException {

    public IncidentNotFoundException(String message) {
        super(message);
    }
}
