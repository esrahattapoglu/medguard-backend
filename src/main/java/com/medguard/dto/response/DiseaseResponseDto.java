package com.medguard.dto.response;

public record DiseaseResponseDto(
        Long id,
        String name,
        String description
) {}