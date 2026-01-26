package com.smart.disposal_usage.repository;

import com.nimbusds.openid.connect.sdk.assurance.evidences.attachment.AttachmentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smart.disposal_usage.model.entity.DisposalWhAttachmentEntity;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DisposalAttachmentRepository extends JpaRepository<DisposalWhAttachmentEntity, Long> {
    List<DisposalWhAttachmentEntity> findByRefIdAndType(Long refId, AttachmentType attachmentType);

    @Query(value = "select d from DisposalWhAttachmentEntity d " +
            " where d.code = :code and d.deleted = :deleted and (d.fileError is null or d.fileError = :fileError)")
    Page<DisposalWhAttachmentEntity> findByCodeAndDeletedAndFileError(String code, int deleted, int fileError, Pageable pageable);

    @Query(value = "select d from DisposalWhAttachmentEntity d " +
            " where d.code = :code and d.deleted = :deleted and d.fileError = :fileError" +
            " order by d.createdDTG desc ")
    List<DisposalWhAttachmentEntity> getLstFileError(String code, int deleted, int fileError);


}
