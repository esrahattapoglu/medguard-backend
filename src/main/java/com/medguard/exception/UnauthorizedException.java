package com.medguard.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends MedGuardException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}