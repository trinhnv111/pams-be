package com.smart.warehouse_return.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrHistory;

import java.util.List;

@Repository
public interface RrHistoryRepository extends JpaRepository<RrHistory, Integer> {

    @Query("SELECT h FROM RrHistory h " +
            "JOIN RrReturnReceipt t ON h.recordId = t.code " +
            "WHERE t.id = :id " +
            "ORDER BY h.changeDate DESC")
    Page<RrHistory> findAllHistory(@Param("id") Long id, Pageable pageable);

    List<RrHistory> findByRecordIdAndStatus(String recordId, Integer status);
}

