package com.smart.manage_warehouse.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.manage_warehouse.entity.CatInventory;
import com.smart.manage_warehouse.model.dto.CatInventoryDTO;

import java.time.LocalDateTime;

@Repository
public interface CatInventoryRepository extends JpaRepository<CatInventory, Integer> {

    @Query("""
    SELECT new com.smart.manage_warehouse.model.dto.CatInventoryDTO(
        i.commodityCodeL2, 
        i.commodityNameL2, 
        (i.quantity - i.exportquantity)
    )
    FROM CatInventory i
    WHERE i.wareHouseID = :warehouseId 
    AND i.active = true 
    AND i.deleted = 0
""")
    Page<CatInventoryDTO> findByWarehouseId(@Param("warehouseId") Integer warehouseId, Pageable pageable);

    @Query("""
    SELECT new com.smart.manage_warehouse.model.dto.CatInventoryDTO(i.wareHouseID, i.commodityCodeL2, i.commodityNameL2, SUM(i.quantity - i.exportquantity))
    FROM CatInventory i 
    JOIN CatWarehouse w ON i.wareHouseID = w.warehouseId
    WHERE i.wareHouseID = :warehouseId AND i.active = true AND i.deleted = 0
    AND (
        LOWER(i.commodityCodeL2) LIKE LOWER(CONCAT('%', :keyword, '%')) OR 
        LOWER(i.commodityNameL2) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    GROUP BY i.wareHouseID, i.commodityCodeL2, i.commodityNameL2
""")
    Page<CatInventoryDTO> searchByWarehouseNameAndKeyword(
            @Param("warehouseId") Integer warehouseId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
    SELECT new com.smart.manage_warehouse.model.dto.CatInventoryDTO(
        i.inputCode, i.createdDTG, i.quantity - i.exportquantity, i.unitPrice) 
    FROM CatInventory i 
    JOIN CatWarehouse w ON i.wareHouseID = w.warehouseId 
    WHERE i.wareHouseID = :warehouseId 
      AND i.active = true 
      AND i.deleted = 0 
      AND i.commodityCodeL2 = :commodityCodeL2 
      AND i.inputCode LIKE CONCAT(:nkPrefix, '%')
      AND (
          :keyword IS NULL 
          OR TRIM(:keyword) = '' 
          OR LOWER(i.inputCode) LIKE LOWER(CONCAT('%', TRIM(:keyword), '%'))
      )
    ORDER BY w.createdDTG DESC
""")
    Page<CatInventoryDTO> searchByWarehouseNameAndCommodityCodeL2(
            @Param("warehouseId") Integer warehouseId,
            @Param("commodityCodeL2") String commodityCodeL2,
            @Param("keyword") String keyword,
            @Param("nkPrefix") String nkPrefix,
            Pageable pageable
    );
    @Query("""
    SELECT new com.smart.manage_warehouse.model.dto.CatInventoryDTO(
        i.inputCode, i.createdDTG, i.quantity - i.exportquantity, i.unitPrice) 
    FROM CatInventory i 
    JOIN CatWarehouse w ON i.wareHouseID = w.warehouseId 
    WHERE i.wareHouseID = :warehouseId 
      AND i.active = true 
      AND i.deleted = 0 
      AND i.commodityCodeL2 = :commodityCodeL2 
      AND i.inputCode LIKE CONCAT(:nkPrefix, '%')
      AND i.createdDTG BETWEEN :startDate  AND :endDate
    ORDER BY w.createdDTG DESC
""")
    Page<CatInventoryDTO> searchByDate(
            @Param("warehouseId") Integer warehouseId,
            @Param("commodityCodeL2") String commodityCodeL2,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("nkPrefix") String nkPrefix,
            Pageable pageable
    );



}


