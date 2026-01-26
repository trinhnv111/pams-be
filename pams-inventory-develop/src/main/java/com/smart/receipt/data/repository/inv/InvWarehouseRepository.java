package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvWarehouse;

import java.util.Optional;

@Repository
public interface InvWarehouseRepository
    extends JpaRepository<InvWarehouse, Long>, JpaSpecificationExecutor<InvWarehouse> {

    Optional<InvWarehouse> findTopByOrderById();
}
