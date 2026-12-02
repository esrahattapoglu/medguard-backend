package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PrescriptionCheckRequestDto(

        @JsonProperty("patient_id")
        Long patientId,

        @NotNull
        List<PrescriptionItemRequestDto> items
) {}