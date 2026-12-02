package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DoctorRequestDto(

        @NotNull
        @NotBlank
        @NotEmpty
        @Size(max = 100)
        @JsonProperty("first_name")
        String firstName,

        @NotNull
        @NotBlank
        @NotEmpty
        @Size(max = 100)
        @JsonProperty("last_name")
        String lastName,

        @Size(max = 100)
        String specialization,

        @Size(max = 20)
        @JsonProperty("phone_number")
        String phoneNumber,

        @JsonProperty("user_id")
        Long userId
) {}