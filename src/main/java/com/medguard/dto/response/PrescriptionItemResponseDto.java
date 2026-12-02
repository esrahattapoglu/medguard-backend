package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PrescriptionItemResponseDto(

        @JsonProperty("drug_name")
        String drugName,

        String dosage,
        String frequency,
        String instructions
) {}