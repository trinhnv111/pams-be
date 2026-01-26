package com.smart.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.TransferWarehouse;

import java.util.Optional;

@Repository
public interface DcTransferWarehouseRepository extends JpaRepository<TransferWarehouse, Integer> {
    Optional<TransferWarehouse> findByWarehouseIdAndDeleted(Integer warehouseId, Integer deleted);
}

