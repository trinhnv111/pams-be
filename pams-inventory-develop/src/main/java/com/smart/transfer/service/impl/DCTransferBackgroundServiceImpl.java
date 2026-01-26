package com.smart.transfer.service.impl;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Const;
import com.smart.common.enums.Status;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.service.PrintMaterialService;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.IResponseCommodityConfigDc;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.DcTransferMapper;
import com.smart.transfer.model.dto.DcTransferDetailsPublicationDTO;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.model.dto.TransferInventoryDTO;
import com.smart.transfer.model.mapper.DcTransferDetailsPublicationMapper;
import com.smart.transfer.model.mapper.TransferInventoryMapper;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.repository.request.TransferInfoRepository;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.DCTransferBackgroundService;
import com.smart.transfer.service.DcTransferDetailService;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.repository.AttachmentRepository;
import com.smart.warehouse.repository.custom.AttachmentRepositoryCustom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.MDC;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DCTransferBackgroundServiceImpl implements DCTransferBackgroundService {

    private final TransferOrderRepository transferOrderRepository;
    private final TransferInventoryRepository inventoryRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final TransferDetailRepository transferDetailRepository;
    private final TransferWarehouseRepository transferWarehouseRepository;
    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final PrintMaterialService printMaterialService;
    private final DcTransferDetailRepository dcTransferDetailRepository;
    private final DcTransferDetailService dcTransferDetailService;
    private final TransferTransferDetailRepository transferTransferDetailRepository;


    @Override
    public void createDCTransferBackgroundFullTransactionRun(Integer refId, String token, String resourceCode, String resourceId,
                                                             String clientMessageId, String currentUser, Integer status) {
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
        try {
            TransferTransferOrder transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(refId,
                    GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                    + refId));
            if (Status.TAO_DIEU_CHUYEN_NGAM.getValue() == status) { // CASE KHỞI TẠO
                log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO Bắt đầu tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode());
                // Xóa lệnh cũ (nếu có) trước khi tạo
                var dcOrder = dcTransferOrderRepository.findAllByCodeAndDeleted(transferOrders.getCode(), GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(dcOrder)) {
                    /// Xóa id thẻ trong kho theo id lệnh điều chuyển
                    var resultTag = nativeQueryRepository.deleteIdTheKhiTuDcChoiNoiBo(dcOrder.getFirst().getDcTransferOrderID());
                    log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO xóa thông tin lệnh điều chuyển ngầm cũ từ đề nghị " + dcOrder.getFirst().getCode()
                            + ": Đã xóa " + resultTag + " tag theo lệnh ngầm cũ trong kho");
                    /// Xóa inventoryIdBi TuChoi
                    var resultInv = nativeQueryRepository.deleteInventoryKhiTuDcChoiNoiBo(transferOrders.getCode());
                    log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO xóa thông tin lệnh điều chuyển ngầm cũ từ đề nghị " + dcOrder.getFirst().getCode()
                            + ": Đã xóa " + resultInv + " bản ghi Inventory theo lệnh ngầm cũ trong kho");
                    // Xóa lệnh DC
                    var logError = "DCTransferBackgroudServiceImpl : CASE KHỞI TẠO xóa thông tin lệnh điều chuyển ngầm cũ từ đề nghị " + dcOrder.getFirst().getCode();
                    deleteFullDetailsDCTransferOrderId(dcOrder, clientMessageId,logError);
                    // Xóa lệnh
                    dcOrder.forEach(el -> {
                        el.setDeleted(GlobalConstant.IS_DELETE);
                    });

                    saveTransferDCTransferOrder(dcOrder,null);
                }
                // Tạo lệnh
                var order = taoLenh(transferOrders, token, resourceCode, resourceId, clientMessageId, currentUser);
                log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
                // Điều chuyển (Trừ kho và Đóng hồ Sơ)
                log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO Bắt đầu điều chuyển lệnh điều chuyển ngầm từ đề nghị " + order.getCode());
                dieuChuyenTamHangHoa(transferOrders, order, token, resourceCode, resourceId, clientMessageId, currentUser);
                log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO điều chuyển lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
                // Cập nhật status Lệnh đề nghị
                log.info("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO Update_Status lệnh điều chuyển ngầm từ đề nghị " + order.getCode());
                var orderUpdate = dcTransferOrderRepository.findByDcTransferOrderID(order.getDcTransferOrderID());
                orderUpdate.setStatus(Status.WAITING_APPROVAL.getValue());
                saveTransferDCTransferOrder(null,orderUpdate);
                transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(refId,
                        GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                        + refId));
                transferOrders.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_DA_SAN_SANG);
                transferOrderRepository.saveAndFlush(transferOrders);
            } else if (Status.WAITING_APPROVAL.getValue() == status) { // CASE TRÌNH KÝ
                // TRÌNH KÝ Điều chuyển (Trừ kho)
                var dcOrder = dcTransferOrderRepository.findAllByCodeAndDeleted(transferOrders.getCode(), GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(dcOrder)) {
                    log.info("DCTransferBackgroudServiceImpl : CASE TRÌNH KÝ Bắt đầu trừ kho tạm lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode());
                    truTamHangHoa(transferOrders, dcOrder.getFirst(), token, resourceCode, resourceId, clientMessageId, currentUser);
                    log.info("DCTransferBackgroudServiceImpl : CASE TRÌNH KÝ trừ kho tạm lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
                }
            } else if (Status.TRANSFERRING.getValue() == status) { // CASE PHÊ DUYỆT
                transferOrderRepository.updateStatus(Long.valueOf(refId), Status.CLOSED.getValue()); // Đóng lệnh
                var dcOrder = dcTransferOrderRepository.findAllByCodeAndDeleted(transferOrders.getCode(), GlobalConstant.NOT_DELETE);
//                if (CollectionUtils.isEmpty(dcOrder)) { // Bắt Case Trình ngoài sẽ không tạo lệnh nên phải tạo lệnh trước
//                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Bắt đầu tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode());
//                    // Tạo lệnh
//                    var order = taoLenh(transferOrders, token, resourceCode, resourceId, clientMessageId, currentUser);
//                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
//                    // Điều chuyển (Trừ kho và Đóng hồ Sơ)
//                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Bắt đầu điều chuyển tạm lệnh điều chuyển ngầm từ đề nghị " + order.getCode());
//                    truTamHangHoa(transferOrders, order, token, resourceCode, resourceId, clientMessageId, currentUser);
//                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT điều chuyển tạm lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
//                    // Cập nhật status Lệnh đề nghị
//                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Update_Status lệnh điều chuyển ngầm từ đề nghị " + order.getCode());
//                    var orderUpdate = dcTransferOrderRepository.findByDcTransferOrderID(order.getDcTransferOrderID());
//                    orderUpdate.setStatus(Status.WAITING_APPROVAL.getValue());
//                    saveTransferDCTransferOrder(null,orderUpdate);
//                    dcOrder.add(orderUpdate);
//                }
                if (CollectionUtils.isNotEmpty(dcOrder)) {
                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Bắt đầu xác nhận ĐÓNG lệnh điều chuyển ngầm từ đề nghị " + dcOrder.getFirst().getCode());
                    dongHoSo(transferOrders, dcOrder.getFirst(), token, resourceCode, resourceId, clientMessageId, currentUser);
                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT xác nhận ĐÓNG lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Update_Status lệnh điều chuyển ngầm từ đề nghị " + dcOrder.getFirst().getCode());
                    var orderUpdate = dcTransferOrderRepository.findByDcTransferOrderID(dcOrder.getFirst().getDcTransferOrderID());
                    orderUpdate.setStatus(Status.CLOSED.getValue());
                    saveTransferDCTransferOrder(null,orderUpdate);
                    transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(refId,
                            GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                            + refId));
                    transferOrders.setStatusSendApproval(null);
                    transferOrders.setLogErrorCreateDcTransfer(null);
                    transferOrderRepository.saveAndFlush(transferOrders);
                    log.info("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT xác nhận ĐÓNG lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                            + " Reset StatusSendApproval, LogErrorCreateDcTransfer THÀNH CÔNG !");
                }
            } else if (Status.UNIT_REJECTED.getValue() == status) { ///CASE TỪ CHỐI
                transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(refId,
                        GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                        + refId));
                transferOrders.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_DANG_XU_LY);
                transferOrders.setLogErrorCreateDcTransfer(null);
                transferOrderRepository.saveAndFlush(transferOrders);
                log.info("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI xác nhận TỪ CHỐI lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                        + " Reset StatusSendApproval, LogErrorCreateDcTransfer THÀNH CÔNG !");
                var dcOrder = dcTransferOrderRepository.findAllByCodeAndDeleted(transferOrders.getCode(), GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(dcOrder)) {
                    log.info("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI Bắt đầu xác nhận TỪ CHỐI lệnh điều chuyển ngầm từ đề nghị " + dcOrder.getFirst().getCode());
                    tuChoiTrinhKy(transferOrders, dcOrder.getFirst(), token, resourceCode, resourceId, clientMessageId, currentUser);
                    log.info("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI xác nhận TỪ CHỐI lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THÀNH CÔNG !");
                    log.info("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI Update_Status lệnh điều chuyển ngầm từ đề nghị " + dcOrder.getFirst().getCode());
                    dcOrder.forEach(order -> {
                        order.setStatus(Status.DRAFT.getValue());
                        order.setDeleted(GlobalConstant.IS_DELETE);
                    });
                    saveTransferDCTransferOrder(dcOrder,null);
                    log.info("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI Update_Status lệnh điều chuyển ngầm từ đề nghị " + dcOrder.getFirst().getCode()
                            + " THÀNH CÔNG !");
                }
                transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(refId,
                        GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                        + refId));
                transferOrders.setStatusSendApproval(null);
                transferOrders.setLogErrorCreateDcTransfer(null);
                transferOrderRepository.saveAndFlush(transferOrders);
                log.info("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI xác nhận TỪ CHỐI lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                        + " Reset StatusSendApproval, LogErrorCreateDcTransfer THÀNH CÔNG !");
            } else {
                log.info("DCTransferBackgroudServiceImpl : Không nhận được status -> END");
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            String logError = "";
            // Xóa lệnh nếu trót tạo (roll back)
            TransferTransferOrder transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(refId,
                    GlobalConstant.NOT_DELETE).orElse(null);
            transferOrders.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_CO_LOI);
            if (Status.WAITING_APPROVAL.getValue() == status) { // CASE KHỞI TẠO
                log.error("DCTransferBackgroudServiceImpl : CASE KHỞI TẠO Điều chuyển ngầm từ đề nghị THẤT BẠI -> ID lệnh Đề nghị " + refId
                        +" với STATUS " + status
                        + e.getMessage());
                logError = "DCTransferBackgroudServiceImpl : CASE KHỞI TẠO Điều chuyển ngầm từ đề nghị THẤT BẠI -> ID lệnh Đề nghị " + refId;
            }else if (Status.TRANSFERRING.getValue() == status) { // CASE PHÊ DUYỆT
                log.error("DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Điều chuyển ngầm từ đề nghị THẤT BẠI -> ID lệnh Đề nghị " + refId
                        +" với STATUS " + status
                        + e.getMessage());
                logError = "DCTransferBackgroudServiceImpl : CASE PHÊ DUYỆT Điều chuyển ngầm từ đề nghị THẤT BẠI -> ID lệnh Đề nghị " + refId;
                transferOrders.setLogErrorCreateDcTransfer("Phê duyệt điều chuyển ngầm từ đề nghị THẤT BẠI do gặp lỗi không mong muốn," +
                        " liên hệ quản trị hỗ trợ với clientMessageId " + clientMessageId);
                log.error("DCTransferBackgroudServiceImpl : Phê duyệt điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                        + " Đã log kết quả lỗi trả lại cho user");
            } else if (Status.UNIT_REJECTED.getValue() == status) { ///CASE TỪ CHỐI
                log.error("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI Điều chuyển ngầm từ đề nghị THẤT BẠI -> ID lệnh Đề nghị " + refId
                        +" với STATUS " + status
                        + e.getMessage());
                logError = "DCTransferBackgroudServiceImpl : CASE TỪ CHỐI điều chuyển ngầm từ đề nghị THẤT BẠI -> ID lệnh Đề nghị " + refId;
                transferOrders.setLogErrorCreateDcTransfer("Phê duyệt điều chuyển ngầm từ đề nghị THẤT BẠI do gặp lỗi không mong muốn," +
                        " liên hệ quản trị hỗ trợ với clientMessageId " + clientMessageId);
                log.error("DCTransferBackgroudServiceImpl : CASE TỪ CHỐI điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                        + " Đã log kết quả lỗi trả lại cho user");
            }
            transferOrderRepository.saveAndFlush(transferOrders);
            if (Objects.nonNull(transferOrders)) {
                var dcOrder = dcTransferOrderRepository.findAllByCodeAndDeleted(transferOrders.getCode(), GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(dcOrder)) {
                    // Xóa HH trong lệnh nếu trót tạo (roll back)
                    deleteFullDetailsDCTransferOrderId(dcOrder, clientMessageId,logError);
                    // Xóa lệnh
                    dcOrder.forEach(el -> {
                        el.setDeleted(GlobalConstant.IS_DELETE);
                    });

                    saveTransferDCTransferOrder(dcOrder,null);
                }
            }
            if (Status.TAO_DIEU_CHUYEN_NGAM.getValue() != status) { // CASE Tạo DC Ngầm
                transferOrderRepository.updateStatus(Long.valueOf(refId), status); // Cập nhật lại trạng thái lệnh để điều chuyển tiếp
            }
        }
    }

    public TransferDCTransferOrder taoLenh(TransferTransferOrder transferOrders, String token, String resourceCode, String resourceId,
                                           String clientMessageId, String currentUser) throws ApplicationException {
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
        log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode());
        LocalDateTime current = LocalDateTime.now();
        try {
            List<TransferWarehouse> warehouseList = transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
            var mappingWarehouse = warehouseList.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Objects.nonNull(el.getWarehouseId()))
                    .collect(Collectors.toMap(TransferWarehouse::getWarehouseId, e -> e, (e1, e2) -> e1));
            DcTransferOrderDTO dcTransferOrderDTO = new DcTransferOrderDTO();
            dcTransferOrderDTO.setFromWarehouseID(transferOrders.getFromWarehouseId());
            if (Objects.nonNull(mappingWarehouse.get(transferOrders.getFromWarehouseId()))
                    && Strings.isNotBlank(mappingWarehouse.get(transferOrders.getFromWarehouseId()).getName())) {
                dcTransferOrderDTO.setFromWarehouseName(mappingWarehouse.get(transferOrders.getFromWarehouseId()).getName());
            } else {
                dcTransferOrderDTO.setFromWarehouseName(transferOrders.getToOrganization());
            }
            dcTransferOrderDTO.setTransferType(transferOrders.getTransferType());
            dcTransferOrderDTO.setType(GlobalConstant.DIEU_CHUYEN_TAO_TU_DE_NGHI);
            dcTransferOrderDTO.setTransferBase(transferOrders.getTransferBase());
            dcTransferOrderDTO.setPersonalizedCard(true); //Luôn luôn có ID thẻ
            dcTransferOrderDTO.setTransferOrderID(transferOrders.getTransferOrderId()); //Luôn luôn có ID thẻ
            List<TransferTransferDetail> transferDetails = transferDetailRepository
                    .findByTransferOrderIdAndDeleted(transferOrders.getTransferOrderId(), GlobalConstant.NOT_DELETE);
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": lấy hàng hóa trong lệnh số lượng " + transferDetails.size() + " bản ghi.");
            // Lay hang hoa trong Kho
            List<String> lstCommodityCodeL2 = transferDetails.stream()
                    .filter(Objects::nonNull)
                    .map(TransferTransferDetail::getCode)
                    .filter(Strings::isNotBlank)
                    .distinct().toList();
            var listCommodityCodeL2Partition = ListUtils.partition(lstCommodityCodeL2, 500);
            var lstInventories = listCommodityCodeL2Partition.stream()
                    .flatMap(code ->
                            inventoryRepository
                                    .findALlByCommodityCodeL2InAndWareHouseIDAndDeletedAndActiveOrderByInventoryIdAsc(code,
                                            transferOrders.getFromWarehouseId(), GlobalConstant.NOT_DELETE,
                                            GlobalConstant.INVENTORY_ACTIVE).stream())
                    .toList();
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": lấy hàng hóa trong kho số lượng " + lstInventories.size() + " bản ghi.");
            Map<String, List<TransferInventory>> mappingInventoryByCodeL2 = new HashMap<>();
            if (CollectionUtils.isNotEmpty(lstInventories)) {
                mappingInventoryByCodeL2 = lstInventories.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> Objects.nonNull(el.getInventoryId()))
                        .collect(Collectors.groupingBy(TransferInventory::getCommodityCodeL2));
            }
            // Lay don gia ca the hoa hien tai
            var cardPrintingCost = dcTransferDetailService.getStellaPrice(transferOrders.getFromWarehouseId());
            if (Objects.isNull(cardPrintingCost)) {
                log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                        + ": Thời điểm tạo lệnh không có đơn giá STELLA");
            } else {
                log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                        + ": Thời điểm tạo lệnh có đơn giá STELLA là : " + cardPrintingCost.getStellaPrice());
                log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                        + ": Thời điểm tạo lệnh có đơn giá NON_STELLA là : " + cardPrintingCost.getNotStellaPrice());
            }
            List<String> logError = new ArrayList<>();
            Map<String, String> mapLogs = new HashMap<>();
            Map<Integer, Integer> mappingInventoryAndQuantityRemain = new HashMap<>();
            List<TransferDCTransferDetail> listDetailsSave = new ArrayList<>();
            Integer keyMapping = 0;

            for (TransferTransferDetail transferTransferDetail : transferDetails) {
                String codeL2 = transferTransferDetail.getCode();
                List<TransferInventory> inventories = mappingInventoryByCodeL2.get(codeL2.trim());

                List<TransferInventoryDTO> inventoryList = DcTransferMapper.INSTANCE.listInventoryToListInventoryDTO(inventories);
                if (inventoryList.isEmpty()) {
                    MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
                    MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
                    log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                            + "Không còn hàng hóa " + codeL2 + " trong kho tại thời điểm tạo lệnh");
                    throw new ApplicationException("Mã hàng hóa không tồn tại trong kho: " + codeL2);
                } else {
                    inventoryList.sort(Comparator.comparing(TransferInventoryDTO::getCreatedDTG));
                    for (int k = 0; k < inventoryList.size(); k++) {
                        TransferInventoryDTO inventory = inventoryList.get(k);
                        var check = mappingInventoryAndQuantityRemain.get(inventory.getInventoryId());
                        if (Objects.isNull(check)) {
                            mappingInventoryAndQuantityRemain.put(inventory.getInventoryId(),
                                    ((Objects.nonNull(inventory.getQuantity()) ? inventory.getQuantity() : 0)
                                            - (Objects.nonNull(inventory.getExportQuantity()) ? inventory.getExportQuantity() : 0)));
                        }
                        var quantityRemain = mappingInventoryAndQuantityRemain.get(inventory.getInventoryId());
                        if (quantityRemain < 1) {
                            if (k == inventoryList.size() - 1) {
                                if (Strings.isNotBlank(mapLogs.get(inventory.getCommodityCodeL2()))) {
                                    logError.add("Hàng hóa " + inventory.getCommodityCodeL2()
                                            + " không còn đủ để tiếp tục điều chuyển tại thời điểm tạo lệnh");
                                    mapLogs.put(inventory.getCommodityCodeL2(),inventory.getCommodityCodeL2());
                                }
                            }
                        } else {
                            TransferDCTransferDetail entity = new TransferDCTransferDetail();

                            entity.setToWarehouseID(transferOrders.getToWarehouseId());
                            if (Objects.nonNull(mappingWarehouse.get(transferOrders.getToWarehouseId()))
                                    && Strings.isNotBlank(mappingWarehouse.get(transferOrders.getToWarehouseId()).getName())) {
                                entity.setToWarehouseName(mappingWarehouse.get(transferOrders.getToWarehouseId()).getName());
                            } else {
                                entity.setToWarehouseName(transferOrders.getToOrganization());
                            }
                            entity.setCommodityCodeL2(codeL2);
                            entity.setCommodityNameL2(inventory.getCommodityNameL2());
                            entity.setInventoryID(inventory.getInventoryId());
                            entity.setUnitPrice(inventory.getUnitPrice());
                            entity.setTransferDetailsID(transferTransferDetail.getTransferDetailsId());
                            entity.setIsExportTransfer(1);
                            entity.setLocation(transferTransferDetail.getLocation());
                            if (GlobalConstant.COMMON_NAME_IN_HO.equalsIgnoreCase(transferTransferDetail.getLocation())) {
                                entity.setLocationCommon(GlobalConstant.COMMON_CODE_IN_HO);
                                entity.setCardPrintingCost(BigInteger.ZERO);
                            } else if (GlobalConstant.COMMON_NAME_IN_OUTSOURCE.equalsIgnoreCase(transferTransferDetail.getLocation())) {
                                entity.setLocationCommon(GlobalConstant.COMMON_CODE_IN_OUTSOURCE);
                                if (Objects.nonNull(cardPrintingCost)) {
                                    if (Strings.isNotBlank(entity.getCommodityNameL2())
                                            && entity.getCommodityNameL2().trim().toUpperCase().contains(GlobalConstant.TEXT_STELLA)) {
                                        entity.setCardPrintingCost(Objects.nonNull(cardPrintingCost.getStellaPrice()) ?
                                                BigInteger.valueOf(cardPrintingCost.getStellaPrice()) : BigInteger.ZERO);
                                    } else {
                                        entity.setCardPrintingCost(Objects.nonNull(cardPrintingCost.getNotStellaPrice()) ?
                                                BigInteger.valueOf(cardPrintingCost.getNotStellaPrice()) : BigInteger.ZERO);
                                    }
                                } else {
                                    entity.setCardPrintingCost(BigInteger.ZERO);
                                }
                            } else {
                                entity.setLocationCommon(transferTransferDetail.getLocation());
                                entity.setCardPrintingCost(BigInteger.ZERO);
                            }
                            entity.setTag(transferTransferDetail.getTempTag());
                            entity.setTransferOrderId(transferOrders.getTransferOrderId());
                            entity.setCodeIssuingUnits(transferTransferDetail.getCodeIssuingUnits());
                            entity.setInventoryQuantity(quantityRemain);
                            entity.setDcQuantityTransfer(1);
                            entity.setDeleted(GlobalConstant.NOT_DELETE);
                            entity.setKeyMapping(keyMapping.toString()); /// Maping để lấy ID lưu â phảm sau khi save data vao db
                            mappingInventoryAndQuantityRemain.merge(inventory.getInventoryId(), -1, Integer::sum);

                            listDetailsSave.add(entity);
                            keyMapping++;
                            break;   // dừng, không duyệt inventory tiếp theo
                        }
                    }
                }
            }
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": Mapping xong : " + listDetailsSave.size() + " DCTransferDetail");
            // Láy thông tin ấn phẩm đi kèm
            List<IResponseCommodityConfigDc.Request> req = listDetailsSave.stream()
                    .collect(Collectors.toMap(
                            x -> x.getCommodityCodeL2() + "_" + x.getLocationCommon(), // key duy nhất
                            x -> new IResponseCommodityConfigDc.Request(x.getCommodityCodeL2(), x.getLocationCommon()),
                            (oldV, newV) -> oldV     // Nếu trùng key thì giữ thằng cũ
                    ))
                    .values()
                    .stream()
                    .toList();
            var lstAnPhamDinhKem = printMaterialService.findByListCommodityCodeForDc(req);
            List<DcTransferDetailsPublicationEntity> anPhamSaveDb = new ArrayList<>();
            List<PMCommodityConfigDetailDto> anPhamSaveTheoHH = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(lstAnPhamDinhKem)) {
                List<String> distinctCodes52 = lstAnPhamDinhKem.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> CollectionUtils.isNotEmpty(el.getList()))
                        .flatMap(res -> res.getList().stream())        // gom tất cả PMCommodityConfigDetailDto
                        .filter(Objects::nonNull)
                        .map(PMCommodityConfigDetailDto::getCommodityCode52)
                        .filter(Strings::isNotBlank)                      // bỏ null
                        .distinct()                                    // lấy duy nhất
                        .toList();
                // Tìm ấn phẩm trong kho
                var lstInventoriesAnPham = inventoryRepository
                        .findALlByCommodityCodeL2InAndWareHouseIDAndDeletedAndActiveOrderByInventoryIdAsc(distinctCodes52,
                                transferOrders.getFromWarehouseId(), GlobalConstant.NOT_DELETE,
                                GlobalConstant.INVENTORY_ACTIVE);
                if (CollectionUtils.isNotEmpty(lstInventoriesAnPham)) {
                    var mappingAnPhamByCodeL2 = lstInventoriesAnPham.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                            .collect(Collectors.groupingBy(TransferInventory::getCommodityCodeL2));

                    var mappingAnPham = lstAnPhamDinhKem.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Strings.isNotBlank(el.getPrintLocationCode())
                                    && CollectionUtils.isNotEmpty(el.getList()))
                            .collect(Collectors.toMap(IResponseCommodityConfigDc.Response::getPrintLocationCode,
                                    IResponseCommodityConfigDc.Response::getList,
                                    (e1, e2) -> e1));
                    listDetailsSave.forEach(el -> {
                        var key = el.getLocationCommon();
                        if (Strings.isNotBlank(key)) {
                            var lstAnPhamTheoHH = mappingAnPham.get(key);
                            if (CollectionUtils.isNotEmpty(lstAnPhamTheoHH)) {
                                var cloneLst = lstAnPhamTheoHH.stream()
                                        .filter(ap -> el.getCommodityCodeL2().equalsIgnoreCase(ap.getCommodityCode()))
                                        .map(ap -> {
                                            PMCommodityConfigDetailDto clone = new PMCommodityConfigDetailDto(ap);
                                            return clone;
                                        }).collect(Collectors.toList());
                                cloneLst.forEach(ap -> {
                                    ap.setKeyMapping(el.getKeyMapping());
                                }); // Lưu key của thẻ để save lại id thẻ sau khi save
                                anPhamSaveTheoHH.addAll(cloneLst);
                            }
                        }
                    });
                    if (CollectionUtils.isNotEmpty(anPhamSaveTheoHH)) {
                        for (PMCommodityConfigDetailDto anPhamTheoHH : anPhamSaveTheoHH) {
                            String codeL2 = anPhamTheoHH.getCommodityCode52();
                            List<TransferInventory> anPham = mappingAnPhamByCodeL2.get(codeL2.trim());

                            List<TransferInventoryDTO> anPhamList = DcTransferMapper.INSTANCE.listInventoryToListInventoryDTO(anPham);
                            if (anPhamList.isEmpty()) {
                                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
                                MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
                                log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                                        + "Không còn hàng hóa " + codeL2 + " trong kho tại thời điểm tạo lệnh");
                                throw new ApplicationException("Mã hàng hóa không tồn tại trong kho: " + codeL2);
                            } else {
                                anPhamList.sort(Comparator.comparing(TransferInventoryDTO::getCreatedDTG));
                                for (int k = 0; k < anPhamList.size(); k++) {
                                    TransferInventoryDTO inventory = anPhamList.get(k);
                                    var check = mappingInventoryAndQuantityRemain.get(inventory.getInventoryId());
                                    if (Objects.isNull(check)) {
                                        mappingInventoryAndQuantityRemain.put(inventory.getInventoryId(),
                                                ((Objects.nonNull(inventory.getQuantity()) ? inventory.getQuantity() : 0)
                                                        - (Objects.nonNull(inventory.getExportQuantity()) ? inventory.getExportQuantity() : 0)));
                                    }
                                    var quantityRemain = mappingInventoryAndQuantityRemain.get(inventory.getInventoryId());
                                    if (quantityRemain < 1) {
                                        if (k == anPhamList.size() - 1) {
                                            if (Strings.isNotBlank(mapLogs.get(inventory.getCommodityCodeL2()))) {
                                                mapLogs.put(inventory.getCommodityCodeL2(), inventory.getCommodityCodeL2());
                                                logError.add("Hàng hóa " + inventory.getCommodityCodeL2()
                                                        + " không còn đủ để tiếp tục điều chuyển  tại thời điểm tạo lệnh");
                                            }
                                        }
                                    } else {
                                        DcTransferDetailsPublicationEntity anPhamEntity = new DcTransferDetailsPublicationEntity();

                                        anPhamEntity.setKeyMapping(anPhamTheoHH.getKeyMapping());//Lưu key của thẻ để save lại id thẻ sau khi save
                                        anPhamEntity.setIdPublication(inventory.getInventoryId());
                                        anPhamEntity.setCommondityCode52(inventory.getCommodityCodeL2());
                                        anPhamEntity.setCommondityName52(inventory.getCommodityNameL2());
                                        anPhamEntity.setPrice(
                                                (Objects.nonNull(inventory.getUnitPrice()) ? inventory.getUnitPrice() : BigDecimal.ZERO)
                                                        .multiply(Objects.nonNull(anPhamTheoHH.getRatio()) ? anPhamTheoHH.getRatio() : BigDecimal.ZERO));
                                        anPhamEntity.setRatio(anPhamTheoHH.getRatio());
                                        anPhamEntity.setDeleted(GlobalConstant.NOT_DELETE);
                                        mappingInventoryAndQuantityRemain.merge(inventory.getInventoryId(), -1, Integer::sum);

                                        anPhamSaveDb.add(anPhamEntity);
                                        break;// dừng, không duyệt inventory tiếp theo
                                    }
                                }
                            }
                        }
                    }
                    log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                            + ": Mapping xong : " + anPhamSaveDb.size() + " DcTransferDetailsPublication");
                }
            }
            // Lưu vào DB

            if (CollectionUtils.isNotEmpty(logError)) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
                MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
                log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                        + String.join(";", logError));
                throw new ApplicationException(String.join(";", logError));
            }
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": Insert vào Database");
            // Luu lenh :
            TransferDCTransferOrder transferDCTransferOrder = DcTransferMapper.INSTANCE.toDCTransferOrder(dcTransferOrderDTO);
            transferDCTransferOrder.setCode(transferOrders.getCode());
            transferDCTransferOrder.setDeleted(GlobalConstant.NOT_DELETE);
            transferDCTransferOrder.setStatus(Status.CREATED.getValue()); /// bản ghi lưu nháp
            transferDCTransferOrder.setCreatorId(transferOrders.getCreatedBy());
            transferDCTransferOrder.setCreatedBy(transferOrders.getCreatedBy());
            transferDCTransferOrder.setCreatedDTG(current);
            transferDCTransferOrder.setUpdatedBy(transferOrders.getCreatedBy());
            transferDCTransferOrder.setUpdatedDTG(current);
            transferDCTransferOrder.setInternalTransferProposal(GlobalConstant.INVENTORY_ACTIVE);
            dcTransferOrderRepository.save(transferDCTransferOrder);
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": Tạo lệnh điều chuyển mã "+transferDCTransferOrder.getCode()+" thành công");
            // Luu the
            var mappingAnPhamLayDonGia = anPhamSaveDb.stream()
                            .filter(Objects::nonNull)
                            .collect(Collectors.groupingBy(DcTransferDetailsPublicationEntity::getKeyMapping));
            listDetailsSave.forEach(el -> {
                el.setDcTransferOrderID(transferDCTransferOrder.getDcTransferOrderID());
                var anPhamDiKemThe = mappingAnPhamLayDonGia.get(el.getKeyMapping());
                var tongDonGiaAnPhamDiKem = BigDecimal.ZERO;
                if (CollectionUtils.isNotEmpty(anPhamDiKemThe)) {
                    tongDonGiaAnPhamDiKem = anPhamDiKemThe.stream().filter(Objects::nonNull)
                            .map(DcTransferDetailsPublicationEntity::getPrice)      // lấy BigDecimal
                            .filter(Objects::nonNull)  // tránh NullPointerException
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                }
                el.setTotalFee((Objects.nonNull(el.getUnitPrice())?el.getUnitPrice():BigDecimal.ZERO)
                        .add(Objects.nonNull(el.getCardPrintingCost())? new BigDecimal(el.getCardPrintingCost()):BigDecimal.ZERO)
                        .add(tongDonGiaAnPhamDiKem));
            });
            var resultDCTransferDetails = nativeQueryRepository.insertChiTietHangHoaLenhDieuChuyen(listDetailsSave);
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": Insert "+resultDCTransferDetails+" DCTransferDetails vào lệnh thành công");
            listDetailsSave.clear(); // clear Ram
            listDetailsSave = null; // clear Ram
            // get lại data từ db
            var dataFromDb = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(transferDCTransferOrder.getDcTransferOrderID(),
                    GlobalConstant.NOT_DELETE);
            var mappingIdAndKey = dataFromDb.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(TransferDCTransferDetail::getKeyMapping,
                            TransferDCTransferDetail::getDcTransferDetailsID,
                            (e1, e2) -> e1));
            dataFromDb.clear();
            dataFromDb = null;
            anPhamSaveDb.forEach(el -> {
                if (Strings.isNotBlank(el.getKeyMapping()) && Objects.nonNull(mappingIdAndKey.get(el.getKeyMapping()))) {
                    el.setDcTransferDetailsId(mappingIdAndKey.get(el.getKeyMapping()));
                }
            });
            var resultAnPham = nativeQueryRepository.insertChiTietAnPhamDiKemLenhDieuChuyen(anPhamSaveDb);
            log.info("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode()
                    + ": Insert "+resultAnPham+" ấn phẩm đi kèm vào lệnh thành công");
            anPhamSaveDb.clear(); // clear Ram
            anPhamSaveDb = null; // clear Ram
            /// xóa keyMapping trongDB
            dcTransferDetailRepository.deleteKeyMappingByDCTransferOrderID(transferDCTransferOrder.getDcTransferOrderID());
            return transferDCTransferOrder;
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
            var transferOrdersLog = transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrders.getTransferOrderId(),
                    GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                    + transferOrders.getTransferOrderId()));
            transferOrdersLog.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_CO_LOI);
            transferOrdersLog.setLogErrorCreateDcTransfer("Tạo lệnh điều chuyển ngầm từ đề nghị THẤT BẠI do gặp lỗi không mong muốn (taoLenh)," +
                    " liên hệ quản trị hỗ trợ với clientMessageId " + clientMessageId);
            log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                    + " Đã log kết quả lỗi trả lại cho user");
            transferOrderRepository.saveAndFlush(transferOrdersLog);
            throw new ApplicationException("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " +
                    transferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
        }
    }


    public void dieuChuyenTamHangHoa(TransferTransferOrder transferOrders,TransferDCTransferOrder dcTransferOrders, String token, String resourceCode, String resourceId,
                         String clientMessageId, String currentUser) throws ApplicationException {
        log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode());
        LocalDateTime current = LocalDateTime.now();
