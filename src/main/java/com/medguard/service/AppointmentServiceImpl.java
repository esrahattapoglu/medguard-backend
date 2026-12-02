package com.medguard.service;

import com.medguard.dto.request.AppointmentPatchRequestDto;
import com.medguard.dto.request.AppointmentRequestDto;
import com.medguard.dto.response.AppointmentResponseDto;
import com.medguard.entity.Appointment;
import com.medguard.entity.Doctor;
import com.medguard.entity.Patient;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.AppointmentRepository;
import com.medguard.repository.DoctorRepository;
import com.medguard.repository.PatientRepository;
import com.medguard.util.mapper.AppointmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Override
    public List<AppointmentResponseDto> getAll() {
        return appointmentRepository
                .findAll()
                .stream()
                .map(appointmentMapper::toResponseDto)
                .toList();
    }

    @Override
    public AppointmentResponseDto findById(Long id) {
        Appointment appointment = appointmentRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found, id: " + id));
        return appointmentMapper.toResponseDto(appointment);
    }

    @Override
    public AppointmentResponseDto create(AppointmentRequestDto dto) {

        Patient patient = patientRepository
                .findById(dto.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + dto.patientId()));

        Doctor doctor = doctorRepository
                .findById(dto.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor not found, id: " + dto.doctorId()));

        Appointment appointment = appointmentMapper.toEntity(dto);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);

        appointmentRepository.save(appointment);
        return appointmentMapper.toResponseDto(appointment);
    }

    @Override
    public AppointmentResponseDto update(Long id, AppointmentPatchRequestDto dto) {

        Appointment appointment = appointmentRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found, id: " + id));

        appointmentMapper.updateEntity(appointment, dto);
        appointmentRepository.save(appointment);
        return appointmentMapper.toResponseDto(appointment);
    }

    @Override
    public void deleteById(Long id) {
        appointmentRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found, id: " + id));
        appointmentRepository.deleteById(id);
    }

    @Override
    public List<AppointmentResponseDto> findByPatientId(Long patientId) {
        return appointmentRepository
                .findByPatientId(patientId)
                .stream()
                .map(appointmentMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<AppointmentResponseDto> findByDoctorId(Long doctorId) {
        return appointmentRepository
                .findByDoctorId(doctorId)
                .stream()
                .map(appointmentMapper::toResponseDto)
                .toList();
    }
}