package com.medguard.service;

import com.medguard.dto.response.PendingDoctorResponseDto;

import java.util.List;

public interface AdminService {

    List<PendingDoctorResponseDto> getPendingDoctors();

    void approveUser(Long userId);

    void rejectUser(Long userId);
}