//        List<TransferInventory> dataRollback = new ArrayList<>();
        try {
            // Xử lý phôi thẻ
            var phoiTheTrenLenh = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(
                    dcTransferOrders.getDcTransferOrderID(), GlobalConstant.NOT_DELETE);
            log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                + " Lấy được " + phoiTheTrenLenh.size() + " phôi thẻ trên lệnh");
            var anPhamDiKemTrenLenh = nativeQueryRepository.layAnPhamDiKemTuDieuChuyenBangIdLenhDieuChuyen(
                    dcTransferOrders.getDcTransferOrderID());
            log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                    + " Lấy được " + anPhamDiKemTrenLenh.size() + " ấn phẩm đi kèm phôi thẻ trên lệnh");
            Map<Integer, List<DcTransferDetailsPublicationDTO>> mapAnPhamTheoDcDetailsId = anPhamDiKemTrenLenh.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getDcTransferDetailsId));
            // Lay transferInfo
            var transferInfoByTransferDetailId = nativeQueryRepository.layTransferInfoTuIDLenhDeNghi(
                    transferOrders.getTransferOrderId());
            Map<Integer, List<TransferInfo>> mapTransferInfoTheoDetailsId = transferInfoByTransferDetailId.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(TransferInfo::getTransferDetailsID));

            if (CollectionUtils.isNotEmpty(phoiTheTrenLenh)) {
                // Lay inventory
                var lstInvetoryId = new ArrayList<>(phoiTheTrenLenh.stream()
                        .filter(Objects::nonNull)
                        .map(TransferDCTransferDetail::getInventoryID)
                        .filter(Objects::nonNull)
                        .distinct().toList());
                if (CollectionUtils.isNotEmpty(anPhamDiKemTrenLenh)) {
                    lstInvetoryId.addAll(anPhamDiKemTrenLenh.stream()
                            .filter(Objects::nonNull)
                            .map(DcTransferDetailsPublicationDTO::getIdPublication)
                            .filter(Objects::nonNull)
                            .distinct().collect(Collectors.toList()));
                }
                log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                        + " Tổng hợp được " + lstInvetoryId.size() + " idInventory sử dụng trên lệnh");
                var lstInvetoryIdPartition = ListUtils.partition(lstInvetoryId, 500);
                var lstInventoryBiTru = lstInvetoryIdPartition.stream()
                        .flatMap(ids -> inventoryRepository.findByInventoryIdInAndDeleted(ids,
                                GlobalConstant.NOT_DELETE).stream())
                        .toList();
