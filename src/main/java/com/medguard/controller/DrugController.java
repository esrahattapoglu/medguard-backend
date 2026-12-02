package com.medguard.controller;

import com.medguard.dto.request.DrugPatchRequestDto;
import com.medguard.dto.request.DrugRequestDto;
import com.medguard.dto.response.DrugResponseDto;
import com.medguard.service.DrugService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/drugs")
public class DrugController {

    @Autowired
    private DrugService drugService;

    @GetMapping
    public List<DrugResponseDto> getAll() {
        return drugService.getAll();
    }

    @GetMapping("/{id}")
    public DrugResponseDto findById(@Positive @PathVariable("id") Long id) {
        return drugService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DrugResponseDto create(@Validated @RequestBody DrugRequestDto drugRequestDto) {
        return drugService.create(drugRequestDto);
    }

    @PutMapping("/{id}")
    public DrugResponseDto replaceOrCreate(@Positive @PathVariable("id") Long id,
                                           @Validated @RequestBody DrugRequestDto drugRequestDto) {
        return drugService.replaceOrCreate(id, drugRequestDto);
    }

    @PatchMapping("/{id}")
    public DrugResponseDto update(@Positive @PathVariable("id") Long id,
                                  @Validated @RequestBody DrugPatchRequestDto drugPatchRequestDto) {
        return drugService.update(id, drugPatchRequestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        drugService.deleteById(id);
    }

    @GetMapping("/search")
    public List<DrugResponseDto> searchByName(@RequestParam("name") String name) {
        return drugService.searchByName(name);
    }

    @GetMapping("/category")
    public List<DrugResponseDto> findByCategory(@RequestParam("category") String category) {
        return drugService.findByCategory(category);
    }

    @GetMapping("/page")
    public Page<DrugResponseDto> getAllPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return drugService.getAllPaged(page, size);
    }
}