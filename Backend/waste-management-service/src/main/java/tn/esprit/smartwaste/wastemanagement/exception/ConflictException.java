package tn.esprit.smartwaste.wastemanagement.exception;

/** Doublon ou état incompatible -> 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
