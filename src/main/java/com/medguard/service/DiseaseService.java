package com.medguard.service;

import com.medguard.dto.request.DiseaseRequestDto;
import com.medguard.dto.response.DiseaseResponseDto;

import java.util.List;

public interface DiseaseService {
    List<DiseaseResponseDto> getAll();
    DiseaseResponseDto findById(Long id);
    DiseaseResponseDto create(DiseaseRequestDto dto);
    void deleteById(Long id);
}