package com.medguard.service;

import com.medguard.dto.request.ActiveIngredientRequestDto;
import com.medguard.dto.response.ActiveIngredientResponseDto;
import com.medguard.entity.ActiveIngredient;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.ActiveIngredientRepository;
import com.medguard.util.mapper.ActiveIngredientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActiveIngredientServiceImpl implements ActiveIngredientService {

    @Autowired
    private ActiveIngredientRepository activeIngredientRepository;

    @Autowired
    private ActiveIngredientMapper activeIngredientMapper;

    @Override
    public List<ActiveIngredientResponseDto> getAll() {
        return activeIngredientRepository
                .findAll()
                .stream()
                .map(activeIngredientMapper::toResponseDto)
                .toList();
    }

    @Override
    public ActiveIngredientResponseDto findById(Long id) {
        ActiveIngredient activeIngredient = activeIngredientRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Active ingredient not found, id: " + id));
        return activeIngredientMapper.toResponseDto(activeIngredient);
    }

    @Override
    public ActiveIngredientResponseDto create(ActiveIngredientRequestDto dto) {
        ActiveIngredient activeIngredient = activeIngredientMapper.toEntity(dto);
        activeIngredientRepository.save(activeIngredient);
        return activeIngredientMapper.toResponseDto(activeIngredient);
    }

    @Override
    public void deleteById(Long id) {
        activeIngredientRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Active ingredient not found, id: " + id));
        activeIngredientRepository.deleteById(id);
    }
}