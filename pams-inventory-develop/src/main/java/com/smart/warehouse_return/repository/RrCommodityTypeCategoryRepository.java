package com.smart.warehouse_return.repository;


import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrCommodityTypeCategory;

import java.util.List;
import java.util.Optional;

@Repository
public interface RrCommodityTypeCategoryRepository extends JpaRepository<RrCommodityTypeCategory, Integer> {

    @Query("SELECT a " +
           "FROM RrCommodityTypeCategory a " +
           "LEFT JOIN RrTransferDetail td ON td.commodityTypeCategoryId = a.id AND td.deleted = 0 " +
           "LEFT JOIN RrDisposalUsageDetail dud ON dud.commodityTypeCategoryID = a.id AND dud.deleted = 0 " +
           "LEFT JOIN RrTransferOrder tOrder ON tOrder.id = td.transferOrderID AND tOrder.deleted = 0 " +
           "LEFT JOIN RrDisposalUsageOrder dOrder ON dOrder.id = dud.id AND dOrder.deleted = 0 " +
           "WHERE a.deleted = :deleted " +
           "  AND a.level = :level " +
           "  AND :warehouseId = tOrder.fromWarehouseID ")
    List<RrCommodityTypeCategory> findAllByLevelAndDeleted(Integer level, Integer deleted, Integer warehouseId);


    @Query(value = "SELECT DISTINCT NameCardPortal " +
            "from card.wh_CommodityTypeCategory " +
            "   WHERE NameCardPortal IS NOT NULL", nativeQuery = true)
    List<String> findAllByDistinctNameCardPortal();
    RrCommodityTypeCategory findByNameCardPortal(String nameCardPortal);
    @Query("Select c from RrCommodityTypeCategory c where c.id =:commodityTypeCategoryId")
    Optional<RrCommodityTypeCategory> findByCommodityTypeCategoryId(Integer commodityTypeCategoryId);

    Optional<RrCommodityTypeCategory> findByCodeAndDeleted(@Size(max = 32) String code, Integer deleted);
    @Query("SELECT c FROM RrCommodityTypeCategory c WHERE c.deleted = :deleted")
    List<RrCommodityTypeCategory> findAllByDeleted(@Param("deleted") Integer deleted);

    @Query("SELECT c FROM RrCommodityTypeCategory c WHERE UPPER(c.nameCardPortal) IN :names AND c.deleted = 0")
    List<RrCommodityTypeCategory> findByNameCardPortalInIgnoreCase(@Param("names") List<String> names);

}
