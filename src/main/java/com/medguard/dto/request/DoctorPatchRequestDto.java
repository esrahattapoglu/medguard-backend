package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public record DoctorPatchRequestDto(

        @Size(max = 100)
        @JsonProperty("first_name")
        String firstName,

        @Size(max = 100)
        @JsonProperty("last_name")
        String lastName,

        @Size(max = 100)
        String specialization,

        @Size(max = 20)
        @JsonProperty("phone_number")
        String phoneNumber
) {}