//                dataRollback = TransferInventoryMapper.INSTANCE.cloneEntity(lstInventoryBiTru); // clone data hieen taij ddeer rollback khi sai
                if (CollectionUtils.isNotEmpty(lstInventoryBiTru)) {
                    //Check SL bi tru
                    Map<Integer, List<TransferDCTransferDetail>> mapInvetoryDieuChuyen = phoiTheTrenLenh.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Objects.nonNull(el.getInventoryID()))
                            .collect(Collectors.groupingBy(TransferDCTransferDetail::getInventoryID));
                    Map<Integer, List<DcTransferDetailsPublicationDTO>> mapAnPhamDieuChuyen = anPhamDiKemTrenLenh.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Objects.nonNull(el.getIdPublication()))
                            .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getIdPublication));
                    lstInventoryBiTru.forEach(el->{
                        var lstTheSuDung = mapInvetoryDieuChuyen.get(el.getInventoryId());
                        if (CollectionUtils.isNotEmpty(lstTheSuDung)) {
                            //Chỉ trừ 1 do dều là thẻ cá thể hóa
                            el.setExportQuantity((Objects.nonNull(el.getExportQuantity()) ? el.getExportQuantity() : 0)
                                + lstTheSuDung.stream().filter(hhDc->Objects.nonNull(hhDc.getDcQuantityTransfer()))
                                    .mapToInt(TransferDCTransferDetail::getDcQuantityTransfer)
                                    .sum());
                            el.setExportQuantityTheoLenh((Objects.nonNull(el.getExportQuantityTheoLenh())
                                    ? el.getExportQuantityTheoLenh() : BigDecimal.ZERO).add(
                                     BigDecimal.valueOf(lstTheSuDung.stream()
                                             .filter(hhDc->Objects.nonNull(hhDc.getDcQuantityTransfer()))
                                             .mapToInt(TransferDCTransferDetail::getDcQuantityTransfer)
                                             .sum())
                            ));
                        }
                        var lstAnPhamDiKemSuDung = mapAnPhamDieuChuyen.get(el.getInventoryId());
                        if (CollectionUtils.isNotEmpty(lstAnPhamDiKemSuDung)) {
                            //Chỉ trừ 1 do dều là thẻ cá thể hóa
                            el.setExportQuantityDecimal((Objects.nonNull(el.getExportQuantityDecimal())
                                    ? el.getExportQuantityDecimal() : BigDecimal.ZERO).add(lstAnPhamDiKemSuDung.stream()
                                    .map(DcTransferDetailsPublicationDTO::getRatio)
                                    .filter(Objects::nonNull)
                                    .reduce(BigDecimal.ZERO,BigDecimal::add)));
                            el.setExportQuantityTheoLenh((Objects.nonNull(el.getExportQuantityTheoLenh())
                                    ? el.getExportQuantityTheoLenh() : BigDecimal.ZERO).add(lstAnPhamDiKemSuDung.stream()
                                    .map(DcTransferDetailsPublicationDTO::getRatio)
                                    .filter(Objects::nonNull)
                                    .reduce(BigDecimal.ZERO,BigDecimal::add)));
                        }
                    });
                    // Luu thong tin tru
                    lstInventoryBiTru.forEach(el->{
                        // Cộng thêm với trường hợp ấn phẩm đi kèm theo tỷ lệ có tỷ lệ lẻ
                        // -> làm tròn trước khi công vào số tổng
                        if (Objects.nonNull(el.getExportQuantityDecimal())) {
                            el.setExportQuantity((Objects.nonNull(el.getExportQuantity()) ?
                                    el.getExportQuantity() : 0)
                                    + el.getExportQuantityDecimal().setScale(0, RoundingMode.HALF_UP).intValueExact());
                        }
                        if (Objects.nonNull(el.getExportQuantity()) && el.getExportQuantity() < 0) {
                            // phòng trường hợp tiếp quỹ sẽ có 2 tag khác nhau cùng inventoryId => Bị trừ 2 lần dẫn đến âm
                            el.setExportQuantity(0);
                        };
                        el.setUpdatedDTG(current);
                        el.setUpdatedBy(transferOrders.getCreatedBy());
                    });
