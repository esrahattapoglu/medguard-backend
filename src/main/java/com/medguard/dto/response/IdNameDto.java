package com.medguard.dto.response;

// YENİ DOSYA: hastalık / bitkisel takviye gibi kayıtların numarası ve adı.
// Frontend "sil" butonu için numaraya (id) ihtiyaç duyar.
public record IdNameDto(
        Long id,
        String name
) {}