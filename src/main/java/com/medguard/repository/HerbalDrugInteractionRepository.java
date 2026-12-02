package com.medguard.repository;

import com.medguard.entity.HerbalDrugInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HerbalDrugInteractionRepository extends JpaRepository<HerbalDrugInteraction, Long> {

    @Query("""
        SELECT hdi FROM HerbalDrugInteraction hdi
        WHERE hdi.herbalSupplement.id = :herbalId
        AND hdi.drug.id = :drugId
    """)
    List<HerbalDrugInteraction> findByHerbalAndDrug(
            @Param("herbalId") Long herbalId,
            @Param("drugId") Long drugId
    );

    // Hastanın tüm bitkisel takviyeleri için kontrol
    @Query("""
        SELECT hdi FROM HerbalDrugInteraction hdi
        WHERE hdi.herbalSupplement.id IN :herbalIds
        AND hdi.drug.id IN :drugIds
    """)
    List<HerbalDrugInteraction> findByHerbalsAndDrugs(
            @Param("herbalIds") List<Long> herbalIds,
            @Param("drugIds") List<Long> drugIds
    );
}