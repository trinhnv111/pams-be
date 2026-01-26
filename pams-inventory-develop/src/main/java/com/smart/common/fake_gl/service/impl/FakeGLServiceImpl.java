package com.smart.common.fake_gl.service.impl;

import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.repository.DisposalInventoryTagRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.fake_gl.service.FakeGLService;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.repository.DisposalDisposalUsageOrdersRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.warehouse.entity.WhHistory;
import com.smart.warehouse.repository.GoodsReceiptNoteRepository;
import com.smart.warehouse.repository.HistoryRepository;
import com.smart.warehouse.repository.WarehouseInventoryRepository;
import com.smart.warehouse_return.entity.RrInventory;
import com.smart.warehouse_return.entity.RrInventoryTag;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.entity.RrReturnReceiptDetail;
import com.smart.warehouse_return.repository.RrInventoryRepository;
import com.smart.warehouse_return.repository.RrInventoryTagRepository;
import com.smart.warehouse_return.repository.RrReturnReceiptDetailRepository;
import com.smart.warehouse_return.repository.RrReturnReceiptRepository;

import java.time.LocalDateTime;
import java.util.*;

import static com.smart.common.approval_process.enums.ApprovalType.DISPOSAL_USAGE_ORDER;

@Slf4j
@Service
@RequiredArgsConstructor
public class FakeGLServiceImpl implements FakeGLService {
    private static final Integer STATUS_GL = 12;
    private final GoodsReceiptNoteRepository receiptRepository;
    private final HistoryRepository historyRepository;
    private final WarehouseInventoryRepository inventoryRepository;
    private final RrReturnReceiptRepository returnReceiptRepository;
    private final RrInventoryTagRepository rrInventoryTagRepository;
    private final RrInventoryRepository rrInventoryRepository;
    private final RrReturnReceiptDetailRepository rrReturnReceiptDetailRepository;
    private final RrReturnReceiptRepository rrReturnReceiptRepository;
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;
    private final DcTransferOrderRepository transferDCTransferOrderRepository;
    private final TransferInventoryTagRepository transferInventoryTagRepository;
    private final TransferInventoryRepository transferInventoryRepository;
    private final TransferDetailRepository transferDetailRepository;
    private final DcTransferDetailRepository dcTransferDetailRepository;
    private final TransferTransferOrderRepository transferOrderRepository;
    private final NativeQueryRepository nativeQueryRepository;
    public static final String description = "FAKE GL";
    private final DisposalInventoryTagRepository disposalInventoryTagRepository;


    @Override
    public Object fakeGL(Integer id, Integer refType){
        ApprovalType type = ApprovalType.fromRefType(refType);
        handleUpdateStatus(id, type);
        return null;
    }

    private void handleUpdateStatus(Integer refId, ApprovalType type) {
        switch (type) {
            case WAREHOUSE:
                syncReceiptStatus(refId);
                break;
            case TRANSFER_RECEIPT:
                syncTransferStatus(refId);
                break;
            case RETURN:
                syncReturn(refId);
                break;
            case DISPOSAL_USAGE_ORDER, LIQUIDATION:
                syncDisposalUsage(refId, type);
                break;
            default:
                break;
        }
    }

    @Transactional
    public void syncReceiptStatus(Integer refId) {
        try {

            var receipt = receiptRepository.findByIdAndNotDeleted(refId)
                    .orElseThrow(() -> new ApplicationException("Receipt not found with id: " + refId));

            // Log trước khi update
            log.info("Updating receipt {} (ID: {}) status from {} to {}",
                    receipt.getCode(),
                    receipt.getGoodsReceiptNoteId(),
                    receipt.getStatus(),
                    STATUS_GL);

            updateReceiptStatus(Math.toIntExact(refId),STATUS_GL);
            updateInventoryActive(receipt.getGoodsReceiptNoteId());
            createReceiptHistory(
                    receipt.getCode(),
                    description,
                    STATUS_GL
            );

            log.info("Successfully synced receipt status -  ID: {}, Code: {}, Status: {}, Note: {}",
                    refId, receipt.getCode(), STATUS_GL, description);

        } catch (Exception e) {
            log.error("Error syncing receipt status for  Receipt ID: {}", refId, e);
            throw new ApplicationException("Failed to sync receipt status:  "+ e.getMessage());
        }
    }

