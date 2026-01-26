package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrTransferOrder;

import java.util.List;

@Repository
public interface RrTransferOrderRepository extends JpaRepository<RrTransferOrder, Integer> {
    boolean existsByFromWarehouseIDAndStatus(Integer warehouseId, int i);

    List<RrTransferOrder> findAllByFromWarehouseIDAndStatus(Integer fromWarehouseID, Integer status);

    List<RrTransferOrder> findAllByCodeAndDeleted(String code, Integer deleted);
}

