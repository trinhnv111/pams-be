package com.smart.warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.common.enums.Status;
import com.smart.warehouse.entity.WhWarehouseEntity;

import java.util.List;
import java.util.Optional;

public interface WarehouseRepository extends JpaRepository<WhWarehouseEntity, Integer> {
    @Query("SELECT w FROM WhWarehouseEntity w WHERE w.warehouseId = :id AND w.deleted = :deleted")
    Optional<WhWarehouseEntity> findByIdAndDeletedIs(@Param("id") Integer id, @Param("deleted") Integer deleted);

    List<WhWarehouseEntity> findAll();

    List<WhWarehouseEntity> findAllByDeleted(Integer integer);
    List<WhWarehouseEntity> findAllByDeletedAndStatus(Integer deleted, Status status);

    @Query("SELECT w FROM WhWarehouseEntity w WHERE w.warehouseId in (:id) AND w.deleted = :deleted")
    List<WhWarehouseEntity> findByIdInAndDeletedIs(@Param("id") List<Integer> id, @Param("deleted") Integer deleted);
}

