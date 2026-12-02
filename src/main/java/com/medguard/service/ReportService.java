package com.medguard.service;

import com.medguard.dto.response.DoctorReportDto;
import com.medguard.dto.response.DrugUsageReportDto;
import com.medguard.dto.response.InteractionWarningReportDto;
import com.medguard.entity.DrugInteraction;
import com.medguard.repository.DrugInteractionRepository;
import com.medguard.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private DrugInteractionRepository drugInteractionRepository;

    // En çok yazılan ilaçlar
    public List<DrugUsageReportDto> getMostPrescribedDrugs() {
        return reportRepository.getMostPrescribedDrugs();
    }

    // Doktor bazlı istatistik
    public List<DoctorReportDto> getDoctorPrescriptionStats() {
        return reportRepository.getDoctorPrescriptionStats();
    }

    // En kritik etkileşimler (MAJOR olanlar)
    public List<InteractionWarningReportDto> getMajorInteractions() {
        return drugInteractionRepository.findAll()
                .stream()
                .filter(i -> i.getSeverityLevel().name().equals("MAJOR"))
                .map(i -> new InteractionWarningReportDto(
                        i.getDrug1().getName(),
                        i.getDrug2().getName(),
                        i.getSeverityLevel().name(),
                        1L
                ))
                .collect(Collectors.toList());
    }
}