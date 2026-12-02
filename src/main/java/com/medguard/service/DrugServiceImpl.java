package com.medguard.service;

import com.medguard.dto.request.DrugPatchRequestDto;
import com.medguard.dto.request.DrugRequestDto;
import com.medguard.dto.response.DrugResponseDto;
import com.medguard.entity.ActiveIngredient;
import com.medguard.entity.Drug;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.ActiveIngredientRepository;
import com.medguard.repository.DrugRepository;
import com.medguard.util.mapper.DrugMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DrugServiceImpl implements DrugService {

    @Autowired
    private DrugRepository drugRepository;

    @Autowired
    private ActiveIngredientRepository activeIngredientRepository;

    @Autowired
    private DrugMapper drugMapper;

    @Override
    public List<DrugResponseDto> getAll() {
        return drugRepository
                .findAll()
                .stream()
                .map(drugMapper::toResponseDto)
                .toList();
    }

    @Override
    public DrugResponseDto findById(Long id) {
        Drug drug = drugRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Drug not found, id: " + id));
        return drugMapper.toResponseDto(drug);
    }

    @Override
    public DrugResponseDto create(DrugRequestDto drugRequestDto) {

        Drug drug = drugMapper.toEntity(drugRequestDto);

        if (drugRequestDto.activeIngredientId() != null) {
            ActiveIngredient activeIngredient = activeIngredientRepository
                    .findById(drugRequestDto.activeIngredientId())
                    .orElseThrow(() -> new NotFoundException("Active ingredient not found"));
            drug.setActiveIngredient(activeIngredient);
        }

        drugRepository.save(drug);
        return drugMapper.toResponseDto(drug);
    }

    @Override
    public DrugResponseDto replaceOrCreate(Long id, DrugRequestDto drugRequestDto) {

        Drug drug = drugMapper.toEntity(drugRequestDto);

        if (drugRequestDto.activeIngredientId() != null) {
            ActiveIngredient activeIngredient = activeIngredientRepository
                    .findById(drugRequestDto.activeIngredientId())
                    .orElseThrow(() -> new NotFoundException("Active ingredient not found"));
            drug.setActiveIngredient(activeIngredient);
        }

        Optional<Drug> optionalDrug = drugRepository.findById(id);

        if (optionalDrug.isPresent()) {
            drug.setId(id);
            drugRepository.save(drug);
            return drugMapper.toResponseDto(drug);
        }

        drugRepository.save(drug);
        return drugMapper.toResponseDto(drug);
    }

    @Override
    public DrugResponseDto update(Long id, DrugPatchRequestDto drugPatchRequestDto) {

        Drug drug = drugRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Drug not found, id: " + id));

        drugMapper.updateEntity(drug, drugPatchRequestDto);

        if (drugPatchRequestDto.activeIngredientId() != null) {
            ActiveIngredient activeIngredient = activeIngredientRepository
                    .findById(drugPatchRequestDto.activeIngredientId())
                    .orElseThrow(() -> new NotFoundException("Active ingredient not found"));
            drug.setActiveIngredient(activeIngredient);
        }

        drugRepository.save(drug);
        return drugMapper.toResponseDto(drug);
    }

    @Override
    public void deleteById(Long id) {
        drugRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Drug not found, id: " + id));
        drugRepository.deleteById(id);
    }

    @Override
    public List<DrugResponseDto> searchByName(String name) {
        return drugRepository
                .searchByName(name)
                .stream()
                .map(drugMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<DrugResponseDto> findByCategory(String category) {
        return drugRepository
                .findByCategory(category)
                .stream()
                .map(drugMapper::toResponseDto)
                .toList();
    }

    @Override
    public Page<DrugResponseDto> getAllPaged(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return drugRepository.findAll(pageable)
                .map(drugMapper::toResponseDto);
    }
}