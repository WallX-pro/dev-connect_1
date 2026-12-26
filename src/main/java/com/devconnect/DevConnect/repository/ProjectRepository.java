package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(Long developerId, String projectTitle);

    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long developerId, String projectTitle, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s "
            + "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY p.projectId")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    // Projects the developer owns OR is a member of. LEFT JOIN keeps projects with no members.
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m "
            + "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId "
            + "ORDER BY p.projectId")
    List<Project> findByDeveloper(@Param("developerId") Long developerId);
}
