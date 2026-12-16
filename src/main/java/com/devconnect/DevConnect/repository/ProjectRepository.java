package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Projects whose tech stack contains the skill (case-insensitive), without duplicates. */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
           "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY p.projectId")
    List<Project> findByTechStackSkill(@Param("skillName") String skillName);

    /** Projects owned by a developer (Project.owner -> Developer.developerId). */
    List<Project> findByOwner_DeveloperIdOrderByProjectIdAsc(Long developerId);

    // Duplicate rule: a developer cannot own two projects with the same title.
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(Long developerId, String projectTitle);

    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long developerId, String projectTitle, Long projectId);
}
