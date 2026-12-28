package edu.sst.homerepairservicehub.repository;

import edu.sst.homerepairservicehub.model.RepairRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {
    @Query(
        value = "select distinct r from RepairRequest r join r.tags t where lower(t) = lower(:tag)",
        countQuery = "select count(distinct r.id) from RepairRequest r join r.tags t where lower(t) = lower(:tag)"
    )
    Page<RepairRequest> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<RepairRequest> findByOwner_Id(Long ownerId, Pageable pageable);
}
