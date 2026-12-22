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
import com.medguard.repository.PrescriptionRepository;
import com.medguard.repository.UserRepository;
import com.medguard.security.AccessGuard;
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

    // YENİ: doktorun kendi hastalarını bulmak için
    @Autowired
    private PrescriptionRepository prescriptionRepository;

    // YENİ: "bu hasta senin mi?" kontrolü
    @Autowired
    private AccessGuard accessGuard;

    @Override
    public List<PatientResponseDto> getAll() {
        // DEĞİŞTİ: admin tüm hastaları görür, doktor sadece reçete yazdığı hastaları
        List<Patient> patients = accessGuard.isAdmin()
                ? patientRepository.findAll()
                : prescriptionRepository.findPatientsByDoctorEmail(accessGuard.currentEmail());
        return patients
                .stream()
                .map(patientMapper::toResponseDto)
                .toList();
    }

    @Override
    public PatientResponseDto findById(Long id) {
        accessGuard.checkPatientAccess(id); // YENİ
        Patient patient = patientRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + id));
        return patientMapper.toResponseDto(patient);
    }

    // YENİ: e-postayla tek hasta bul (doktorun ilk reçeteden önce hastayı seçmesi için)
    @Override
    public PatientResponseDto findByEmail(String email) {
        Patient patient = patientRepository
                .findByUserEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new NotFoundException("No patient found with this email."));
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
        accessGuard.checkPatientAccess(id); // YENİ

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
        accessGuard.checkPatientAccess(patientId); // YENİ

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
        accessGuard.checkPatientAccess(patientId); // YENİ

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
        accessGuard.checkPatientAccess(patientId); // YENİ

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
        accessGuard.checkPatientAccess(patientId); // YENİ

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

    // ---------- YENİ: hastanın kendi profili ----------
    // Hasta sadece kendi kaydını değiştirebilir; hangi hasta olduğu token'dan bulunur,
    // istekte hasta numarası yok. Bu yüzden başkasının kaydına dokunamaz.

    private Patient currentPatient() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        return patientRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("Patient profile not found for current user"));
    }

    @Override
    public PatientResponseDto updateMyProfile(PatientPatchRequestDto dto) {
        Patient patient = currentPatient();
        patientMapper.updateEntity(patient, dto);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto addMyDisease(Long diseaseId) {
        Patient patient = currentPatient();
        Disease disease = diseaseRepository
                .findById(diseaseId)
                .orElseThrow(() -> new NotFoundException("Disease not found, id: " + diseaseId));
        patient.addDisease(disease);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto removeMyDisease(Long diseaseId) {
        Patient patient = currentPatient();
        Disease disease = diseaseRepository
                .findById(diseaseId)
                .orElseThrow(() -> new NotFoundException("Disease not found, id: " + diseaseId));
        patient.removeDisease(disease);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto addMyHerbal(Long herbalId) {
        Patient patient = currentPatient();
        HerbalSupplement herbal = herbalSupplementRepository
                .findById(herbalId)
                .orElseThrow(() -> new NotFoundException("Herbal supplement not found, id: " + herbalId));
        patient.addHerbalSupplement(herbal);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

    @Override
    public PatientResponseDto removeMyHerbal(Long herbalId) {
        Patient patient = currentPatient();
        HerbalSupplement herbal = herbalSupplementRepository
                .findById(herbalId)
                .orElseThrow(() -> new NotFoundException("Herbal supplement not found, id: " + herbalId));
        patient.removeHerbalSupplement(herbal);
        patientRepository.save(patient);
        return patientMapper.toResponseDto(patient);
    }

}