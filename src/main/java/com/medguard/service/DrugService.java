package com.medguard.service;

import com.medguard.dto.request.DrugPatchRequestDto;
import com.medguard.dto.request.DrugRequestDto;
import com.medguard.dto.response.DrugResponseDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DrugService {

    List<DrugResponseDto> getAll();
    DrugResponseDto findById(Long id);
    DrugResponseDto create(DrugRequestDto drugRequestDto);
    DrugResponseDto replaceOrCreate(Long id, DrugRequestDto drugRequestDto);
    DrugResponseDto update(Long id, DrugPatchRequestDto drugPatchRequestDto);
    void deleteById(Long id);
    List<DrugResponseDto> searchByName(String name);
    List<DrugResponseDto> findByCategory(String category);
    Page<DrugResponseDto> getAllPaged(int page, int size);
}