package com.medguard.repository;

import com.medguard.entity.Doctor;
import com.medguard.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);
    Optional<Doctor> findByUserEmail(String email);

    // YENİ: hesabı belirli durumda olan doktorlar (örn. admin onayı bekleyenler)
    List<Doctor> findByUserStatus(AccountStatus status);
}