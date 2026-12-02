package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medguard.enums.AppointmentStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentPatchRequestDto(

        @JsonProperty("appointment_date")
        LocalDateTime appointmentDate,

        AppointmentStatus status,

        @Size(max = 500)
        String notes
) {}