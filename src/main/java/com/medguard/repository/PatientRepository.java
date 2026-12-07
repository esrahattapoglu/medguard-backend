package com.medguard.repository;

import com.medguard.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUserId(Long userId);

    // YENİ: doktorun hastayı e-postasıyla bulması için (büyük/küçük harf fark etmez)
    Optional<Patient> findByUserEmailIgnoreCase(String email);
}