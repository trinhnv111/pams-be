package com.smart.warehouse.services.impl;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.BaseResponseFile;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.utils.FileSevices;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.repository.DcTransferOrderRepository;
import com.smart.transfer.repository.request.TransferOrderRequestRepository;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.model.request.FileNameRequest;
import com.smart.warehouse.repository.AttachmentRepository;
import com.smart.warehouse.repository.CommodityTypeCategoryRepository;
import com.smart.warehouse.repository.GoodsReceiptNoteRepository;
import com.smart.warehouse.repository.custom.AttachmentRepositoryCustom;
import com.smart.warehouse.services.AttachmentService;
import com.smart.warehouse_return.repository.RrReturnReceiptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final AttachmentRepositoryCustom attachmentRepositoryCustom;
    private final TransferOrderRequestRepository transferOrderRepository;
    private final FileSevices fileSevices;
    private final GoodsReceiptNoteRepository goodsReceiptNoteRepository;
    private final RrReturnReceiptRepository rrReturnReceiptRepository;
    private  final DcTransferOrderRepository dcTransferOrderRepository;
    private final CommodityTypeCategoryRepository commodityTypeCategoryRepository;
    private record AttachmentInfo(String code, int refType) {}

    @Override
    @Transactional(readOnly = true)
    public Page<AttachmentDTO> getAttachmentByRefId(Integer type, Integer refId, Integer page, Integer size) {
        log.info("Get attachments by refId: {}", refId);
        try {
            ///  24/04/2025 BUG-C0425-0248 BEGINNNNNNN
            if(type == 2) {
                Optional<TransferTransferOrder> transferOrder = transferOrderRepository.findByTransferOrderIdAndDeleted(refId, 0);
                if(transferOrder.isEmpty()) {
                    throw new ApplicationException(I18n.RECORD_NOT_EXITS);
                }
            }
            ///  24/04/2025 BUG-C0425-0248 ENDDDDDDD

            return attachmentRepositoryCustom.findAttachments(type, refId, PageRequest.of(page, size));
        } catch (Exception e) {
            log.error("Error getting attachments for refId {}: {}", refId, e.getMessage());
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public AttachmentDTO uploadSupplementaryDocument(Integer type, Long refId, MultipartFile file) {
        if (Objects.nonNull(refId)) {
//            var goodsReceiptNote = goodsReceiptNoteRepository
//                    .findByGoodsReceiptNoteIdAndDeleted(Math.toIntExact(refId),GlobalConstant.NOT_DELETE)
//                    .orElse(null);
            var dcTransfer = dcTransferOrderRepository.findByDcTransferOrderID(Math.toIntExact(refId));
            if (Objects.nonNull(dcTransfer) && (Objects.nonNull(dcTransfer.getStatus())
                    && GlobalConstant.STATUS_NHAP != dcTransfer.getStatus()
                    && GlobalConstant.STATUS_TAO_MOI != dcTransfer.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != dcTransfer.getStatus()
                    && GlobalConstant.STATUS_BO_SUNG_HO_SO != dcTransfer.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != dcTransfer.getStatus())) {
                throw new ApplicationException("Trạng thái phiếu không được upload file");
            }
        }
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(file)
                .type(AttachmentType.SUPPLEMENTARY_DOCUMENT)
                .build();

        return saveAttachment(type, request);
    }
    //BUG-C0425-0281
    //huydq - SSV - 24/04 - begin
    @Override
    @Transactional
    public AttachmentDTO saveAttachment(Integer type, AttachmentRequest request) {
        log.info("Save attachment for refId: {}", request.getRefId());
        try {
            AttachmentInfo info = switch (type) {
                case 1 -> {
                    String code = goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted
                                    (request.getRefId().intValue(),0)
                            .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS))
                            .getCode();
                    yield new AttachmentInfo(code, ApprovalType.WAREHOUSE.getRefType());
                }
                case 2 -> {
                    String code = transferOrderRepository.findByTransferOrderIdAndDeleted(
                                    request.getRefId().intValue(),0)
                            .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS))
                            .getCode();
                    yield new AttachmentInfo(code, ApprovalType.TRANSFER_TRANSFER.getRefType());
                }
                //huydq - SSV - 12/05 - begin
                case 3 -> {
                    ///  26/04/2025 mkhai BEGINNNNNNN
//                    String code = dcTransferOrderRepository.findByDcTransferOrderIDAndDeleted
//                                    (request.getRefId().intValue(),0)
//                            .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS))
//                            .getCode();

                    TransferDCTransferOrder order = dcTransferOrderRepository.findByDcTransferOrderID(request.getRefId().intValue());
                    if(order == null) {
                        throw new ApplicationException(I18n.RECORD_NOT_EXITS);
                    }
                    /// 19/05/2025 mkhai fix pentest BUG-C0425-0281 BEGINNNNNNNNNNN
                    if ((order.getDeleted() == 0 && order.getStatus() != 1 && order.getStatus() != 3
                            && order.getStatus() != 7 && order.getStatus() != 5)
                            || (order.getDeleted() == 1 && order.getStatus() != 0)) {
                        throw new ApplicationException(I18n.RECORD_NOT_EXITS);
                    }
                    /// 19/05/2025 mkhai fix pentest BUG-C0425-0281 ENDDDDDDD
                    ///  26/04/2025 mkhai ENDDDDDDDDDDDDDDD
                    yield new AttachmentInfo(order.getCode(), ApprovalType.TRANSFER_RECEIPT.getRefType());
                }
                //huydq - SSV - 12/05 - end
                case 4 -> {
                    String code = rrReturnReceiptRepository.findByIdAndDeleted(request.getRefId().intValue(),0)
                            .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS))
                            .getCode();
                    yield new AttachmentInfo(code, ApprovalType.RETURN.getRefType());
                }
                case 5 -> {
                    String code = commodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(
                                    (long) request.getRefId().intValue(),0)
                            .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS))
                            .getCode();
                    yield new AttachmentInfo("HHDV." +code, ApprovalType.COMMODITYTYPECATEGORY.getRefType());
                }
                default -> throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
            };
            return fileSevices.saveAttachment(info.code(), null,
                    (long) info.refType(),
                    Status.CREATED,  request);

        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error saving attachment: {}", e.getMessage());
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
    ////huydq - SSV - 24/04 - end


    @Override
    @Transactional
    public void deleteAttachment(Long attachmentId) {
        log.info("Delete attachment: {}", attachmentId);
        try {
            WhAttachmentEntity attachment = attachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            if (attachment.getType().equals(AttachmentType.HANDOVER_RECORD)) {
                throw new ApplicationException("Không thể xóa biên bản ban giao");
            }
            if (attachment.getStatus().equals(Status.SYSTEM_FILE.getValue())) {
                throw new ApplicationException("Không thể xóa tài liệu được sinh ra từ hệ thống");
            }
            if (Objects.nonNull(attachment) && Strings.isNotBlank(attachment.getCode())) {
                if (attachment.getCode().contains(GlobalConstant.DE_NGHI_DIEU_CHUYEN_PREFIX)) {
                    var check = transferOrderRepository.findByTransferOrderId(attachment.getRefId())
                            .orElse(null);
                    if (Objects.nonNull(check) && GlobalConstant.STATUS_TAO_MOI != check.getStatus()
                            && GlobalConstant.STATUS_DON_VI_TU_CHOI != check.getStatus()
                            && GlobalConstant.STATUS_TU_CHO_HO_SO != check.getStatus()
                            && GlobalConstant.STATUS_BO_SUNG_HO_SO != check.getStatus()) {
                        throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc xóa file");
                    }
                }
                if (attachment.getCode().contains(GlobalConstant.NHAP_KHO_PREFIX)) {
                    var goodsReceiptNote = goodsReceiptNoteRepository
                            .findByGoodsReceiptNoteIdAndDeleted(attachment.getRefId(),GlobalConstant.NOT_DELETE)
                            .orElse(null);
                    if (Objects.nonNull(goodsReceiptNote) && (Objects.nonNull(goodsReceiptNote.getStatus())
                            && GlobalConstant.STATUS_TAO_MOI != goodsReceiptNote.getStatus().getValue()
                            && GlobalConstant.STATUS_DON_VI_TU_CHOI != goodsReceiptNote.getStatus().getValue()
                            && GlobalConstant.STATUS_TU_CHO_HO_SO != goodsReceiptNote.getStatus().getValue()
                            && GlobalConstant.STATUS_BO_SUNG_HO_SO != goodsReceiptNote.getStatus().getValue())) {
                        throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc xóa file");
                    }
                }
                if (attachment.getCode().contains(GlobalConstant.DIEU_CHUYEN_PREFIX)) {
                    var transferOrder = transferOrderRepository
                            .findByTransferOrderId(attachment.getRefId())
                            .orElse(null);
                    if (Objects.nonNull(transferOrder) && (Objects.nonNull(transferOrder.getStatus())
                            && GlobalConstant.STATUS_TAO_MOI != transferOrder.getStatus()
                            && GlobalConstant.STATUS_DON_VI_TU_CHOI != transferOrder.getStatus()
                            && GlobalConstant.STATUS_TU_CHO_HO_SO != transferOrder.getStatus()
                            && GlobalConstant.STATUS_BO_SUNG_HO_SO != transferOrder.getStatus())) {
                        throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc xóa file");
                    }
                }
                if (attachment.getCode().contains(GlobalConstant.TAI_NHAP_PREFIX)) {
                    var returnReceipt = rrReturnReceiptRepository
                            .findByIdAndDeleted(attachment.getRefId(),GlobalConstant.NOT_DELETE)
                            .orElse(null);
                    if (Objects.nonNull(returnReceipt) && (Objects.nonNull(returnReceipt.getStatus())
                            && GlobalConstant.STATUS_TAO_MOI != returnReceipt.getStatus()
                            && GlobalConstant.STATUS_DON_VI_TU_CHOI != returnReceipt.getStatus()
                            && GlobalConstant.STATUS_TU_CHO_HO_SO != returnReceipt.getStatus()
                            && GlobalConstant.STATUS_BO_SUNG_HO_SO != returnReceipt.getStatus())) {
                        throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc xóa file");
                    }
                }
            }

            attachment.setDeleted(1);
            attachmentRepository.save(attachment);

        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error deleting attachment {}: {}", attachmentId, e.getMessage());
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
    //huydq - SSV - 22/04 - begin
    //BUG-C0425-0242
    @Override
    public BaseResponseFile downloadAttachment(Long attachmentId) {
        WhAttachmentEntity attachment = attachmentRepository.findByIdAndExistsInMainFlow(attachmentId)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy tệp đính kèm hoặc bản ghi chính đã bị xóa"));

        byte[] fileBytes = fileSevices.downloadFileEcm(attachment.getAdmAttachmentId());

        return new BaseResponseFile(
                fileBytes,
                attachment.getFileName(),
                attachment.getMimeType());
    }
    //huydq - SSV - 22/04 - end

    @Override
    public Boolean checkExistFileName(FileNameRequest request) {
        log.info("Checking file name: {}", request.getFileName());

        if (StringUtils.isBlank(request.getFileName())) {
            log.warn("File name is blank or null");
            return false;
        }

        try {
            long count = attachmentRepository.countByFileNameAndCodeAndDeleted(request.getFileName().trim(),request.getCode(), 0);
            log.info("Found {} files with name: {}", count, request.getFileName());

            return count > 0;

        } catch (Exception e) {
            log.error("Error checking file existence: {}", e.getMessage());
            return false;
        }
    }
}
