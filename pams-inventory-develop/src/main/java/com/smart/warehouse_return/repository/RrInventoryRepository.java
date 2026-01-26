package com.smart.warehouse_return.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrInventory;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RrInventoryRepository extends JpaRepository<RrInventory, Integer> {

    @Query("SELECT distinct it FROM RrInventory it " +
           "left JOIN RrInventoryTag t ON it.inventoryId = t.inventoryID and t.deleted = 0 " +
           "left JOIN RrTransferDetail trd ON trd.commodityTypeCategoryId = it.commodityTypeCategoryID and trd.deleted = 0 " +
           "WHERE it.deleted = 0 and it.active = 1" +
           "and (t.tag = :tagReturn) " +
           "and (trd.commodityTypeCategoryId = :commodityTypeCategoryId) " +
           "and it.wareHouseID = :warehouseId")
    Optional<RrInventory> findValidInventory(String tagReturn, Integer commodityTypeCategoryId, Integer warehouseId);


    @Query("SELECT distinct it FROM RrInventory it " +
           "LEFT JOIN RrDisposalUsageDetail trd ON trd.commodityTypeCategoryID = it.commodityTypeCategoryID AND trd.deleted = 0 " +
           "LEFT JOIN RrCommodityTypeCategory ct ON ct.id = it.commodityTypeCategoryID and ct.deleted = 0  " +
           "WHERE it.deleted = 0 and it.active = 1 " +
           "AND trd.tag = :tagReturn " +
           "AND ct.id = :commodityTypeCategoryId " +
           "and it.wareHouseID = :warehouseId")
    Optional<RrInventory> findValidInventory2(String tagReturn, Integer commodityTypeCategoryId, Integer warehouseId);

    @Query("SELECT i FROM RrInventory i " +
            "LEFT JOIN RrTransferDetail td ON td.commodityTypeCategoryId = i.commodityTypeCategoryID " +
            "LEFT JOIN RrDisposalUsageDetail dud ON dud.commodityTypeCategoryIDL2 = i.commodityTypeCategoryID " +
            "LEFT JOIN RrCommodityTypeCategory ctc ON ctc.id = i.commodityTypeCategoryID " +
            "LEFT JOIN RrInventoryTag it ON it.inventoryID = i.inventoryId " +
            "WHERE (ctc.id = td.commodityTypeCategoryId OR ctc.id = dud.commodityTypeCategoryIDL2) " +
            "AND (it.tag IS NULL OR dud.tag IS NULL) " +
            "AND i.deleted = 0 " +
            "AND i.commodityTypeCategoryID in :commodityTypeCategoryId")
    List<RrInventory> findByCommodityTypeCategoryId(@Param("commodityTypeCategoryId") Collection<Integer> commodityTypeCategoryId);
    @Query("SELECT i FROM RrInventory i WHERE i.commodityCodeL2 = :commodityCodeL2 AND i.active = :active AND i.deleted = 0 ORDER BY i.createdDTG DESC")
    List<RrInventory> findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(@Param("commodityCodeL2") String commodityCodeL2, @Param("active") Integer active);
    @Query("""
        SELECT i FROM RrInventory i
        WHERE i.commodityCodeL2 IN :codes
          AND i.active = :active
        ORDER BY i.createdDTG DESC
        """)
    List<RrInventory> findLatestActiveByCommodityCodeL2In(
            @Param("codes") List<String> codes,
            @Param("active") Integer active);

}
