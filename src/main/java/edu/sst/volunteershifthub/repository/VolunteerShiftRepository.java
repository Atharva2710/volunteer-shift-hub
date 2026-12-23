package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {
    String COUNT_BY_TAG = "select count(distinct e.id) from VolunteerShift e join e.causeTags t where lower(t) = lower(:tag)";

    Page<VolunteerShift> findByOwner_Id(Long ownerId, Pageable pageable);

    @Query(value = "select distinct e from VolunteerShift e join e.causeTags t where lower(t) = lower(:tag)",
            countQuery = COUNT_BY_TAG)
    Page<VolunteerShift> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    @Query(COUNT_BY_TAG)
    long countDistinctByTag(@Param("tag") String tag);

    long countByOwner_Id(Long ownerId);
}
