package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DrugRequestDto(

        @NotNull
        @NotBlank
        @NotEmpty
        @Size(max = 150)
        String name,

        @Size(max = 100)
        @JsonProperty("brand_name")
        String brandName,

        @Size(max = 100)
        String category,

        @Size(max = 500)
        String description,

        @Size(max = 200)
        @JsonProperty("storage_condition")
        String storageCondition,

        @JsonProperty("active_ingredient_id")
        Long activeIngredientId
) {}