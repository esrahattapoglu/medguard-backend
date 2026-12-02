package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record PrescriptionResponseDto(

        Long id,

        @JsonProperty("created_at")
        LocalDateTime createdAt,

        String notes,

        @JsonProperty("override_reason")
        String overrideReason,

        @JsonProperty("patient_name")
        String patientName,

        @JsonProperty("doctor_name")
        String doctorName,

        List<PrescriptionItemResponseDto> items,
        List<InteractionWarningDto> warnings
) {}