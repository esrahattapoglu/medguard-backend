package com.medguard.repository;

import com.medguard.entity.Drug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DrugRepository extends JpaRepository<Drug, Long> {

    List<Drug> findByCategory(String category);

    @Query("SELECT d FROM Drug d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Drug> searchByName(@Param("name") String name);

    Optional<Drug> findByName(String name);
}