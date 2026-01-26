package com.smart.disposal_usage.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.entity.DisposalTransferOrdersEntity;

import java.util.List;

@Repository
public interface DisposalTransferOrdersRepository extends JpaRepository<DisposalTransferOrdersEntity, Integer> {


    @Query(value = """
                SELECT new com.smart.disposal_usage.model.dto.InventoryDto(
                    b.inventoryId,
                    b.commodityCodeL0,
                    b.quantity,
                    b.exportquantity,
                    b.unitPrice,
                    b.commodityNameL1,
                    b.commodityCodeL1,
                    b.commodityNameL2,
                    b.commodityCodeL2,
                    b.commodityTypeCategoryID,
                    cast (a.quantityUsed as int),
                    b.goodsReceiptNoteDetailID,
                    b.inventoryParentId)
                from
                    (
                    select
                       d.inventoryId as inventoryId,
                        count(1) as quantityUsed
                    from
                        DisposalTransferDetail d
                    where
                        d.transferOrderID = :transferOrderId
                    GROUP by
                        d.inventoryId )  a,
                    DisposalInventory  b
                where
                    a.inventoryId = b.inventoryId
                    and b.active <> 0
            """)
    List<InventoryDto> findListInventoryTransfer(Integer transferOrderId);

    Page<DisposalTransferOrdersEntity> findAllByCodeContainingAndStatus(String code,int status, Pageable pageable);
}
