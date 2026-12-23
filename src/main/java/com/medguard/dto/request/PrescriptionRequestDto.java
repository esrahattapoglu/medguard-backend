package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PrescriptionRequestDto(

        @NotNull
        @JsonProperty("patient_id")
        Long patientId,

        @NotNull
        @JsonProperty("doctor_id")
        Long doctorId,

        @NotNull
        List<PrescriptionItemRequestDto> items,

        @Size(max = 500)
        String notes,

        @Size(max = 500)
        @JsonProperty("override_reason")
        String overrideReason,

        // YENİ: tedavi kaç gün sürecek? (isteğe bağlı; boşsa süresiz)
        @Positive(message = "must be at least 1 day")
        @Max(value = 365, message = "must be at most 365 days")
        @JsonProperty("duration_days")
        Integer durationDays
) {}