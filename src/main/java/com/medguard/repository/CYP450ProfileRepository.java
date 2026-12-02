package com.medguard.repository;

import com.medguard.entity.CYP450Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CYP450ProfileRepository extends JpaRepository<CYP450Profile, Long> {

    Optional<CYP450Profile> findByDrugId(Long drugId);
}