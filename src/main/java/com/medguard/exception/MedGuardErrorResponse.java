package com.medguard.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class MedGuardErrorResponse {

    private String message;
    private int status;
    private long timestamp;
    private LocalDateTime localDateTime;
}