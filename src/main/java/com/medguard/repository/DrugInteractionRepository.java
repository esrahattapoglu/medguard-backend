package com.medguard.repository;

import com.medguard.entity.DrugInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DrugInteractionRepository extends JpaRepository<DrugInteraction, Long> {

    // İki ilaç arasındaki etkileşimi her iki yönde de ara
    @Query("""
        SELECT di FROM DrugInteraction di
        WHERE (di.drug1.id = :drug1Id AND di.drug2.id = :drug2Id)
        OR (di.drug1.id = :drug2Id AND di.drug2.id = :drug1Id)
    """)
    List<DrugInteraction> findInteractionBetween(
            @Param("drug1Id") Long drug1Id,
            @Param("drug2Id") Long drug2Id
    );
}