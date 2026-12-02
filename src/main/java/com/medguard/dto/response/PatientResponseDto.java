package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.Set;

public record PatientResponseDto(

        Long id,

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        @JsonProperty("birth_date")
        LocalDate birthDate,

        Double weight,
        String gender,

        @JsonProperty("phone_number")
        String phoneNumber,

        String email,
        Set<String> diseases,

        @JsonProperty("herbal_supplements")
        Set<String> herbalSupplements
) {}