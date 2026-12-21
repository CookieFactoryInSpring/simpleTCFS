package fr.univcotedazur.simpletcfs.customer.exceptions;

public class AlreadyExistingCustomerException extends Exception {

    private String conflictingName;

    public AlreadyExistingCustomerException(String name) {
        conflictingName = name;
    }

    public String getConflictingName() {
        return conflictingName;
    }

    public void setConflictingName(String conflictingName) {
        this.conflictingName = conflictingName;
    }

}
