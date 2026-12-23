package com.medguard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// YENİ DOSYA: reçete iptal ederken gönderilen gerekçe (zorunlu)
public record PrescriptionCancelRequestDto(

        @NotBlank(message = "A reason is required to cancel a prescription")
        @Size(max = 500)
        String reason
) {}