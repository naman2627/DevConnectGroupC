package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    /** Derived query over the ManyToOne relationships: WHERE project_id = ? */
    List<ProjectMember> findByProject_ProjectId(Long projectId);

    /** Derived query: WHERE developer_id = ? */
    List<ProjectMember> findByDeveloper_Id(Long developerId);

    /** Backs the (developer_id, project_id) uniqueness rule on membership. */
    Optional<ProjectMember> findByProject_ProjectIdAndDeveloper_Id(Long projectId, Long developerId);

    boolean existsByProject_ProjectIdAndDeveloper_Id(Long projectId, Long developerId);

    void deleteByProject_ProjectId(Long projectId);
}
