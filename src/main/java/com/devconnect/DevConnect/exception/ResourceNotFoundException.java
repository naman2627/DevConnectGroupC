package com.devconnect.DevConnect.exception;

/**
 * Thrown by the service layer when a requested entity does not exist.
 * Mapped to HTTP 404 by {@link ApiExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException developer(Long id) {
        return new ResourceNotFoundException("Developer not found with id " + id);
    }

    public static ResourceNotFoundException project(Long id) {
        return new ResourceNotFoundException("Project not found with id " + id);
    }
}
