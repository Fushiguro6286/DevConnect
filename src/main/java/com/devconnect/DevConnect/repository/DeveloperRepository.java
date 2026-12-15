package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * DeveloperRepository provides all database operations for Developer entities.
 *
 * JpaRepository<Developer, Long> means:
 *   - Developer: the entity type this repository manages
 *   - Long: the type of the entity's @Id field
 *
 * Spring Data JPA auto-generates the implementation at startup.
 * We write ZERO SQL for standard CRUD operations.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // These are automatically available — no implementation needed:
    //
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll(Sort sort)         → SELECT * FROM developers ORDER BY ...
    // List<Developer> findAllById(Iterable ids)  → SELECT WHERE id IN (...)
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?


    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.

    /** SELECT * FROM developers WHERE email = ? */
    Optional<Developer> findByEmail(String email);

    /** SELECT * FROM developers WHERE email LIKE %domainName% */
    List<Developer> findByEmailContaining(String domainName);

    /** SELECT * FROM developers WHERE phone_number = ? */
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    // ─── Duplicate checks (unique columns) ────────────────────────
    // Used on create. The starter's native "SELECT COUNT FROM ..." was invalid SQL and
    // findByEmailOrPhoneNumber returned Optional, which throws when the email matches one
    // developer and the phone another, so both are replaced by these existence checks.

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByGithubInURL(String githubInURL);

    boolean existsByLinkedInURL(String linkedInURL);

    // Used on PUT/PATCH: "is this value taken by a DIFFERENT developer?"

    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);

    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);


    /**
     * Custom JPQL query for skill-based search.
     * JPQL uses entity class names and field names, not table/column names.
     *
     * Developer.skills is a @ManyToMany to the Skill entity, so the join alias "s" is a
     * Skill and we compare its name. (The starter compared LOWER(s), the entity itself,
     * which fails query validation at startup.)
     * DISTINCT prevents a developer appearing twice if the join yields several rows.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)" +
            " ORDER BY d.developerId")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skill);
}
