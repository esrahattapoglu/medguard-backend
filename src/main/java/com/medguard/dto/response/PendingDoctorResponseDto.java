package com.medguard.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

// Admin panelindeki "onay bekleyen doktorlar" listesinin bir satırı
public record PendingDoctorResponseDto(

        @JsonProperty("doctor_id")
        Long doctorId,

        // Onay/red işlemi kullanıcı hesabı üzerinden yapılır, bu yüzden user_id de gönderilir
        @JsonProperty("user_id")
        Long userId,

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        String email,

        String specialization
) {}