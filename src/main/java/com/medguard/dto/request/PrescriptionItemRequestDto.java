package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrescriptionItemRequestDto(

        @NotNull
        @JsonProperty("drug_id")
        Long drugId,

        @Size(max = 100)
        String dosage,

        @Size(max = 100)
        String frequency,

        @Size(max = 500)
        String instructions
) {}