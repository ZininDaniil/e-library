package org.example.elibrary.exception;

public class ReaderNotFoundException extends ResourceNotFound {

    public ReaderNotFoundException(Long id) {
        super("Reader with id " + id + " not found");
    }
}
