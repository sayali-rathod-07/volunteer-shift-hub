package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrganizerProfileRepository
        extends JpaRepository<OrganizerProfile, Long> {

    @Query("""
        SELECT p
        FROM OrganizerProfile p
        WHERE LOWER(p.contactEmail) = LOWER(:email)
        """)
    Optional<OrganizerProfile> findByEmailIgnoreCase(
            @Param("email") String email);

    @Query("""
        SELECT DISTINCT p
        FROM OrganizerProfile p
        JOIN p.tags tag
        WHERE LOWER(tag) = LOWER(:tag)
        """)
    List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);
}
