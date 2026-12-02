package com.medguard.service;

import com.medguard.dto.request.DoctorPatchRequestDto;
import com.medguard.dto.request.DoctorRequestDto;
import com.medguard.dto.response.DoctorResponseDto;
import com.medguard.dto.response.PatientResponseDto;
import com.medguard.entity.Doctor;
import com.medguard.entity.User;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.DoctorRepository;
import com.medguard.repository.PrescriptionRepository;
import com.medguard.repository.UserRepository;
import com.medguard.util.mapper.DoctorMapper;
import com.medguard.util.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Override
    public List<DoctorResponseDto> getAll() {
        return doctorRepository
                .findAll()
                .stream()
                .map(doctorMapper::toResponseDto)
                .toList();
    }

    @Override
    public DoctorResponseDto findById(Long id) {
        Doctor doctor = doctorRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor not found, id: " + id));
        return doctorMapper.toResponseDto(doctor);
    }

    @Override
    public DoctorResponseDto create(DoctorRequestDto dto) {

        Doctor doctor = doctorMapper.toEntity(dto);

        if (dto.userId() != null) {
            User user = userRepository
                    .findById(dto.userId())
                    .orElseThrow(() -> new NotFoundException("User not found, id: " + dto.userId()));
            doctor.setUser(user);
        }

        doctorRepository.save(doctor);
        return doctorMapper.toResponseDto(doctor);
    }

    @Override
    public DoctorResponseDto update(Long id, DoctorPatchRequestDto dto) {

        Doctor doctor = doctorRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor not found, id: " + id));

        doctorMapper.updateEntity(doctor, dto);
        doctorRepository.save(doctor);
        return doctorMapper.toResponseDto(doctor);
    }

    @Override
    public void deleteById(Long id) {
        doctorRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor not found, id: " + id));
        doctorRepository.deleteById(id);
    }

    @Override
    public List<PatientResponseDto> getMyPatients(String email) {
        return prescriptionRepository
                .findPatientsByDoctorEmail(email)
                .stream()
                .map(patientMapper::toResponseDto)
                .toList();
    }
    @Override
    public DoctorResponseDto findByEmail(String email) {
        Doctor doctor = doctorRepository
                .findByUserEmail(email)
                .orElseThrow(() -> new NotFoundException("Doctor not found"));
        return doctorMapper.toResponseDto(doctor);
    }
}