    private void updateReceiptStatus(Integer receiptId, Integer newStatus) {
        try {
            receiptRepository.updateStatus(receiptId, newStatus);
            log.info("Updated status for receipt ID {} to {}", receiptId, newStatus);
        } catch (Exception e) {
            log.error("Error updating receipt status - ID: {}, New Status: {}", receiptId, newStatus, e);
            throw new ApplicationException("Failed to update receipt status: " + e.getMessage());
        }
    }
    private void updateInventoryActive(Integer goodReceiptNoteId) {
        try {
            inventoryRepository.updateActiveStatus(goodReceiptNoteId, true);
            log.info("Updated inventory active status for transfer ID: {}", goodReceiptNoteId);
        } catch (Exception e) {
            log.error("Error updating inventory active status - Transfer ID: {}", goodReceiptNoteId, e);
            throw new ApplicationException("Failed to update inventory active status: " +e.getMessage());
        }
    }

    private void createReceiptHistory(String recordId, String description, Integer status) {
        try {
            String userName = Utils.getUserName() ;
            log.info("userName: {}", userName);
            List<WhHistory> histories = historyRepository.findByCodeAndStatus(recordId, status);
            if(histories.isEmpty()){
                historyRepository.insertHistory(recordId, description, status, userName);
            }            log.info("Created history - RecordID: {}, Status: {}, Description: {}",
                    recordId, status, description);
        } catch (Exception e) {
            log.error("Error creating receipt history: {}", recordId, e);
            throw new ApplicationException("Failed to create receipt history: " + e.getMessage());
        }
    }
    @Transactional
    public void syncDisposalUsage(Integer retId, ApprovalType type){
        try{
            log.info("[handleDisposalUsage] Starting syc for KTNB RetId: {}", retId);
            var disposal = disposalUsageOrdersRepository.findByIdAndNotDeleted(Math.toIntExact(retId))
                    .orElseThrow(() -> new ApplicationException("[handleDisposal]Disposal not found with id: " + retId));
            log.info("[handleDisposalUsage]Updating Disposal {} (ID: {}) status from {} to {}",
                    disposal.getCode(),
                    disposal.getOrderId(),
                    disposal.getStatus(),
                    STATUS_GL);
            updateDisposalUsageStatus(retId, STATUS_GL);
            createReceiptHistory(
                    disposal.getCode(),
                    description,
                    STATUS_GL
            );
            List<Integer> tralainhucu = Arrays.asList(3, 5, 7, 13);
            var dataSave = nativeQueryRepository.findAllByCode(disposal.getCode(), null);
            var listTag = dataSave.stream()
                    .map(DisposalUsageDetailsDto::getTag)
                    .filter(Strings::isNotBlank)
                    .distinct().toList();
            var listTagPatition = ListUtils.partition(listTag, 500);
            var inventoryTag = new ArrayList<>(listTagPatition.stream()
                    .flatMap(tag ->
                            disposalInventoryTagRepository.findAllByTagInAndStatusAndDeleted(tag,
                                    GlobalConstant.INVENTORY_TAG_SEND_APPROVAL_EXPORT_USING,
                                    GlobalConstant.NOT_DELETE).stream())
                    .toList());
            /// Cập nhật Status ID thẻ
            inventoryTag.replaceAll(el-> {
                if (type.equals(DISPOSAL_USAGE_ORDER)) {
                    el.setStatus(2);
                } else {
                    el.setStatus(3);
                }
                return el;
            });
            disposalInventoryTagRepository.saveAll(inventoryTag);
            log.info("Successfully synced disposalUsage status - ret ID: {}, Code: {}, Status: {}, Note: {}",
                    retId, disposal.getCode(), STATUS_GL, description);

        } catch (Exception e) {
            log.error("Error syncing disposalUsage status for ret ID: {}", retId, e);
            throw new ApplicationException("Failed to sync disposalUsage status: " + e.getMessage());
        }
    }
    private void updateDisposalUsageStatus(Integer OrderId, Integer newStatus) {
        try {
            disposalUsageOrdersRepository.updateStatus(Long.valueOf(OrderId), newStatus);
            log.info("Updated status for DisposalUsage ID {} to {}", OrderId, newStatus);
        } catch (Exception e) {
            log.error("Error updating DisposalUsage status - ID: {}, New Status: {}", OrderId, newStatus, e);
            throw new ApplicationException("Failed to update DisposalUsage status: " + e.getMessage());
        }
    }
    @Transactional
    public void syncReturn(Integer retId){
        try{
            var returnReceipt = returnReceiptRepository.findByIdAndNotDeleted(retId)
                    .orElseThrow(() -> new ApplicationException("[handleReturn]Return not found with id: " + retId));
            log.info("[handleReturn]Updating Return {} (ID: {}) status from {} to {}",
                    returnReceipt.getCode(),
                    returnReceipt.getId(),
                    returnReceipt.getStatus(),
                    STATUS_GL);
            updateReturnStatus(returnReceipt.getId(), STATUS_GL);
            createReceiptHistory(
                    returnReceipt.getCode(),
                    description,
                    STATUS_GL
            );


            log.info("Successfully synced Return status - ret ID: {}, Code: {}, Status: {}, Note: {}",
                    retId, returnReceipt.getCode(), STATUS_GL, description);

        } catch (Exception e) {
            log.error("Error syncing Return status for ret ID: {}", retId, e);
            throw new ApplicationException("Failed to sync Return status: "+ e.getMessage());
        }
    }
    //huydq - SSV - 12/05 - begin//////////////
    private void updateReturnStatus(Integer id, Integer newStatus) {
        try {
            returnReceiptRepository.updateStatus(id, newStatus);
            processApprovalSuccess(id);
            log.info("Updated status for Return ID {} to {}", id, newStatus);
        } catch (Exception e) {
            log.error("Error updating Return status - ID: {}, New Status: {}", id, newStatus, e);
            throw new ApplicationException("Failed to update Return status: " + e.getMessage());
        }
    }


