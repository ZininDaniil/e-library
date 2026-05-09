package org.example.elibrary.exception;

public class BookNotFoundException extends ResourceNotFound {

    public BookNotFoundException(Long id) {
        super("Book with id " + id + " not found");
    }
}