//                    inventoryRepository.saveAll(lstInventoryBiTru);
//                    var resultInventory = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(lstInventoryBiTru);
//                    log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
//                            + ": Đã trừ tạm " + resultInventory + " bản ghi thẻ trong kho");
                    /// => Không trừ ở bước này !
                    // Dieu Chuyen Tag
                    List<TransferInventoryTag> lstTagSave = new ArrayList<>();
                    for (var phoiThe : phoiTheTrenLenh) {
                        TransferInventoryTag tagNew = new TransferInventoryTag();
                        tagNew.setTag(phoiThe.getTag());
                        tagNew.setStatus(GlobalConstant.STATUS_TAG_INACTIVE); // NOT ACTIVE
                        tagNew.setPrintLocation(phoiThe.getLocation());
                        tagNew.setPersonalizedPrice(phoiThe.getCardPrintingCost());
                        var anPhamDiKemThe = mapAnPhamTheoDcDetailsId.get(phoiThe.getDcTransferDetailsID());
                        if (CollectionUtils.isNotEmpty(anPhamDiKemThe)) {
                            tagNew.setUnitPricePublication(anPhamDiKemThe.stream().filter(Objects::nonNull)
                                    .map(DcTransferDetailsPublicationDTO::getPrice)      // lấy BigDecimal
                                    .filter(Objects::nonNull)  // tránh NullPointerException
                                    .reduce(BigDecimal.ZERO, BigDecimal::add));
                        } else {
                            tagNew.setUnitPricePublication(BigDecimal.ZERO);
                        }
                        var transferInfo = mapTransferInfoTheoDetailsId.get(phoiThe.getTransferDetailsID());
                        if (CollectionUtils.isNotEmpty(transferInfo)) {
                            tagNew.setCustomerCode(transferInfo.getFirst().getCustomerCode());
                            tagNew.setCustomerName(transferInfo.getFirst().getCustomerName());
                        }
                        tagNew.setCreatedDTG(current);
                        tagNew.setCreatedBy(transferOrders.getCreatedBy());
                        tagNew.setDeleted(GlobalConstant.NOT_DELETE);
                        tagNew.setUpdatedDTG(current);
                        tagNew.setUpdatedBy(transferOrders.getUpdatedBy());
                        tagNew.setKeyMapping(phoiThe.getInventoryID().toString());
                        lstTagSave.add(tagNew);
                    }
                    // Dieu Chuyen Inventory
                    List<TransferInventory> lstInventoryDc = new ArrayList<>();
                    for (var inventory:lstInventoryBiTru) {
                        var quantityDc =Objects.nonNull(inventory.getExportQuantityTheoLenh()) ?
                                inventory.getExportQuantityTheoLenh().setScale(0, RoundingMode.HALF_UP).intValue()
                                : 0;
                        if (quantityDc > 0) {// Neu dieu chuyen 0 thif khong tao hang hoa moi nua
                            TransferInventory inventoryDc = new TransferInventory();
                            inventoryDc.setCommodityTypeCategoryID(inventory.getCommodityTypeCategoryID());
                            inventoryDc.setWareHouseID(transferOrders.getToWarehouseId());
                            inventoryDc.setGoodsReceiptNoteDetailID(inventory.getGoodsReceiptNoteDetailID());
                            inventoryDc.setCommodityTypeCategoryIDL1(inventory.getCommodityTypeCategoryIDL1());
                            inventoryDc.setCommodityNameL1(inventory.getCommodityNameL1());
                            inventoryDc.setCommodityCodeL1(inventory.getCommodityCodeL1());
                            inventoryDc.setCommodityTypeCategoryIDL2(inventory.getCommodityTypeCategoryIDL2());
                            inventoryDc.setCommodityCodeL2(inventory.getCommodityCodeL2());
                            inventoryDc.setCommodityNameL2(inventory.getCommodityNameL2());
                            inventoryDc.setQuantity(quantityDc);
                            inventoryDc.setUnitPrice(inventory.getUnitPrice());
                            inventoryDc.setTotalAmount((Objects.nonNull(inventory.getUnitPrice())
                                    ? inventory.getUnitPrice() : BigDecimal.ZERO).multiply(BigDecimal.valueOf(quantityDc)));
                            inventoryDc.setInventoryParentId(inventory.getInventoryParentId());
                            inventoryDc.setExportQuantity(0);
                            inventoryDc.setActive(GlobalConstant.INVENTORY_INACTIVE); // Not active
                            inventoryDc.setNameCardPortal(inventory.getNameCardPortal());
                            inventoryDc.setInputCode(dcTransferOrders.getCode());
                            inventoryDc.setDeleted(GlobalConstant.NOT_DELETE); // not delete
                            inventoryDc.setCreatedDTG(current);
                            inventoryDc.setCreatedBy(transferOrders.getCreatedBy());
                            inventoryDc.setUpdatedDTG(current);
                            inventoryDc.setUpdatedBy(transferOrders.getUpdatedBy());
                            inventoryDc.setKeyMapping(inventory.getInventoryId().toString()); // Map lai de lay ID cho tag va lenh

                            lstInventoryDc.add(inventoryDc);
                        }
                    }
