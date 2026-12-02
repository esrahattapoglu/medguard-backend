package com.medguard.exception;

import org.springframework.http.HttpStatus;

public class AlreadyExistsException extends MedGuardException {

    public AlreadyExistsException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}