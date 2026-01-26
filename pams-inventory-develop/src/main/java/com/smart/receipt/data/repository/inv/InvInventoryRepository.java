package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvInventory;

import java.util.Optional;

@Repository
public interface InvInventoryRepository
    extends JpaRepository<InvInventory, Long>, JpaSpecificationExecutor<InvInventory> {

    Optional<InvInventory> findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(Long commodityTypeCategoryID);
}
