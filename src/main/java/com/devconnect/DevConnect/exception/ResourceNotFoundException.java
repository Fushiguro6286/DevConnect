package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Thrown by the service layer when an id does not exist.
 * Extends ResponseStatusException, so Spring MVC answers 404 on its own:
 * no global exception handler is needed (that is out of scope for this lab).
 */
public class ResourceNotFoundException extends ResponseStatusException {

    public ResourceNotFoundException(String resource, Object id) {
        super(HttpStatus.NOT_FOUND, resource + " not found with id " + id);
    }

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
