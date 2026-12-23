package com.medguard.service;

import com.medguard.dto.request.PrescriptionCheckRequestDto;
import com.medguard.dto.request.PrescriptionItemRequestDto;
import com.medguard.dto.request.PrescriptionRequestDto;
import com.medguard.dto.response.InteractionWarningDto;
import com.medguard.dto.response.PrescriptionResponseDto;
import com.medguard.entity.*;
import com.medguard.enums.PrescriptionStatus;
import com.medguard.enums.SeverityLevel;
import com.medguard.exception.MedGuardException;
import com.medguard.exception.NotFoundException;
import com.medguard.exception.UnauthorizedException;
import com.medguard.repository.*;
import com.medguard.security.AccessGuard;
import com.medguard.util.mapper.PrescriptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PrescriptionServiceImpl implements PrescriptionService {

    private static final Logger log = LoggerFactory.getLogger(PrescriptionServiceImpl.class);

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DrugRepository drugRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InteractionCheckService interactionCheckService;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    // YENİ: "bu kayıt senin mi?" kontrolü
    @Autowired
    private AccessGuard accessGuard;

    @Override
    public PrescriptionResponseDto create(PrescriptionRequestDto dto) {

        Patient patient = patientRepository
                .findById(dto.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + dto.patientId()));

        // DEĞİŞTİ: doktor artık istekten değil, giriş yapan kişiden alınıyor.
        // Böylece bir doktor başka bir doktor adına reçete yazamaz. (Admin istekteki doktoru kullanır.)
        Doctor doctor = accessGuard.isAdmin()
                ? doctorRepository
                .findById(dto.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor not found, id: " + dto.doctorId()))
                : accessGuard.currentDoctor();

        List<Drug> drugs = new ArrayList<>();
        for (PrescriptionItemRequestDto itemDto : dto.items()) {
            Drug drug = drugRepository
                    .findById(itemDto.drugId())
                    .orElseThrow(() -> new NotFoundException("Drug not found, id: " + itemDto.drugId()));
            drugs.add(drug);
        }

        List<InteractionWarningDto> warnings = interactionCheckService.checkAll(drugs, patient);

        // YENİ: ciddi (MAJOR) etkileşim varsa gerekçe zorunlu.
        // Ekran zaten engelliyor; bu kontrol ekranı atlayıp doğrudan gelen istekleri de durdurur.
        boolean hasMajor = warnings.stream()
                .anyMatch(w -> w.severity() == SeverityLevel.MAJOR);
        if (hasMajor && (dto.overrideReason() == null || dto.overrideReason().isBlank())) {
            throw new MedGuardException(
                    "An override reason is required for major interactions.", HttpStatus.BAD_REQUEST);
        }

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setCreatedAt(LocalDateTime.now());
        prescription.setNotes(dto.notes());
        prescription.setOverrideReason(dto.overrideReason());

        // YENİ: yeni reçete aktif başlar; süre verildiyse son günü hesaplanır
        // (7 gün = bugün dahil 7 gün, yani son gün bugün + 6)
        prescription.setStatus(PrescriptionStatus.ACTIVE);
        if (dto.durationDays() != null) {
            prescription.setEndDate(LocalDate.now().plusDays(dto.durationDays() - 1));
        }

        prescriptionRepository.save(prescription);

        for (int i = 0; i < drugs.size(); i++) {
            PrescriptionItemRequestDto itemDto = dto.items().get(i);
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescription(prescription);
            item.setDrug(drugs.get(i));
            item.setDosage(itemDto.dosage());
            item.setFrequency(itemDto.frequency());
            item.setInstructions(itemDto.instructions());
            prescription.addItem(item);
        }

        prescriptionRepository.save(prescription);

        log.info("Prescription created: id={}, doctor={}, patient={}, warnings={}",
                prescription.getId(),
                doctor.getFirstName() + " " + doctor.getLastName(),
                patient.getFirstName() + " " + patient.getLastName(),
                warnings.size());

        if (dto.overrideReason() != null) {
            log.warn("Prescription override: id={}, doctor={}, reason={}",
                    prescription.getId(),
                    doctor.getFirstName() + " " + doctor.getLastName(),
                    dto.overrideReason());
        }

        return prescriptionMapper.toResponseDto(prescription, warnings);
    }

    @Override
    public PrescriptionResponseDto findById(Long id) {
        Prescription prescription = prescriptionRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Prescription not found, id: " + id));
        accessGuard.checkPatientAccess(prescription.getPatient().getId()); // YENİ
        return prescriptionMapper.toResponseDto(prescription, new ArrayList<>());
    }

    @Override
    public List<PrescriptionResponseDto> findByPatientId(Long patientId) {
        accessGuard.checkPatientAccess(patientId); // YENİ
        return prescriptionRepository
                .findByPatientId(patientId)
                .stream()
                .map(p -> prescriptionMapper.toResponseDto(p, new ArrayList<>()))
                .toList();
    }

    @Override
    public List<PrescriptionResponseDto> findByDoctorId(Long doctorId) {
        // YENİ: doktor sadece kendi reçete listesini görebilir
        if (!accessGuard.isAdmin() && !accessGuard.currentDoctor().getId().equals(doctorId)) {
            throw new MedGuardException("You can only view your own prescriptions.", HttpStatus.FORBIDDEN);
        }
        return prescriptionRepository
                .findByDoctorId(doctorId)
                .stream()
                .map(p -> prescriptionMapper.toResponseDto(p, new ArrayList<>()))
                .toList();
    }

    // DEĞİŞTİ: reçete artık SİLİNMİYOR, İPTAL ediliyor.
    // Kayıt veritabanında kalır; kim, ne zaman ve neden iptal ettiği saklanır.
    @Override
    public PrescriptionResponseDto cancel(Long id, String email, String reason) {

        Prescription prescription = prescriptionRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Prescription not found, id: " + id));

        String prescriptionDoctorEmail = prescription.getDoctor().getUser() != null
                ? prescription.getDoctor().getUser().getEmail()
                : null;

        // Sadece reçeteyi yazan doktor (veya admin) iptal edebilir
        if (!accessGuard.isAdmin()
                && (prescriptionDoctorEmail == null || !prescriptionDoctorEmail.equals(email))) {
            throw new MedGuardException(
                    "You can only cancel your own prescriptions.", HttpStatus.FORBIDDEN);
        }

        // Zaten iptal edilmiş reçete tekrar iptal edilemez
        if (prescription.getEffectiveStatus() == PrescriptionStatus.CANCELLED) {
            throw new MedGuardException(
                    "This prescription is already cancelled.", HttpStatus.CONFLICT);
        }

        prescription.setStatus(PrescriptionStatus.CANCELLED);
        prescription.setCancelledAt(LocalDateTime.now());
        prescription.setCancelledBy(email);
        prescription.setCancelReason(reason.trim());
        prescriptionRepository.save(prescription);

        log.info("Prescription cancelled: id={}, by={}", id, email);

        return prescriptionMapper.toResponseDto(prescription, new ArrayList<>());
    }

    @Override
    public List<InteractionWarningDto> check(PrescriptionCheckRequestDto dto) {

        List<Drug> drugs = new ArrayList<>();
        for (PrescriptionItemRequestDto itemDto : dto.items()) {
            Drug drug = drugRepository
                    .findById(itemDto.drugId())
                    .orElseThrow(() -> new NotFoundException("Drug not found, id: " + itemDto.drugId()));
            drugs.add(drug);
        }

        if (dto.patientId() == null) {
            return interactionCheckService.checkWithoutPatient(drugs);
        }

        Patient patient = patientRepository
                .findById(dto.patientId())
                .orElseThrow(() -> new NotFoundException("Patient not found, id: " + dto.patientId()));

        return interactionCheckService.checkAll(drugs, patient);
    }

    @Override
    public List<PrescriptionResponseDto> getMyPrescriptions(String email) {
        return prescriptionRepository
                .findByPatientEmail(email)
                .stream()
                .map(p -> prescriptionMapper.toResponseDto(p, new ArrayList<>()))
                .toList();
    }
}