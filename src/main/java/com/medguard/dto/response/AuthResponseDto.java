package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponseDto(

        String email,
        String role,

        @JsonProperty("access_token")
        String accessToken,

        // YENİ: hesabın durumu (ACTIVE / PENDING).
        // PENDING ise access_token boş gelir; frontend "onay bekleniyor" mesajı gösterir.
        String status
) {}