//                    inventoryRepository.saveAll(lstInventoryDc);
                    // Lưu hàng hóa mới vào kho
                    var resultNewInv = nativeQueryRepository.insertHangHoaVaoKhoTuLenhDieuChuyen(lstInventoryDc);
                    log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": Đã lưu tạm " + resultNewInv + " bản ghi thẻ mới trong kho");
                    // Lấy hàng hóa mới vừa lưu vào để cập nhật ID
                    var hangHoaVuaLuu = inventoryRepository.findAllByInputCodeAndDeleted(dcTransferOrders.getCode(),
                            GlobalConstant.NOT_DELETE);
                    log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": Lấy ra " + hangHoaVuaLuu.size() + " bản ghi thẻ mới trong kho để mapping lại");
                    var mappingHangHoaMoiVoiIdCu = hangHoaVuaLuu.stream()
                                    .filter(el->Strings.isNotBlank(el.getKeyMapping()))
                                    .collect(Collectors.toMap(TransferInventory::getKeyMapping,
                                            TransferInventory::getInventoryId,(e1,e2)->e1));
                    lstTagSave.forEach(tag->{
                        if (Objects.nonNull(mappingHangHoaMoiVoiIdCu.get(tag.getKeyMapping()))) {
                            tag.setInventoryId(mappingHangHoaMoiVoiIdCu.get(tag.getKeyMapping()));
                        }
                    });
