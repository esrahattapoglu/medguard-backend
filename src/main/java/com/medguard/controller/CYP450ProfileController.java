package com.medguard.controller;

import com.medguard.dto.request.CYP450ProfileRequestDto;
import com.medguard.dto.response.CYP450ProfileResponseDto;
import com.medguard.service.CYP450ProfileService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cyp450")
public class CYP450ProfileController {

    @Autowired
    private CYP450ProfileService cyp450ProfileService;

    @GetMapping
    public List<CYP450ProfileResponseDto> getAll() {
        return cyp450ProfileService.getAll();
    }

    @GetMapping("/drug/{drugId}")
    public CYP450ProfileResponseDto findByDrugId(@Positive @PathVariable("drugId") Long drugId) {
        return cyp450ProfileService.findByDrugId(drugId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CYP450ProfileResponseDto create(@Validated @RequestBody CYP450ProfileRequestDto dto) {
        return cyp450ProfileService.create(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        cyp450ProfileService.deleteById(id);
    }
}