package com.school.exception;

/** A rule violation that should be shown to the user (e.g. "Fee already fully paid"). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
