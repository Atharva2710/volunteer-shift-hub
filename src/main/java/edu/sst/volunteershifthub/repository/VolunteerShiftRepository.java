package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {
    Page<VolunteerShift> findByOwner_Id(Long ownerId, Pageable pageable);

    @Query(value = "select distinct e from VolunteerShift e join e.causeTags t where lower(t) = lower(:tag)",
            countQuery = "select count(distinct e.id) from VolunteerShift e join e.causeTags t where lower(t) = lower(:tag)")
    Page<VolunteerShift> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
