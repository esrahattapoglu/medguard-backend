package com.medguard.service;

import com.medguard.dto.request.DiseaseRequestDto;
import com.medguard.dto.response.DiseaseResponseDto;
import com.medguard.entity.Disease;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.DiseaseRepository;
import com.medguard.util.mapper.DiseaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiseaseServiceImpl implements DiseaseService {

    @Autowired
    private DiseaseRepository diseaseRepository;

    @Autowired
    private DiseaseMapper diseaseMapper;

    @Override
    public List<DiseaseResponseDto> getAll() {
        return diseaseRepository
                .findAll()
                .stream()
                .map(diseaseMapper::toResponseDto)
                .toList();
    }

    @Override
    public DiseaseResponseDto findById(Long id) {
        Disease disease = diseaseRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Disease not found, id: " + id));
        return diseaseMapper.toResponseDto(disease);
    }

    @Override
    public DiseaseResponseDto create(DiseaseRequestDto dto) {
        Disease disease = diseaseMapper.toEntity(dto);
        diseaseRepository.save(disease);
        return diseaseMapper.toResponseDto(disease);
    }

    @Override
    public void deleteById(Long id) {
        diseaseRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Disease not found, id: " + id));
        diseaseRepository.deleteById(id);
    }
}