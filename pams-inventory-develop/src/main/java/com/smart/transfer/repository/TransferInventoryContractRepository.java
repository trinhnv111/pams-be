package com.smart.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.TransferTransferInventoryContract;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransferInventoryContractRepository extends JpaRepository<TransferTransferInventoryContract, Integer> {
    @Query(nativeQuery = true, value = """
        SELECT 
            :transferDetailId as transferDetailsId,
            i.inventoryId as inventoryId,
            a.ContractNo as contractNo,
            g.AssignmentCode as assignmentCode,
            i.Quantity as transferQuantity,
            GETDATE() as createdDTG,
            i.UnitPrice as unitPrice,
            g.AssignmentCode as assignmentCode
        from card.wh_TransferDetails td
        join card.wh_TransferOrders tfo ON td.TransferOrderID = tfo.TransferOrderID
        join card.wh_Inventory i ON i.CommodityTypeCategoryID = td.CommodityTypeCategoryID
            AND i.wareHouseID = tfo.FromWarehouseID
        LEFT join card.wh_GoodsReceiptNoteDetail g ON g.GoodsReceiptNoteDetailID = i.GoodsReceiptNoteDetailID
        LEFT join card.wh_Assignment a ON a.AssignmentCode = g.AssignmentCode
        LEFT join card.wh_TransferInventoryContract tic ON tic.TransferDetailsID = td.TransferDetailsID
            AND tic.InventoryID = i.InventoryID
            AND tic.ContractNo = a.ContractNo 
            AND tic.AssignmentCode = g.AssignmentCode
            AND tic.Deleted = 0
        WHERE td.TransferDetailsID = :transferDetailId
            AND i.Deleted = 0
            AND tic.TransferInventoryContractID IS NULL
        ORDER BY i.CreatedDTG ASC
    """)
    List<Object[]> findTransferInventoryContractData(@Param("transferDetailId") Integer transferDetailId);
    @Query("""
        SELECT tic FROM TransferTransferInventoryContract tic
        WHERE tic.transferDetailsId = :transferDetailsId 
        AND tic.inventoryId = :inventoryId
        AND tic.deleted = 0
        AND tic.contractNo = :contractNo
        AND tic.assignmentCode = :assignmentCode
    """)
    Optional<TransferTransferInventoryContract> findExistingContract(
            @Param("transferDetailsId") Integer transferDetailsId,
            @Param("inventoryId") Integer inventoryId,
            @Param("contractNo") String contractNo,
            @Param("assignmentCode") String assignmentCode
    );
}
