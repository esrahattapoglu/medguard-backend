package com.medguard.controller;

import com.medguard.dto.request.ActiveIngredientRequestDto;
import com.medguard.dto.response.ActiveIngredientResponseDto;
import com.medguard.service.ActiveIngredientService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/active-ingredients")
public class ActiveIngredientController {

    @Autowired
    private ActiveIngredientService activeIngredientService;

    @GetMapping
    public List<ActiveIngredientResponseDto> getAll() {
        return activeIngredientService.getAll();
    }

    @GetMapping("/{id}")
    public ActiveIngredientResponseDto findById(@Positive @PathVariable("id") Long id) {
        return activeIngredientService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActiveIngredientResponseDto create(@Validated @RequestBody ActiveIngredientRequestDto dto) {
        return activeIngredientService.create(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        activeIngredientService.deleteById(id);
    }
}