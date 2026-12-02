package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DrugUsageReportDto(

        @JsonProperty("drug_name")
        String drugName,

        @JsonProperty("prescription_count")
        Long prescriptionCount
) {}