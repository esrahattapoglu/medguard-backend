package com.medguard.util.mapper;

import com.medguard.dto.request.PatientPatchRequestDto;
import com.medguard.dto.request.PatientRequestDto;
import com.medguard.dto.response.IdNameDto;
import com.medguard.dto.response.PatientResponseDto;
import com.medguard.entity.Patient;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PatientMapper {

    public PatientResponseDto toResponseDto(Patient patient) {
        return new PatientResponseDto(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getBirthDate(),
                patient.getWeight(),
                patient.getGender(),
                patient.getPhoneNumber(),
                patient.getUser() != null ? patient.getUser().getEmail() : null,
                patient.getDiseases().stream()
                        .map(d -> d.getName())
                        .collect(Collectors.toSet()),
                patient.getHerbalSupplements().stream()
                        .map(h -> h.getName())
                        .collect(Collectors.toSet()),
                // YENİ: numaralı listeler
                patient.getDiseases().stream()
                        .map(d -> new IdNameDto(d.getId(), d.getName()))
                        .collect(Collectors.toSet()),
                patient.getHerbalSupplements().stream()
                        .map(h -> new IdNameDto(h.getId(), h.getName()))
                        .collect(Collectors.toSet())
        );
    }

    public Patient toEntity(PatientRequestDto dto) {
        Patient patient = new Patient();
        patient.setFirstName(dto.firstName());
        patient.setLastName(dto.lastName());
        patient.setBirthDate(dto.birthDate());
        patient.setWeight(dto.weight());
        patient.setGender(dto.gender());
        patient.setPhoneNumber(dto.phoneNumber());
        return patient;
    }

    public void updateEntity(Patient patient, PatientPatchRequestDto dto) {
        if (dto.firstName() != null)
            patient.setFirstName(dto.firstName());
        if (dto.lastName() != null)
            patient.setLastName(dto.lastName());
        if (dto.birthDate() != null)
            patient.setBirthDate(dto.birthDate());
        if (dto.weight() != null)
            patient.setWeight(dto.weight());
        if (dto.gender() != null)
            patient.setGender(dto.gender());
        if (dto.phoneNumber() != null)
            patient.setPhoneNumber(dto.phoneNumber());
    }
}