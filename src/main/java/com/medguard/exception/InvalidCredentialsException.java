package com.medguard.exception;

import org.springframework.http.HttpStatus;

// Hatalı giriş: e-posta yok VEYA şifre yanlış.
// İki durumda da aynı mesaj ve 401 döner, böylece saldırgan
// hangi e-postaların sistemde kayıtlı olduğunu öğrenemez.
public class InvalidCredentialsException extends MedGuardException {

    public InvalidCredentialsException() {
        super("Invalid email or password.", HttpStatus.UNAUTHORIZED);
    }
}