package com.medguard.controller;

import com.medguard.dto.request.DoctorPatchRequestDto;
import com.medguard.dto.request.DoctorRequestDto;
import com.medguard.dto.response.DoctorResponseDto;
import com.medguard.dto.response.PatientResponseDto;
import com.medguard.service.DoctorService;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping
    public List<DoctorResponseDto> getAll() {
        return doctorService.getAll();
    }

    @GetMapping("/{id}")
    public DoctorResponseDto findById(@Positive @PathVariable("id") Long id) {
        return doctorService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponseDto create(@Validated @RequestBody DoctorRequestDto dto) {
        return doctorService.create(dto);
    }

    @PatchMapping("/{id}")
    public DoctorResponseDto update(@Positive @PathVariable("id") Long id,
                                    @Validated @RequestBody DoctorPatchRequestDto dto) {
        return doctorService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Positive @PathVariable("id") Long id) {
        doctorService.deleteById(id);
    }

    @GetMapping("/my-patients")
    public List<PatientResponseDto> getMyPatients(
            @AuthenticationPrincipal UserDetails userDetails) {
        return doctorService.getMyPatients(userDetails.getUsername());
    }

    @GetMapping("/me")
    public DoctorResponseDto getMe(@AuthenticationPrincipal UserDetails userDetails) {
        return doctorService.findByEmail(userDetails.getUsername());
    }
}