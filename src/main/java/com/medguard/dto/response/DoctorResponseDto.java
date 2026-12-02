package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DoctorResponseDto(

        Long id,

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        String specialization,

        @JsonProperty("phone_number")
        String phoneNumber,

        String email
) {}