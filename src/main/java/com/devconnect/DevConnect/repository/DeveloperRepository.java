package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // Standard persistence / ID lookups come from JpaRepository
    // (save, findById, findAll, existsById, ...).

    Optional<Developer> findByEmail(String email);

    // Duplicate checks on create
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // Duplicate checks on update: "another developer already uses this value"
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    /**
     * Skill search. JPQL refers to entity/property names: Developer.skills is a
     * List<Skill>, so the name must be compared through s.name (not the Skill itself).
     * DISTINCT prevents a developer from appearing twice because of the join.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
           "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY d.developerId")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skillName);
}