//                    transferInventoryTagRepository.saveAll(lstTagSave);
                    var resultTag = nativeQueryRepository.insertIDTheVaoKhoTuLenhDieuChuyen(lstTagSave);
                    log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": Đã lưu tạm " + resultTag + " ID thẻ mới vào trong kho");
//                    phoiTheTrenLenh.forEach(el->{
//                        if (Objects.nonNull(mappingHangHoaMoiVoiIdCu.get(el.getInventoryID().toString()))) {
//                            el.setToInventoryID(mappingHangHoaMoiVoiIdCu.get(el.getInventoryID().toString()));
//                        }
//                    });
//                    dcTransferDetailRepository.saveAll(phoiTheTrenLenh);
//                    var resultHangHoaLenh = nativeQueryRepository.capNhatInventoryIdChoHangHoaLenhDieuChuyen(phoiTheTrenLenh);
                    var resultHangHoaLenh = nativeQueryRepository
                            .capToInventoryIDDetailsTheoIdLenhDC(dcTransferOrders.getDcTransferOrderID());
                    phoiTheTrenLenh.clear();
                    phoiTheTrenLenh = null ;
                    log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": Đã cập nhật Id mới cho" + resultHangHoaLenh + " bản ghi hàng hóa trên lệnh");
//                    anPhamDiKemTrenLenh.forEach(el->{
//                        if (Objects.nonNull(mappingHangHoaMoiVoiIdCu.get(el.getIdPublication().toString()))) {
//                            el.setToIdPublication(mappingHangHoaMoiVoiIdCu.get(el.getIdPublication().toString()));
//                        }
//                    });
//                    dcTransferDetailsPublicationRepository.saveAll(anPhamDiKemTrenLenh);
//                    var resultAnPhamDiKemLenh = nativeQueryRepository.capNhatInventoryIdChoAnPhamDiKemLenhDieuChuyen(anPhamDiKemTrenLenh);
                    var resultAnPhamDiKemLenh = nativeQueryRepository.capToIdPublicationTheoIdLenhDC(dcTransferOrders.getDcTransferOrderID());
                    anPhamDiKemTrenLenh.clear();
                    anPhamDiKemTrenLenh = null ;
                    log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": Đã cập nhật Id mới cho " + resultAnPhamDiKemLenh + " bản ghi ấn phẩm đi kèm trên lệnh");
                }
            } else {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
                MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
                log.info("DCTransferBackgroudServiceImpl :  Điều chuyển hàng hóa ngầm từ đề nghị " + dcTransferOrders.getCode()
                +": Lỗi không thấy hàng háo trên lệnh");
                throw new ApplicationException("DCTransferBackgroudServiceImpl : Điều chuyển hàng hóa ngầm từ đề nghị " +
                        dcTransferOrders.getCode() + " THẤT BẠI: "
                        + ": Lỗi không thấy hàng háo trên lệnh");
            }

        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("DCTransferBackgroudServiceImpl :  Điều chuyển hàng hóa ngầm từ đề nghị " + dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
            // roll back hàng hóa đã trừ nếu có
//            if (CollectionUtils.isNotEmpty(dataRollback)) {
//                var resultInventory = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(dataRollback);
//                log.info("DCTransferBackgroudServiceImpl :  Điều chuyển tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
//                        + ": Đã roll back lại số lượng cho " + resultInventory + " bản ghi thẻ trong kho");
//            }
            var transferOrdersLog = transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrders.getTransferOrderId(),
                    GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                    + transferOrders.getTransferOrderId()));
            transferOrdersLog.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_CO_LOI);
            transferOrdersLog.setLogErrorCreateDcTransfer("Tạo lệnh điều chuyển ngầm từ đề nghị THẤT BẠI do gặp lỗi không mong muốn (truTamHangHoa)," +
                    " liên hệ quản trị hỗ trợ với clientMessageId " + clientMessageId);
            transferOrderRepository.saveAndFlush(transferOrdersLog);
            log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                    + " Đã log kết quả lỗi trả lại cho user");
            throw new ApplicationException("DCTransferBackgroudServiceImpl : Điều chuyển hàng hóa ngầm từ đề nghị " +
                    dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
        }
    }

    public void truTamHangHoa(TransferTransferOrder transferOrders,TransferDCTransferOrder dcTransferOrders, String token, String resourceCode, String resourceId,
                              String clientMessageId, String currentUser) throws ApplicationException {
        log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode());
        LocalDateTime current = LocalDateTime.now();
        List<TransferInventory> dataRollback = new ArrayList<>();
        try {
            // Xử lý phôi thẻ
            var phoiTheTrenLenh = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(
                    dcTransferOrders.getDcTransferOrderID(), GlobalConstant.NOT_DELETE);
            log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                    + " Lấy được " + phoiTheTrenLenh.size() + " phôi thẻ trên lệnh");
            var anPhamDiKemTrenLenh = nativeQueryRepository.layAnPhamDiKemTuDieuChuyenBangIdLenhDieuChuyen(
                    dcTransferOrders.getDcTransferOrderID());
            log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                    + " Lấy được " + anPhamDiKemTrenLenh.size() + " ấn phẩm đi kèm phôi thẻ trên lệnh");
            Map<Integer, List<DcTransferDetailsPublicationDTO>> mapAnPhamTheoDcDetailsId = anPhamDiKemTrenLenh.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getDcTransferDetailsId));
            // Lay transferInfo
            var transferInfoByTransferDetailId = nativeQueryRepository.layTransferInfoTuIDLenhDeNghi(
                    transferOrders.getTransferOrderId());
            Map<Integer, List<TransferInfo>> mapTransferInfoTheoDetailsId = transferInfoByTransferDetailId.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(TransferInfo::getTransferDetailsID));

            if (CollectionUtils.isNotEmpty(phoiTheTrenLenh)) {
                // Lay inventory
                var lstInvetoryId = new ArrayList<>(phoiTheTrenLenh.stream()
                        .filter(Objects::nonNull)
                        .map(TransferDCTransferDetail::getInventoryID)
                        .filter(Objects::nonNull)
                        .distinct().toList());
                if (CollectionUtils.isNotEmpty(anPhamDiKemTrenLenh)) {
                    lstInvetoryId.addAll(anPhamDiKemTrenLenh.stream()
                            .filter(Objects::nonNull)
                            .map(DcTransferDetailsPublicationDTO::getIdPublication)
                            .filter(Objects::nonNull)
                            .distinct().collect(Collectors.toList()));
                }
                log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                        + " Tổng hợp được " + lstInvetoryId.size() + " idInventory sử dụng trên lệnh");
                var lstInvetoryIdPartition = ListUtils.partition(lstInvetoryId, 500);
                var lstInventoryBiTru = lstInvetoryIdPartition.stream()
                        .flatMap(ids -> inventoryRepository.findByInventoryIdInAndDeleted(ids,
                                GlobalConstant.NOT_DELETE).stream())
                        .toList();
                dataRollback = TransferInventoryMapper.INSTANCE.cloneEntity(lstInventoryBiTru); // clone data hieen taij ddeer rollback khi sai
                if (CollectionUtils.isNotEmpty(lstInventoryBiTru)) {
                    //Check SL bi tru
                    Map<Integer, List<TransferDCTransferDetail>> mapInvetoryDieuChuyen = phoiTheTrenLenh.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Objects.nonNull(el.getInventoryID()))
                            .collect(Collectors.groupingBy(TransferDCTransferDetail::getInventoryID));
                    Map<Integer, List<DcTransferDetailsPublicationDTO>> mapAnPhamDieuChuyen = anPhamDiKemTrenLenh.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Objects.nonNull(el.getIdPublication()))
                            .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getIdPublication));
                    lstInventoryBiTru.forEach(el->{
                        var lstTheSuDung = mapInvetoryDieuChuyen.get(el.getInventoryId());
                        if (CollectionUtils.isNotEmpty(lstTheSuDung)) {
                            //Chỉ trừ 1 do dều là thẻ cá thể hóa
                            el.setExportQuantity((Objects.nonNull(el.getExportQuantity()) ? el.getExportQuantity() : 0)
                                    + lstTheSuDung.stream().filter(hhDc->Objects.nonNull(hhDc.getDcQuantityTransfer()))
                                    .mapToInt(TransferDCTransferDetail::getDcQuantityTransfer)
                                    .sum());
                            el.setExportQuantityTheoLenh((Objects.nonNull(el.getExportQuantityTheoLenh())
                                    ? el.getExportQuantityTheoLenh() : BigDecimal.ZERO).add(
                                    BigDecimal.valueOf(lstTheSuDung.stream()
                                            .filter(hhDc->Objects.nonNull(hhDc.getDcQuantityTransfer()))
                                            .mapToInt(TransferDCTransferDetail::getDcQuantityTransfer)
                                            .sum())
                            ));
                        }
                        var lstAnPhamDiKemSuDung = mapAnPhamDieuChuyen.get(el.getInventoryId());
                        if (CollectionUtils.isNotEmpty(lstAnPhamDiKemSuDung)) {
                            //Chỉ trừ 1 do dều là thẻ cá thể hóa
                            el.setExportQuantityDecimal((Objects.nonNull(el.getExportQuantityDecimal())
                                    ? el.getExportQuantityDecimal() : BigDecimal.ZERO).add(lstAnPhamDiKemSuDung.stream()
                                    .map(DcTransferDetailsPublicationDTO::getRatio)
                                    .filter(Objects::nonNull)
                                    .reduce(BigDecimal.ZERO,BigDecimal::add)));
                            el.setExportQuantityTheoLenh((Objects.nonNull(el.getExportQuantityTheoLenh())
                                    ? el.getExportQuantityTheoLenh() : BigDecimal.ZERO).add(lstAnPhamDiKemSuDung.stream()
                                    .map(DcTransferDetailsPublicationDTO::getRatio)
                                    .filter(Objects::nonNull)
                                    .reduce(BigDecimal.ZERO,BigDecimal::add)));
                        }
                    });
                    // Luu thong tin tru
                    lstInventoryBiTru.forEach(el->{
                        // Cộng thêm với trường hợp ấn phẩm đi kèm theo tỷ lệ có tỷ lệ lẻ
                        // -> làm tròn trước khi công vào số tổng
                        if (Objects.nonNull(el.getExportQuantityDecimal())) {
                            el.setExportQuantity((Objects.nonNull(el.getExportQuantity()) ?
                                    el.getExportQuantity() : 0)
                                    + el.getExportQuantityDecimal().setScale(0, RoundingMode.HALF_UP).intValueExact());
                        }
                        if (Objects.nonNull(el.getExportQuantity()) && el.getExportQuantity() < 0) {
                            // phòng trường hợp tiếp quỹ sẽ có 2 tag khác nhau cùng inventoryId => Bị trừ 2 lần dẫn đến âm
                            el.setExportQuantity(0);
                        };
                        el.setUpdatedDTG(current);
                        el.setUpdatedBy(transferOrders.getCreatedBy());
                    });
