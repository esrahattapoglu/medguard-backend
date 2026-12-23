package com.medguard.repository;

import com.medguard.entity.Patient;
import com.medguard.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByPatientId(Long patientId);
    List<Prescription> findByDoctorId(Long doctorId);

    // DEĞİŞTİ: sadece AKTİF reçetelerdeki ilaçlar.
    // İptal edilenler ve süresi dolanlar artık "hâlâ kullanıyor" sayılmıyor.
    // (status boşsa eski kayıttır, aktif sayılır)
    @Query("""
        SELECT DISTINCT pi.drug FROM PrescriptionItem pi
        WHERE pi.prescription.patient.id = :patientId
          AND (pi.prescription.status IS NULL
               OR pi.prescription.status = com.medguard.enums.PrescriptionStatus.ACTIVE)
          AND (pi.prescription.endDate IS NULL
               OR pi.prescription.endDate >= CURRENT_DATE)
    """)
    List<com.medguard.entity.Drug> findActiveDrugsByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT DISTINCT p.patient FROM Prescription p WHERE p.doctor.user.email = :email")
    List<Patient> findPatientsByDoctorEmail(@Param("email") String email);

    @Query("SELECT p FROM Prescription p WHERE p.patient.user.email = :email")
    List<Prescription> findByPatientEmail(@Param("email") String email);

    // YENİ: bu doktor bu hastaya hiç reçete yazmış mı? (doktor-hasta bağı)
    boolean existsByPatientIdAndDoctorUserEmail(Long patientId, String email);
}