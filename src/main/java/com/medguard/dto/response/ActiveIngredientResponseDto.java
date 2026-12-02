package com.medguard.dto.response;

public record ActiveIngredientResponseDto(
        Long id,
        String name,
        String description
) {}