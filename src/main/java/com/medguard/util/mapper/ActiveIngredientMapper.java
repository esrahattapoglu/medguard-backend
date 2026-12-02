package com.medguard.util.mapper;

import com.medguard.dto.request.ActiveIngredientRequestDto;
import com.medguard.dto.response.ActiveIngredientResponseDto;
import com.medguard.entity.ActiveIngredient;
import org.springframework.stereotype.Component;

@Component
public class ActiveIngredientMapper {

    public ActiveIngredientResponseDto toResponseDto(ActiveIngredient activeIngredient) {
        return new ActiveIngredientResponseDto(
                activeIngredient.getId(),
                activeIngredient.getName(),
                activeIngredient.getDescription()
        );
    }

    public ActiveIngredient toEntity(ActiveIngredientRequestDto dto) {
        ActiveIngredient activeIngredient = new ActiveIngredient();
        activeIngredient.setName(dto.name());
        activeIngredient.setDescription(dto.description());
        return activeIngredient;
    }
}