package com.medguard.service;

import com.medguard.dto.response.InteractionWarningDto;
import com.medguard.entity.*;
import com.medguard.repository.DiseaseContraindicationRepository;
import com.medguard.repository.DrugInteractionRepository;
import com.medguard.repository.HerbalDrugInteractionRepository;
import com.medguard.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InteractionCheckService {

    @Autowired
    private DrugInteractionRepository drugInteractionRepository;

    @Autowired
    private HerbalDrugInteractionRepository herbalDrugInteractionRepository;

    @Autowired
    private DiseaseContraindicationRepository diseaseContraindicationRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public List<InteractionWarningDto> checkAll(List<Drug> drugs, Patient patient) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        // Hastanın aktif reçetelerindeki ilaçları al
        List<Drug> activeDrugs = prescriptionRepository.findActiveDrugsByPatientId(patient.getId());

        // Yeni ilaçları aktif ilaçlarla birleştir (tekrar olmayanlar)
        List<Drug> allDrugs = new ArrayList<>(drugs);
        for (Drug activeDrug : activeDrugs) {
            boolean alreadyInList = drugs.stream()
                    .anyMatch(d -> d.getId().equals(activeDrug.getId()));
            if (!alreadyInList) {
                allDrugs.add(activeDrug);
            }
        }

        // Katman 1: İlaç-İlaç (tüm ilaçlarla)
        warnings.addAll(checkDrugDrugInteractions(allDrugs));

        // Katman 2: Aktif Madde Doz Aşımı (tüm ilaçlarla)
        warnings.addAll(checkActiveIngredientDuplication(allDrugs));

        // Katman 3: CYP450 (tüm ilaçlarla)
        warnings.addAll(checkCYP450Interactions(allDrugs));

        // Katman 4: Hastalık Kontrendikasyon (sadece yeni ilaçlar)
        warnings.addAll(checkDiseaseContraindications(drugs, patient));

        // Katman 5: Bitkisel Ürün (sadece yeni ilaçlar)
        warnings.addAll(checkHerbalInteractions(drugs, patient));

        return warnings;
    }

    public List<InteractionWarningDto> checkWithoutPatient(List<Drug> drugs) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        // Layer 1: Drug-Drug
        warnings.addAll(checkDrugDrugInteractions(drugs));

        // Layer 2: Active Ingredient
        warnings.addAll(checkActiveIngredientDuplication(drugs));

        // Layer 3: CYP450
        warnings.addAll(checkCYP450Interactions(drugs));

        return warnings;
    }

    // Katman 1: İlaç-İlaç
    private List<InteractionWarningDto> checkDrugDrugInteractions(List<Drug> drugs) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        for (int i = 0; i < drugs.size(); i++) {
            for (int j = i + 1; j < drugs.size(); j++) {

                Drug drug1 = drugs.get(i);
                Drug drug2 = drugs.get(j);

                List<DrugInteraction> interactions = drugInteractionRepository
                        .findInteractionBetween(drug1.getId(), drug2.getId());

                for (DrugInteraction interaction : interactions) {
                    warnings.add(new InteractionWarningDto(
                            interaction.getSeverityLevel(),
                            "DRUG_DRUG",
                            drug1.getName(),
                            drug2.getName(),
                            interaction.getDescription(),
                            interaction.getMechanism()
                    ));
                }
            }
        }

        return warnings;
    }

    // Katman 2: Aktif Madde Doz Aşımı
    private List<InteractionWarningDto> checkActiveIngredientDuplication(List<Drug> drugs) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        for (int i = 0; i < drugs.size(); i++) {
            for (int j = i + 1; j < drugs.size(); j++) {

                Drug drug1 = drugs.get(i);
                Drug drug2 = drugs.get(j);

                if (drug1.getActiveIngredient() == null || drug2.getActiveIngredient() == null)
                    continue;

                if (drug1.getActiveIngredient().getId().equals(drug2.getActiveIngredient().getId())) {
                    warnings.add(new InteractionWarningDto(
                            com.medguard.enums.SeverityLevel.MAJOR,
                            "ACTIVE_INGREDIENT",
                            drug1.getName(),
                            drug2.getName(),
                            "Both drugs contain the same active ingredient: "
                                    + drug1.getActiveIngredient().getName(),
                            "Risk of overdose due to duplicate active ingredient"
                    ));
                }
            }
        }

        return warnings;
    }

    // Katman 3: CYP450
    private List<InteractionWarningDto> checkCYP450Interactions(List<Drug> drugs) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        for (int i = 0; i < drugs.size(); i++) {
            for (int j = 0; j < drugs.size(); j++) {

                if (i == j) continue;

                Drug metabolizedDrug = drugs.get(i);
                Drug inhibitorDrug = drugs.get(j);

                CYP450Profile metabolizedProfile = metabolizedDrug.getCyp450Profile();
                CYP450Profile inhibitorProfile = inhibitorDrug.getCyp450Profile();

                if (metabolizedProfile == null || inhibitorProfile == null) continue;
                if (metabolizedProfile.getMetabolizedBy() == null) continue;
                if (inhibitorProfile.getInhibits() == null) continue;

                List<String> inhibitedEnzymes = Arrays.asList(
                        inhibitorProfile.getInhibits().split(",")
                );

                if (inhibitedEnzymes.contains(metabolizedProfile.getMetabolizedBy().trim())) {
                    warnings.add(new InteractionWarningDto(
                            com.medguard.enums.SeverityLevel.MAJOR,
                            "CYP450",
                            metabolizedDrug.getName(),
                            inhibitorDrug.getName(),
                            inhibitorDrug.getName() + " inhibits " +
                                    metabolizedProfile.getMetabolizedBy() +
                                    " enzyme, causing " + metabolizedDrug.getName() +
                                    " to accumulate in blood",
                            "CYP450 enzyme inhibition"
                    ));
                }
            }
        }

        return warnings;
    }

    // Katman 4: Hastalık Kontrendikasyon
    private List<InteractionWarningDto> checkDiseaseContraindications(List<Drug> drugs, Patient patient) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        if (patient.getDiseases().isEmpty()) return warnings;

        List<Long> diseaseIds = patient.getDiseases().stream()
                .map(Disease::getId)
                .collect(Collectors.toList());

        List<Long> drugIds = drugs.stream()
                .map(Drug::getId)
                .collect(Collectors.toList());

        List<DiseaseContraindication> contraindications = diseaseContraindicationRepository
                .findByDiseasesAndDrugs(diseaseIds, drugIds);

        for (DiseaseContraindication contraindication : contraindications) {
            warnings.add(new InteractionWarningDto(
                    contraindication.getSeverityLevel(),
                    "DISEASE_CONTRAINDICATION",
                    contraindication.getDrug().getName(),
                    contraindication.getDisease().getName(),
                    contraindication.getDescription(),
                    null
            ));
        }

        return warnings;
    }

    // Katman 5: Bitkisel Ürün
    private List<InteractionWarningDto> checkHerbalInteractions(List<Drug> drugs, Patient patient) {

        List<InteractionWarningDto> warnings = new ArrayList<>();

        if (patient.getHerbalSupplements().isEmpty()) return warnings;

        List<Long> herbalIds = patient.getHerbalSupplements().stream()
                .map(HerbalSupplement::getId)
                .collect(Collectors.toList());

        List<Long> drugIds = drugs.stream()
                .map(Drug::getId)
                .collect(Collectors.toList());

        List<HerbalDrugInteraction> herbalInteractions = herbalDrugInteractionRepository
                .findByHerbalsAndDrugs(herbalIds, drugIds);

        for (HerbalDrugInteraction interaction : herbalInteractions) {
            warnings.add(new InteractionWarningDto(
                    interaction.getSeverityLevel(),
                    "HERBAL",
                    interaction.getDrug().getName(),
                    interaction.getHerbalSupplement().getName(),
                    interaction.getDescription(),
                    interaction.getMechanism()
            ));
        }

        return warnings;
    }
}