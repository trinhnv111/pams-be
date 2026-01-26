package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvAttachment;

@Repository
public interface InvAttachmentRepository
    extends JpaRepository<InvAttachment, Long>, JpaSpecificationExecutor<InvAttachment> {}
