package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DoctorReportDto(

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        @JsonProperty("prescription_count")
        Long prescriptionCount
) {}