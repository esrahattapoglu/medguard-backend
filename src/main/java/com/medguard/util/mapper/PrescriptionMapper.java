package com.medguard.util.mapper;

import com.medguard.dto.response.InteractionWarningDto;
import com.medguard.dto.response.PrescriptionItemResponseDto;
import com.medguard.dto.response.PrescriptionResponseDto;
import com.medguard.entity.Prescription;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PrescriptionMapper {

    public PrescriptionResponseDto toResponseDto(Prescription prescription,
                                                 List<InteractionWarningDto> warnings) {
        return new PrescriptionResponseDto(
                prescription.getId(),
                prescription.getCreatedAt(),
                prescription.getNotes(),
                prescription.getOverrideReason(),
                prescription.getPatient().getFirstName() + " " +
                        prescription.getPatient().getLastName(),
                prescription.getDoctor().getFirstName() + " " +
                        prescription.getDoctor().getLastName(),
                prescription.getItems().stream()
                        .map(item -> new PrescriptionItemResponseDto(
                                item.getDrug().getName(),
                                item.getDosage(),
                                item.getFrequency(),
                                item.getInstructions()
                        ))
                        .collect(Collectors.toList()),
                warnings,
                // YENİ: bugünkü gerçek durum + süre + iptal bilgileri
                prescription.getEffectiveStatus(),
                prescription.getEndDate(),
                prescription.getCancelledAt(),
                prescription.getCancelledBy(),
                prescription.getCancelReason()
        );
    }
}