package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponseDto(

        String email,
        String role,

        @JsonProperty("access_token")
        String accessToken
) {}