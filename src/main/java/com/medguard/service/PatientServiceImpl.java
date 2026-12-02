package com.medguard.service;

import com.medguard.dto.request.PatientPatchRequestDto;
import com.medguard.dto.request.PatientRequestDto;
import com.medguard.dto.response.PatientResponseDto;
import com.medguard.entity.Disease;
import com.medguard.entity.HerbalSupplement;
import com.medguard.entity.Patient;
import com.medguard.entity.User;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.DiseaseRepository;
import com.medguard.repository.HerbalSupplementRepository;
import com.medguard.repository.PatientRepository;
import com.medguard.repository.UserRepository;
import com.medguard.util.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DiseaseRepository diseaseRepository;

    @Autowired
    private HerbalSupplementRepository herbalSupplementRepository;

    @Autowired
    private PatientMapper patientMapper;

    @Override
    public List<PatientResponseDto> getAll() {
        return patientRepository
                .findAll()
                .stream()
                .map(patientMapper::toResponseDto)
                .toList();
    }

    @Override
    public PatientResponseDto findById(Long id) {
        Patient patient = patientRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + id));
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto create(PatientRequestDto dto) {

        Patient patient = patientMapper.toEntity(dto);

        if (dto.userId() != null) {
            User user = userRepository
                    .findById(dto.userId())
                    .orElseThrow(() -> new NotFoundException("User not found, id: " + dto.userId()));
            patient.setUser(user);
        }

        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto update(Long id, PatientPatchRequestDto dto) {

        Patient patient = patientRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + id));

        patientMapper.updateEntity(patient, dto);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public void deleteById(Long id) {
        patientRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + id));
        patientRepository.deleteById(id);
    }

    @Override
    public PatientResponseDto addDisease(Long patientId, Long diseaseId) {

        Patient patient = patientRepository
                .findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + patientId));

        Disease disease = diseaseRepository
                .findById(diseaseId)
                .orElseThrow(() -> new NotFoundException("Disease not found, id: " + diseaseId));

        patient.addDisease(disease);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto removeDisease(Long patientId, Long diseaseId) {

        Patient patient = patientRepository
                .findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + patientId));

        Disease disease = diseaseRepository
                .findById(diseaseId)
                .orElseThrow(() -> new NotFoundException("Disease not found, id: " + diseaseId));

        patient.removeDisease(disease);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto addHerbalSupplement(Long patientId, Long herbalId) {

        Patient patient = patientRepository
                .findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + patientId));

        HerbalSupplement herbal = herbalSupplementRepository
                .findById(herbalId)
                .orElseThrow(() -> new NotFoundException("Herbal supplement not found, id: " + herbalId));

        patient.addHerbalSupplement(herbal);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto removeHerbalSupplement(Long patientId, Long herbalId) {

        Patient patient = patientRepository
                .findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + patientId));

        HerbalSupplement herbal = herbalSupplementRepository
                .findById(herbalId)
                .orElseThrow(() -> new NotFoundException("Herbal supplement not found, id: " + herbalId));

        patient.removeHerbalSupplement(herbal);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        Patient patient = patientRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("Patient profile not found for current user"));

        return patientMapper.toResponseDto(patient);
    }

}