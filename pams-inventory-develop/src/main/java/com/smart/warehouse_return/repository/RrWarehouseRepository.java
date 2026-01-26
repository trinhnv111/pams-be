package com.smart.warehouse_return.repository;

import com.smart.common.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.warehouse_return.entity.RrWarehouse;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RrWarehouseRepository extends JpaRepository<RrWarehouse, Integer> {

    Collection<RrWarehouse> findAllByDeleted(Integer deleted);
    @Query(value = "select distinct GLCode  from card.wh_Warehouse where GLCode is not null and Status = 21 and Approval_status = 1 ", nativeQuery = true)
    List<String> findAllByDistinctGlCode();

    @Query(value ="select  top 1 WarehouseID from card.wh_Warehouse where GLCode = :glCode and Deleted = 0 and Status = 21 and Approval_status = 1\n" +
            "order by CreatedDTG desc", nativeQuery = true)
    Integer findWarehouseIdByGlCode(@Param("glCode") String glCode);

    Optional<RrWarehouse> findByWarehouseIdAndDeleted(Integer warehouseId, Integer deleted);

    List<RrWarehouse> findAllByDeletedAndStatus(Integer deleted, Status status);
    @Query("SELECT w.gLCode, w.warehouseId FROM RrWarehouse w WHERE w.gLCode IN :glCodes AND w.deleted = 0")
    List<Object[]> findIdByGlCodeIn(@Param("glCodes") List<String> glCodes);

}