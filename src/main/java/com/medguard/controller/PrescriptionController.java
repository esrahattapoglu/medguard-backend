package com.medguard.controller;

import com.medguard.dto.request.PrescriptionCheckRequestDto;
import com.medguard.dto.request.PrescriptionRequestDto;
import com.medguard.dto.response.InteractionWarningDto;
import com.medguard.dto.response.PrescriptionResponseDto;
import com.medguard.service.PrescriptionService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrescriptionResponseDto create(@Validated @RequestBody PrescriptionRequestDto dto) {
        return prescriptionService.create(dto);
    }

    @GetMapping("/{id}")
    public PrescriptionResponseDto findById(@Positive @PathVariable("id") Long id) {
        return prescriptionService.findById(id);
    }

    @GetMapping("/patient/{patientId}")
    public List<PrescriptionResponseDto> findByPatientId(
            @Positive @PathVariable("patientId") Long patientId) {
        return prescriptionService.findByPatientId(patientId);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<PrescriptionResponseDto> findByDoctorId(
            @Positive @PathVariable("doctorId") Long doctorId) {
        return prescriptionService.findByDoctorId(doctorId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id,
                           @AuthenticationPrincipal UserDetails userDetails) {
        prescriptionService.deleteById(id, userDetails.getUsername());
    }

    @PostMapping("/check")
    public List<InteractionWarningDto> check(@Validated @RequestBody PrescriptionCheckRequestDto dto) {
        return prescriptionService.check(dto);
    }

    @GetMapping("/my")
    public List<PrescriptionResponseDto> getMyPrescriptions(
            @AuthenticationPrincipal UserDetails userDetails) {
        return prescriptionService.getMyPrescriptions(userDetails.getUsername());
    }
}