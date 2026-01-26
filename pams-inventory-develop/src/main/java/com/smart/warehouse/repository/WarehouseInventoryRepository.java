package com.smart.warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse_return.entity.RrInventory;

@Repository
public interface WarehouseInventoryRepository extends JpaRepository<RrInventory, Integer> {


    @Modifying
    @Transactional
    @Query(value = """
            UPDATE card.wh_Inventory 
            SET Active = :active
            WHERE inventoryId IN 
                (SELECT i.inventoryId FROM card.wh_Inventory i
                 JOIN card.wh_GoodsReceiptNoteDetail grnd ON i.GoodsReceiptNoteDetailID = grnd.GoodsReceiptNoteDetailID
                 WHERE grnd.GoodsReceiptNoteID = :goodsReceiptNoteId)
            """, nativeQuery = true)
    void updateActiveStatus(
            @Param("goodsReceiptNoteId") Integer goodsReceiptNoteId,
            @Param("active") Boolean active
    );

}
