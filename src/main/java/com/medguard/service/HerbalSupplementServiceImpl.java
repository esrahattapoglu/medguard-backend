package com.medguard.service;

import com.medguard.dto.request.HerbalSupplementRequestDto;
import com.medguard.dto.response.HerbalSupplementResponseDto;
import com.medguard.entity.HerbalSupplement;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.HerbalSupplementRepository;
import com.medguard.util.mapper.HerbalSupplementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class HerbalSupplementServiceImpl implements HerbalSupplementService {

    @Autowired
    private HerbalSupplementRepository herbalSupplementRepository;

    @Autowired
    private HerbalSupplementMapper herbalSupplementMapper;

    @Override
    public List<HerbalSupplementResponseDto> getAll() {
        return herbalSupplementRepository
                .findAll()
                .stream()
                .map(herbalSupplementMapper::toResponseDto)
                .toList();
    }

    @Override
    public HerbalSupplementResponseDto findById(Long id) {
        HerbalSupplement herbal = herbalSupplementRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Herbal supplement not found, id: " + id));
        return herbalSupplementMapper.toResponseDto(herbal);
    }

    @Override
    public HerbalSupplementResponseDto create(HerbalSupplementRequestDto dto) {
        HerbalSupplement herbal = herbalSupplementMapper.toEntity(dto);
        herbalSupplementRepository.save(herbal);
        return herbalSupplementMapper.toResponseDto(herbal);
    }

    @Override
    public void deleteById(Long id) {
        herbalSupplementRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Herbal supplement not found, id: " + id));
        herbalSupplementRepository.deleteById(id);
    }
}