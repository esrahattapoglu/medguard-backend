package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CYP450ProfileRequestDto(

        @NotNull
        @JsonProperty("drug_id")
        Long drugId,

        @JsonProperty("metabolized_by")
        @Size(max = 100)
        String metabolizedBy,

        @Size(max = 100)
        String inhibits,

        @Size(max = 100)
        String induces
) {}