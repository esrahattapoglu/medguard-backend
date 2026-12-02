package com.medguard.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(

        @NotNull
        @NotBlank
        @NotEmpty
        @Email
        @Size(max = 100)
        String email,

        @NotNull
        @NotBlank
        @NotEmpty
        @Size(min = 6, max = 255)
        String password
) {}