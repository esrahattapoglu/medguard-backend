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

    @Query("""
        SELECT DISTINCT pi.drug FROM PrescriptionItem pi
        WHERE pi.prescription.patient.id = :patientId
    """)
    List<com.medguard.entity.Drug> findActiveDrugsByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT DISTINCT p.patient FROM Prescription p WHERE p.doctor.user.email = :email")
    List<Patient> findPatientsByDoctorEmail(@Param("email") String email);

    @Query("SELECT p FROM Prescription p WHERE p.patient.user.email = :email")
    List<Prescription> findByPatientEmail(@Param("email") String email);

    // YENİ: bu doktor bu hastaya hiç reçete yazmış mı? (doktor-hasta bağı)
    boolean existsByPatientIdAndDoctorUserEmail(Long patientId, String email);
}