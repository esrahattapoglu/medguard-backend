package com.medguard.config;

import com.medguard.entity.*;
import com.medguard.enums.SeverityLevel;
import com.medguard.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ActiveIngredientRepository activeIngredientRepository;

    @Autowired
    private DrugRepository drugRepository;

    @Autowired
    private DiseaseRepository diseaseRepository;

    @Autowired
    private HerbalSupplementRepository herbalSupplementRepository;

    @Autowired
    private DrugInteractionRepository drugInteractionRepository;

    @Autowired
    private HerbalDrugInteractionRepository herbalDrugInteractionRepository;

    @Autowired
    private DiseaseContraindicationRepository diseaseContraindicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Demo hesaplarının ortak şifresi (Login sayfasındaki demo butonları bunu kullanıyor).
    // Sadece örnek veriye erişir; canlıya alırken demo modu ayarıyla birlikte ele alınacak.
    private static final String DEMO_PASSWORD = "123456";

    @Override
    public void run(String... args) throws Exception {
        loadRoles();
        loadActiveIngredients();
        loadDrugs();
        loadDiseases();
        loadHerbalSupplements();
        loadDrugInteractions();
        loadHerbalInteractions();
        loadDiseaseContraindications();
        loadDemoAccounts();
    }

    /* ---------- Demo hesapları ---------- */

    // Boş bir veritabanında admin, doktor ve hasta demo hesaplarını profilleriyle birlikte oluşturur.
    // Hesap zaten varsa (örneğin mevcut veritabanında) hiçbir şeye dokunmaz.
    private void loadDemoAccounts() {
        createAdminIfMissing("admin@medguard.com");
        createDoctorIfMissing("doktor@medguard.com", "Mehmet", "Demir", "Internal Medicine", "05321234567");
        createPatientIfMissing("hasta@medguard.com", "Ahmet", "Yılmaz",
                LocalDate.of(1990, 5, 15), "Male", "05551234567", "Kidney Failure");
    }

    private void createAdminIfMissing(String email) {
        if (userRepository.findByEmail(email).isPresent()) return;
        createUser(email, "ADMIN");
        log.info("DataLoader: Demo admin account created ({})", email);
    }

    private void createDoctorIfMissing(String email, String firstName, String lastName,
                                       String specialization, String phone) {
        if (userRepository.findByEmail(email).isPresent()) return;
        User user = createUser(email, "DOCTOR");

        Doctor doctor = new Doctor();
        doctor.setFirstName(firstName);
        doctor.setLastName(lastName);
        doctor.setSpecialization(specialization);
        doctor.setPhoneNumber(phone);
        doctor.setUser(user);
        doctorRepository.save(doctor);
        log.info("DataLoader: Demo doctor account created ({})", email);
    }

    private void createPatientIfMissing(String email, String firstName, String lastName,
                                        LocalDate birthDate, String gender, String phone,
                                        String diseaseName) {
        if (userRepository.findByEmail(email).isPresent()) return;
        User user = createUser(email, "PATIENT");

        Patient patient = new Patient();
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setBirthDate(birthDate);
        patient.setGender(gender);
        patient.setPhoneNumber(phone);
        patient.setUser(user);
        Disease disease = findDisease(diseaseName);
        if (disease != null) {
            patient.addDisease(disease);
        }
        patientRepository.save(patient);
        log.info("DataLoader: Demo patient account created ({})", email);
    }

    private User createUser(String email, String authority) {
        Role role = roleRepository.findByAuthority(authority)
                .orElseThrow(() -> new IllegalStateException("Role missing: " + authority));
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        user.setRoles(Set.of(role));
        return userRepository.save(user);
    }

    private void loadRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.save(createRole("ADMIN"));
            roleRepository.save(createRole("DOCTOR"));
            roleRepository.save(createRole("PATIENT"));
            log.info("DataLoader: Roles loaded successfully");
        }
    }

    private Role createRole(String authority) {
        Role role = new Role();
        role.setAuthority(authority);
        return role;
    }

    private void loadActiveIngredients() {
        if (activeIngredientRepository.count() == 0) {
            activeIngredientRepository.save(createIngredient("Acetylsalicylic Acid", "NSAID and antiplatelet agent"));
            activeIngredientRepository.save(createIngredient("Warfarin", "Vitamin K antagonist anticoagulant"));
            activeIngredientRepository.save(createIngredient("Metformin", "Biguanide antidiabetic agent"));
            activeIngredientRepository.save(createIngredient("Fluconazole", "Triazole antifungal agent"));
            activeIngredientRepository.save(createIngredient("Sertraline", "Selective serotonin reuptake inhibitor"));
            activeIngredientRepository.save(createIngredient("Fluoxetine", "Selective serotonin reuptake inhibitor"));
            activeIngredientRepository.save(createIngredient("Paracetamol", "Analgesic and antipyretic"));
            activeIngredientRepository.save(createIngredient("Ibuprofen", "Non-steroidal anti-inflammatory drug"));
            activeIngredientRepository.save(createIngredient("Amoxicillin", "Broad-spectrum penicillin antibiotic"));
            activeIngredientRepository.save(createIngredient("Atorvastatin", "HMG-CoA reductase inhibitor"));
            activeIngredientRepository.save(createIngredient("Lisinopril", "ACE inhibitor antihypertensive"));
            activeIngredientRepository.save(createIngredient("Omeprazole", "Proton pump inhibitor"));
            activeIngredientRepository.save(createIngredient("Codeine", "Opioid analgesic prodrug"));
            activeIngredientRepository.save(createIngredient("Ciprofloxacin", "Fluoroquinolone antibiotic"));
            activeIngredientRepository.save(createIngredient("Digoxin", "Cardiac glycoside"));
            activeIngredientRepository.save(createIngredient("Methotrexate", "Antimetabolite and antifolate"));
            log.info("DataLoader: Active ingredients loaded successfully");
        }
    }

    private ActiveIngredient createIngredient(String name, String description) {
        ActiveIngredient ingredient = new ActiveIngredient();
        ingredient.setName(name);
        ingredient.setDescription(description);
        return ingredient;
    }

    private void loadDrugs() {
        if (drugRepository.count() == 0) {
            ActiveIngredient aspirin = findIngredient("Acetylsalicylic Acid");
            ActiveIngredient warfarin = findIngredient("Warfarin");
            ActiveIngredient metformin = findIngredient("Metformin");
            ActiveIngredient fluconazole = findIngredient("Fluconazole");
            ActiveIngredient sertraline = findIngredient("Sertraline");
            ActiveIngredient fluoxetine = findIngredient("Fluoxetine");
            ActiveIngredient paracetamol = findIngredient("Paracetamol");
            ActiveIngredient ibuprofen = findIngredient("Ibuprofen");
            ActiveIngredient amoxicillin = findIngredient("Amoxicillin");
            ActiveIngredient atorvastatin = findIngredient("Atorvastatin");
            ActiveIngredient lisinopril = findIngredient("Lisinopril");
            ActiveIngredient omeprazole = findIngredient("Omeprazole");
            ActiveIngredient codeine = findIngredient("Codeine");
            ActiveIngredient ciprofloxacin = findIngredient("Ciprofloxacin");
            ActiveIngredient digoxin = findIngredient("Digoxin");
            ActiveIngredient methotrexate = findIngredient("Methotrexate");

            drugRepository.save(createDrug("Aspirin", "Bayer Aspirin", "NSAID", "Pain reliever and blood thinner", "Room temperature", aspirin));
            drugRepository.save(createDrug("Warfarin", "Coumadin", "Anticoagulant", "Blood thinner", "Room temperature", warfarin));
            drugRepository.save(createDrug("Metformin", "Glucophage", "Antidiabetic", "First-line treatment for type 2 diabetes", "Room temperature", metformin));
            drugRepository.save(createDrug("Fluconazole", "Diflucan", "Antifungal", "Used to treat fungal infections", "Room temperature", fluconazole));
            drugRepository.save(createDrug("Sertraline", "Zoloft", "Antidepressant", "SSRI for depression and anxiety", "Room temperature", sertraline));
            drugRepository.save(createDrug("Fluoxetine", "Prozac", "Antidepressant", "SSRI for depression", "Room temperature", fluoxetine));
            drugRepository.save(createDrug("Parol", "Parol", "Analgesic", "Pain reliever and fever reducer", "Room temperature", paracetamol));
            drugRepository.save(createDrug("Tylol", "Tylol", "Analgesic", "Pain reliever and fever reducer", "Room temperature", paracetamol));
            drugRepository.save(createDrug("Ibuprofen", "Advil", "NSAID", "Anti-inflammatory pain reliever", "Room temperature", ibuprofen));
            drugRepository.save(createDrug("Amoxicillin", "Amoksiklav", "Antibiotic", "Broad-spectrum penicillin antibiotic", "Room temperature", amoxicillin));
            drugRepository.save(createDrug("Atorvastatin", "Lipitor", "Statin", "Cholesterol lowering medication", "Room temperature", atorvastatin));
            drugRepository.save(createDrug("Lisinopril", "Zestril", "ACE Inhibitor", "Blood pressure medication", "Room temperature", lisinopril));
            drugRepository.save(createDrug("Omeprazole", "Losec", "PPI", "Reduces stomach acid production", "Room temperature", omeprazole));
            drugRepository.save(createDrug("Codeine", "Codein", "Opioid", "Opioid pain reliever", "Room temperature", codeine));
            drugRepository.save(createDrug("Ciprofloxacin", "Cipro", "Antibiotic", "Fluoroquinolone antibiotic", "Room temperature", ciprofloxacin));
            drugRepository.save(createDrug("Digoxin", "Lanoxin", "Cardiac Glycoside", "Used for heart failure", "Room temperature", digoxin));
            drugRepository.save(createDrug("Methotrexate", "Methofar", "Antimetabolite", "Used for rheumatoid arthritis", "Room temperature", methotrexate));
            log.info("DataLoader: Drugs loaded successfully");
        }
    }

    private ActiveIngredient findIngredient(String name) {
        return activeIngredientRepository.findByName(name).orElse(null);
    }

    private Drug createDrug(String name, String brandName, String category,
                            String description, String storageCondition,
                            ActiveIngredient activeIngredient) {
        Drug drug = new Drug();
        drug.setName(name);
        drug.setBrandName(brandName);
        drug.setCategory(category);
        drug.setDescription(description);
        drug.setStorageCondition(storageCondition);
        drug.setActiveIngredient(activeIngredient);
        return drug;
    }

    private void loadDiseases() {
        if (diseaseRepository.count() == 0) {
            diseaseRepository.save(createDisease("Kidney Failure", "Chronic kidney disease"));
            diseaseRepository.save(createDisease("Type 2 Diabetes", "Chronic condition affecting blood sugar"));
            diseaseRepository.save(createDisease("Hypertension", "High blood pressure"));
            diseaseRepository.save(createDisease("Peptic Ulcer", "Sores in stomach lining"));
            diseaseRepository.save(createDisease("Liver Failure", "Severe liver dysfunction"));
            diseaseRepository.save(createDisease("Heart Failure", "Heart unable to pump sufficient blood"));
            log.info("DataLoader: Diseases loaded successfully");
        }
    }

    private Disease createDisease(String name, String description) {
        Disease disease = new Disease();
        disease.setName(name);
        disease.setDescription(description);
        return disease;
    }

    private void loadHerbalSupplements() {
        if (herbalSupplementRepository.count() == 0) {
            herbalSupplementRepository.save(createHerbal("St. Johns Wort", "Hypericum perforatum", "Herbal antidepressant"));
            herbalSupplementRepository.save(createHerbal("Garlic Supplement", "Allium sativum", "Used for cardiovascular health"));
            herbalSupplementRepository.save(createHerbal("Ginkgo Biloba", "Ginkgo biloba", "Used for cognitive function"));
            herbalSupplementRepository.save(createHerbal("Ginseng", "Panax ginseng", "Used for energy and immune support"));
            herbalSupplementRepository.save(createHerbal("Fish Oil", "Omega-3", "Used for cardiovascular health"));
            log.info("DataLoader: Herbal supplements loaded successfully");
        }
    }

    private HerbalSupplement createHerbal(String name, String latinName, String description) {
        HerbalSupplement herbal = new HerbalSupplement();
        herbal.setName(name);
        herbal.setLatinName(latinName);
        herbal.setDescription(description);
        return herbal;
    }

    private void loadDrugInteractions() {
        if (drugInteractionRepository.count() == 0) {
            Drug aspirin = findDrug("Aspirin");
            Drug warfarin = findDrug("Warfarin");
            Drug metformin = findDrug("Metformin");
            Drug fluconazole = findDrug("Fluconazole");
            Drug sertraline = findDrug("Sertraline");
            Drug fluoxetine = findDrug("Fluoxetine");
            Drug parol = findDrug("Parol");
            Drug tylol = findDrug("Tylol");
            Drug ibuprofen = findDrug("Ibuprofen");
            Drug atorvastatin = findDrug("Atorvastatin");
            Drug ciprofloxacin = findDrug("Ciprofloxacin");
            Drug digoxin = findDrug("Digoxin");
            Drug methotrexate = findDrug("Methotrexate");

            drugInteractionRepository.save(createDrugInteraction(warfarin, aspirin, SeverityLevel.MAJOR,
                    "Serious bleeding risk when combined",
                    "Both inhibit platelet aggregation; additive anticoagulant effect"));
            drugInteractionRepository.save(createDrugInteraction(warfarin, fluconazole, SeverityLevel.MAJOR,
                    "Fluconazole significantly increases Warfarin plasma levels",
                    "Fluconazole inhibits CYP2C9 enzyme responsible for Warfarin metabolism"));
            drugInteractionRepository.save(createDrugInteraction(warfarin, ibuprofen, SeverityLevel.MAJOR,
                    "Increased bleeding risk",
                    "Ibuprofen inhibits platelet aggregation"));
            drugInteractionRepository.save(createDrugInteraction(warfarin, ciprofloxacin, SeverityLevel.MAJOR,
                    "Ciprofloxacin increases anticoagulant effect of Warfarin",
                    "Inhibition of CYP1A2 and CYP3A4 enzymes"));
            drugInteractionRepository.save(createDrugInteraction(sertraline, fluoxetine, SeverityLevel.MAJOR,
                    "Risk of serotonin syndrome",
                    "Both increase serotonin levels in the brain"));
            drugInteractionRepository.save(createDrugInteraction(fluoxetine, findDrug("Codeine"), SeverityLevel.MAJOR,
                    "Fluoxetine blocks conversion of Codeine to morphine",
                    "Fluoxetine inhibits CYP2D6 enzyme"));
            drugInteractionRepository.save(createDrugInteraction(metformin, ibuprofen, SeverityLevel.MODERATE,
                    "NSAIDs may reduce kidney function increasing Metformin accumulation",
                    "Reduced renal clearance of Metformin"));
            drugInteractionRepository.save(createDrugInteraction(aspirin, ibuprofen, SeverityLevel.MODERATE,
                    "Ibuprofen may reduce cardioprotective effect of Aspirin",
                    "Competitive inhibition of COX-1 enzyme"));
            drugInteractionRepository.save(createDrugInteraction(atorvastatin, fluconazole, SeverityLevel.MODERATE,
                    "Increased risk of statin myopathy",
                    "Fluconazole inhibits CYP3A4 increasing Atorvastatin levels"));
            drugInteractionRepository.save(createDrugInteraction(digoxin, ciprofloxacin, SeverityLevel.MAJOR,
                    "Ciprofloxacin increases Digoxin toxicity risk",
                    "Altered gut flora increases Digoxin absorption"));
            drugInteractionRepository.save(createDrugInteraction(methotrexate, ibuprofen, SeverityLevel.MAJOR,
                    "NSAIDs significantly increase Methotrexate toxicity",
                    "Reduced renal elimination of Methotrexate"));
            drugInteractionRepository.save(createDrugInteraction(parol, tylol, SeverityLevel.MAJOR,
                    "Both contain Paracetamol - serious overdose risk",
                    "Duplicate active ingredient leads to hepatotoxicity"));
            log.info("DataLoader: Drug interactions loaded successfully");
        }
    }

    private Drug findDrug(String name) {
        return drugRepository.findByName(name).orElse(null);
    }

    private DrugInteraction createDrugInteraction(Drug drug1, Drug drug2,
                                                  SeverityLevel severity,
                                                  String description, String mechanism) {
        DrugInteraction interaction = new DrugInteraction();
        interaction.setDrug1(drug1);
        interaction.setDrug2(drug2);
        interaction.setSeverityLevel(severity);
        interaction.setDescription(description);
        interaction.setMechanism(mechanism);
        return interaction;
    }

    private void loadHerbalInteractions() {
        if (herbalDrugInteractionRepository.count() == 0) {
            HerbalSupplement stJohns = findHerbal("St. Johns Wort");
            HerbalSupplement garlic = findHerbal("Garlic Supplement");
            HerbalSupplement ginkgo = findHerbal("Ginkgo Biloba");
            HerbalSupplement ginseng = findHerbal("Ginseng");
            HerbalSupplement fishOil = findHerbal("Fish Oil");

            Drug warfarin = findDrug("Warfarin");
            Drug aspirin = findDrug("Aspirin");
            Drug sertraline = findDrug("Sertraline");

            herbalDrugInteractionRepository.save(createHerbalInteraction(stJohns, sertraline, SeverityLevel.MAJOR,
                    "Risk of serotonin syndrome",
                    "St. Johns Wort increases serotonin levels similar to SSRIs"));
            herbalDrugInteractionRepository.save(createHerbalInteraction(stJohns, warfarin, SeverityLevel.MAJOR,
                    "St. Johns Wort significantly reduces Warfarin effectiveness",
                    "Induces CYP2C9 increasing Warfarin metabolism"));
            herbalDrugInteractionRepository.save(createHerbalInteraction(garlic, warfarin, SeverityLevel.MAJOR,
                    "Garlic supplements increase bleeding risk with Warfarin",
                    "Additive antiplatelet effects"));
            herbalDrugInteractionRepository.save(createHerbalInteraction(ginkgo, warfarin, SeverityLevel.MAJOR,
                    "Ginkgo increases bleeding risk with Warfarin",
                    "Inhibits platelet activating factor"));
            herbalDrugInteractionRepository.save(createHerbalInteraction(ginkgo, aspirin, SeverityLevel.MODERATE,
                    "Combined antiplatelet effect increases bleeding risk",
                    "Additive inhibition of platelet aggregation"));
            herbalDrugInteractionRepository.save(createHerbalInteraction(ginseng, warfarin, SeverityLevel.MODERATE,
                    "Ginseng may reduce Warfarin effectiveness",
                    "Possible CYP enzyme induction"));
            herbalDrugInteractionRepository.save(createHerbalInteraction(fishOil, warfarin, SeverityLevel.MODERATE,
                    "High dose fish oil may increase bleeding risk with Warfarin",
                    "Additive antiplatelet effect"));
            log.info("DataLoader: Herbal interactions loaded successfully");
        }
    }

    private HerbalSupplement findHerbal(String name) {
        return herbalSupplementRepository.findByName(name).orElse(null);
    }

    private HerbalDrugInteraction createHerbalInteraction(HerbalSupplement herbal, Drug drug,
                                                          SeverityLevel severity,
                                                          String description, String mechanism) {
        HerbalDrugInteraction interaction = new HerbalDrugInteraction();
        interaction.setHerbalSupplement(herbal);
        interaction.setDrug(drug);
        interaction.setSeverityLevel(severity);
        interaction.setDescription(description);
        interaction.setMechanism(mechanism);
        return interaction;
    }

    private void loadDiseaseContraindications() {
        if (diseaseContraindicationRepository.count() == 0) {
            Disease kidneyFailure = findDisease("Kidney Failure");
            Disease pepticUlcer = findDisease("Peptic Ulcer");
            Disease liverFailure = findDisease("Liver Failure");
            Disease heartFailure = findDisease("Heart Failure");

            Drug metformin = findDrug("Metformin");
            Drug aspirin = findDrug("Aspirin");
            Drug ibuprofen = findDrug("Ibuprofen");
            Drug methotrexate = findDrug("Methotrexate");
            Drug atorvastatin = findDrug("Atorvastatin");

            diseaseContraindicationRepository.save(createContraindication(kidneyFailure, metformin,
                    SeverityLevel.MAJOR, "Metformin is contraindicated in kidney failure due to lactic acidosis risk"));
            diseaseContraindicationRepository.save(createContraindication(pepticUlcer, aspirin,
                    SeverityLevel.MAJOR, "Aspirin worsens peptic ulcer and increases bleeding risk"));
            diseaseContraindicationRepository.save(createContraindication(pepticUlcer, ibuprofen,
                    SeverityLevel.MAJOR, "NSAIDs inhibit prostaglandins protecting stomach lining"));
            diseaseContraindicationRepository.save(createContraindication(liverFailure, methotrexate,
                    SeverityLevel.MAJOR, "Methotrexate is hepatotoxic and contraindicated in liver failure"));
            diseaseContraindicationRepository.save(createContraindication(liverFailure, atorvastatin,
                    SeverityLevel.MAJOR, "Statins are contraindicated in active liver disease"));
            diseaseContraindicationRepository.save(createContraindication(heartFailure, ibuprofen,
                    SeverityLevel.MAJOR, "NSAIDs cause sodium retention worsening heart failure"));
            log.info("DataLoader: Disease contraindications loaded successfully");
        }
    }

    private Disease findDisease(String name) {
        return diseaseRepository.findByName(name).orElse(null);
    }

    private DiseaseContraindication createContraindication(Disease disease, Drug drug,
                                                           SeverityLevel severity,
                                                           String description) {
        DiseaseContraindication contraindication = new DiseaseContraindication();
        contraindication.setDisease(disease);
        contraindication.setDrug(drug);
        contraindication.setSeverityLevel(severity);
        contraindication.setDescription(description);
        return contraindication;
    }
}