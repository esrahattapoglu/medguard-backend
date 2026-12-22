package com.medguard.service;

import com.medguard.dto.request.LoginRequestDto;
import com.medguard.dto.request.RegisterRequestDto;
import com.medguard.dto.response.AuthResponseDto;
import com.medguard.entity.Doctor;
import com.medguard.entity.Patient;
import com.medguard.entity.Role;
import com.medguard.entity.User;
import com.medguard.enums.AccountStatus;
import com.medguard.exception.AccountNotActiveException;
import com.medguard.exception.AlreadyExistsException;
import com.medguard.exception.InvalidCredentialsException;
import com.medguard.exception.InvalidRoleException;
import com.medguard.exception.MedGuardException;
import com.medguard.exception.NotFoundException;
import com.medguard.repository.DoctorRepository;
import com.medguard.repository.PatientRepository;
import com.medguard.repository.RoleRepository;
import com.medguard.repository.UserRepository;
import com.medguard.security.JwtService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class AuthServiceImpl implements AuthService {

    // Kendi kendine kayıt olurken seçilebilecek roller. ADMIN bilerek yok:
    // admin hesapları sadece veritabanından / mevcut bir admin tarafından oluşturulur.
    private static final Set<String> SELF_REGISTER_ROLES = Set.of("DOCTOR", "PATIENT");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    // Zamanlama saldırısına karşı sahte hash (login'de açıklama var)
    private String dummyPasswordHash;

    @PostConstruct
    void initDummyHash() {
        dummyPasswordHash = passwordEncoder.encode("medguard-timing-protection");
    }

    // @Transactional: User ve profil (Patient/Doctor) ya BİRLİKTE kaydedilir ya da HİÇ kaydedilmez.
    // Profil kaydında hata olursa User da geri alınır, böylece "yarım hesap" kalmaz.
    @Override
    @Transactional
    public AuthResponseDto register(RegisterRequestDto registerRequestDto) {

        String email = normalizeEmail(registerRequestDto.email());

        // 1) Rol kontrolü: sadece DOCTOR veya PATIENT kabul edilir
        String requestedRole = registerRequestDto.role() == null
                ? ""
                : registerRequestDto.role().trim().toUpperCase(Locale.ROOT);

        if (!SELF_REGISTER_ROLES.contains(requestedRole)) {
            throw new InvalidRoleException();
        }

        // 2) E-posta daha önce kullanılmış mı?
        if (userRepository.findByEmail(email).isPresent()) {
            throw new AlreadyExistsException("Email already exists: " + email);
        }

        // 3) Rol veritabanında yoksa bu bir kurulum hatasıdır
        Role role = roleRepository.findByAuthority(requestedRole)
                .orElseThrow(() -> new NotFoundException("Role not found: " + requestedRole));

        // 4) Kullanıcıyı oluştur
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(registerRequestDto.password()));
        user.setRoles(Set.of(role));
        // YENİ: doktor hesapları admin onayına kadar PENDING başlar; hastalar hemen ACTIVE
        user.setStatus("DOCTOR".equals(requestedRole) ? AccountStatus.PENDING : AccountStatus.ACTIVE);
        userRepository.save(user);

        // 5) Role göre profili oluştur ve kullanıcıya bağla
        String firstName = registerRequestDto.firstName().trim();
        String lastName = registerRequestDto.lastName().trim();

        if ("PATIENT".equals(requestedRole)) {
            Patient patient = new Patient();
            patient.setFirstName(firstName);
            patient.setLastName(lastName);
            patient.setUser(user);
            patientRepository.save(patient);
        } else {
            Doctor doctor = new Doctor();
            doctor.setFirstName(firstName);
            doctor.setLastName(lastName);
            doctor.setUser(user);
            doctorRepository.save(doctor);
        }

        // YENİ: onay bekleyen hesaba token verilmez, frontend "onay bekleniyor" mesajı gösterir
        if (user.getStatus() == AccountStatus.PENDING) {
            return new AuthResponseDto(user.getEmail(), role.getAuthority(), null, AccountStatus.PENDING.name());
        }

        String token = jwtService.generateToken(user);

        return new AuthResponseDto(user.getEmail(), role.getAuthority(), token, AccountStatus.ACTIVE.name());
    }

    @Override
    public AuthResponseDto login(LoginRequestDto loginRequestDto) {

        String email = normalizeEmail(loginRequestDto.email());
        String rawPassword = loginRequestDto.password() == null ? "" : loginRequestDto.password();

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            // Kullanıcı yoksa da BCrypt çalıştırıyoruz ki cevap süresi
            // "şifre yanlış" durumuyla aynı olsun (timing attack önlemi)
            passwordEncoder.matches(rawPassword, dummyPasswordHash);
            throw new InvalidCredentialsException();
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            // Kullanıcı yoksa da, şifre yanlışsa da AYNI hata ve AYNI mesaj (401)
            throw new InvalidCredentialsException();
        }

        // YENİ: şifre doğru ama hesap aktif değilse giriş yok (403).
        // Bu kontrol şifre kontrolünden SONRA: hesabın durumunu sadece şifreyi bilen öğrenebilir.
        if (user.getStatus() == AccountStatus.PENDING) {
            throw new AccountNotActiveException("Your account is awaiting administrator approval.");
        }
        if (user.getStatus() == AccountStatus.REJECTED) {
            throw new AccountNotActiveException("Your account application was not approved. Contact your administrator.");
        }

        // DEĞİŞTİ: rolü olmayan hesaba uydurma "USER" rolü verilmiyor; açık bir hata dönüyor.
        // Rol, token üretilmeden ÖNCE kontrol ediliyor: rolsüz hesaba token da verilmez.
        String roleName = user.getRoles().stream()
                .findFirst()
                .map(Role::getAuthority)
                .orElseThrow(() -> new MedGuardException(
                        "Your account has no role assigned. Contact your administrator.",
                        HttpStatus.FORBIDDEN));

        String token = jwtService.generateToken(user);

        return new AuthResponseDto(user.getEmail(), roleName, token, AccountStatus.ACTIVE.name());
    }

    // "Doktor@MedGuard.com " ile "doktor@medguard.com" aynı kişi sayılsın
    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}