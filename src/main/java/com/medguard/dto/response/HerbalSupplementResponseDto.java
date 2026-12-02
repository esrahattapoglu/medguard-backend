package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HerbalSupplementResponseDto(

        Long id,
        String name,

        @JsonProperty("latin_name")
        String latinName,

        String description
) {}