//                    inventoryRepository.saveAll(lstInventoryBiTru);
                    var resultInventory = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(lstInventoryBiTru);
                    log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": Đã trừ tạm " + resultInventory + " bản ghi thẻ trong kho");
                    log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                            + ": DONE");
                }
            } else {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
                MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
                log.info("DCTransferBackgroudServiceImpl :  Điều chuyển hàng hóa ngầm từ đề nghị " + dcTransferOrders.getCode()
                        +": Lỗi không thấy hàng háo trên lệnh");
                throw new ApplicationException("DCTransferBackgroudServiceImpl : Điều chuyển hàng hóa ngầm từ đề nghị " +
                        dcTransferOrders.getCode() + " THẤT BẠI: "
                        + ": Lỗi không thấy hàng háo trên lệnh");
            }

        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("DCTransferBackgroudServiceImpl :  Điều chuyển hàng hóa ngầm từ đề nghị " + dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
            // roll back hàng hóa đã trừ nếu có
            if (CollectionUtils.isNotEmpty(dataRollback)) {
                var resultInventory = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(dataRollback);
                log.info("DCTransferBackgroudServiceImpl :  Trừ tạm hàng hóa điều chuyển ngầm từ đề nghị " + dcTransferOrders.getCode()
                        + ": Đã roll back lại số lượng cho " + resultInventory + " bản ghi thẻ trong kho");
            }
            var transferOrdersLog = transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrders.getTransferOrderId(),
                    GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                    + transferOrders.getTransferOrderId()));
            transferOrdersLog.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_CO_LOI);
            transferOrdersLog.setLogErrorCreateDcTransfer("Tạo lệnh điều chuyển ngầm từ đề nghị THẤT BẠI do gặp lỗi không mong muốn (truTamHangHoa)," +
                    " liên hệ quản trị hỗ trợ với clientMessageId " + clientMessageId);
            transferOrderRepository.saveAndFlush(transferOrdersLog);
            log.error("DCTransferBackgroudServiceImpl : Tạo lệnh điều chuyển ngầm từ đề nghị " + transferOrders.getCode() + " THẤT BẠI: "
                    + " Đã log kết quả lỗi trả lại cho user");
            throw new ApplicationException("DCTransferBackgroudServiceImpl : Điều chuyển hàng hóa ngầm từ đề nghị " +
                    dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
        }
    }

    public void dongHoSo(TransferTransferOrder transferOrders,TransferDCTransferOrder dcTransferOrders, String token, String resourceCode, String resourceId,
                              String clientMessageId, String currentUser) throws ApplicationException {
        log.info("DCTransferBackgroudServiceImpl :  Đóng lệnh điều chuyển hàng hóa ngầm từ đề nghị " + dcTransferOrders.getCode());
        LocalDateTime current = LocalDateTime.now();
        try {
            // Xử lý phôi thẻ
            var phoiTheTrenLenh = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(
                    dcTransferOrders.getDcTransferOrderID(), GlobalConstant.NOT_DELETE);
            var anPhamDiKemTrenLenh = nativeQueryRepository.layAnPhamDiKemTuDieuChuyenBangIdLenhDieuChuyen(
                    dcTransferOrders.getDcTransferOrderID());
            var lstInventoryIdDC = new ArrayList<>(phoiTheTrenLenh.stream()
                    .filter(Objects::nonNull)
                    .map(TransferDCTransferDetail::getToInventoryID)
                    .filter(Objects::nonNull).distinct()
                    .toList());
            log.info("DCTransferBackgroudServiceImpl :  Đóng lệnh điều chuyển hàng hóa ngầm từ đề nghị "
                    + dcTransferOrders.getCode()
                    + ": Tìm thấy " + lstInventoryIdDC.size() + " Inventory có tag ");
            if (CollectionUtils.isNotEmpty(anPhamDiKemTrenLenh)) {
                lstInventoryIdDC.addAll(anPhamDiKemTrenLenh.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getToIdPublication()))
                        .map(DcTransferDetailsPublicationDTO::getToIdPublication)
                        .filter(Objects::nonNull).distinct()
                        .toList());
            }
            if (CollectionUtils.isNotEmpty(lstInventoryIdDC)) {
                log.info("DCTransferBackgroudServiceImpl :  Đóng lệnh điều chuyển hàng hóa ngầm từ đề nghị "
                        + dcTransferOrders.getCode()
                        + ": Tìm thấy " + lstInventoryIdDC.size() + " Inventory cần active");

                var resultActive = nativeQueryRepository
                        .activeHangHoaTheoIdLenhDieuChuyen(dcTransferOrders.getDcTransferOrderID(),
                                GlobalConstant.INVENTORY_ACTIVE);
                log.info("DCTransferBackgroudServiceImpl :  Đóng lệnh điều chuyển hàng hóa ngầm từ đề nghị "
                        + dcTransferOrders.getCode()
                        + ": Đã active " + resultActive + " Inventory ");

                var resultStatusTag = nativeQueryRepository
                        .activeTheTheoIdLenhDieuChuyen(dcTransferOrders.getDcTransferOrderID(),
                                GlobalConstant.STATUS_TAG_ACTIVE);
                log.info("DCTransferBackgroudServiceImpl :  Đóng lệnh điều chuyển hàng hóa ngầm từ đề nghị "
                        + dcTransferOrders.getCode()
                        + ": Đã active " + resultStatusTag + " TAG ");
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("DCTransferBackgroudServiceImpl :  Điều chuyển hàng hóa ngầm từ đề nghị " + dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
            throw new ApplicationException("DCTransferBackgroudServiceImpl : Điều chuyển hàng hóa ngầm từ đề nghị " +
                    dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
        }
    }

    public void tuChoiTrinhKy(TransferTransferOrder transferOrders,TransferDCTransferOrder dcTransferOrders, String token, String resourceCode, String resourceId,
                         String clientMessageId, String currentUser) throws ApplicationException {
        log.info("DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " + dcTransferOrders.getCode());
        LocalDateTime current = LocalDateTime.now();
        try {
            // Xử lý phôi thẻ
            var phoiTheTrenLenh = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(
                    dcTransferOrders.getDcTransferOrderID(), GlobalConstant.NOT_DELETE);
            var anPhamDiKemTrenLenh = nativeQueryRepository.layAnPhamDiKemTuDieuChuyenBangIdLenhDieuChuyen(
                    dcTransferOrders.getDcTransferOrderID());
            var lstInventoryIdDC = new ArrayList<>(phoiTheTrenLenh.stream()
                    .filter(Objects::nonNull)
                    .map(TransferDCTransferDetail::getInventoryID)
                    .filter(Objects::nonNull).distinct()
                    .toList());
            if (CollectionUtils.isNotEmpty(anPhamDiKemTrenLenh)) {
                lstInventoryIdDC.addAll(anPhamDiKemTrenLenh.stream()
                        .filter(Objects::nonNull)
                        .map(DcTransferDetailsPublicationDTO::getIdPublication)
                        .filter(Objects::nonNull).distinct()
                        .collect(Collectors.toList()));
            }
            var lstInvetoryIdPartition = ListUtils.partition(lstInventoryIdDC, 500);
            var lstInventoryBiTru = lstInvetoryIdPartition.stream()
                    .flatMap(ids -> inventoryRepository.findByInventoryIdInAndDeleted(ids,
                            GlobalConstant.NOT_DELETE).stream())
                    .toList();
            //Check SL bi tru
            Map<Integer, List<TransferDCTransferDetail>> mapInvetoryDieuChuyen = phoiTheTrenLenh.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Objects.nonNull(el.getInventoryID()))
                    .collect(Collectors.groupingBy(TransferDCTransferDetail::getInventoryID));
            Map<Integer, List<DcTransferDetailsPublicationDTO>> mapAnPhamDieuChuyen = anPhamDiKemTrenLenh.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Objects.nonNull(el.getIdPublication()))
                    .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getIdPublication));
            lstInventoryBiTru.forEach(el->{
                var lstTheSuDung = mapInvetoryDieuChuyen.get(el.getInventoryId());
                if (CollectionUtils.isNotEmpty(lstTheSuDung)) {
                    //Chỉ cộng lại 1 do dều là thẻ cá thể hóa
                    el.setExportQuantity((Objects.nonNull(el.getExportQuantity()) ? el.getExportQuantity() : 0)
                            - lstTheSuDung.stream().filter(hhDc->Objects.nonNull(hhDc.getDcQuantityTransfer()))
                            .mapToInt(TransferDCTransferDetail::getDcQuantityTransfer)
                            .sum());
                }
                var lstAnPhamDiKemSuDung = mapAnPhamDieuChuyen.get(el.getInventoryId());
                if (CollectionUtils.isNotEmpty(lstAnPhamDiKemSuDung)) {
                    //Chỉ trừ 1 do dều là thẻ cá thể hóa
                    el.setExportQuantityDecimal((Objects.nonNull(el.getExportQuantityDecimal())
                            ? el.getExportQuantityDecimal() : BigDecimal.ZERO).add(lstAnPhamDiKemSuDung.stream()
                            .map(DcTransferDetailsPublicationDTO::getRatio)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO,BigDecimal::add)));
                }
            });
            // Luu thong tin tru
            lstInventoryBiTru.forEach(el->{
                // Cộng thêm với trường hợp ấn phẩm đi kèm theo tỷ lệ có tỷ lệ lẻ
                // -> làm tròn trước khi công vào số tổng
                if (Objects.nonNull(el.getExportQuantityDecimal())) {
                    el.setExportQuantity((Objects.nonNull(el.getExportQuantity()) ?
                            el.getExportQuantity() : 0)
                            - el.getExportQuantityDecimal().setScale(0, RoundingMode.HALF_UP).intValueExact());
                }
                if (Objects.nonNull(el.getExportQuantity()) && el.getExportQuantity() < 0) {
                    // phòng trường hợp tiếp quỹ sẽ có 2 tag khác nhau cùng inventoryId => Bị trừ 2 lần dẫn đến âm
                    el.setExportQuantity(0);
                };
                el.setUpdatedDTG(current);
                el.setUpdatedBy(transferOrders.getCreatedBy());
            });
            var resultInventory = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(lstInventoryBiTru);
            log.info("DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " + dcTransferOrders.getCode()
                    + ": Đã hoàn trả " + resultInventory + " bản ghi thẻ bị từ chối trong kho");
            /// Xóa id thẻ trong kho theo id lệnh điều chuyển
            var resultTag = nativeQueryRepository.deleteIdTheKhiTuDcChoiNoiBo(dcTransferOrders.getDcTransferOrderID());
            log.info("DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " + dcTransferOrders.getCode()
            + ": Đã xóa " + resultTag + " tag bị từ chối trong kho");
            /// Xóa inventoryIdBi TuChoi
            var resultInv = nativeQueryRepository.deleteInventoryKhiTuDcChoiNoiBo(transferOrders.getCode());
            log.info("DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " + dcTransferOrders.getCode()
                    + ": Đã xóa " + resultInv + " bản ghi Inventory bị từ chối trong kho");
            // Xóa lệnh DC
            var dcOrder = dcTransferOrderRepository.findAllByCodeAndDeleted(transferOrders.getCode(), GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(dcOrder)) {
                // Xóa HH trong lệnh nếu trót tạo (roll back)
                var logError = "DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " + dcTransferOrders.getCode();
                deleteFullDetailsDCTransferOrderId(dcOrder, clientMessageId,logError);
                // Xóa lệnh
                dcOrder.forEach(el -> {
                    el.setDeleted(GlobalConstant.IS_DELETE);
                });

                saveTransferDCTransferOrder(dcOrder,null);
            }

        } catch (Exception e) {
            e.printStackTrace();
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory Error");
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " + dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
            throw new ApplicationException("DCTransferBackgroudServiceImpl : Từ chối Điều chuyển hàng hóa từ đề nghị " +
                    dcTransferOrders.getCode() + " THẤT BẠI: "
                    + e.getMessage());
        }
    }

    public Integer deleteFullDetailsDCTransferOrderId(List<TransferDCTransferOrder> dcOrder, String clientMessageId,
                                                      String logError) {
        for (var order : dcOrder) {
            nativeQueryRepository.deleteFullDetailsDCTransferOrderId(order, clientMessageId,logError);
        }
        return dcOrder.size();
    }

    public void saveTransferDCTransferOrder(List<TransferDCTransferOrder> dcOrders, TransferDCTransferOrder dcOrder ) {
        if (CollectionUtils.isNotEmpty(dcOrders)) {
            dcTransferOrderRepository.saveAll(dcOrders);
        }
        if (Objects.nonNull(dcOrder)) {
            dcTransferOrderRepository.save(dcOrder);
        }
    }

}
