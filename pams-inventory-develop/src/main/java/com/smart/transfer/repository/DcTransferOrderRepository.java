package com.smart.transfer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.common.approval_process.model.dto.TransferOrderEmailDTO;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.model.dto.DcTransferOrderDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface DcTransferOrderRepository extends JpaRepository<TransferDCTransferOrder, Integer> {

    Optional<TransferDCTransferOrder> findByCodeAndDeleted(String code, int notDelete);

    @Query("""
    SELECT new com.smart.transfer.model.dto.DcTransferOrderDTO(
        ord.dcTransferOrderID,
        ord.code,
        ord.createdBy,
        ord.createdDTG,
        ord.status,
        cm.commonName,
        ord.fromWarehouseName,
        ord.updatedDTG,
        ord.error,
        ord.internalTransferProposal
    )
    from TransferDCTransferOrder ord
    left join TransferCommon cm on ord.transferType = cm.commonCode

    where ord.deleted = 0 
    and (ord.internalTransferProposal IS NULL OR ord.internalTransferProposal <> 1)
    and (
        (:#{#filter.textSearch} is null or ord.code LIKE %:#{#filter.textSearch}%)
        or (:#{#filter.textSearch} is null or ord.fromWarehouseName LIKE %:#{#filter.textSearch}%)
    )
    and (:#{#filter.transferCode} is null or ord.code LIKE %:#{#filter.transferCode}%)
    and (:#{#filter.fromWarehouse} is null or ord.fromWarehouseName LIKE %:#{#filter.fromWarehouse}%)
    and (:#{#filter.transferType} is null or cm.commonCode LIKE %:#{#filter.transferType}%)
    and (
        (:#{#filter.fromDate} is null or cast(ord.createdDTG as date) >= cast(:#{#filter.fromDate} as date))
        and (:#{#filter.toDate} is null or cast(ord.createdDTG as date) <= cast(:#{#filter.toDate} as date))
    )
    and (:#{#filter.createdFullName} is null or ord.createdBy LIKE %:#{#filter.createdFullName}%)
    and (:#{#filter.status} is null or ord.status = :#{#filter.status})
    and (:#{#filter.isTransfer} is null)
    group by ord.dcTransferOrderID, ord.code, ord.transferOrderID, ord.fromWarehouseID, ord.fromWarehouseName,
        cm.commonName, ord.type, ord.error, ord.personalizedCard, ord.status, ord.deleted,
        ord.version, ord.createdBy, ord.createdDTG, ord.updatedBy, ord.updatedDTG,
        ord.internalTransferProposal
    order by ord.createdDTG desc
""")
    Page<DcTransferOrderDTO> searchForDcTransfer(@Param("filter") DcTransferOrderDTO.Request filter, Pageable pageable);
    List<TransferDCTransferOrder> findAllByDeletedOrderByCreatedDTGDesc(Integer deleted);

    @Query("""
            SELECT MAX(c.code)
                FROM TransferDCTransferOrder c
                WHERE c.code LIKE concat( :prefix, "%")
            """)
    String findMaxCodeByPrefix(String prefix);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
                UPDATE TransferDCTransferOrder c
                SET c.status = :status
                WHERE c.dcTransferOrderID = :dcTransferOrderId
            """)
    int updateStatus(Long dcTransferOrderId, Integer status);

    @Query("select distinct new com.smart.transfer.model.dto.DcTransferOrderDTO(ord.createdBy) " +
            "from TransferDCTransferOrder ord where ord.deleted = 0 and ord.createdBy IS NOT NULL")
    List<DcTransferOrderDTO> findCreatedFullName();

    @Transactional
    @Modifying
    @Query("UPDATE TransferDCTransferOrder e SET e.status = :status WHERE e.dcTransferOrderID = :dcTransferOrderId")
    int markOrderAsStatus(@Param("status") Integer status, @Param("dcTransferOrderId") Integer dcTransferOrderId);


    TransferDCTransferOrder findByDcTransferOrderID(Integer dcTransferOrderID);
    Optional<TransferDCTransferOrder> findByDcTransferOrderIDAndDeleted(Integer dcTransferOrderID, Integer deleted);
    @Query("""
    SELECT new com.smart.common.approval_process.model.dto.TransferOrderEmailDTO(
        t.code, 
        c.commonName, 
        SUM(d.dcQuantityTransfer)
    )
    FROM TransferDCTransferOrder dc
    JOIN TransferDCTransferDetail d ON d.dcTransferOrderID = dc.dcTransferOrderID
    JOIN TransferTransferDetail td ON td.transferDetailsId = d.transferDetailsID
    JOIN TransferTransferOrder t ON t.transferOrderId = td.transferOrderId
    JOIN TransferCommon c ON c.commonCode = t.transferBase
    WHERE dc.dcTransferOrderID = :dcTransferOrderId 
    AND dc.status = 12 
    AND dc.deleted = 0 
    AND d.deleted = 0 
    AND td.deleted = 0 
    AND t.deleted = 0
    GROUP BY t.transferOrderId, t.code, c.commonName
""")
    List<TransferOrderEmailDTO> findTransferOrderEmailInfoByDcTransferOrderId(@Param("dcTransferOrderId") Integer dcTransferOrderId);

    @Query("""
    SELECT new com.smart.transfer.model.dto.DcTransferOrderDTO(
        ord.dcTransferOrderID,
        ord.code,
        ord.createdBy,
        ord.createdDTG,
        ord.status,
        cm.commonName,
        ord.fromWarehouseName,
        ord.updatedDTG,
        ord.error,
        ord.internalTransferProposal
    )
    from TransferDCTransferOrder ord
    left join TransferCommon cm on ord.transferType = cm.commonCode
    left join TransferDCTransferDetail detail on detail.transferOrderId = ord.transferOrderID

    where ord.deleted = 0
    and (:#{#filter.transferCode} is null or trim(:#{#filter.transferCode}) = '' \s
     or ord.code LIKE %:#{#filter.transferCode}%)
    and (:#{#filter.status} is null or ord.status = :#{#filter.status})
    and (COALESCE(:excludedIds, NULL) IS NULL OR ord.dcTransferOrderID NOT IN :excludedIds)
    and (:#{#filter.fromWarehouseId} is null or ord.fromWarehouseID = :#{#filter.fromWarehouseId})
    and (COALESCE(:excludedIdsToWarehouse, NULL) IS NULL OR ord.dcTransferOrderID IN :excludedIdsToWarehouse)
    group by ord.dcTransferOrderID, ord.code, ord.transferOrderID, ord.fromWarehouseID, ord.fromWarehouseName,
        cm.commonName, ord.type, ord.error, ord.personalizedCard, ord.status, ord.deleted,
        ord.version, ord.createdBy, ord.createdDTG, ord.updatedBy, ord.updatedDTG
    order by ord.dcTransferOrderID desc
""")
    Page<DcTransferOrderDTO> searchDcTransferForExportUsing(@Param("filter") DcTransferOrderDTO.Request filter,
                                                            @Param("excludedIds") List<Integer> excludedIds,
                                                            @Param("excludedIdsToWarehouse") List<Integer> excludedIdsToWarehouse,
                                                            Pageable pageable);

    List<TransferDCTransferOrder> findAllByDcTransferOrderIDIn(List<Integer> transferOrderID);

    @Query(
            value = """
            SELECT 
                a.AttachmentID,
                a.Adm_AttachmentID,
                a.RefID,
                a.Type,
                a.FileName,
                a.FileNameECM,
                a.MimeType,
                a.Status,
                a.CreatedBy,
                a.CreatedDTGUTC,
                a.UpdatedDTGUTC,
                a.FullName,
                a.ApproverBy,
                a.ApproverFullName
            from card.wh_Attachment a
            join card.wh_TransferOrders t ON a.RefID = t.TransferOrderID
            WHERE a.RefID in (:refIds)
              AND a.Code LIKE 'DN%'
              AND a.Deleted = 0
              AND t.Deleted = 0
            ORDER BY a.CreatedDTGUTC DESC
            """,
            nativeQuery = true
    )
    List<Object[]> findAttachmentNativeByRefIdIn(@Param("refIds") List<Integer> refIds, Pageable pageable);

    //huydq - SSV - 02/06 - begin
    @Query("SELECT COUNT(t.code) FROM TransferDCTransferOrder t WHERE t.deleted = 0  AND t.createdDTG BETWEEN :startOfDay AND :endOfDay")
    Integer countDCTransferOrderByCreatedDTG(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );
    //huydq - SSV - 02/06 - end
    @Modifying
    @Transactional
    @Query(value = "UPDATE card.wh_DCTransferOrders SET Status = :status WHERE DCTransferOrderID = :dcTransferOrderId", nativeQuery = true)
    void updateStatus(@Param("dcTransferOrderId") Integer dcTransferOrderId, @Param("status") Integer status);
    @Query("SELECT d FROM TransferDCTransferDetail d WHERE d.dcTransferOrderID = :dcTransferOrderId AND d.deleted = 0 ORDER BY d.createdDTG DESC")
    List<TransferDCTransferDetail> findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(@Param("dcTransferOrderId") Integer dcTransferOrderId);

    @Query(" select distinct (d.dcTransferOrderID) " +
            " from DisposalWhDisposalUsageDetails a " +
            " join DisposalWhDisposalUsageOrders b on a.code = b.code " +
            " join TransferDCTransferDetail c on a.dCTransferDetailsID is not null " +
            " and a.dCTransferDetailsID = c.dcTransferDetailsID " +
            " join TransferDCTransferOrder d on c.dcTransferOrderID = d.dcTransferOrderID " +
            " where a.deleted = 0 and b.deleted = 0 and b.status <> 13 and b.saveDraft = 0 ")
    List<Integer> findExcludedTransferOrderIDs ();

    @Query(" select distinct (a.dcTransferOrderID) " +
            " from TransferDCTransferDetail a " +
            " join TransferDCTransferOrder b On b.dcTransferOrderID = a.dcTransferOrderID " +
            " and b.deleted = 0 and b.status = 12 " +
            " where a.deleted = 0 and a.toWarehouseID = :toWarehouseId")
    List<Integer> findTransferOrderIDsByToWarehouseId (@Param("toWarehouseId") Integer toWarehouseId);

    List<TransferDCTransferOrder> findAllByCodeAndDeleted(String code, Integer deleted);
}
