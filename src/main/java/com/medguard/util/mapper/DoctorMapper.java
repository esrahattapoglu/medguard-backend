package com.medguard.util.mapper;

import com.medguard.dto.request.DoctorPatchRequestDto;
import com.medguard.dto.request.DoctorRequestDto;
import com.medguard.dto.response.DoctorResponseDto;
import com.medguard.entity.Doctor;
import org.springframework.stereotype.Component;

@Component
public class DoctorMapper {

    public DoctorResponseDto toResponseDto(Doctor doctor) {
        return new DoctorResponseDto(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getSpecialization(),
                doctor.getPhoneNumber(),
                doctor.getUser() != null ? doctor.getUser().getEmail() : null
        );
    }

    public Doctor toEntity(DoctorRequestDto dto) {
        Doctor doctor = new Doctor();
        doctor.setFirstName(dto.firstName());
        doctor.setLastName(dto.lastName());
        doctor.setSpecialization(dto.specialization());
        doctor.setPhoneNumber(dto.phoneNumber());
        return doctor;
    }

    public void updateEntity(Doctor doctor, DoctorPatchRequestDto dto) {
        if (dto.firstName() != null)
            doctor.setFirstName(dto.firstName());
        if (dto.lastName() != null)
            doctor.setLastName(dto.lastName());
        if (dto.specialization() != null)
            doctor.setSpecialization(dto.specialization());
        if (dto.phoneNumber() != null)
            doctor.setPhoneNumber(dto.phoneNumber());
    }
}