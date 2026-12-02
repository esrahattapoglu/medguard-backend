package com.medguard.service;

import com.medguard.dto.request.CYP450ProfileRequestDto;
import com.medguard.dto.response.CYP450ProfileResponseDto;

import java.util.List;

public interface CYP450ProfileService {

    List<CYP450ProfileResponseDto> getAll();
    CYP450ProfileResponseDto findByDrugId(Long drugId);
    CYP450ProfileResponseDto create(CYP450ProfileRequestDto dto);
    void deleteById(Long id);
}