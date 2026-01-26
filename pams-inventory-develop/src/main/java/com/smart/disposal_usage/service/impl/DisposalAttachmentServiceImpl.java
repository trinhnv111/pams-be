package com.smart.disposal_usage.service.impl;

import com.smart.client.utils.BaseResponseFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.common.utils.FileSevices;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DisposalAttachmentDTO;
import com.smart.disposal_usage.model.entity.DisposalWhAttachmentEntity;
import com.smart.disposal_usage.model.mapper.DisposalAttachmentMapper;
import com.smart.disposal_usage.repository.DisposalAttachmentRepository;
import com.smart.disposal_usage.repository.DisposalDisposalUsageDetailsRepository;
import com.smart.disposal_usage.repository.DisposalDisposalUsageOrdersRepository;
import com.smart.disposal_usage.service.DisposalAttachmentService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisposalAttachmentServiceImpl implements DisposalAttachmentService {
    private final DisposalAttachmentRepository disposalAttachmentRepository;
    private final FileSevices fileSevices;
    private final DisposalDisposalUsageDetailsRepository disposalDisposalUsageDetailsRepository;
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;

    @Override
    @Transactional
    public void deleteAttachment(Long attachmentId) {
        log.info("Delete attachment: {}", attachmentId);
        try {
            DisposalWhAttachmentEntity attachment = disposalAttachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
            if (Objects.nonNull(attachment.getRefId())) {
                var order = disposalUsageOrdersRepository
                        .findByOrderIdAndDeleted(Math.toIntExact(attachment.getRefId()), 0)
                        .orElse(null);
                if (Objects.nonNull(order)
                    && GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                        && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                        && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                    throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc xóa file");
                }
            }
            attachment.setDeleted(1);
            disposalAttachmentRepository.saveAndFlush(attachment);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error deleting attachment {}: {}", attachmentId, e.getMessage());
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    public Page<DisposalAttachmentDTO> getListAttachment(String code, Pageable pageable) {
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0279 - PENTEST - begin
        /// KHAI TM 24/04/2025 BUG-C0425-0265 BEGINNNNNNNNNNN
        var detail = disposalUsageOrdersRepository.findByCodeAndDeleted(code, 0);
        if(Objects.isNull(detail)) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        /// KHAI TM 24/04/2025 BUG-C0425-0265 BEGINNNNNNNNNNN
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0279 - PENTEST - end

        Page<DisposalWhAttachmentEntity> page = disposalAttachmentRepository.findByCodeAndDeletedAndFileError(code, GlobalConstant.NOT_DELETE,
                GlobalConstant.FILE_NO_ERROR, pageable);
        List<DisposalAttachmentDTO> results = page.stream()
                .map(DisposalAttachmentMapper.INSTANCE::toDto)
                .collect(Collectors.toList());

        return new PageImpl<>(results, pageable, page.getTotalElements());
    }



    @Override
    public DisposalWhAttachmentEntity create(DisposalWhAttachmentEntity disposalAttachment) {
        return disposalAttachmentRepository.save(disposalAttachment);
    }

    @Override
    public BaseResponseFile downloadAttachment(Long attachmentId) {
        DisposalWhAttachmentEntity attachment = disposalAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

        ///  22/04/2025 BEGINNNNNN
        var order = disposalUsageOrdersRepository.findByOrderIdAndDeleted(Math.toIntExact(attachment.getRefId()), 0);
        if(order.isEmpty()) {
            throw new ApplicationException(I18n.RECORD_NOT_EXITS);
        }
        ///  22/04/2025 ENDDDDDDD

        byte[] fileBytes = fileSevices.downloadFileEcm(attachment.getAdmAttachmentId());
        return new BaseResponseFile(
                fileBytes,
                attachment.getFileName(),
                attachment.getMimeType());

    }

    @Override
    public DisposalAttachmentDTO getAttachmentLogError(String code) {
//        var detail = disposalUsageOrdersRepository.findByCodeAndDeleted(code, 0);
//        if(Objects.isNull(detail)) {
//            return null;
//        }
        List<DisposalWhAttachmentEntity> resuilt = disposalAttachmentRepository.getLstFileError(code,
                GlobalConstant.NOT_DELETE,
                GlobalConstant.FILE_ERROR);
        if (CollectionUtils.isNotEmpty(resuilt)) {
            return DisposalAttachmentMapper.INSTANCE.toDto(resuilt.getFirst());
        }
        return null;
    }

}
