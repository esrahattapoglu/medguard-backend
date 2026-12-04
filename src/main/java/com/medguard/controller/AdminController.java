package com.medguard.controller;

import com.medguard.dto.response.PendingDoctorResponseDto;
import com.medguard.service.AdminService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Sadece ADMIN erişebilir (SecurityConfig'teki /admin/** kuralı)
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/doctors/pending")
    public List<PendingDoctorResponseDto> getPendingDoctors() {
        return adminService.getPendingDoctors();
    }

    @PatchMapping("/users/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(@Positive @PathVariable("id") Long userId) {
        adminService.approveUser(userId);
    }

    @PatchMapping("/users/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@Positive @PathVariable("id") Long userId) {
        adminService.rejectUser(userId);
    }
}