package edu.rescuegrid.exception;

/**
 * Thrown when a unit cannot handle the given incident type.
 */
public class IncompatibleUnitException extends RescueGridException {

    public IncompatibleUnitException(String message) {
        super(message);
    }
}
