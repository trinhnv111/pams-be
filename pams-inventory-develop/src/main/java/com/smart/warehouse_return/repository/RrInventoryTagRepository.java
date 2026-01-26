package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrInventoryTag;

import java.util.List;

@Repository
public interface RrInventoryTagRepository extends JpaRepository<RrInventoryTag, Integer> {
    List<RrInventoryTag> findByTagAndStatusAndDeleted(String tag, String status, Integer deleted);
    @Query(value = """
    SELECT TOP 1 t.* 
    FROM card.wh_InventoryTags t
    JOIN card.wh_Inventory i ON t.InventoryID = i.inventoryId
    JOIN card.wh_ReturnReceiptDetail r ON r.InventoryID = i.inventoryId
    WHERE r.ReturnReceiptID = :returnReceiptId 
      AND t.Deleted = 0
    ORDER BY t.CreatedDTG DESC
    """, nativeQuery = true)
    RrInventoryTag findLatestByReturnReceiptId(@Param("returnReceiptId") Integer returnReceiptId);
}
