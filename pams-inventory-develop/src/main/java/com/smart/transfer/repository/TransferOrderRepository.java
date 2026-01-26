package com.smart.transfer.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.TransferOrderGeneralInformationDTO;

import java.util.List;
import java.util.Optional;


@Repository
public interface TransferOrderRepository extends JpaRepository<TransferTransferOrder, Integer> {
    @Query(value = """
    SELECT 
        c1.CommonName as transferType,
        c2.CommonName as transferBaseCommon,
        t.TransferBase as transferBase,
        c3.CommonName as transferCardTypeName,
        t.Code as transferCode,
        CONVERT(NVARCHAR(MAX), t.TransferReason) as transferReason,
        t.CreatedDTG as createdDTG, 
        t.OrganizationName as organizationName,
        t.Status as status,
        CONVERT(NVARCHAR(MAX), t.TransferCardType) as transferCardType,
        w1.Name as fromWarehouseName,
        w2.Name as toWarehouseName,
        t.ToOrganization as toOrganization,
        t.FromOrganization as fromOrganization,
        t.CreatedFullName as createdFullName,
        t.TransferOrderDTG as transferOrderDTG,
        t.RequestForIssuanceUser as requestForIssuanceUser,
        t.ControlledByUser as controlledByUser,
        t.DeptManagerOperationsSupportUser as deptManagerOperationsSupportUser,
        t.IssuingPartyUser as issuingPartyUser,
        t.ReceivingPartyUser as receivingPartyUser,
        t.PlatformMerchantManagerUser as platformMerchantManagerUser,
        t.ExecutiveBoardDigitalOpsCardCenterUser as executiveBoardDigitalOpsCardCenterUser,
        t.ImportFileStatus as importFileStatus,
        t.LogError as logError,
        t.code as code,
        t.LogErrorCreateDcTransfer as logErrorCreateDcTransfer,
        t.StatusSendApproval as statusSendApproval,
        t.TransferType as transferTypeCode 
    from card.wh_TransferOrders t
    LEFT join card.wh_Common_Card c1 ON c1.CommonCode = t.TransferType
    LEFT join card.wh_Common_Card c2 ON c2.CommonCode = CONVERT(NVARCHAR(MAX), t.TransferBase)
    LEFT join card.wh_Common_Card c3 ON c3.CommonCode = t.TransferCardType
    LEFT join card.wh_Warehouse w1 ON w1.WarehouseID = t.FromWarehouseID 
    LEFT join card.wh_Warehouse w2 ON w2.WarehouseID = t.ToWarehouseID
    WHERE t.TransferOrderID = :transferOrderId and t.Deleted = 0
    """, nativeQuery = true)
    TransferOrderGeneralInformationDTO findTransferGeneralInformationById(@Param("transferOrderId") Integer transferOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE TransferTransferOrder e SET e.deleted = 1 WHERE e.transferOrderId = :transferOrderId")
    int markOrderAsDeleted(@Param("transferOrderId") Integer transferOrderId);

    @Transactional
    @Modifying
    @Query("UPDATE TransferTransferOrder e SET e.status = :status WHERE e.transferOrderId = :transferOrderId")
    int markOrderAsStatus(@Param("status") Integer status, @Param("transferOrderId") Integer transferOrderId);


    @Query("SELECT t.status FROM TransferTransferOrder t WHERE t.transferOrderId = :id and t.deleted = 0")
    Integer findStatusById(@Param("id") Integer id);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = """
    UPDATE card.wh_TransferOrders 
    SET Status = :status 
    WHERE TransferOrderID = :transferOrderId 
    AND Deleted = 0
    """, nativeQuery = true)
    int updateStatus(@Param("transferOrderId") Long transferOrderId,
                     @Param("status") Integer status);


    Optional<TransferTransferOrder> findByTransferOrderIdAndDeleted(Integer transferOrderId, Integer deleted);

    @Query(value = """
            SELECT TOP 1 t.*
            from card.wh_TransferOrders t 
            WHERE t.Code LIKE :prefix% 
            AND t.Deleted = 0
            ORDER BY t.Code DESC
            """, nativeQuery = true)
    Optional<TransferTransferOrder> findFirstByCodeStartingWithOrderByCodeDesc(@Param("prefix") String prefix);

    List<TransferTransferOrder> findByTransferOrderIdIn(List<Integer> transferOrderIds);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional
    @Query("SELECT t FROM TransferTransferOrder t WHERE t.transferOrderId = :transferOrderId AND t.deleted = 0")
    Optional<TransferTransferOrder> findByTransferOrderIdWithLock(Integer transferOrderId);

    TransferTransferOrder findByTransferOrderId(Integer transferOrderId);
}
