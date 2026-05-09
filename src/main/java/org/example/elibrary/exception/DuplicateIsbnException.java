package org.example.elibrary.exception;

public class DuplicateIsbnException extends RuntimeException{
    public DuplicateIsbnException(String isbn) {
        super("Book with ISBN " + isbn + " already exist.");
    }
}
