package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medguard.enums.SeverityLevel;

public record InteractionWarningDto(

        SeverityLevel severity,

        String type,

        @JsonProperty("involved_drug")
        String involvedDrug,

        @JsonProperty("interacting_with")
        String interactingWith,

        String description,
        String mechanism
) {}