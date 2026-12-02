package com.medguard.repository;

import com.medguard.entity.HerbalSupplement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HerbalSupplementRepository extends JpaRepository<HerbalSupplement, Long> {

    Optional<HerbalSupplement> findByName(String name);
}