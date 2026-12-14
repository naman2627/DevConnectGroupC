package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer,Long> {


    // ─── Methods Inherited from JpaRepository ────────────────────
    // These are automatically available — no implementation needed:
    //
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll()                  → SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) → paginated SELECT
    // void deleteById(Long id)                   → DELETE WHERE id = ?
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?
    // long count()                               → SELECT COUNT(*)
    // void deleteAll()                           → DELETE all rows

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.
    // This is called "Query Method Derivation".

    /**
     * Derived query : SELECT * FROM developers WHERE email = ?
     * Spring parses: findBy → WHERE, Email → email column
     * @param email -> Email used to search for a developer
     * @return
     */
    Optional<Developer> findByEmail(String email);


    /**
     * Derived query : SELECT * FROM developers WHERE phone_number = ?
     * Spring parses: findBy → WHERE, Email → phone_number column
     * @param phoneNumber -> Email used to search for a developer
     * @return
     */
    Optional<Developer> findByPhoneNumber(String phoneNumber);


    /**
     * Existence checks used by the service layer to enforce the project's
     * duplicate rules without loading the whole row.
     */
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);


    // ─── Custom JPQL ─────────────────────────────────────────────
    // JPQL refers to entity names and property names (Developer, d.skills,
    // s.name), not to table and column names.

    /**
     * Skill search over the Developer.skills ManyToMany relationship.
     * DISTINCT stops the join from emitting one row per matching skill, so a
     * developer never appears twice in the result.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Developer> getDeveloperBySkill(@Param("skill") String skill);

    /**
     * Same search widened to a partial, case-insensitive match, used by the
     * optional name filter on GET /api/v1/developers/search.
     */
    @Query("""
            SELECT DISTINCT d FROM Developer d
            JOIN d.skills s
            WHERE LOWER(s.name) = LOWER(:skill)
              AND LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    List<Developer> getDeveloperBySkillAndName(@Param("skill") String skill, @Param("name") String name);
}
