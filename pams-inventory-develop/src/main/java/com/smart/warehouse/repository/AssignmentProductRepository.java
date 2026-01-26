package com.smart.warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse.entity.WhAssignmentProductEntity;

import java.util.List;
import java.util.Optional;

public interface AssignmentProductRepository extends JpaRepository<WhAssignmentProductEntity, Integer> {
    List<WhAssignmentProductEntity> findByAssignmentIdAndDeletedIs(Integer assignmentIds, Integer deleted);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE ap SET ap.Status = :status
            FROM card.wh_AssignmentProduct ap
            INNER JOIN card.wh_GoodsReceiptNoteDetail d ON ap.AssignmentProductID = d.AssignmentProductID
            WHERE d.GoodsReceiptNoteID = :goodsReceiptNoteId
            AND ap.Deleted = 0 AND d.Deleted = 0
            """, nativeQuery = true)
    int updateStatusForAssignmentProduct(@Param("goodsReceiptNoteId") Long goodsReceiptNoteId,
                                         @Param("status") Integer status);

    @Query("SELECT w FROM WhAssignmentProductEntity w WHERE w.assignmentProductId = :assignmentProductId ORDER BY w.id DESC LIMIT 1")
    Optional<WhAssignmentProductEntity> findLatestByAssignmentProductId(@Param("assignmentProductId") Integer assignmentProductId);
    @Query("""
        SELECT w FROM WhAssignmentProductEntity w 
        WHERE w.assignmentProductId IN :assignmentProductIds 
        ORDER BY w.id DESC
        """)
    List<WhAssignmentProductEntity> findLatestByAssignmentProductIdIn(@Param("assignmentProductIds") List<Integer> assignmentProductIds);

}
