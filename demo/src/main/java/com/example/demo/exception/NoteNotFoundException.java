package com.example.demo.exception;

/**
 * Thrown when a note does not exist for the given user. Used for both missing
 * ids and ids owned by another user so the two cases are indistinguishable.
 */
public class NoteNotFoundException extends RuntimeException {

    public NoteNotFoundException() {
        super("Note not found");
    }
}
