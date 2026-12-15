package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Thrown when a create/update would break a uniqueness rule
 * (developer email, phone, GitHub or LinkedIn URL; project title per owner).
 * Spring MVC answers 409 Conflict.
 */
public class DuplicateResourceException extends ResponseStatusException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
