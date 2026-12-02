package com.medguard.util.mapper;

import com.medguard.dto.response.CYP450ProfileResponseDto;
import com.medguard.entity.CYP450Profile;
import org.springframework.stereotype.Component;

@Component
public class CYP450ProfileMapper {

    public CYP450ProfileResponseDto toResponseDto(CYP450Profile profile) {
        return new CYP450ProfileResponseDto(
                profile.getId(),
                profile.getDrug().getName(),
                profile.getMetabolizedBy(),
                profile.getInhibits(),
                profile.getInduces()
        );
    }
}