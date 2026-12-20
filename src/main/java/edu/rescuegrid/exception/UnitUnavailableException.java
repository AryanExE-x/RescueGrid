package edu.rescuegrid.exception;

/**
 * Thrown when the requested unit is not in AVAILABLE status.
 */
public class UnitUnavailableException extends RescueGridException {

    public UnitUnavailableException(String message) {
        super(message);
    }
}
