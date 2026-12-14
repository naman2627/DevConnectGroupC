package com.devconnect.DevConnect.exception;

/**
 * Thrown by the service layer when a write would violate one of the project's
 * uniqueness rules (duplicate developer email/phone, duplicate project title
 * for the same owner, or the same developer listed twice as a project member).
 * Mapped to HTTP 409 by {@link ApiExceptionHandler}.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
