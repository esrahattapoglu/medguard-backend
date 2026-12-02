package com.medguard.util.mapper;

import com.medguard.dto.request.DrugPatchRequestDto;
import com.medguard.dto.request.DrugRequestDto;
import com.medguard.dto.response.DrugResponseDto;
import com.medguard.entity.Drug;
import org.springframework.stereotype.Component;

@Component
public class DrugMapper {

    public DrugResponseDto toResponseDto(Drug drug) {
        return new DrugResponseDto(
                drug.getId(),
                drug.getName(),
                drug.getBrandName(),
                drug.getCategory(),
                drug.getDescription(),
                drug.getStorageCondition(),
                drug.getActiveIngredient() != null ? drug.getActiveIngredient().getName() : null
        );
    }

    public Drug toEntity(DrugRequestDto drugRequestDto) {
        Drug drug = new Drug();
        drug.setName(drugRequestDto.name());
        drug.setBrandName(drugRequestDto.brandName());
        drug.setCategory(drugRequestDto.category());
        drug.setDescription(drugRequestDto.description());
        drug.setStorageCondition(drugRequestDto.storageCondition());
        return drug;
    }

    public void updateEntity(Drug drug, DrugPatchRequestDto drugPatchRequestDto) {
        if (drugPatchRequestDto.name() != null)
            drug.setName(drugPatchRequestDto.name());
        if (drugPatchRequestDto.brandName() != null)
            drug.setBrandName(drugPatchRequestDto.brandName());
        if (drugPatchRequestDto.category() != null)
            drug.setCategory(drugPatchRequestDto.category());
        if (drugPatchRequestDto.description() != null)
            drug.setDescription(drugPatchRequestDto.description());
        if (drugPatchRequestDto.storageCondition() != null)
            drug.setStorageCondition(drugPatchRequestDto.storageCondition());
    }
}