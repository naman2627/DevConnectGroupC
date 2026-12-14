package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.dto.project.ProjectRefResponse;
import com.devconnect.DevConnect.dto.skill.SkillResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between Developer entities and the developer DTO contracts.
 *
 * The mapper never touches a repository: skills arrive already resolved from
 * the service layer, which owns the "look the related row up, then assign it"
 * step. Mapping of lazy collections runs inside the service's transaction.
 */
@Component
public class DeveloperMapper {

    // ─── Request DTO -> entity ───────────────────────────────────

    /**
     * Builds a brand-new Developer from a create request. The id and createdAt
     * are left to JPA and the @PrePersist callback.
     */
    public Developer toEntity(CreateDeveloperRequest request, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(request.githubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setSkills(resolvedSkills);
        return developer;
    }

    /**
     * PUT semantics: every client-owned field is overwritten, including the
     * optional ones, which are cleared when the request omits them. The id,
     * createdAt and the owned/joined project relationships are left untouched.
     */
    public void applyFullUpdate(Developer developer,
                                UpdateDeveloperRequest request,
                                List<Skill> resolvedSkills) {
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(request.githubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setSkills(resolvedSkills);
    }

    /**
     * PATCH semantics: only non-null fields are applied, so anything the client
     * left out keeps its stored value. resolvedSkills is null when the request
     * carried no "skills" key at all, and non-null (possibly empty) when it did.
     */
    public void applyPatch(Developer developer,
                           PatchDeveloperRequest request,
                           List<Skill> resolvedSkills) {
        if (request.name() != null) {
            developer.setName(request.name());
        }
        if (request.email() != null) {
            developer.setEmail(request.email());
        }
        if (request.phoneNumber() != null) {
            developer.setPhoneNumber(request.phoneNumber());
        }
        if (request.bio() != null) {
            developer.setBio(request.bio());
        }
        if (request.city() != null) {
            developer.setCity(request.city());
        }
        if (request.yearsOfExperience() != null) {
            developer.setYearsOfExperience(request.yearsOfExperience());
        }
        if (request.githubUrl() != null) {
            developer.setGithubInURL(request.githubUrl());
        }
        if (request.linkedInUrl() != null) {
            developer.setLinkedInURL(request.linkedInUrl());
        }
        if (resolvedSkills != null) {
            developer.setSkills(resolvedSkills);
        }
    }

    // ─── Entity -> response DTO ──────────────────────────────────

    public DeveloperResponse toResponse(Developer developer) {
        if (developer == null) {
            return null;
        }

        List<SkillResponse> skills = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skills.add(SkillResponse.from(skill));
            }
        }

        List<ProjectRefResponse> ownedProjects = new ArrayList<>();
        if (developer.getOwnedProjects() != null) {
            for (Project project : developer.getOwnedProjects()) {
                ownedProjects.add(new ProjectRefResponse(project.getProjectId(), project.getProjectTitle()));
            }
        }

        List<DeveloperMembershipResponse> joinedProjects = new ArrayList<>();
        if (developer.getJoinedProjects() != null) {
            for (ProjectMember membership : developer.getJoinedProjects()) {
                Project project = membership.getProject();
                joinedProjects.add(new DeveloperMembershipResponse(
                        project == null ? null : project.getProjectId(),
                        project == null ? null : project.getProjectTitle(),
                        membership.getRole(),
                        membership.getJoinedAt()
                ));
            }
        }

        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                skills,
                ownedProjects,
                joinedProjects,
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

    public DeveloperSummaryResponse toSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        List<String> skillNames = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skillNames.add(skill.getName());
            }
        }
        return new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                skillNames
        );
    }

    public List<DeveloperSummaryResponse> toSummaries(List<Developer> developers) {
        List<DeveloperSummaryResponse> summaries = new ArrayList<>();
        if (developers != null) {
            for (Developer developer : developers) {
                summaries.add(toSummary(developer));
            }
        }
        return summaries;
    }

    public DeveloperRefResponse toRef(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperRefResponse(developer.getId(), developer.getName(), developer.getEmail());
    }
}
