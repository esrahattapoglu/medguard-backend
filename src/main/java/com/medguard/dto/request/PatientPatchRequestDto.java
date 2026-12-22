package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientPatchRequestDto(

        @Size(max = 100)
        @JsonProperty("first_name")
        String firstName,

        @Size(max = 100)
        @JsonProperty("last_name")
        String lastName,

        // YENİ: doğum tarihi gelecekte olamaz
        @Past(message = "must be in the past")
        @JsonProperty("birth_date")
        LocalDate birthDate,

        // YENİ: kilo (kg) 0'dan büyük ve gerçekçi olmalı
        @Positive(message = "must be greater than 0")
        @Max(value = 400, message = "must be at most 400 kg")
        Double weight,

        @Size(max = 10)
        String gender,

        @Size(max = 20)
        @JsonProperty("phone_number")
        String phoneNumber
) {}