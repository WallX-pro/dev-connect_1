package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // "IdNot" ignores the developer being updated, so keeping your own email is not a conflict
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s "
            + "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY d.developerId")
    List<Developer> findBySkillName(@Param("skillName") String skillName);
}
