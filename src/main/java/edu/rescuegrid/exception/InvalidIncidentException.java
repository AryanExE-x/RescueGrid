package edu.rescuegrid.exception;

/**
 * Thrown when an incident has invalid data (null id, bad severity, etc.).
 */
public class InvalidIncidentException extends RescueGridException {

    public InvalidIncidentException(String message) {
        super(message);
    }
}
