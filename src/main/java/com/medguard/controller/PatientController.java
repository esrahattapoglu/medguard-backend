package com.medguard.controller;

import com.medguard.dto.request.PatientPatchRequestDto;
import com.medguard.dto.request.PatientRequestDto;
import com.medguard.dto.response.PatientResponseDto;
import com.medguard.service.PatientService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @GetMapping("/me")
    public PatientResponseDto getMyProfile() {
        return patientService.getMyProfile();
    }

    // YENİ: hasta kendi profilini günceller (doğum tarihi, kilo, cinsiyet, telefon)
    @PatchMapping("/me")
    public PatientResponseDto updateMyProfile(@Validated @RequestBody PatientPatchRequestDto dto) {
        return patientService.updateMyProfile(dto);
    }

    // YENİ: hasta kendi hastalıklarını ekler / çıkarır
    @PatchMapping("/me/diseases/{diseaseId}")
    public PatientResponseDto addMyDisease(@Positive @PathVariable("diseaseId") Long diseaseId) {
        return patientService.addMyDisease(diseaseId);
    }

    @DeleteMapping("/me/diseases/{diseaseId}")
    public PatientResponseDto removeMyDisease(@Positive @PathVariable("diseaseId") Long diseaseId) {
        return patientService.removeMyDisease(diseaseId);
    }

    // YENİ: hasta kullandığı bitkisel takviyeleri ekler / çıkarır
    @PatchMapping("/me/herbals/{herbalId}")
    public PatientResponseDto addMyHerbal(@Positive @PathVariable("herbalId") Long herbalId) {
        return patientService.addMyHerbal(herbalId);
    }

    @DeleteMapping("/me/herbals/{herbalId}")
    public PatientResponseDto removeMyHerbal(@Positive @PathVariable("herbalId") Long herbalId) {
        return patientService.removeMyHerbal(herbalId);
    }

    // YENİ: doktor yeni hastasını e-postasıyla bulur (tam eşleşme, liste dönmez)
    @GetMapping("/search")
    public PatientResponseDto findByEmail(@RequestParam("email") String email) {
        return patientService.findByEmail(email);
    }

    @GetMapping
    public List<PatientResponseDto> getAll() {
        return patientService.getAll();
    }

    @GetMapping("/{id}")
    public PatientResponseDto findById(@Positive @PathVariable("id") Long id) {
        return patientService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponseDto create(@Validated @RequestBody PatientRequestDto dto) {
        return patientService.create(dto);
    }

    @PatchMapping("/{id}")
    public PatientResponseDto update(@Positive @PathVariable("id") Long id,
                                     @Validated @RequestBody PatientPatchRequestDto dto) {
        return patientService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        patientService.deleteById(id);
    }

    @PatchMapping("/{patientId}/diseases/{diseaseId}")
    public PatientResponseDto addDisease(@Positive @PathVariable("patientId") Long patientId,
                                         @Positive @PathVariable("diseaseId") Long diseaseId) {
        return patientService.addDisease(patientId, diseaseId);
    }

    @DeleteMapping("/{patientId}/diseases/{diseaseId}")
    public PatientResponseDto removeDisease(@Positive @PathVariable("patientId") Long patientId,
                                            @Positive @PathVariable("diseaseId") Long diseaseId) {
        return patientService.removeDisease(patientId, diseaseId);
    }

    @PatchMapping("/{patientId}/herbals/{herbalId}")
    public PatientResponseDto addHerbalSupplement(@Positive @PathVariable("patientId") Long patientId,
                                                  @Positive @PathVariable("herbalId") Long herbalId) {
        return patientService.addHerbalSupplement(patientId, herbalId);
    }

    @DeleteMapping("/{patientId}/herbals/{herbalId}")
    public PatientResponseDto removeHerbalSupplement(@Positive @PathVariable("patientId") Long patientId,
                                                     @Positive @PathVariable("herbalId") Long herbalId) {
        return patientService.removeHerbalSupplement(patientId, herbalId);
    }
}