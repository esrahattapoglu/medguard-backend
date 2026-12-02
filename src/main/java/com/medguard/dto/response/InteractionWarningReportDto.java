package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record InteractionWarningReportDto(

        @JsonProperty("drug1_name")
        String drug1Name,

        @JsonProperty("drug2_name")
        String drug2Name,

        @JsonProperty("severity_level")
        String severityLevel,

        @JsonProperty("interaction_count")
        Long interactionCount
) {}