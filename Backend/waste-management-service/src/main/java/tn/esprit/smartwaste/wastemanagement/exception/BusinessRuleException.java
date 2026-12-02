package tn.esprit.smartwaste.wastemanagement.exception;

/** Demande valide en forme mais contraire à une règle métier -> 400. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
