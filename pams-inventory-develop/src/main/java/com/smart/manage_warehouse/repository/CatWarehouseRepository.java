package com.smart.manage_warehouse.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;
import com.smart.manage_warehouse.model.request.WarehouseSearchRequest;

import java.util.List;

@Repository
public interface CatWarehouseRepository extends JpaRepository<CatWarehouse, Integer> {

    @Query("SELECT new com.smart.manage_warehouse.model.dto.CatWarehouseDTO(cw.warehouseId, cw.warehouseCode, cw.warehouseName, " +
            "cw.location, cw.warehouseManagerId, cw.warehouseManagerName, cw.approvalStatus, cw.createdDTG, cw.createdBy, cw.status) " +
            "from CatWarehouse cw " +
            "where cw.deleted = 0 " +
            "and (:#{#filter.textSearch} is null or cw.warehouseCode LIKE concat('%', :#{#filter.textSearch}, '%') " +
            "     or cw.warehouseName LIKE concat('%', :#{#filter.textSearch}, '%')) " +
            "and (:#{#filter.warehouseCode} is null or cw.warehouseCode = :#{#filter.warehouseCode}) " +
            "and (:#{#filter.warehouseName} is null or cw.warehouseName = :#{#filter.warehouseName}) " +
            "and (:#{#filter.warehouseType} is null or cw.warehouseType = :#{#filter.warehouseType}) " +
            "and (:#{#filter.warehouseAddress} is null or cw.location LIKE concat('%', :#{#filter.warehouseAddress}, '%')) " +
            "AND (:#{#filter.status} IS NULL OR cw.status = :#{#filter.status}) " +
            "AND (:#{#filter.approvalStatus} IS NULL OR cw.approvalStatus = :#{#filter.approvalStatus}) " +
            "and (:#{#filter.createdDTG} is null or cast(cw.createdDTG as date) = cast(:#{#filter.createdDTG} as date)) " +
            "and (:#{#filter.createdBy} is null or cw.createdBy = :#{#filter.createdBy}) " +
            "and (:#{#filter.warehouseManagerId} is null or cw.warehouseManagerId = :#{#filter.warehouseManagerId}) " +
            "and (:#{#filter.warehouseManagerName} is null or cw.warehouseManagerName = :#{#filter.warehouseManagerName}) " +
            "group by cw.warehouseId, cw.warehouseCode, cw.warehouseName,cw.warehouseManagerName, cw.location, cw.warehouseManagerId, cw.approvalStatus, cw.createdDTG, cw.createdBy, cw.status " +
            " order by " +
            " (case when cw.warehouseCode like 'HO%' then 0 else 1 end)," +
            " (case when cw.warehouseCode like 'HO%' then cw.warehouseCode end) asc, " +
            " (case when cw.warehouseCode not like 'HO%' then cw.warehouseId end) desc")

    Page<CatWarehouseDTO> search(@Param("filter") WarehouseSearchRequest filter, Pageable pageable);

    CatWarehouse findByWarehouseName(String warehouseName);
    CatWarehouse findByWarehouseId(Integer warehouseId);

    CatWarehouse findByInputCodeAndDeleted(String inputCode, Integer deleted);

    boolean existsByWarehouseCode(String warehouseCode);


    @Query("SELECT COUNT(w) > 0 FROM CatWarehouse w WHERE w.warehouseCode = :warehouseCode and w.warehouseId <> :id")
    boolean existsByWarehouseCode(String warehouseCode, Integer id);

    List<CatWarehouse> findAllByDeleted(Integer deleted);



}




