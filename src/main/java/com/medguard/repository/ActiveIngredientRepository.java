package com.medguard.repository;

import com.medguard.entity.ActiveIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActiveIngredientRepository extends JpaRepository<ActiveIngredient, Long> {

    Optional<ActiveIngredient> findByName(String name);
}