    private void processApprovalSuccess(Integer returnReceiptId) {
        log.info("Bắt đầu xử lý phiếu trả kho ID: {} ở trạng thái phê duyệt thành công (12)", returnReceiptId);

        // Lấy thông tin phiếu trả kho
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId,GlobalConstant.NOT_DELETE)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu trả kho với ID: " + returnReceiptId));

        // Lấy tất cả chi tiết của phiếu trả kho
        List<RrReturnReceiptDetail> receiptDetails = rrReturnReceiptDetailRepository.findByReturnReceiptIDAndDeleted(
                returnReceiptId, 0);

        // Xử lý dựa vào loại phiếu
        if(Objects.equals(returnReceipt.getTypeID(), "CM013.001")) {
            // Xử lý phiếu có ID thẻ
            for (RrReturnReceiptDetail detail : receiptDetails) {
                processApprovalWithTagId(detail);
            }
        } else {
            // Xử lý phiếu không có ID thẻ
            for (RrReturnReceiptDetail detail : receiptDetails) {
                processApprovalWithoutTagId(detail);
            }
        }

        log.info("Hoàn tất xử lý phiếu trả kho ID: {} ở trạng thái phê duyệt thành công (12)", returnReceiptId);
    }

    //huydq - SSV - 12/05 - begin///////////////////
    //Xử lý chi tiết có ID thẻ khi phiếu được phê duyệt
    private void processApprovalWithTagId(RrReturnReceiptDetail detail) {
        String tagId = detail.getTagReturn();

        // Kiểm tra nếu không có inventoryID được gán, bỏ qua xử lý
        if (detail.getInventoryID() == null) {
            log.warn("Chi tiết phiếu trả kho với ID {} không có inventoryID, bỏ qua xử lý", detail.getId());
            return;
        }

        Integer inventoryId = detail.getInventoryID();

        // 1. Tìm đối tượng inventory từ DB
        Optional<RrInventory> inventoryOpt = rrInventoryRepository.findById(inventoryId);
        if (inventoryOpt.isEmpty()) {
            log.warn("Không tìm thấy inventory với ID {}", inventoryId);
            return;
        }

        RrInventory inventory = inventoryOpt.get();

        // 2. Cập nhật trạng thái inventory (active = 1)
        inventory.setActive(1);
        inventory.setUpdatedDTG(LocalDateTime.now());
        rrInventoryRepository.save(inventory);

        // 3. Cập nhật trạng thái thẻ trong bảng InventoryTags
        RrInventoryTag tagOpt = rrInventoryTagRepository.findLatestByReturnReceiptId(detail.getReturnReceiptID());
        if (tagOpt != null) {
            // Kích hoạt thẻ (status = 1)
            tagOpt.setStatus("1");
            tagOpt.setUpdatedDTG(LocalDateTime.now());
            rrInventoryTagRepository.save(tagOpt);
            log.info("Đã cập nhật trạng thái thẻ ID {} sang 1 (kích hoạt)", tagId);
        } else {
            log.warn("Không tìm thấy thẻ {} trong bảng inventory tags", tagId);
        }
    }


    private void processApprovalWithoutTagId(RrReturnReceiptDetail detail) {
        // Kiểm tra nếu không có inventoryID được gán, bỏ qua xử lý
        if (detail.getInventoryID() == null ) {
            log.warn("Chi tiết phiếu trả kho với ID {} không có inventoryID, bỏ qua xử lý", detail.getId());
            return;
        }

        Integer inventoryId = detail.getInventoryID();

        // Tìm đối tượng inventory từ DB
        Optional<RrInventory> inventoryOpt = rrInventoryRepository.findById(inventoryId);
        if (inventoryOpt.isEmpty()) {
            log.warn("Không tìm thấy inventory với ID {}", inventoryId);
            return;
        }

        RrInventory inventory = inventoryOpt.get();

        // Kích hoạt inventory (active = 1)
        inventory.setActive(1);
        inventory.setUpdatedDTG(LocalDateTime.now());
        rrInventoryRepository.save(inventory);
        log.info("Đã kích hoạt inventory ID {} cho mặt hàng không có thẻ", inventoryId);
    }
    @Transactional
    public void syncTransferStatus(Integer refId) {
        try {
            log.info("Starting sync for KTNB Adjust ID: {}", refId);

            var transfer = transferDCTransferOrderRepository.findByDcTransferOrderIDAndDeleted(refId,
                            GlobalConstant.NOT_DELETE)
                    .orElseThrow(() -> new ApplicationException("Transfer not found with id: " + refId));

            log.info("Updating transfer {} (ID: {}) status from {} to {}",
                    transfer.getCode(),
                    transfer.getDcTransferOrderID(),
                    transfer.getStatus(),
                    STATUS_GL);

            updateTransferStatus(transfer.getDcTransferOrderID(), STATUS_GL);
            createReceiptHistory(
                    transfer.getCode(),
                    description,
                    STATUS_GL
            );
            log.info("Successfully synced transfer status - Adjust ID: {}, Code: {}, Status: {}, Note: {}",
                    refId, transfer.getCode(), STATUS_GL, description);

        } catch (Exception e) {
            log.error("Error syncing transfer status for Adjust ID: {}", refId, e);
            throw new ApplicationException("Failed to sync transfer status " +e.getMessage());
        }
    }
    private void updateTransferStatus(Integer transferId, Integer newStatus) {
        try {
            transferDCTransferOrderRepository.updateStatus(transferId, newStatus);
            List<TransferDCTransferDetail> dcTransferDetailList= transferDCTransferOrderRepository.
                    findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(transferId);
            for (TransferDCTransferDetail dcTransferDetail : dcTransferDetailList) {

                TransferInventory inventory = transferInventoryRepository.findById(dcTransferDetail.getToInventoryID()).orElseThrow(
                        () -> new ApplicationException("Không tìm thấy kho hàng hóa")
                );
                inventory.setActive(1);
                transferInventoryRepository.save(inventory);

                if (dcTransferDetail.getTag() != null) {
                    Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository.
                            findByTagAndDeleted(dcTransferDetail.getTag(),0);
                    if (tagOptional.isPresent() ) {
                        TransferInventoryTag tag = tagOptional.get();
                        tag.setStatus(1);
                        transferInventoryTagRepository.save(tag);
                    }else {
                        throw new ApplicationException("Không tìm thấy ID thẻ") ;
                    }
                }
            }
            Optional<TransferDCTransferOrder> dcTransferOrderOpt = transferDCTransferOrderRepository
                    .findByDcTransferOrderIDAndDeleted(Math.toIntExact(transferId), 0);
            if (dcTransferOrderOpt.isPresent()
                    && dcTransferOrderOpt.get().getType() == 2)  {

                //huydq - SSV - 12/05 - bug mantis 0004409 - begin
                List<TransferDCTransferDetail> transferDCTransferDetails;
                try {
                    transferDCTransferDetails = dcTransferDetailRepository
                            .findByDcTransferOrderIDAndDeleted(Math.toIntExact(transferId), 0);
                } catch (Exception e) {
                    throw new ApplicationException("dcTransferOrderId vượt quá giới hạn của Integer");
                }
                if (!transferDCTransferDetails.isEmpty()) {
                    // Lấy danh sách transferDetailsID từ transferDCTransferDetails
                    List<Integer> transferDetailIds = transferDCTransferDetails.stream()
                            .map(TransferDCTransferDetail::getTransferDetailsID)
                            .toList();

                    // Kiểm tra transferDetailIds không rỗng
                    if (!transferDetailIds.isEmpty()) {
                        // Lấy danh sách TransferTransferDetail dựa trên transferDetailIds
                        List<TransferTransferDetail> transferTransferDetails = transferDetailRepository
                                .findByTransferDetailsIdIn(transferDetailIds);

                        // Lấy danh sách transferOrderId từ TransferTransferDetail
                        List<Integer> transferOrderIds = transferTransferDetails.stream()
                                .map(TransferTransferDetail::getTransferOrderId)
                                .distinct()
                                .toList();

                        // Kiểm tra transferOrderIds không rỗng
                        if (!transferOrderIds.isEmpty()) {
                            // Tìm các TransferTransferOrder dựa trên transferOrderIds
                            List<TransferTransferOrder> transferTransferOrders = transferOrderRepository
                                    .findByTransferOrderIdIn(transferOrderIds);

                            // Cập nhật status cho các TransferTransferOrder
                            transferTransferOrders.forEach(order -> order.setStatus(STATUS_GL));

                            // Lưu tất cả TransferTransferOrder đã cập nhật
                            transferOrderRepository.saveAll(transferTransferOrders);
                        }
                    }
                }
                //huydq - SSV - 12/05 - bug mantis 0004409 - end
            }
            log.info("Updated status for transfer ID {} to {}", transferId, newStatus);
        } catch (Exception e) {
            log.error("Error updating transfer status - ID: {}, New Status: {}", transferId, newStatus, e);
            throw new ApplicationException("Failed to update transfer status " +e.getMessage());
        }
    }
}
