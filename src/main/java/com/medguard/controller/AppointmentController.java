package com.medguard.controller;

import com.medguard.dto.request.AppointmentPatchRequestDto;
import com.medguard.dto.request.AppointmentRequestDto;
import com.medguard.dto.response.AppointmentResponseDto;
import com.medguard.service.AppointmentService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public List<AppointmentResponseDto> getAll() {
        return appointmentService.getAll();
    }

    @GetMapping("/{id}")
    public AppointmentResponseDto findById(@Positive @PathVariable("id") Long id) {
        return appointmentService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponseDto create(@Validated @RequestBody AppointmentRequestDto dto) {
        return appointmentService.create(dto);
    }

    @PatchMapping("/{id}")
    public AppointmentResponseDto update(@Positive @PathVariable("id") Long id,
                                         @Validated @RequestBody AppointmentPatchRequestDto dto) {
        return appointmentService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        appointmentService.deleteById(id);
    }

    @GetMapping("/patient/{patientId}")
    public List<AppointmentResponseDto> findByPatientId(@Positive @PathVariable("patientId") Long patientId) {
        return appointmentService.findByPatientId(patientId);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<AppointmentResponseDto> findByDoctorId(@Positive @PathVariable("doctorId") Long doctorId) {
        return appointmentService.findByDoctorId(doctorId);
    }
}