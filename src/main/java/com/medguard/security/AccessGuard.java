package com.medguard.security;

import com.medguard.entity.Doctor;
import com.medguard.exception.MedGuardException;
import com.medguard.repository.DoctorRepository;
import com.medguard.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// YENİ DOSYA: "Bu kayıt senin mi?" kontrolünü tek yerde toplar.
// Kural: ADMIN her şeyi görür. DOKTOR sadece reçete yazdığı hastaları görür.
@Component
public class AccessGuard {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    // Giriş yapan kişinin e-postası (JWT'den gelir)
    public String currentEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    // Giriş yapan kişi ADMIN mi?
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> "ADMIN".equals(a.getAuthority()));
    }

    // Giriş yapan doktorun kendi profili
    public Doctor currentDoctor() {
        return doctorRepository
                .findByUserEmail(currentEmail())
                .orElseThrow(() -> new MedGuardException(
                        "Doctor profile not found for current user.", HttpStatus.FORBIDDEN));
    }

    // Doktor bu hastaya en az bir reçete yazmadıysa 403 fırlatır
    public void checkPatientAccess(Long patientId) {
        if (isAdmin()) {
            return;
        }
        boolean linked = prescriptionRepository
                .existsByPatientIdAndDoctorUserEmail(patientId, currentEmail());
        if (!linked) {
            throw new MedGuardException(
                    "You do not have access to this patient.", HttpStatus.FORBIDDEN);
        }
    }
}