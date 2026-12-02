package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CYP450ProfileResponseDto(

        Long id,

        @JsonProperty("drug_name")
        String drugName,

        @JsonProperty("metabolized_by")
        String metabolizedBy,

        String inhibits,
        String induces
) {}