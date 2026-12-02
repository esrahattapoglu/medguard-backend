package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientPatchRequestDto(

        @Size(max = 100)
        @JsonProperty("first_name")
        String firstName,

        @Size(max = 100)
        @JsonProperty("last_name")
        String lastName,

        @JsonProperty("birth_date")
        LocalDate birthDate,

        Double weight,

        @Size(max = 10)
        String gender,

        @Size(max = 20)
        @JsonProperty("phone_number")
        String phoneNumber
) {}