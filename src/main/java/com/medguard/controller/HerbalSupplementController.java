package com.medguard.controller;

import com.medguard.dto.request.HerbalSupplementRequestDto;
import com.medguard.dto.response.HerbalSupplementResponseDto;
import com.medguard.service.HerbalSupplementService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/herbals")
public class HerbalSupplementController {

    @Autowired
    private HerbalSupplementService herbalSupplementService;

    @GetMapping
    public List<HerbalSupplementResponseDto> getAll() {
        return herbalSupplementService.getAll();
    }

    @GetMapping("/{id}")
    public HerbalSupplementResponseDto findById(@Positive @PathVariable("id") Long id) {
        return herbalSupplementService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HerbalSupplementResponseDto create(@Validated @RequestBody HerbalSupplementRequestDto dto) {
        return herbalSupplementService.create(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        herbalSupplementService.deleteById(id);
    }
}