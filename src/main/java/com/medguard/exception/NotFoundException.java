package com.medguard.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends MedGuardException {

    public NotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}