package com.medguard.service;

import com.medguard.dto.request.HerbalSupplementRequestDto;
import com.medguard.dto.response.HerbalSupplementResponseDto;

import java.util.List;

public interface HerbalSupplementService {

    List<HerbalSupplementResponseDto> getAll();
    HerbalSupplementResponseDto findById(Long id);
    HerbalSupplementResponseDto create(HerbalSupplementRequestDto dto);
    void deleteById(Long id);
}