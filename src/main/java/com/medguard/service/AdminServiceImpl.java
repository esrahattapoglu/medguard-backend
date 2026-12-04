package com.medguard.service;

import com.medguard.dto.response.PendingDoctorResponseDto;
import com.medguard.entity.Doctor;
import com.medguard.entity.User;
import com.medguard.enums.AccountStatus;
import com.medguard.exception.MedGuardException;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.DoctorRepository;
import com.medguard.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminServiceImpl.class);

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<PendingDoctorResponseDto> getPendingDoctors() {
        return doctorRepository.findByUserStatus(AccountStatus.PENDING)
                .stream()
                .map(this::toPendingDto)
                .toList();
    }

    @Override
    @Transactional
    public void approveUser(Long userId) {
        changeStatus(userId, AccountStatus.ACTIVE);
    }

    @Override
    @Transactional
    public void rejectUser(Long userId) {
        changeStatus(userId, AccountStatus.REJECTED);
    }

    // Sadece onay bekleyen (PENDING) bir hesabın durumu değiştirilebilir.
    // Böylece admin yanlışlıkla aktif bir hesabı reddedemez ya da aynı işlemi iki kez yapamaz.
    private void changeStatus(Long userId, AccountStatus newStatus) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        if (user.getStatus() != AccountStatus.PENDING) {
            throw new MedGuardException("Only accounts awaiting approval can be approved or rejected.",
                    HttpStatus.CONFLICT);
        }

        user.setStatus(newStatus);
        userRepository.save(user);
        log.info("Admin changed account status: userId={}, newStatus={}", userId, newStatus);
    }

    private PendingDoctorResponseDto toPendingDto(Doctor doctor) {
        return new PendingDoctorResponseDto(
                doctor.getId(),
                doctor.getUser().getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getUser().getEmail(),
                doctor.getSpecialization()
        );
    }
}