package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;

/**
 * Project module use cases. Like DeveloperService, this interface exchanges
 * DTOs only; Project entities stay inside the service and repository layers.
 */
public interface ProjectService {

    List<ProjectSummaryResponse> getAllProjects();

    /**
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no such projectId
     */
    ProjectResponse getProjectById(Long projectId);

    /**
     * Projects matching a skill, searched across both skill collections the
     * model defines: the shared techStack relationship and the project's own
     * free-text tags. Results are de-duplicated. Empty list when nothing matches.
     */
    List<ProjectSummaryResponse> getProjectBySkill(String skill);

    /**
     * Projects a developer is involved in, through either relationship in the
     * model: the projects they own and the projects they are a member of.
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the developer does not exist
     */
    List<ProjectSummaryResponse> getProjectByDeveloperId(Long developerId);

    /**
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the owner or a member id is unknown
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException if the owner already has a project with that title
     */
    ProjectResponse createProject(CreateProjectRequest createProjectRequest);

    ProjectResponse replaceProject(Long projectId, UpdateProjectRequest updateProjectRequest);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest patchProjectRequest);
}
