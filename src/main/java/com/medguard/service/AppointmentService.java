package com.medguard.service;

import com.medguard.dto.request.AppointmentPatchRequestDto;
import com.medguard.dto.request.AppointmentRequestDto;
import com.medguard.dto.response.AppointmentResponseDto;

import java.util.List;

public interface AppointmentService {

    List<AppointmentResponseDto> getAll();
    AppointmentResponseDto findById(Long id);
    AppointmentResponseDto create(AppointmentRequestDto dto);
    AppointmentResponseDto update(Long id, AppointmentPatchRequestDto dto);
    void deleteById(Long id);
    List<AppointmentResponseDto> findByPatientId(Long patientId);
    List<AppointmentResponseDto> findByDoctorId(Long doctorId);
}