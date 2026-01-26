package com.smart.disposal_usage.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.smart.disposal_usage.model.entity.DisposalHistory;

import java.util.List;

@Repository
public interface DisposalHistoryRepository extends JpaRepository<DisposalHistory, Integer> {

    @Query("SELECT h FROM DisposalHistory h " +
            "JOIN DisposalWhDisposalUsageOrders t ON h.recordId = t.code " +
            "WHERE t.code = :code and t.deleted = 0" +
            "ORDER BY h.changeDate DESC")
    Page<DisposalHistory> findAllHistory(String code, Pageable pageable);

    List<DisposalHistory> findAllByRecordId(String recordId);
}