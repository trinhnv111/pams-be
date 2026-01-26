package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrTransferInventoryContract;

import java.util.Collection;
import java.util.List;

@Repository
public interface RrTransferInventoryContractRepository extends JpaRepository<RrTransferInventoryContract, Integer> {
    List<RrTransferInventoryContract> findAllByTransferDetailsIDInAndDeleted(Collection<Integer> transferDetailsID, Integer deleted);

    List<RrTransferInventoryContract> findAllByInventoryIDInAndDeleted(List<Integer> inventoryId, Integer noDelete);
}
