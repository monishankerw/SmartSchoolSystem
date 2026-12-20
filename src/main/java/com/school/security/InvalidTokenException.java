package com.school.security;

import org.springframework.security.core.AuthenticationException;

/** A refresh token that is malformed, expired, of the wrong type or signed with another key. */
public class InvalidTokenException extends AuthenticationException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
