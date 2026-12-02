package com.medguard.controller;

import com.medguard.dto.request.DiseaseRequestDto;
import com.medguard.dto.response.DiseaseResponseDto;
import com.medguard.service.DiseaseService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/diseases")
public class DiseaseController {

    @Autowired
    private DiseaseService diseaseService;

    @GetMapping
    public List<DiseaseResponseDto> getAll() {
        return diseaseService.getAll();
    }

    @GetMapping("/{id}")
    public DiseaseResponseDto findById(@Positive @PathVariable("id") Long id) {
        return diseaseService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DiseaseResponseDto create(@Validated @RequestBody DiseaseRequestDto dto) {
        return diseaseService.create(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        diseaseService.deleteById(id);
    }
}