package com.medguard.exception;

import org.springframework.http.HttpStatus;

// Kayıtta izin verilmeyen rol (örneğin ADMIN) gönderilirse 400 döner.
public class InvalidRoleException extends MedGuardException {

    public InvalidRoleException() {
        super("Role must be DOCTOR or PATIENT.", HttpStatus.BAD_REQUEST);
    }
}