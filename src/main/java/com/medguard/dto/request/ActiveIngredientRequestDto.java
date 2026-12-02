package com.medguard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActiveIngredientRequestDto(

        @NotNull
        @NotBlank
        @NotEmpty
        @Size(max = 150)
        String name,

        @Size(max = 500)
        String description
) {}