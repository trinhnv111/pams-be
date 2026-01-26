package com.smart.warehouse.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse.entity.WhHistory;

import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<WhHistory, Integer> {

    @Query("SELECT h FROM WhHistory h " +
            "JOIN WhGoodsReceiptNoteEntity t ON h.recordId = t.code " +
            "WHERE t.goodsReceiptNoteId = :id " +
            "ORDER BY h.changeDate DESC")
    Page<WhHistory> findAllHistory(@Param("id") Integer id, Pageable pageable);
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO card.wh_History (
            RecordID, 
            Description, 
            Status, 
            ChangeDate,
            ChangeBy
        ) VALUES (
            :recordId,
            :description,
            :status,
            GETDATE(),
            :changeBy
        )
        """, nativeQuery = true)
    void insertHistory(
            @Param("recordId") String recordId,
            @Param("description") String description,
            @Param("status") Integer status,
            @Param("changeBy") String changeBy
    );
    @Query("SELECT h FROM WhHistory h WHERE h.recordId = :code and h.status = :status")
    List<WhHistory> findByCodeAndStatus(@Param("code") String code, @Param("status") Integer status );
}


