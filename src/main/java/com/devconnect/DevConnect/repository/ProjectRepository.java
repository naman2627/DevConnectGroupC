package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Inherited from JpaRepository ────────────────────────────
    // save / findById / findAll / existsById / deleteById / count

    // ─── Derived query methods ───────────────────────────────────

    /**
     * Derived query: SELECT * FROM projects WHERE owner_id = ?
     * Walks the Project.projectOwner ManyToOne relationship.
     */
    List<Project> findByProjectOwner_Id(Long developerId);

    /**
     * Backs the duplicate rule for projects: a single owner may not have two
     * projects with the same title (case-insensitive).
     */
    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_Id(String projectTitle, Long ownerId);

    Optional<Project> findByProjectTitleIgnoreCaseAndProjectOwner_Id(String projectTitle, Long ownerId);

    // ─── Custom JPQL ─────────────────────────────────────────────
    // JPQL names entities and properties, not tables and columns.

    /**
     * Skill search over the Project.techStack ManyToMany relationship.
     * DISTINCT prevents the join from returning the same project once per
     * matching tech-stack row.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> searchByTechStackSkill(@Param("skill") String skill);

    /**
     * Skill search over the Project.skills @ElementCollection of free-text
     * tags. Here the joined value IS the string, so there is no .name.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills tag WHERE LOWER(tag) = LOWER(:skill)")
    List<Project> searchBySkillTag(@Param("skill") String skill);

    /**
     * Projects a developer is involved in, through either relationship defined
     * in the model: ownership (Project.projectOwner) or membership
     * (Project.members -> ProjectMember.developer). LEFT JOIN keeps owned
     * projects that have no members; DISTINCT removes rows duplicated when a
     * developer is both owner and member.
     */
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.members m
            WHERE p.projectOwner.id = :developerId
               OR m.developer.id = :developerId
            """)
    List<Project> findAllByDeveloperInvolvement(@Param("developerId") Long developerId);
}
