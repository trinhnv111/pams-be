package com.smart.warehouse.repository;

import com.nimbusds.openid.connect.sdk.assurance.evidences.attachment.AttachmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.warehouse.entity.WhAttachmentEntity;

import java.util.List;
import java.util.Optional;

public interface AttachmentRepository extends JpaRepository<WhAttachmentEntity, Long> {
    List<WhAttachmentEntity> findByRefIdAndType(Long refId, AttachmentType attachmentType);

    List<WhAttachmentEntity> findAllByCodeAndDeleted(String code, Integer deleted);
    List<WhAttachmentEntity> findAllByRefIdAndDeleted(Long refId, Integer deleted);

    long countByFileNameAndCodeAndDeleted(String fileName, String code, Integer deleted);
    //huydq - SSV - 22/04 - begin
    @Query("SELECT a FROM WhAttachmentEntity a WHERE a.attachmentId = :attachmentId AND a.deleted = 0 AND (" +
            "(a.code LIKE 'NK%' AND EXISTS (SELECT 1 FROM WhGoodsReceiptNoteEntity g WHERE g.goodsReceiptNoteId = a.refId AND g.deleted = 0)) OR " +
            "(a.code LIKE 'DN%' AND EXISTS (SELECT 1 FROM TransferTransferOrder t WHERE t.transferOrderId = a.refId AND t.deleted = 0)) OR " +
            "(a.code LIKE 'DC%' AND EXISTS (SELECT 1 FROM TransferDCTransferOrder d WHERE d.dcTransferOrderID = a.refId AND ((d.deleted = 0 and d.status <> 0) or (d.deleted = 1 and d.status = 0)))) OR " +
            "(a.code LIKE 'TN%' AND EXISTS (SELECT 1 FROM RrReturnReceipt r WHERE r.id = a.refId AND r.deleted = 0)))")
    Optional<WhAttachmentEntity> findByIdAndExistsInMainFlow(@Param("attachmentId") Long attachmentId);
    List<WhAttachmentEntity> findAllByAttachmentIdInAndDeleted(List<Integer> attachmentId, Integer deleted);

//huydq - SSV - 22/04 - end
    Optional<WhAttachmentEntity> findByAttachmentIdAndDeleted(Integer attachmentId, Integer deleted);


    @Query("SELECT a FROM WhAttachmentEntity a WHERE a.attachmentId = :attachmentId AND a.deleted = 0")
    Optional<WhAttachmentEntity> findAllByAttachmentIdAndDeleted(@Param("attachmentId") Integer attachmentId);


}

