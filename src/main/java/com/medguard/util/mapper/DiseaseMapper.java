package com.medguard.util.mapper;

import com.medguard.dto.request.DiseaseRequestDto;
import com.medguard.dto.response.DiseaseResponseDto;
import com.medguard.entity.Disease;
import org.springframework.stereotype.Component;

@Component
public class DiseaseMapper {

    public DiseaseResponseDto toResponseDto(Disease disease) {
        return new DiseaseResponseDto(
                disease.getId(),
                disease.getName(),
                disease.getDescription()
        );
    }

    public Disease toEntity(DiseaseRequestDto dto) {
        Disease disease = new Disease();
        disease.setName(dto.name());
        disease.setDescription(dto.description());
        return disease;
    }
}