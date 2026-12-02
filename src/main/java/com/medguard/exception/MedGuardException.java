package com.medguard.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class MedGuardException extends RuntimeException {

    private HttpStatus httpStatus;

    public MedGuardException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}