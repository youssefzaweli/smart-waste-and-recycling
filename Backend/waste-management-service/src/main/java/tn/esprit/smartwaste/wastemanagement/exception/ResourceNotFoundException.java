package tn.esprit.smartwaste.wastemanagement.exception;

/** Ressource inexistante -> 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
