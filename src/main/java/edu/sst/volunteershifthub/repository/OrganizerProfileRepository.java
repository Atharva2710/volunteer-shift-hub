package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {
    String COUNT_BY_TAG = "select count(distinct e.id) from OrganizerProfile e join e.causes t where lower(t) = lower(:tag)";

    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct e from OrganizerProfile e join e.causes t where lower(t) = lower(:tag)",
            countQuery = COUNT_BY_TAG)
    Page<OrganizerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    @Query(COUNT_BY_TAG)
    long countDistinctByTag(@Param("tag") String tag);
}
