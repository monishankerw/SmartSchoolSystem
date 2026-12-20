package com.school.exception;

/** A unique value (admission number, ISBN, payment reference...) already exists. */
public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
