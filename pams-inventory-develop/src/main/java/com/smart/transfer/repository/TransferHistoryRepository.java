package com.smart.transfer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.transfer.entity.TransferHistory;

public interface TransferHistoryRepository extends JpaRepository<TransferHistory, Integer> {

    @Query("SELECT h FROM TransferHistory h " +
            "JOIN TransferTransferOrder t ON h.recordId = t.code " +
            "WHERE t.transferOrderId = :id " +
            "ORDER BY h.changeDate DESC")
    Page<TransferHistory> findAllHistory(@Param("id") Long id, Pageable pageable);
    @Query("SELECT h FROM TransferHistory h " +
            "JOIN RpDCTransferOrder t ON h.recordId = t.code " +
            "WHERE t.dcTransferOrderID = :id " +
            "ORDER BY h.changeDate DESC")
    Page<TransferHistory> findAllHistoryForDc(@Param("id") Long id, Pageable pageable);
}
