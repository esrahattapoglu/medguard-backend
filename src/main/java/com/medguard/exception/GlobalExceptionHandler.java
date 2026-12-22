package com.medguard.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MedGuardException.class)
    public ResponseEntity<MedGuardErrorResponse> handleException(MedGuardException exception) {

        // DEĞİŞTİ: 4xx (kullanıcı kaynaklı) hatalar kısa uyarı olarak loglanır, stack trace yok.
        // 5xx (sunucu kaynaklı) hatalar yine tam detayla loglanır.
        if (exception.getHttpStatus().is5xxServerError()) {
            log.error(exception.getMessage(), exception);
        } else {
            log.warn("{} {}", exception.getHttpStatus().value(), exception.getMessage());
        }

        MedGuardErrorResponse errorResponse = new MedGuardErrorResponse(
                exception.getMessage(),
                exception.getHttpStatus().value(),
                System.currentTimeMillis(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, exception.getHttpStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MedGuardErrorResponse> handleException(MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");

        log.warn("400 {}", message); // DEĞİŞTİ: stack trace yerine kısa uyarı

        MedGuardErrorResponse errorResponse = new MedGuardErrorResponse(
                message,
                HttpStatus.BAD_REQUEST.value(),
                System.currentTimeMillis(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<MedGuardErrorResponse> handleException(ConstraintViolationException exception) {

        String message = exception.getConstraintViolations()
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .findFirst()
                .orElse("Constraint violation");

        log.warn("400 {}", message); // DEĞİŞTİ: stack trace yerine kısa uyarı

        MedGuardErrorResponse errorResponse = new MedGuardErrorResponse(
                message,
                HttpStatus.BAD_REQUEST.value(),
                System.currentTimeMillis(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MedGuardErrorResponse> handleException(MethodArgumentTypeMismatchException exception) {

        log.warn("400 Invalid parameter type: {}", exception.getName()); // DEĞİŞTİ: stack trace yerine kısa uyarı

        MedGuardErrorResponse errorResponse = new MedGuardErrorResponse(
                "Invalid parameter type: " + exception.getName(),
                HttpStatus.BAD_REQUEST.value(),
                System.currentTimeMillis(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MedGuardErrorResponse> handle(Exception exception) {

        // Tam detay sadece sunucu loguna gider
        log.error(exception.getMessage(), exception);

        // DEĞİŞTİ: kullanıcıya Java'nın iç mesajı yerine genel bir mesaj
        MedGuardErrorResponse errorResponse = new MedGuardErrorResponse(
                "Something went wrong. Please try again later.",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                System.currentTimeMillis(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}