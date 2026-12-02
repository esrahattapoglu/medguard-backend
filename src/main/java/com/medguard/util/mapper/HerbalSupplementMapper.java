package com.medguard.util.mapper;

import com.medguard.dto.request.HerbalSupplementRequestDto;
import com.medguard.dto.response.HerbalSupplementResponseDto;
import com.medguard.entity.HerbalSupplement;
import org.springframework.stereotype.Component;

@Component
public class HerbalSupplementMapper {

    public HerbalSupplementResponseDto toResponseDto(HerbalSupplement herbal) {
        return new HerbalSupplementResponseDto(
                herbal.getId(),
                herbal.getName(),
                herbal.getLatinName(),
                herbal.getDescription()
        );
    }

    public HerbalSupplement toEntity(HerbalSupplementRequestDto dto) {
        HerbalSupplement herbal = new HerbalSupplement();
        herbal.setName(dto.name());
        herbal.setLatinName(dto.latinName());
        herbal.setDescription(dto.description());
        return herbal;
    }
}