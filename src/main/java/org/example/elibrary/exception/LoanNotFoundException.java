package org.example.elibrary.exception;

public class LoanNotFoundException extends ResourceNotFound {

    public LoanNotFoundException(Long id) {
        super("Loan with id " + id + " not found");
    }
}
