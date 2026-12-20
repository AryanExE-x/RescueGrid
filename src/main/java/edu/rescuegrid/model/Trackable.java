package edu.rescuegrid.model;

/**
 * Interface for any entity that can be tracked geographically.
 */
public interface Trackable {
    String getCurrentLocation();
    void updateLocation(String newLocation);
    String getTrackingId();
}
