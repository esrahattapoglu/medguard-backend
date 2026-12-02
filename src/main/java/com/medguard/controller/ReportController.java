package com.medguard.controller;

import com.medguard.dto.response.DoctorReportDto;
import com.medguard.dto.response.DrugUsageReportDto;
import com.medguard.dto.response.InteractionWarningReportDto;
import com.medguard.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/most-prescribed")
    public List<DrugUsageReportDto> getMostPrescribedDrugs() {
        return reportService.getMostPrescribedDrugs();
    }

    @GetMapping("/doctors")
    public List<DoctorReportDto> getDoctorPrescriptionStats() {
        return reportService.getDoctorPrescriptionStats();
    }

    @GetMapping("/major-interactions")
    public List<InteractionWarningReportDto> getMajorInteractions() {
        return reportService.getMajorInteractions();
    }
}