package edu.rescuegrid.exception;

/**
 * Base custom exception for all RescueGrid application errors.
 * Demonstrates custom exception hierarchy.
 */
public class RescueGridException extends Exception {

    public RescueGridException(String message) {
        super(message);
    }

    public RescueGridException(String message, Throwable cause) {
        super(message, cause);
    }
}
