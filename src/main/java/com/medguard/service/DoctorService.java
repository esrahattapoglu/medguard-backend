package com.medguard.service;

import com.medguard.dto.request.DoctorPatchRequestDto;
import com.medguard.dto.request.DoctorRequestDto;
import com.medguard.dto.response.DoctorResponseDto;
import com.medguard.dto.response.PatientResponseDto;

import java.util.List;

public interface DoctorService {

    List<DoctorResponseDto> getAll();
    DoctorResponseDto findById(Long id);
    DoctorResponseDto create(DoctorRequestDto dto);
    DoctorResponseDto update(Long id, DoctorPatchRequestDto dto);
    void deleteById(Long id);
    List<PatientResponseDto> getMyPatients(String email);
    DoctorResponseDto findByEmail(String email);
}