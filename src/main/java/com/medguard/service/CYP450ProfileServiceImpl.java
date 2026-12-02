package com.medguard.service;

import com.medguard.dto.request.CYP450ProfileRequestDto;
import com.medguard.dto.response.CYP450ProfileResponseDto;
import com.medguard.entity.CYP450Profile;
import com.medguard.entity.Drug;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.CYP450ProfileRepository;
import com.medguard.repository.DrugRepository;
import com.medguard.util.mapper.CYP450ProfileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CYP450ProfileServiceImpl implements CYP450ProfileService {

    @Autowired
    private CYP450ProfileRepository cyp450ProfileRepository;

    @Autowired
    private DrugRepository drugRepository;

    @Autowired
    private CYP450ProfileMapper cyp450ProfileMapper;

    @Override
    public List<CYP450ProfileResponseDto> getAll() {
        return cyp450ProfileRepository
                .findAll()
                .stream()
                .map(cyp450ProfileMapper::toResponseDto)
                .toList();
    }

    @Override
    public CYP450ProfileResponseDto findByDrugId(Long drugId) {
        CYP450Profile profile = cyp450ProfileRepository
                .findByDrugId(drugId)
                .orElseThrow(() -> new NotFoundException("CYP450 profile not found for drug id: " + drugId));
        return cyp450ProfileMapper.toResponseDto(profile);
    }

    @Override
    public CYP450ProfileResponseDto create(CYP450ProfileRequestDto dto) {

        Drug drug = drugRepository
                .findById(dto.drugId())
                .orElseThrow(() -> new NotFoundException("Drug not found, id: " + dto.drugId()));

        CYP450Profile profile = new CYP450Profile();
        profile.setDrug(drug);
        profile.setMetabolizedBy(dto.metabolizedBy());
        profile.setInhibits(dto.inhibits());
        profile.setInduces(dto.induces());

        cyp450ProfileRepository.save(profile);
        return cyp450ProfileMapper.toResponseDto(profile);
    }

    @Override
    public void deleteById(Long id) {
        cyp450ProfileRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("CYP450 profile not found, id: " + id));
        cyp450ProfileRepository.deleteById(id);
    }
}