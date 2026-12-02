package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medguard.enums.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponseDto(

        Long id,

        @JsonProperty("appointment_date")
        LocalDateTime appointmentDate,

        AppointmentStatus status,
        String notes,

        @JsonProperty("patient_name")
        String patientName,

        @JsonProperty("doctor_name")
        String doctorName
) {}