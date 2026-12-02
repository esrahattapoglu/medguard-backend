package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DrugResponseDto(

        Long id,
        String name,

        @JsonProperty("brand_name")
        String brandName,

        String category,
        String description,

        @JsonProperty("storage_condition")
        String storageCondition,

        @JsonProperty("active_ingredient")
        String activeIngredient
) {}