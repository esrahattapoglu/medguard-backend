package com.medguard.repository;

import com.medguard.dto.response.DrugUsageReportDto;
import com.medguard.dto.response.DoctorReportDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.medguard.entity.Prescription;

import java.util.List;

public interface ReportRepository extends JpaRepository<Prescription, Long> {

    // En çok yazılan ilaçlar
    @Query("""
        SELECT new com.medguard.dto.response.DrugUsageReportDto(
            pi.drug.name, COUNT(pi.drug.name)
        )
        FROM PrescriptionItem pi
        GROUP BY pi.drug.name
        ORDER BY COUNT(pi.drug.name) DESC
    """)
    List<DrugUsageReportDto> getMostPrescribedDrugs();

    // Doktor bazlı reçete sayısı
    @Query("""
        SELECT new com.medguard.dto.response.DoctorReportDto(
            p.doctor.firstName, p.doctor.lastName, COUNT(p)
        )
        FROM Prescription p
        GROUP BY p.doctor.firstName, p.doctor.lastName
        ORDER BY COUNT(p) DESC
    """)
    List<DoctorReportDto> getDoctorPrescriptionStats();
}