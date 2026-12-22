package com.medguard.service;

import com.medguard.dto.request.PatientPatchRequestDto;
import com.medguard.dto.request.PatientRequestDto;
import com.medguard.dto.response.PatientResponseDto;

import java.util.List;

public interface PatientService {

    List<PatientResponseDto> getAll();
    PatientResponseDto findById(Long id);
    PatientResponseDto create(PatientRequestDto dto);
    PatientResponseDto update(Long id, PatientPatchRequestDto dto);
    void deleteById(Long id);
    PatientResponseDto addDisease(Long patientId, Long diseaseId);
    PatientResponseDto removeDisease(Long patientId, Long diseaseId);
    PatientResponseDto addHerbalSupplement(Long patientId, Long herbalId);
    PatientResponseDto removeHerbalSupplement(Long patientId, Long herbalId);
    PatientResponseDto getMyProfile();
    PatientResponseDto findByEmail(String email);

    // YENİ: hastanın kendi profili
    PatientResponseDto updateMyProfile(PatientPatchRequestDto dto);
    PatientResponseDto addMyDisease(Long diseaseId);
    PatientResponseDto removeMyDisease(Long diseaseId);
    PatientResponseDto addMyHerbal(Long herbalId);
    PatientResponseDto removeMyHerbal(Long herbalId);
}