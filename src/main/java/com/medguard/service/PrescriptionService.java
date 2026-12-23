package com.medguard.service;

import com.medguard.dto.request.PrescriptionCheckRequestDto;
import com.medguard.dto.request.PrescriptionRequestDto;
import com.medguard.dto.response.InteractionWarningDto;
import com.medguard.dto.response.PrescriptionResponseDto;

import java.util.List;

public interface PrescriptionService {

    PrescriptionResponseDto create(PrescriptionRequestDto dto);
    PrescriptionResponseDto findById(Long id);
    List<PrescriptionResponseDto> findByPatientId(Long patientId);
    List<PrescriptionResponseDto> findByDoctorId(Long doctorId);
    // DEĞİŞTİ: silme yerine iptal (gerekçeyle)
    PrescriptionResponseDto cancel(Long id, String email, String reason);
    List<InteractionWarningDto> check(PrescriptionCheckRequestDto dto);
    List<PrescriptionResponseDto> getMyPrescriptions(String email);
}