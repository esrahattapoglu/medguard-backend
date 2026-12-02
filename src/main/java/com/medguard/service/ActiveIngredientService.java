package com.medguard.service;

import com.medguard.dto.request.ActiveIngredientRequestDto;
import com.medguard.dto.response.ActiveIngredientResponseDto;

import java.util.List;

public interface ActiveIngredientService {

    List<ActiveIngredientResponseDto> getAll();
    ActiveIngredientResponseDto findById(Long id);
    ActiveIngredientResponseDto create(ActiveIngredientRequestDto dto);
    void deleteById(Long id);
}