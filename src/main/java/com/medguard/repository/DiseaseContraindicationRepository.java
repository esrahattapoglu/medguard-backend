package com.medguard.repository;

import com.medguard.entity.DiseaseContraindication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DiseaseContraindicationRepository extends JpaRepository<DiseaseContraindication, Long> {

    @Query("""
        SELECT dc FROM DiseaseContraindication dc
        WHERE dc.disease.id IN :diseaseIds
        AND dc.drug.id IN :drugIds
    """)
    List<DiseaseContraindication> findByDiseasesAndDrugs(
            @Param("diseaseIds") List<Long> diseaseIds,
            @Param("drugIds") List<Long> drugIds
    );
}