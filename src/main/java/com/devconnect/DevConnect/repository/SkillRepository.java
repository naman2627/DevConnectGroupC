package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    /**
     * Derived query: SELECT * FROM skills WHERE LOWER(name) = LOWER(?)
     * Used by the service layer to resolve incoming skill names onto existing
     * Skill rows so the vocabulary is not duplicated with different casing.
     */
    Optional<Skill> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
