package com.smart.common.approval_process.service.impl;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Const;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalConstant;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.approval_process.model.UploadFileDTO;
import com.smart.common.approval_process.model.dto.AdmAttachmentDTO;
import com.smart.common.approval_process.model.dto.ExternalApprovalBase64FileUploadDTO;
import com.smart.common.approval_process.model.dto.MOfficeResultDTO;
import com.smart.common.approval_process.service.ApprovalService;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.rest_client.ECMClient;
import com.smart.common.rest_client.PamsMOfficeClient;
import com.smart.common.rest_client.PamsNotifyClient;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import com.smart.common.rest_client.model.moffice.ItgMofficeApprovalRequest;
import com.smart.common.rest_client.model.moffice.MOFileCommonUploadDTO;
import com.smart.common.rest_client.model.moffice.MOFileCommonUploadRequest;
import com.smart.common.rest_client.model.response.MOfficeResponse;
import com.smart.common.utils.FileSevices;
import com.smart.constants.Constant;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.DtoCustom;
import com.smart.disposal_usage.model.entity.*;
import com.smart.disposal_usage.repository.*;
import com.smart.disposal_usage.service.impl.DisposalUsageFacadeService;
import com.smart.disposal_usage.service.validate.DisposalLiquidationValidate;
import com.smart.inventory.repositories.WhInventoryFilesRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.DcTransferMapper;
import com.smart.transfer.model.dto.DcTransferDetailsPublicationDTO;
import com.smart.transfer.model.dto.TransferInventoryDTO;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.repository.request.TransferInfoRepository;
import com.smart.transfer.service.DCTransferBackgroundService;
import com.smart.transfer.service.impl.DCTransferFacadeService;
import com.smart.warehouse.entity.*;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.*;
import com.smart.warehouse_return.entity.*;
import com.smart.warehouse_return.model.dto.RrInventoryTagDTO;
import com.smart.warehouse_return.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {
    private final TransferOrderRepository transferOrderRepository;
    private final DcTransferDetailRepository dcTransferDetailRepository;
    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final TransferTransferDetailRepository transferTransferDetailRepository;
    private final GoodsReceiptNoteRepository goodsReceiptNoteRepository;
    private final GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;
    private final InvoiceRepository invoiceRepository;
    private final AssignmentProductRepository assignmentProductRepository;
    private final RrReturnReceiptRepository rrReturnReceiptRepository;
    private final PamsMOfficeClient pamsMOfficeClient;
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;
    private final DisposalDisposalUsageDetailsRepository disposalUsageDetailsRepository;
    private final DisposalWhPublicationDetailRepository disposalWhPublicationDetailRepository;
    private final DisposalInventoryRepository disposalInventoryRepository;
    private final CommodityTypeCategoryRepository commodityTypeCategoryRepository;
    private final TransferInventoryRepository transferInventoryRepository;
    private final TransferDetailRepository transferDetailRepository;
    private final TransferInventoryTagRepository transferInventoryTagRepository;
    private final RrReturnReceiptDetailRepository rrReturnReceiptDetailRepository;
    private final RrDisposalUsageOrderRepository rrDisposalUsageOrderRepository;
    private final RrDisposalUsageDetailRepository rrDisposalUsageDetailRepository;
    private final RrInventoryTagRepository rrInventoryTagRepository;
    private final RrInventoryRepository rrInventoryRepository;
    private final ECMClient ecmClient;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    private final DisposalLiquidationValidate disposalLiquidationValidate;
    private final DisposalHistoryRepository disposalHistoryRepository; /// SSVN - MBBB 23/04
    private final List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);     //huydq - SSV - 22/04
    private final List<Integer> allowedStatusesForTransfer = Arrays.asList(1, 3);     //huydq - SSV - 22/04
    private final RrHistoryRepository rrHistoryRepository;
    private final AttachmentRepository attachmentRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final DisposalInventoryTagRepository disposalInventoryTagRepository;
    private final RrWarehouseRepository rrWarehouseRepository; ////huydq - SSV - 12/05 - begin
    private Boolean isExRequest= false ;

    private final DcTransferDetailsPublicationRepository dcTransferDetailsPublicationRepository; // HoanNNT - 23/05
    private static final String DEFAULT_USER = "user_not_found";
    private final FileSevices fileSevices;
    private final TransferInfoRepository transferInfoRepository ;/// CR_023
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final DCTransferFacadeService dcTransferFacadeService;
    private final DisposalUsageFacadeService disposalUsageFacadeService;


    @Override
    @Transactional
    public Object approveStart(BaseMoRequest request, Integer refType, HttpServletRequest httpRequest) {
        String currentUser = Utils.getCurrentUserName();
        ApprovalType type = ApprovalType.fromRefType(refType);
        Long refId = request.getMoRequest() != null ?
                request.getMoRequest().getRefId() :
                request.getExRequest().getRefId();

        if (Objects.nonNull(request.getMoRequest())) {
            if (Objects.nonNull(request.getMoRequest().getRequestContentObject())) {
                /// validate File (Có file trùng tên trùng type thì trả lỗi) HuyDQ - MBBB - 26/04 - begin
                List<MOFileCommonUploadRequest> uploadRequests = request.getMoRequest().getRequestContentObject().getFiles();
                if (CollectionUtils.isNotEmpty(uploadRequests)) {
                    boolean duplicatesFileName = uploadRequests.size() != uploadRequests.stream()
                            .filter(Objects::nonNull)
                            .map(MOFileCommonUploadRequest::getFileName)
                            .filter(Strings::isNotBlank)
                            .distinct().count();
                    if (duplicatesFileName) {
                        throw new ApplicationException("Danh sách đính kèm có file trùng tên, Vui lòng đổi tên file nếu nội dung file là khác nhau.");
                    }
                }
                /// validate File (Có file trùng tên trùng type thì trả lỗi) HuyDQ - MBBB - 26/04 - end
                log.info("Trình ký MO với refType: {}", refType);
                // Kiểm tra trạng thái trình ký theo refType
                checkApprovalStatus(refType, refId);

                request.getMoRequest().getRequestContentObject().setFiles(uploadFileMO(request));
                approveMoffice(request, refId, type, currentUser, httpRequest);
            }
        } else if (request.getExRequest() != null) {
            log.info("Trình ký ngoài đơn vị với refType: {}", refType);
            // Kiểm tra trạng thái trình ký theo refType
            checkApprovalStatus(refType, refId);

            approveExternal(request, refId, type);
        }

        return null;
    }

    private void checkApprovalStatus(Integer refType, Long refId) {
        switch (refType) {
            case 310:
                Optional<WhGoodsReceiptNoteEntity> whGoodsReceiptNoteEntity = goodsReceiptNoteRepository
                        .findByGoodsReceiptNoteIdAndDeleted(Math.toIntExact(refId), 0);
                whGoodsReceiptNoteEntity.ifPresent(entity -> {
                    if (!allowedStatuses.contains(entity.getStatus().getValue())) {
                        throw new ApplicationException("Trạng thái phiếu không được phép trình ký");
                    }
                });
                break;

            case 311:
                Optional<TransferTransferOrder> transferOrder = transferOrderRepository
                        .findByTransferOrderIdAndDeleted(Math.toIntExact(refId), 0);
                transferOrder.ifPresent(order -> {
                    if (!allowedStatusesForTransfer.contains(order.getStatus())) {
                        throw new ApplicationException("Trạng thái phiếu không được phép trình ký");
                    }
                });
                break;

            case 312:
                Optional<TransferDCTransferOrder> dcTransferOrder = dcTransferOrderRepository
                        .findByDcTransferOrderIDAndDeleted(Math.toIntExact(refId), 0);
                dcTransferOrder.ifPresent(order -> {
                    if (!allowedStatuses.contains(order.getStatus())) {
                        throw new ApplicationException("Trạng thái phiếu không được phép trình ký");
                    }
                });
                break;

            case 313:
                Optional<RrReturnReceipt> returnReceipt = rrReturnReceiptRepository
                        .findByIdAndDeleted(Math.toIntExact(refId), 0);
                returnReceipt.ifPresent(receipt -> {
                    if (!allowedStatuses.contains(receipt.getStatus())) {
                        throw new ApplicationException("Trạng thái phiếu không được phép trình ký");
                    }
                });
                break;

            case 315:
                Optional<DisposalWhDisposalUsageOrders> disposalWhDisposalUsageOrders = disposalUsageOrdersRepository
                        .findByOrderIdAndDeleted(Math.toIntExact(refId), 0);
                disposalWhDisposalUsageOrders.ifPresent(order -> {
                    if (!allowedStatuses.contains(order.getStatus())) {
                        throw new ApplicationException("Trạng thái phiếu không được phép trình ký");
                    }
                });
                break;

            default:
        }
    }


    private void approveMoffice(BaseMoRequest request, Long refId, ApprovalType type, String currentUser,
                                                                        HttpServletRequest httpRequest) {
        //BUG-C0425-0284 , BUG-C0425-0271, BUG-C0425-0270
        //HOANNNT - SSV - 24/04 - begin
        if (request.getMoRequest() != null
                && request.getMoRequest().getRequestContentObject() != null
                && request.getMoRequest().getRequestContentObject().getFiles() != null) {

            List<MOFileCommonUploadRequest> files = request.getMoRequest().getRequestContentObject().getFiles();
            for (MOFileCommonUploadRequest file : files) {
                if (file.getFileType() != null && (file.getFileType() == 0 ||
                        file.getFileType() == 1)) {
                    String fileName = file.getFileName();
                    if (fileName == null  || !fileName.toLowerCase().endsWith(".pdf")) {
                        throw new ApplicationException("File trình ký và file phụ lục chỉ chấp nhận file PDF");
                    }
                }
            }
        }

        if (request.getMoRequest() != null
                && request.getMoRequest().getRequestContentObject() != null
                && request.getMoRequest().getRequestContentObject().getUploadedFiles() != null) {

            List<MOFileCommonUploadRequest> uploadedFiles = request.getMoRequest().getRequestContentObject().getUploadedFiles();
            for (MOFileCommonUploadRequest file : uploadedFiles) {
                if (file.getFileType() != null && (file.getFileType() == 0 ||
                        file.getFileType() == 1)) {
                    String fileName = file.getFileName();
                    if (fileName == null  || !fileName.toLowerCase().endsWith(".pdf")) {
                        throw new ApplicationException("File trình ký và file phụ lục chỉ chấp nhận file PDF");
                    }
                }
            }
        }
        //HOANNNT - SSV - 24/04 - end

        int status = getInitialStatus(type);
        AdmAttachmentDTO admAttachmentDTO = new AdmAttachmentDTO();
        handleUpdateStatus(refId, status, type, admAttachmentDTO, currentUser, httpRequest);
        ///  Check những case không cần trình MO
        Boolean sendMO = true;
        if (ApprovalType.TRANSFER_RECEIPT.equals(type)) {
            var order = dcTransferOrderRepository.
                    findByDcTransferOrderIDAndDeleted(Math.toIntExact(refId), 0)
                    .orElse(null);
            if (Objects.nonNull(order) && GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(order.getTransferBase())) {
                handleUpdateStatus(refId, Status.CLOSED.getValue(), type, admAttachmentDTO, currentUser,
                        httpRequest);// Tiếp tục đóng lệnh và k cần trình MO nữa
                sendMO = false;
            }
        }
        if (sendMO) {
            try {
                MOfficeResponse response = pamsMOfficeClient.requestSigning(request.getMoRequest()).getData();
                log.info("idMO: {}", response.getIdMO());
            } catch (Exception e) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_MO Error");
                log.error("Pams_MO Error: {}", e.getMessage());
                throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS MO: " + e.getMessage());
            }
        }
    }


    private void saveInventoryWithInactive(Long refId) {
        // Kiểm tra refId hợp lệ
        if (refId == null) {
            log.warn("Invalid refId: null");
            return;
        }

        // 1. Lấy Goods Receipt Note
        Optional<WhGoodsReceiptNoteEntity> whGoodsReceiptNoteOpt = goodsReceiptNoteRepository.findById(refId.intValue());
        if (whGoodsReceiptNoteOpt.isEmpty()) {
            log.warn("No WhGoodsReceiptNote found for refId: {}", refId);
            return;
        }
        WhGoodsReceiptNoteEntity whGoodsReceiptNote = whGoodsReceiptNoteOpt.get();
        //huydq - SSV - 22/04 - begin
        whGoodsReceiptNote.setApproverDTG(LocalDateTime.now());
        goodsReceiptNoteRepository.save(whGoodsReceiptNote);
        //huydq - SSV - 22/04 - end
        // 2. Lấy danh sách chi tiết Goods Receipt Note
        List<WhGoodsReceiptNoteDetailEntity> whGoodsReceiptNoteDetailList =
                goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(whGoodsReceiptNote.getGoodsReceiptNoteId());
        if (whGoodsReceiptNoteDetailList.isEmpty()) {
            log.warn("No WhGoodsReceiptNoteDetail found for GoodsReceiptNoteId: {}",
                    whGoodsReceiptNote.getGoodsReceiptNoteId());
            return;
        }

        // 3. Lấy danh sách AssignmentProductId duy nhất
        List<Integer> assignmentProductIds = whGoodsReceiptNoteDetailList.stream()
                .map(WhGoodsReceiptNoteDetailEntity::getAssignmentProductId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // 4. Lấy tất cả AssignmentProduct và đưa vào Map
        Map<Long, WhAssignmentProductEntity> assignmentProductMap = assignmentProductRepository
                .findLatestByAssignmentProductIdIn(assignmentProductIds)
                .stream()
                .collect(Collectors.toMap(
                        entity -> entity.getAssignmentProductId(),
                        Function.identity(),
                        (existing, duplicate) -> existing,
                        HashMap::new));

        // 5. Lấy danh sách CommodityCodeL2 duy nhất
        List<String> commodityCodesL2 = assignmentProductMap.values().stream()
                .map(WhAssignmentProductEntity::getCommodityCodeL2)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // 6. Lấy InventoryParentId từ CommodityCodeL2
        List<String> printLocations = List.of("CM019.001", "CM019.002", "CM019.003");
        List<PMCommodityConfigDetailDto> configDetails = printLocations.stream()
                .map(location -> printMaterialCommodityConfigDetailRepository
                        .findByCommodityCodesAndPrintLocation(commodityCodesL2, location))
                .filter(details -> !details.isEmpty())
                .findFirst()
                .orElse(Collections.emptyList());

        Map<String, String> commodityConfigMap = configDetails.stream()
                .collect(Collectors.toMap(
                        PMCommodityConfigDetailDto::getCommodityCode,
                        PMCommodityConfigDetailDto::getCommondityConfigCode,
                        (existing, duplicate) -> existing,
                        HashMap::new));

        // 7. Lấy danh sách CommodityTypeCategoryIdL1 duy nhất
        List<Long> commodityTypeCategoryIdsL1 = assignmentProductMap.values().stream()
                .map(WhAssignmentProductEntity::getCommodityTypeCategoryIdL1)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // 8. Lấy tất cả CommodityTypeCategory cần thiết trong một truy vấn
        Set<Long> allCategoryIds = new HashSet<>(commodityTypeCategoryIdsL1);
        List<WhCommodityTypeCategoryEntity> categories = commodityTypeCategoryRepository.findByIdIn(new ArrayList<>(allCategoryIds));

        // Tạo Map cho parentId
        Map<Long, Long> parentIdMap = categories.stream()
                .filter(e -> e.getParentId() != null)
                .collect(Collectors.toMap(
                        WhCommodityTypeCategoryEntity::getCommodityTypeCategoryId,
                        WhCommodityTypeCategoryEntity::getParentId,
                        (existing, duplicate) -> existing,
                        HashMap::new));

        // Thêm parentId vào allCategoryIds để truy vấn CommodityCodeL0
        allCategoryIds.addAll(parentIdMap.values());
        categories = commodityTypeCategoryRepository.findByIdIn(new ArrayList<>(allCategoryIds));

        // Tạo Map cho CommodityCodeL0
        Map<Long, String> commodityCodeL0Map = categories.stream()
                .collect(Collectors.toMap(
                        WhCommodityTypeCategoryEntity::getCommodityTypeCategoryId,
                        WhCommodityTypeCategoryEntity::getCode,
                        (existing, duplicate) -> existing,
                        HashMap::new));

        // 9. Tạo danh sách inventory để lưu
        List<DisposalInventory> inventoryList = new ArrayList<>();
        for (WhGoodsReceiptNoteDetailEntity detail : whGoodsReceiptNoteDetailList) {
            Long assignmentProductId = detail.getAssignmentProductId() != null
                    ? detail.getAssignmentProductId().longValue() : null;
            WhAssignmentProductEntity assignmentProduct = assignmentProductMap.get(assignmentProductId);

            if (assignmentProduct == null) {
                log.warn("No WhAssignmentProductEntity found for GoodsReceiptNoteDetailId: {}",
                        detail.getGoodsReceiptNoteDetailId());
                continue;
            }
            String nameCardPortal = "" ;
            Optional<WhCommodityTypeCategoryEntity> whCommodityTypeCategoryEntity= commodityTypeCategoryRepository
                    .findByCodeAndDeletedAndStatusAndApprovalStatus
                            (assignmentProduct.getCommodityCodeL2(),GlobalConstant.NOT_DELETE,Status.IS_ACTIVE, ApprovalStatus.APPROVED );
            if(whCommodityTypeCategoryEntity.isPresent()){
                nameCardPortal = whCommodityTypeCategoryEntity.get().getNameCardPortal();
            }
            DisposalInventory inventory = DisposalInventory.builder()
                    .warehouseID(whGoodsReceiptNote.getWarehouseId())
                    .goodsReceiptNoteDetailID(detail.getGoodsReceiptNoteDetailId())
                    .quantity(detail.getQuantityReceived())
                    .unitPrice(detail.getUnitPriceReceived())
                    .totalAmount(detail.getTotalAmount())
                    .createdDTG(LocalDateTime.now())
                    .deleted(GlobalConstant.NOT_DELETE)
                    .active(GlobalConstant.INVENTORY_INACTIVE)
                    .exportquantity(0)
                    .commodityTypeCategoryID(assignmentProduct.getCommodityTypeCategoryIdL2())
                    .commodityCodeL1(assignmentProduct.getCommodityCodeL1())
                    .commodityCodeL2(assignmentProduct.getCommodityCodeL2())
                    .commodityNameL1(assignmentProduct.getCommodityNameL1())
                    .commodityNameL2(assignmentProduct.getCommodityNameL2())
                    .commodityTypeCategoryIDL2(assignmentProduct.getCommodityTypeCategoryIdL2())
                    .commodityTypeCategoryIDL1(assignmentProduct.getCommodityTypeCategoryIdL1())
                    .inventoryParentId(commodityConfigMap.get(assignmentProduct.getCommodityCodeL2()))
                    .inputCode(whGoodsReceiptNoteOpt.get().getCode())
                    .nameCardPortal(nameCardPortal)
                    .build();

            // Gán CommodityCodeL0
            Optional.ofNullable(parentIdMap.get(assignmentProduct.getCommodityTypeCategoryIdL1()))
                    .map(commodityCodeL0Map::get)
                    .ifPresent(inventory::setCommodityCodeL0);

            inventoryList.add(inventory);
        }

        // 10. Lưu vào cơ sở dữ liệu
        if (!inventoryList.isEmpty()) {
            try {
                disposalInventoryRepository.saveAll(inventoryList);
                log.info("Successfully saved {} DisposalInventory records for refId: {}", inventoryList.size(), refId);
            } catch (Exception e) {
                log.error("Failed to save DisposalInventory records for refId: {}. Error: {}", refId, e.getMessage(), e);
                throw new ApplicationException("Lỗi khi lưu danh sách DisposalInventory: " + e.getMessage());
            }
        } else {
            log.warn("No DisposalInventory records to save for refId: {}", refId);
        }
    }

    private void approveExternal(BaseMoRequest request, Long refId, ApprovalType approvalType) {
        try {
            pamsMOfficeClient.requestSigningEx(request.getExRequest());
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_MO Error");
            log.error("Pams_MO Error: {}", e.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS MO: " +  e.getMessage());
        }
        isExRequest = true;
        String code = getCodeByRefType(approvalType.getRefType(), refId);
        List<ExternalApprovalBase64FileUploadDTO> files = request.getExRequest().getFiles();
        for(ExternalApprovalBase64FileUploadDTO file:files){
            byte[] decodedString = Base64.getDecoder().decode(file.getBase64FileContent());
            saveFile(file.getFileName(),code,file.getContentType(), refId, approvalType, decodedString);
        }
        if (approvalType == ApprovalType.TRANSFER_RECEIPT) {
            TransferDCTransferOrder dcTransferOrderOpt = dcTransferOrderRepository
                    .findByDcTransferOrderIDAndDeleted(Math.toIntExact(refId), 0).orElse(null);
            if (Objects.isNull(dcTransferOrderOpt)) {
                throw new ApplicationException("Không tìm thấy phiếu điều chuyển");
            }
            try {
                if (Objects.isNull(dcTransferOrderOpt.getPersonalizedCard())
                        || !dcTransferOrderOpt.getPersonalizedCard()) {
                    sendDcTransferNoPersonalizedCard(Math.toIntExact(refId));
                } else {
                    sendDcTransfer(Math.toIntExact(refId));
                }
            } catch (Exception e) {
                log.error("Error updating transfer status for ID: {}", refId, e);
                TransferDCTransferOrder clone = new TransferDCTransferOrder();
                BeanUtils.copyProperties(dcTransferOrderOpt, clone);
                clone.setStatus(1);
                dcTransferOrderRepository.save(clone);

                throw new ApplicationException(e.getMessage());

            }
            List<TransferDCTransferDetail> dcTransferDetailList = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(
                    Integer.parseInt(String.valueOf(refId)), GlobalConstant.NOT_DELETE);

            if(dcTransferOrderOpt.getTransferType().equals("CM001.002")) {
                return;
            }
            if(dcTransferOrderOpt.getPersonalizedCard()) {
//                    calcExportQuantiyAnPham(Math.toIntExact(refId), status);
                updateInventoryAndInventoryTagsPublication(dcTransferDetailList, dcTransferOrderOpt);

            }


            if(Objects.isNull(dcTransferOrderOpt.getPersonalizedCard())
                    || !dcTransferOrderOpt.getPersonalizedCard()) {
                updateInventoryAndInventoryTagsNoPersonalizedCard(dcTransferDetailList);
            } else {
            updateInventoryAndInventoryTags(dcTransferDetailList);
            }

            if (dcTransferOrderOpt.getType() == 2)  {
//                List<TransferOrderEmailDTO> emailInfos = dcTransferOrderRepository
//                        .findTransferOrderEmailInfoByDcTransferOrderId(Math.toIntExact(refId));
//
//                if (!emailInfos.isEmpty()) {
//
//                    // Upload file (nếu có)
////                        List<SendMailRequestDTO.UploadedFile> uploadedFiles = uploadFile();
//
//                    // Gửi email cho từng phiếu wh_TransferOrders
//                    for (TransferOrderEmailDTO emailInfo : emailInfos) {
//                        sendTransferNotificationEmail(emailInfo, TO_EMAIL);
//                    }
//                } else {
//                    log.warn("Không tìm thấy thông tin phiếu đề nghị nào cho DCTransferOrderID: {}", refId);
//                }
                //huydq - SSV - 12/05 - bug mantis 0004409 - begin
                List<TransferDCTransferDetail> transferDCTransferDetails;
                try {
                    transferDCTransferDetails = dcTransferDetailRepository
                            .findByDcTransferOrderIDAndDeleted(Math.toIntExact(refId), 0);
                } catch (ArithmeticException e) {
                    throw new IllegalArgumentException("dcTransferOrderId vượt quá giới hạn của Integer", e);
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
                            transferTransferOrders.forEach(order -> order.setStatus(12));

                            // Lưu tất cả TransferTransferOrder đã cập nhật
                            transferOrderRepository.saveAll(transferTransferOrders);
                        }
                    }
                }
                //huydq - SSV - 12/05 - bug mantis 0004409 - end
            }
//            updateTransferReceiptStatusAndInsertInventory(refId, status, true);
        }

    }

    @Override
    @Transactional
    public Object updateStatusForMo(MOfficeResultDTO resultDTO, Integer refType, HttpServletRequest httpRequest) {
        log.info("MOfficeResultDTO: {}" , resultDTO);
        log.info("MOfficeResultDTO Approver: {}" , resultDTO.getApprover());
        var currentUser = Strings.isNotBlank(resultDTO.getApprover()) ? resultDTO.getApprover() : Utils.getCurrentUserName();
        if(resultDTO.getApprover() == null || resultDTO.getApprover().trim().isEmpty()){
            log.error("Lỗi hệ thống MO không trả về người kí duyệt");
        }
        log.info("MOfficeResultDTO currentUser: {}" , currentUser);
        log.info("MOfficeResultDTO MO TỪ resultDTO.getApproveStatus(): {}", resultDTO.getApproveStatus());

        ApprovalType type = ApprovalType.fromRefType(refType);
        if (!Constant.MOResponseStatus.GUI_PHE_DUYET.equals(resultDTO.getApproveStatus())) {
            if (resultDTO.getApproveStatus().equals(Constant.MOResponseStatus.TU_CHOI)
                    || resultDTO.getApproveStatus().equals(Constant.MOResponseStatus.DA_HUY_LUONG)) {
                log.info("MOfficeResultDTO MO TỪ CHỐI");
                handleUpdateStatus(resultDTO.getRefId(), Status.UNIT_REJECTED.getValue(), type,
                        resultDTO.getAttachmentSignature(), currentUser, httpRequest);
            }
            if (resultDTO.getApproveStatus().equals(Constant.MOResponseStatus.DA_PHE_DUYET)
                    || resultDTO.getApproveStatus().equals(Constant.MOResponseStatus.DA_BAN_HANH)) {
                int status = getApprovedStatus(type, resultDTO.getRefId());
                handleUpdateStatus(resultDTO.getRefId(), status, type, resultDTO.getAttachmentSignature(), currentUser, httpRequest);
                log.info("MOfficeResultDTO MO PHÊ DUYỆT");

            }
        }
        return null;
    }
    @Override
    @Transactional
    public Object updateStatusForExternal(Long refId, Integer refType) {
        return null;
    }

    private void handleUpdateStatus(Long refId, int status, ApprovalType type,AdmAttachmentDTO admAttachmentDTO
            , String currentUser, HttpServletRequest request) {
        switch (type) {
            case WAREHOUSE:
                updateWarehouseStatus(refId, status, admAttachmentDTO, currentUser);
                break;
            case TRANSFER_TRANSFER:
                updateTransferStatus(refId, status, admAttachmentDTO, currentUser, request);
                break;
            case TRANSFER_RECEIPT:
                updateTransferReceiptStatusAndInsertInventory(refId, status, admAttachmentDTO, currentUser);
                break;
            case RETURN:
                updaterReturnStatus(refId,status, admAttachmentDTO, currentUser);
                break;
            case DISPOSAL_USAGE_ORDER:
                updaterDisposalDisposalUsageStatus(refId, status, admAttachmentDTO, currentUser, request);
                break;
            case LIQUIDATION:
                updateLiquidationStatus(refId, status, admAttachmentDTO, currentUser);
                break;
            case INVENTORY:
                updateInventoryStatus(refId, status, admAttachmentDTO, currentUser);
                break;
            default:
                break;
        }
    }

    //huydq - SSV - 22/04 - begin
    private void updateWarehouseStatus(Long refId, int status, AdmAttachmentDTO admAttachmentDTO, String currentUser) {
        try {
            String action = "";
            if(Objects.equals(status, 2))
            {
                action = "Chờ phê duyệt phiếu nhập kho";
            }else{
                action = Objects.equals(status, 4) ?  "Đã phê duyệt phiếu nhập kho" : "Đã từ chối phiếu nhập kho";
            }
            Optional<WhGoodsReceiptNoteEntity> whGoodsReceiptNoteEntity = goodsReceiptNoteRepository.
                    findByGoodsReceiptNoteIdAndDeleted(Math.toIntExact(refId), 0);
            if(whGoodsReceiptNoteEntity.isPresent()){
                createTransferHistory(whGoodsReceiptNoteEntity.get().getCode(), action, status, currentUser);
                goodsReceiptNoteRepository.updateStatusForGoodsReceiptNote(refId, status);
                goodsReceiptNoteDetailRepository.updateStatusForGoodsReceiptNoteDetail(refId, status);
                invoiceRepository.updateStatusForInvoice(refId, status);
                assignmentProductRepository.updateStatusForAssignmentProduct(refId, status);
                if (status == GlobalConstant.STATUS_CHO_KTV_HO_XU){
                    log.info("saveInventoryWithInactive(00000)");
                    saveInventoryWithInactive(refId);
                    getFileResult(refId, ApprovalType.WAREHOUSE.getRefType(),whGoodsReceiptNoteEntity.get().getCode(),
                            admAttachmentDTO, currentUser);
                }
            }

        } catch (Exception e) {
            log.error("Error updating warehouse status for ID: {}", refId, e);
            throw e;
        }
    }
    //huydq - SSV - 22/04 - end
    private void updateInventoryStatus(Long refId, int status, AdmAttachmentDTO admAttachmentDTO, String currentUser) {
        try {

            Optional<WhAttachmentEntity> whInventoryFiles = attachmentRepository.
                    findByAttachmentIdAndDeleted(Math.toIntExact(refId), GlobalConstant.NOT_DELETE);
            if(whInventoryFiles.isPresent()){
                /// validate
                if (status == Status.WAITING_APPROVAL.getValue()) {
                    if (Objects.nonNull(whInventoryFiles.get().getStatus())
                            && Status.CREATED.getValue() != whInventoryFiles.get().getStatus()
                            && Status.UNIT_REJECTED.getValue() != whInventoryFiles.get().getStatus()
                            && Status.DOCUMENT_REJECTED.getValue() != whInventoryFiles.get().getStatus()) {
                        throw new ApplicationException("Trạng thái file không được trình phê duyệt");
                    }
                }
                WhAttachmentEntity attachment = whInventoryFiles.get();
                log.info("Trạng thái hiện tại: {}", attachment.getStatus());
                log.info("Cập nhật sang trạng thái: {}", status);

                attachment.setStatus(status);
                attachmentRepository.save(attachment);
                if(status == GlobalConstant.STATUS_CHO_KTV_HO_XU)
                {
                    getFileResult(refId, ApprovalType.INVENTORY.getRefType(),whInventoryFiles.get().getCode(),
                            admAttachmentDTO, currentUser);
                }
            }
        } catch (Exception e) {
            log.error("Error updating warehouse status for ID: {}", refId, e);
            throw e;
        }
    }
    //huydq - SSV - 22/04 - begin
    private void updateTransferStatus(Long refId, int status, AdmAttachmentDTO admAttachmentDTO,
                                      String currentUser, HttpServletRequest request) {
        try {
            String action = "";
            //huydq - SSV - 12/05 - begin
            if(Objects.equals(status, 2))
            {
                action = "Chờ phê duyệt phiếu đề nghị";
            }else{
                action = Objects.equals(status, 14) ?  "Đã phê duyệt phiếu đề nghị" : "Đã đã từ chối phiếu đề nghị";
            }
            //huydq - SSV - 12/05 - end
            Optional<TransferTransferOrder> transferOrder = transferOrderRepository.
                    findByTransferOrderIdAndDeleted(Math.toIntExact(refId), 0);
            if(transferOrder.isPresent()){
                createTransferHistory(transferOrder.get().getCode(), action, status, currentUser);
                transferOrderRepository.updateStatus(refId, status);
                var resultUpdate = nativeQueryRepository.capTransferDetailStatus(refId, status);
                log.info("ApprovalServiceImpl : Bắt đầu tạo lệnh điều chuyển ngầm từ đề nghị -> ID lệnh Đề nghị " + refId
                        +" Đã UPDATE " + resultUpdate + " bản ghi TransferDetail với STATUS " + status);
                if(status == Status.TRANSFERRING.getValue())
                {
                    getFileResult(refId, ApprovalType.TRANSFER_TRANSFER.getRefType(),transferOrder.get().getCode(), admAttachmentDTO, currentUser);
                }
                if (GlobalConstant.COMMON_CODE_DC_TRONG_DON_VI.equalsIgnoreCase(transferOrder.get().getTransferType())) {
                    /// Nếu là đề nghị điều chuyển trong đơn vị thì tạo lệnh DC luôn !
                    log.info("ApprovalServiceImpl : Bắt đầu tạo lệnh điều chuyển ngầm từ đề nghị -> ID lệnh Đề nghị " + refId
                            +" với STATUS " + status);
                    String token = request.getHeader("Authorization");
                    String resourceCode = request.getHeader("resourceCode");
                    String resourceId = request.getHeader("resourceId");
                    String clientMessageId = request.getHeader("clientMessageId");
                    dcTransferFacadeService.startDCTransfer(Math.toIntExact(refId), token, resourceCode,
                            resourceId, clientMessageId, currentUser, status);
                }
            }
        } catch (Exception e) {
            log.error("Error updating transfer status for ID: {}", refId, e);
            throw e;
        }
    }
    //huydq - SSV - 22/04 - end
    @Transactional
    public void updateTransferReceiptStatusAndInsertInventory(Long dcTransferOrderId, int status,
                                                              AdmAttachmentDTO admAttachmentDTO,
                                                              String currentUser) {
        log.info("updateTransferReceiptStatusAndInsertInventory STATUSSSSSSSS : {}", status);
        TransferDCTransferOrder dcTransferOrder1 = dcTransferOrderRepository.
                findByDcTransferOrderIDAndDeleted(Math.toIntExact(dcTransferOrderId), 0)
                .orElse(null);
        if (Objects.isNull(dcTransferOrder1)) {
            throw new ApplicationException("Lỗi không tìm thấy lệnh điều chuyển");
        }
        try {

            String action = Status.getDescriptionByValue(status) + " phiếu điều chuyển";
            Integer statusHistory =  status;
            if (!GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder1.getTransferBase())
                    || Status.WAITING_TRANSFER_APPROVAL.getValue() != status) {
                createTransferHistory(dcTransferOrder1.getCode(), action, statusHistory, currentUser);
            }
            if(status == GlobalConstant.STATUS_CHO_KTV_HO_XU)
            {
                getFileResult(dcTransferOrderId, ApprovalType.TRANSFER_RECEIPT.getRefType(),dcTransferOrder1.getCode(),
                        admAttachmentDTO, currentUser);
            }
            if(dcTransferOrder1.getTransferOrderID() != null){
                Optional<TransferTransferOrder> transferOrder = transferOrderRepository
                        .findByTransferOrderIdAndDeleted(dcTransferOrder1.getTransferOrderID(), 0);
                if (transferOrder.isPresent()){
                    createTransferHistory(transferOrder.get().getCode(), action, statusHistory, currentUser);
                }
            }
            //huydq - SSV - 22/04 - end
            dcTransferOrderRepository.updateStatus(dcTransferOrderId, status);
            List<TransferDCTransferDetail> dcTransferDetailList = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(
                    Integer.parseInt(String.valueOf(dcTransferOrderId)), GlobalConstant.NOT_DELETE);
//            calcExportQuantiyAnPham(dcTransferDetailList);
            List<Integer> tralainhucu = Arrays.asList(3, 5, 7, 13);
            if(tralainhucu.contains(status) && Objects.nonNull(dcTransferOrder1.getPersonalizedCard())
                && dcTransferOrder1.getPersonalizedCard()) {
                // Có cá thể hóa mới có ấn phẩm đi kèm
                try {
                    saveNewPublicationToInventory(dcTransferDetailList, null, dcTransferOrder1, true);
                } catch (Exception e) {
                    log.info("Lỗi khi xử lý ấn phẩm đi kèm" +e.getMessage());
                }
            }

            if(status == GlobalConstant.WAITING_TRANSFER_APPROVAL){
                if (Objects.isNull(dcTransferOrder1.getPersonalizedCard())
                        || !dcTransferOrder1.getPersonalizedCard()) {
                    sendDcTransferNoPersonalizedCard(Math.toIntExact(dcTransferOrderId));
                } else {
                    sendDcTransfer(Math.toIntExact(dcTransferOrderId));
                }
            }
            else if (status == GlobalConstant.STATUS_DON_VI_TU_CHOI) {
                TransferDCTransferOrder order = dcTransferOrder1;

                Map<String, Integer> mapInventory = dcTransferDetailList.stream()
                        .collect(Collectors.toMap(
                                t -> {
                                    String commodity = t.getCommodityCodeL2();
                                    String supplier = t.getSupplierName();
                                    return (supplier != null && !supplier.trim().isEmpty())
                                            ? commodity + "|" + supplier
                                            : commodity;
                                },
                                TransferDCTransferDetail::getDcQuantityTransfer,
                                Integer::sum
                        ));

                if (Objects.isNull(dcTransferOrder1.getPersonalizedCard())
                        || !dcTransferOrder1.getPersonalizedCard()) {
                    rollbackExportQuantityWithCommodityCodeNoPersonalizedCard(Math.toIntExact(dcTransferOrderId));
                } else {
                    rollbackExportQuantityWithCommodityCode(mapInventory, dcTransferOrder1.getFromWarehouseID());
                }

                // Nếu từ chối: xóa thẻ, xóa inventory mới, cộng lại số lượng
                for (TransferDCTransferDetail dcTransferDetail : dcTransferDetailList) {

                    if (dcTransferDetail.getTransferDetailsID() != null) {
                        transferDetailRepository.findById(dcTransferDetail.getTransferDetailsID())
                                .ifPresent(transferDetail -> {
                                    transferDetail.setQuantityTransfer(
                                            transferDetail.getQuantityTransfer() - dcTransferDetail.getDcQuantityTransfer());
                                    transferDetailRepository.save(transferDetail);
                                });
                    }

                    transferInventoryRepository.deleteByInventoryIdAndActive(
                            dcTransferDetail.getToInventoryID(), GlobalConstant.INVENTORY_INACTIVE);
                    transferInventoryTagRepository.deleteTagNew(dcTransferDetail.getToInventoryID());
                    transferInventoryTagRepository.updateTagToInventoryOld(
                            dcTransferDetail.getToInventoryID(), dcTransferDetail.getInventoryID());
                }
            }
            else if (status == GlobalConstant.STATUS_CHO_KTV_HO_XU) {
            }else if (status == Status.CLOSED.getValue())
            {
//                if(isExRequest){
//                    sendDcTransfer(Math.toIntExact(dcTransferOrderId));
//                }
                Optional<TransferDCTransferOrder> dcTransferOrderOpt = dcTransferOrderRepository
                        .findByDcTransferOrderIDAndDeleted(Math.toIntExact(dcTransferOrderId), 0);
                if(dcTransferOrderOpt.isPresent()) {
//                    if(dcTransferOrderOpt.get().getTransferType().equals("CM001.002")) {
//                        return;
//                    }
                    if(dcTransferOrderOpt.get().getPersonalizedCard()) {
                        updateInventoryAndInventoryTagsPublication(dcTransferDetailList,
                                dcTransferOrderOpt.get());

                    }
                }
                if(Objects.isNull(dcTransferOrderOpt.get().getPersonalizedCard())
                    || !dcTransferOrderOpt.get().getPersonalizedCard()) {
                    updateInventoryAndInventoryTagsNoPersonalizedCard(dcTransferDetailList);
                } else {
                    updateInventoryAndInventoryTags(dcTransferDetailList);
                }

                if (dcTransferOrderOpt.isPresent()
                        && dcTransferOrderOpt.get().getType() == 2)  {
                    //huydq - SSV - 12/05 - bug mantis 0004409 - begin
                    List<TransferDCTransferDetail> transferDCTransferDetails;
                    try {
                        transferDCTransferDetails = dcTransferDetailRepository
                                .findByDcTransferOrderIDAndDeleted(Math.toIntExact(dcTransferOrderId), 0);
                    } catch (ArithmeticException e) {
                        throw new IllegalArgumentException("dcTransferOrderId vượt quá giới hạn của Integer", e);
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

//                            // Kiểm tra transferOrderIds không rỗng
                           if (!transferOrderIds.isEmpty()) {
                               // Tìm các TransferTransferOrder dựa trên transferOrderIds
                               List<TransferTransferOrder> transferTransferOrders = transferOrderRepository
                                       .findByTransferOrderIdIn(transferOrderIds);

                               // Cập nhật status cho các TransferTransferOrder
                               transferTransferOrders.forEach(order -> order.setStatus(12));

                               // Lưu tất cả TransferTransferOrder đã cập nhật
                               transferOrderRepository.saveAll(transferTransferOrders);
                           }
                        }
                    }
                    //huydq - SSV - 12/05 - bug mantis 0004409 - end
                }
            }
        } catch (Exception e) {
            log.error("Error updating transfer status for ID: {}", dcTransferOrderId, e);
            TransferDCTransferOrder clone = new TransferDCTransferOrder();
            BeanUtils.copyProperties(dcTransferOrder1, clone);
            clone.setStatus(status);
            dcTransferOrderRepository.save(clone);

            throw new ApplicationException(e.getMessage());

        }

    }




    private void updateInventoryAndInventoryTags(List<TransferDCTransferDetail> dcTransferDetailList) {

        List<TransferInventory> inventoriesToUpdate = new ArrayList<>();
        List<TransferInventoryTag> tagsToUpdate = new ArrayList<>();
        for (TransferDCTransferDetail dcTransferDetail : dcTransferDetailList) {
            if(dcTransferDetail.getToInventoryID() == null) {
                log.info(" dcDetails {} chưa có to to inventory", dcTransferDetail.getDcTransferDetailsID());
                continue;
            }
            transferInventoryRepository.findById(dcTransferDetail.getToInventoryID())
                    .ifPresent(inventory -> {
                        if (inventory.getActive() != 1) {
                            inventory.setActive(1);
                            inventoriesToUpdate.add(inventory);
                        }
//                        transferInventoryRepository.save(inventory);
                    });

            if (dcTransferDetail.getTag() != null) {
                List<TransferInventoryTag> tags = transferInventoryTagRepository
                        .findAllByTagAndDeleted(dcTransferDetail.getTag(), GlobalConstant.NOT_DELETE);
                if (!tags.isEmpty()) {
                    // Lấy bản ghi mới nhất dựa trên createdDTG
                    TransferInventoryTag latestTag = tags.stream()
                            .filter(el->Objects.nonNull(el.getCreatedDTG()))
                            .max(Comparator.comparing(TransferInventoryTag::getCreatedDTG))
                            .orElseThrow(() -> new IllegalStateException("Không tìm thấy thẻ hợp lệ cho tag: "
                                    + dcTransferDetail.getTag()));
                    if (latestTag.getStatus() != GlobalConstant.STATUS_TAG_ACTIVE) {
                        latestTag.setStatus(GlobalConstant.STATUS_TAG_ACTIVE);
                        tagsToUpdate.add(latestTag);
                    }
//                    transferInventoryTagRepository.save(latestTag);
                } else {
                    log.warn("Không tìm thấy ID thẻ: {}", dcTransferDetail.getTag());
                }
            }
        }
        transferInventoryRepository.saveAll(inventoriesToUpdate);
        transferInventoryTagRepository.saveAll(tagsToUpdate);
    }



    @Transactional
    public void updateInventoryAndInventoryTagsPublication(List<TransferDCTransferDetail> dcTransferDetailList,
                                                           TransferDCTransferOrder dcTransferOrder) {
        if (Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard() ) {
            /// Active hàng hóa mới thêm chưa active
            // Lấy ra inventoryNew
            var listInventoryIdNew = dcTransferDetailList.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getToInventoryIDStr()))
                    .flatMap(obj -> Arrays.stream(obj.getToInventoryIDStr().split(";"))) // tách từng bộ id
                    .map(Integer::parseInt)                               // chuyển sang số nguyên
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            var listInventoryIdNewPartition = ListUtils.partition(listInventoryIdNew, 500);
            // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
            var listInventoryNew = listInventoryIdNewPartition.stream()
                    .flatMap(ids ->
                            transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                    0, 0).stream())
                    .toList();
            if (CollectionUtils.isNotEmpty(listInventoryNew)) {
                listInventoryNew.forEach(el->{
                    el.setDeleted(0);
                    el.setActive(1);
                });
                transferInventoryRepository.saveAll(listInventoryNew);
            }
        } else {
            dcTransferDetailList.forEach(t -> {
                List<DcTransferDetailsPublicationEntity> dbList = dcTransferDetailsPublicationRepository
                        .findAllByDcTransferDetailsIdAndDeleted(t.getDcTransferDetailsID(), GlobalConstant.FALSE);

                List<TransferInventoryTag> tags = transferInventoryTagRepository
                        .findAllByTagAndDeleted(t.getTag(), GlobalConstant.NOT_DELETE);
                if (!tags.isEmpty()) {
                    tags.forEach(q -> {
                        q.setStatus(GlobalConstant.STATUS_TAG_ACTIVE);
                        transferInventoryTagRepository.save(q);
                    });
                }

                dbList.forEach(q -> {
                    if (q.getToIdPublication() == null) return;
                    Optional<TransferInventory> anphamInventory = transferInventoryRepository.findByInventoryIdAndDeleted(q.getToIdPublication(), GlobalConstant.FALSE);
                    anphamInventory.ifPresent(transferInventory -> {
                        transferInventory.setActive(GlobalConstant.TRUE);
                        transferInventoryRepository.save(transferInventory);

                    });


                });

            });
        }
    }


    @Transactional
    public void sendDcTransfer(int dcTransferOrderId) {
        TransferDCTransferOrder dcTransferOrder=  dcTransferOrderRepository.findById(Integer.parseInt(String.valueOf(dcTransferOrderId))).orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu điều chuyển"));
        List<TransferDCTransferDetail> dcTransferDetailList= dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(dcTransferOrderId,GlobalConstant.NOT_DELETE);
        Map<String, Integer> mapInventory = dcTransferDetailList.stream()
                .collect(Collectors.toMap(
                        t -> {
                            if (dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {
                                return t.getInventoryID() + "-" + t.getToWarehouseID() + "-" + t.getLocation();
                            } else {
                                return t.getInventoryID() + "-" + t.getToWarehouseID();
                            }
                        },
                        TransferDCTransferDetail::getDcQuantityTransfer,
                        Integer::sum
                ));
        List<Integer> lstInventory = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .map(TransferDCTransferDetail::getInventoryID)
                .filter(Objects::nonNull)
                .distinct().toList();
        var listIdPartition = ListUtils.partition(lstInventory, 500);
        var listInventory = listIdPartition.stream()
                .flatMap(ids ->
                        transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                GlobalConstant.NOT_DELETE, GlobalConstant.INVENTORY_ACTIVE).stream())
                .toList();
        var mappingInventory = listInventory.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(TransferInventory::getInventoryId,e->e,(e1,e2)->e1));
        // Kiểm tra tồn kho với key đã ghép
        mapInventory.forEach((key, quantityTransfer) -> {
            String[] parts = key.split("-");
            int inventoryId = Integer.parseInt(parts[0]);
            TransferInventory inventory = mappingInventory.get(inventoryId);
            if (Objects.isNull(inventory)) {
                throw new ApplicationException("Không tìm thấy hàng hóa trong kho");
            } else if (dcTransferOrder.getPersonalizedCard()) {
                int available = inventory.getQuantity() - inventory.getExportQuantity();
                if (quantityTransfer > available) {
                    throw new ApplicationException("Số lượng điều chuyển vượt quá số lượng tồn kho");
                }
            }
        });

        var remainQuantityByInventoryId = listIdPartition.stream()
                .flatMap(ids ->
                        nativeQueryRepository.getRemainQuantityByListInventoryId(ids).stream())
                .toList();
        var mappingRemainQuantityByInventoryId = remainQuantityByInventoryId.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(DtoCustom::getInventoryID, e->e,(e1, e2)->e1));
        Map<String, Integer> savedInventoryIds = new HashMap<>();
//        List<TransferInventory> inventoriesToSave = new ArrayList<>();
        List<TransferInventoryTag> tagsToSave = new ArrayList<>();
        List<TransferInventory> clonedListInventoryCommoCodeLv2 = new ArrayList<>();
        List<TransferInventory> clonedListInventories = new ArrayList<>();
        Map<Integer, Integer> quantityMap = new HashMap<>();
        for (TransferDCTransferDetail dcTransferDetail : dcTransferDetailList) {
            Integer inventoryId = dcTransferDetail.getInventoryID();
            if (!quantityMap.containsKey(inventoryId) && Objects.nonNull(inventoryId)
                    && Objects.nonNull(mappingRemainQuantityByInventoryId.get(inventoryId))) {
                Integer quantity =  mappingRemainQuantityByInventoryId.get(inventoryId).getRemainQuantity();
                quantityMap.put(inventoryId, quantity);
            }
        }



        Map<String, List<TransferDCTransferDetail>> dcDetailByCommodity = dcTransferDetailList.stream()
                .collect(Collectors.groupingBy(item -> {
                    String commodityCode = item.getCommodityCodeL2();
                    String supplierName = item.getSupplierName();

                    // Nếu supplierName khác null và không rỗng thì nối thêm
                    if (supplierName != null && !supplierName.trim().isEmpty()) {
                        return commodityCode + "|" + supplierName;
                    } else {
                        return commodityCode;
                    }
                }));

        /// Lay code the tiep quy de check
        var lstTiepQuy = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(GlobalConstant.TIEP_QUY_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeTiepQuy = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstTiepQuy)) {
            codeTiepQuy = lstTiepQuy.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank)
                    .distinct().toList();
        }
        List<String> finalCodeTiepQuy = codeTiepQuy;
        List<String> lstCommodityCodeL2 = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .map(TransferDCTransferDetail::getCommodityCodeL2)
                .filter(Strings::isNotBlank)
                .distinct().toList();
        var listCommodityCodeL2Partition = ListUtils.partition(lstCommodityCodeL2, 500);
        var listInventoryByCode = listCommodityCodeL2Partition.stream()
                .flatMap(code ->
                    transferInventoryRepository
                    .findALlByCommodityCodeL2InAndWareHouseIDAndDeletedAndActiveOrderByInventoryIdAsc(code,
                    dcTransferOrder.getFromWarehouseID(), GlobalConstant.NOT_DELETE, GlobalConstant.INVENTORY_ACTIVE).stream())
                .toList();
        var groupInventoryByCode = listInventoryByCode.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TransferInventory::getCommodityCodeL2));
        List<TransferInventory> lstInventorySave = new ArrayList<>();
        List<TransferDCTransferDetail> lstDcTransferDetailSave = new ArrayList<>();
        for (Map.Entry<String, List<TransferDCTransferDetail>> entry : dcDetailByCommodity.entrySet()) {
//                String commodityCodeL2 = entry.getKey();
                List<TransferDCTransferDetail> detailList = entry.getValue();
                String key = entry.getKey();
                String[] part = key.split("\\|");
                String commodityCodeL2 = part[0];
                String supplierName = null;
                if(part.length > 1) {
                    supplierName = part[1];
                }


            // gom danh sách inventory theo commodityCodeL2
            List<TransferInventory> inventories = new ArrayList<>();

            // nếu có nhà cung cấp
            if(Strings.isNotBlank(supplierName)) {
                try {
                    Integer supplierNameToId = Integer.parseInt(supplierName);
                    inventories.add(mappingInventory.getOrDefault(supplierNameToId,new TransferInventory()));
                } catch (Exception e) {
                    continue;
                }
            } else {
                inventories = groupInventoryByCode.get(commodityCodeL2);
            }


            /// lưu vào clone
                inventories.forEach(item -> {
                    TransferInventory copy = new TransferInventory();
                    BeanUtils.copyProperties(item, copy);
                    clonedListInventories.add(copy);
                });


                int totalQuantity = inventories.stream()
                        .mapToInt(i -> i.getQuantity() != null ? i.getQuantity() : 0)
                        .sum();

                int totalTransfer = detailList.stream()
                        .mapToInt(d -> d.getDcQuantityTransfer() != null ? d.getDcQuantityTransfer() : 0)
                        .sum();

                if (totalTransfer > totalQuantity) {
                    throw new ApplicationException("Số lượng điều chuyển lớn hơn số lượng tồn kho.");
                }

                // Phân bổ exportQuantity theo thứ tự inventoryId
                int remainingTransfer = totalTransfer;
                List<Integer> exportPerInventory = new ArrayList<>();
                for (TransferInventory inventory : inventories) {
                    if (remainingTransfer == 0) break;
                    int available = inventory.getQuantity() - inventory.getExportQuantity();
                    int exportAmount = Math.min(available, remainingTransfer);
                    inventory.setExportQuantity(inventory.getExportQuantity() + exportAmount);
//                    inventoriesToSave.add(inventory);
                    lstInventorySave.add(inventory);
                    exportPerInventory.add(exportAmount);
                    remainingTransfer -= exportAmount;
                }

                // Phân bổ từng exportQuantity vào từng dcTransferDetail
                int index = 0;
                for (TransferDCTransferDetail dcDetail : detailList) {
                    int quantityToDistribute = dcDetail.getDcQuantityTransfer();
                    StringBuilder sb = new StringBuilder();
                    while (quantityToDistribute > 0 && index < exportPerInventory.size()) {
                        int used = Math.min(quantityToDistribute, exportPerInventory.get(index));
                        exportPerInventory.set(index, exportPerInventory.get(index) - used);
                        quantityToDistribute -= used;
                        sb.append(used).append(",");
                        if (exportPerInventory.get(index) == 0) index++;
                    }
                    dcDetail.setListMergeTransferOrderId(sb.toString().replaceAll(",$", ""));
                    lstDcTransferDetailSave.add(dcDetail);
                }
            }
//        transferInventoryRepository.saveAll(lstInventorySave);
        var soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(lstInventorySave);
        log.info("Cập nhật luồng điều chuyển mã đề nghị " + dcTransferOrder.getCode()
                + ": Đã cập nhật " + soTheCapNhat + " thẻ theo lệnh");  // rollback khi xảy ra lỗi
        dcTransferDetailRepository.saveAll(lstDcTransferDetailSave);

        if (dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {
            saveNewPublicationToInventory(dcTransferDetailList, mapInventory, dcTransferOrder, false);
        }


        // Bước 1: Map để cộng dồn exportQuantity theo inventoryId của ấn pẩm
        Map<Integer, Integer> exportQuantityMap = new HashMap<>();
        Map<Integer, TransferInventory> transferInventoryMap = new HashMap<>();

        for (TransferDCTransferDetail dcTransferDetail : dcTransferDetailList) {
            TransferInventory inventory = transferInventoryRepository.findById(dcTransferDetail.getInventoryID()).orElseThrow(
                    () -> {
                        // rollback khi xảy ra lỗi
                        clonedListInventories.forEach(t -> {
                            transferInventoryRepository.findById(t.getInventoryId()).ifPresent(q -> {
                                q.setExportQuantity(t.getExportQuantity());
                                transferInventoryRepository.save(q);
                            });
                        });
//                        transferInventoryRepository.saveAll(clonedListInventories); // rollback khi xảy ra lỗi
                        throw new ApplicationException("Không tìm thấy hàng hóa trong kho");
                    }
            );

            int quantity =   transferInventoryTagRepository.countQuantityCardBlank(dcTransferDetail.getInventoryID());

            transferInventoryRepository.save(inventory);


            if (dcTransferDetail.getTransferDetailsID() != null) {
                TransferTransferDetail transferDetail= transferDetailRepository.findById(dcTransferDetail.getTransferDetailsID()).orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
                transferDetail.setQuantityTransfer(transferDetail.getQuantityTransfer()+dcTransferDetail.getDcQuantityTransfer());

            }

            int newInventoryId;

            String key;
            if (dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {
                key = dcTransferDetail.getInventoryID() + "-"
                        + dcTransferDetail.getToWarehouseID() + "-"
                        + dcTransferDetail.getLocation();
            } else {
                key = dcTransferDetail.getInventoryID() + "-"
                        + dcTransferDetail.getToWarehouseID();
            }
//            if (!savedInventoryIds.containsKey(dcTransferDetail.getInventoryID())) {
            if (!savedInventoryIds.containsKey(key)) {

                TransferInventory newInventory = new TransferInventory();
                newInventory.setWareHouseID(dcTransferDetail.getToWarehouseID());
                newInventory.setCommodityTypeCategoryID(inventory.getCommodityTypeCategoryID());
                Optional<WhCommodityTypeCategoryEntity> whCommodityTypeCategoryEntity = commodityTypeCategoryRepository
                        .findByCommodityTypeCategoryIdAndDeleted(Long.valueOf(inventory.getCommodityTypeCategoryID()), 0);
                if(whCommodityTypeCategoryEntity.isPresent()){
                    newInventory.setCommodityCodeL1(getL1(whCommodityTypeCategoryEntity.get().getBreadCrumbCode()));
                    newInventory.setCommodityNameL1(getL1(whCommodityTypeCategoryEntity.get().getBreadCrumbName()));
                }
                newInventory.setQuantity(mapInventory.get(key));
//                newInventory.setQuantity(mapInventory.get(dcTransferDetail.getInventoryID()));
                newInventory.setCommodityCodeL2(inventory.getCommodityCodeL2());
                newInventory.setCommodityNameL2(inventory.getCommodityNameL2());
                newInventory.setUnitPrice(inventory.getUnitPrice());
                newInventory.setInventoryParentId(inventory.getInventoryParentId());
                newInventory.setActive(0);
                newInventory.setDeleted(0);
                newInventory.setExportQuantity(0);
                newInventory.setInventoryParentId(dcTransferDetail.getListCommondityConfigDetail());
                newInventory.setNameCardPortal(inventory.getNameCardPortal());
                newInventory.setGoodsReceiptNoteDetailID(inventory.getGoodsReceiptNoteDetailID());
                newInventory.setCommodityTypeCategoryIDL1(inventory.getCommodityTypeCategoryIDL1());
                newInventory.setCommodityTypeCategoryIDL2(inventory.getCommodityTypeCategoryIDL2());
                transferInventoryRepository.save(newInventory);
                newInventoryId=newInventory.getInventoryId();
//                savedInventoryIds.put(dcTransferDetail.getInventoryID(),newInventoryId);
                savedInventoryIds.put(key,newInventoryId);
            }else {

//                newInventoryId = savedInventoryIds.get(dcTransferDetail.getInventoryID());
                newInventoryId = savedInventoryIds.get(key);
            }

            dcTransferDetail.setToInventoryID(newInventoryId);
            dcTransferDetailRepository.save(dcTransferDetail);

            List<DcTransferDetailsPublicationEntity> dbListAnPham = dcTransferDetailsPublicationRepository
                    .findAllByDcTransferDetailsIdAndDeleted(dcTransferDetail.getDcTransferDetailsID(), 0);
            BigDecimal totalPriceAnPhamDetail = dbListAnPham.stream()
                    .map(DcTransferDetailsPublicationEntity::getPrice)  // lấy giá trị price
                    .filter(price -> price != null)                     // tránh null pointer
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (dcTransferDetail.getTag() != null) {
                // lưu tag: nếu không tồn tại và còn tồn kho thì thêm mới, nếu tồn tại trong kho thì sửa kho
                ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
                ///  Vì nếu không check trùng -> thẻ tiếp quỹ nhiêu bản ghi -> là List
                Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository.findFirstByTagAndDeleted(dcTransferDetail.getTag(),GlobalConstant.NOT_DELETE);
//                Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository.findByTagAndDeleted(dcTransferDetail.getTag(),GlobalConstant.NOT_DELETE);
                ///  không cần check trùng - end

                if (
                    tagOptional.isPresent()

                ) {
                    TransferInventoryTag tag = tagOptional.get();
                    if (
                        ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
//                        !Objects.equals(dcTransferDetail.getCommodityCodeL2(), GlobalConstant.THE_TIEP_QUY)
                        !finalCodeTiepQuy.contains(dcTransferDetail.getCommodityCodeL2())
                        ///  không cần check trùng - end
                    ) {
                        // nếu tồn tại, kiểm tra tag có trong kho không
                        boolean isExistWarehouse =  transferInventoryTagRepository.checkExistTagWarehouse(tag.getTag(),dcTransferOrder.getFromWarehouseID());
                        if(!isExistWarehouse){
//                            transferInventoryRepository.saveAll(clonedListInventoryCommoCodeLv2); // rollback khi xảy ra lỗi
                            soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(clonedListInventoryCommoCodeLv2);
                            log.info("Rollback luồng điều chuyển mã đề nghị " + dcTransferOrder.getCode()
                                    + ": Đã Rollback " + soTheCapNhat + " thẻ theo lệnh");  // rollback khi xảy ra lỗi
                            // rollback khi xảy ra lỗi
                            clonedListInventories.forEach(t -> {
                                transferInventoryRepository.findById(t.getInventoryId()).ifPresent(q -> {
                                    q.setExportQuantity(t.getExportQuantity());
                                    transferInventoryRepository.save(q);
                                });
                            });
//                        transferInventoryRepository.saveAll(clonedListInventories); // rollback khi xảy ra lỗi
                            throw new ApplicationException("ID thẻ đang ở kho khác");
                        }
                        if (!Objects.equals(tag.getStatus(), GlobalConstant.STATUS_TAG_ACTIVE)){
//                            transferInventoryRepository.saveAll(clonedListInventoryCommoCodeLv2); // rollback khi xảy ra lỗi
                            soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(clonedListInventoryCommoCodeLv2);
                            log.info("Rollback luồng điều chuyển mã đề nghị " + dcTransferOrder.getCode()
                                    + ": Đã Rollback " + soTheCapNhat + " thẻ theo lệnh");  // rollback khi xảy ra lỗi
                            // rollback khi xảy ra lỗi
                            clonedListInventories.forEach(t -> {
                                transferInventoryRepository.findById(t.getInventoryId()).ifPresent(q -> {
                                    q.setExportQuantity(t.getExportQuantity());
                                    transferInventoryRepository.save(q);
                                });
                            });
//                        transferInventoryRepository.saveAll(clonedListInventories); // rollback khi xảy ra lỗi
                            throw new ApplicationException("ID thẻ này không được điều chuyển: "+tag.getTag());
                        }
                    }

                    tag.setInventoryId(newInventoryId);
                    tag.setStatus(GlobalConstant.STATUS_TAG_INACTIVE);
                    tag.setPrintLocation(dcTransferDetail.getLocation());
                    tag.setPersonalizedPrice(dcTransferDetail.getCardPrintingCost());
                    tag.setUnitPricePublication(totalPriceAnPhamDetail);
                    if(dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType() == 2) {
                        Optional<TransferInfo> transferInfo = transferInfoRepository.findByTransferDetailsIDAndDeleted(dcTransferDetail.getTransferDetailsID(), 0);
                        if(!transferInfo.isPresent()) {
                            log.error("Không tìm thấy transferDetail với transferDetailId: = {} của dcTransferId: = {}" , dcTransferDetail.getTransferDetailsID(), dcTransferDetail.getDcTransferDetailsID());
                        } else {
                            tag.setCustomerName(transferInfo.get().getCustomerName());
                            tag.setCustomerCode(transferInfo.get().getCustomerCode());
                        }
                    }

                    tagsToSave.add(tag);
                } else {
                    // kiểm tra kho còn thẻ trống hay không
                    if (quantityMap.get(dcTransferDetail.getInventoryID()) < 1){
//                    if (quantity < 1){
//                        transferInventoryRepository.saveAll(clonedListInventoryCommoCodeLv2); // rollback khi xảy ra lỗi
                        soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(clonedListInventoryCommoCodeLv2);
                        log.info("Rollback luồng điều chuyển mã đề nghị " + dcTransferOrder.getCode()
                                + ": Đã Rollback " + soTheCapNhat + " thẻ theo lệnh");  // rollback khi xảy ra lỗi
                        clonedListInventories.forEach(t -> {
                            transferInventoryRepository.findById(t.getInventoryId()).ifPresent(q -> {
                                q.setExportQuantity(t.getExportQuantity());
                                transferInventoryRepository.save(q);
                            });
                        });
//                        transferInventoryRepository.saveAll(clonedListInventories); // rollback khi xảy ra lỗi
                        throw new ApplicationException("Trong kho không còn thẻ trống");
                    }

                    // tạo mới thẻ
                    TransferInventoryTag tag = new TransferInventoryTag();
                    tag.setTag(dcTransferDetail.getTag());
                    tag.setDeleted(GlobalConstant.NOT_DELETE);
                    tag.setInventoryId(newInventoryId);
                    tag.setStatus(GlobalConstant.STATUS_TAG_INACTIVE);
                    tag.setPrintLocation(dcTransferDetail.getLocation());
                    tag.setPersonalizedPrice(dcTransferDetail.getCardPrintingCost());
                    tag.setUnitPricePublication(totalPriceAnPhamDetail);
                    if(dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType() == 2) {
                        Optional<TransferInfo> transferInfo = transferInfoRepository.findByTransferDetailsIDAndDeleted(dcTransferDetail.getTransferDetailsID(), 0);
                        if(!transferInfo.isPresent()) {
                            log.error("Không tìm thấy transferDetail với transferDetailId: = {} của dcTransferId: = {}" , dcTransferDetail.getTransferDetailsID(), dcTransferDetail.getDcTransferDetailsID());
                        } else {
                            tag.setCustomerName(transferInfo.get().getCustomerName());
                            tag.setCustomerCode(transferInfo.get().getCustomerCode());
                        }
                    }
                    
                    tagsToSave.add(tag);
                }
            }
        }

        // Bước 4: Cập nhật exportQuantity cho từng TransferInventory duy nhất
        for (Map.Entry<Integer, Integer> entry : exportQuantityMap.entrySet()) {
            TransferInventory anpham = transferInventoryMap.get(entry.getKey());
            String commodityCode = anpham.getCommodityCodeL2();

            int totalToAdd = entry.getValue();

            // Lấy danh sách inventory có cùng code, sắp xếp theo ngày tạo tăng dần
            List<TransferInventory> inventories = transferInventoryRepository
                    .findAllByCommodityCodeL2AndDeletedOrderByInventoryId(commodityCode, GlobalConstant.FALSE);

            List<TransferInventory> toSave = new ArrayList<>();

            for (TransferInventory inv : inventories) {
                int available = inv.getQuantity() - inv.getExportQuantity();

                if (available <= 0) {
                    continue; // skip nếu không còn tồn
                }
                int toAdd = Math.min(available, totalToAdd);
                inv.setExportQuantity(inv.getExportQuantity() + toAdd);
                toSave.add(inv);

                totalToAdd -= toAdd;

                if (totalToAdd <= 0) {
                    break;
                }
            }

            if (totalToAdd > 0) {
//                transferInventoryRepository.saveAll(clonedListInventoryCommoCodeLv2); // rollback khi xảy ra lỗi
                soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(clonedListInventoryCommoCodeLv2);
                log.info("Rollback luồng điều chuyển mã đề nghị " + dcTransferOrder.getCode()
                        + ": Đã Rollback " + soTheCapNhat + " thẻ theo lệnh");
                // rollback khi xảy ra lỗi
                clonedListInventories.forEach(t -> {
                    transferInventoryRepository.findById(t.getInventoryId()).ifPresent(q -> {
                        q.setExportQuantity(t.getExportQuantity());
                        transferInventoryRepository.save(q);
                    });
                });
//                transferInventoryRepository.saveAll(clonedListInventories); // rollback khi xảy ra lỗi
                throw new ApplicationException("Không đủ tồn kho để xuất cho mã: " + commodityCode + ", còn thiếu: " + totalToAdd);
            }
//            transferInventoryRepository.saveAll(toSave);
            var soTheCapNhatSave = nativeQueryRepository.capNhatSoLuongTheDieuChuyenTheoList(toSave);
            log.info("Cập nhật luồng điều chuyển mã đề nghị " + dcTransferOrder.getCode()
                    + ": Đã cập nhật " + soTheCapNhatSave + " thẻ theo lệnh");

        }

        // Lưu tất cả các thay đổi vào cơ sở dữ liệu
//        transferInventoryRepository.saveAll(inventoriesToSave);
        transferInventoryTagRepository.saveAll(tagsToSave);

    }
    private String getL1(String breadCrumb) {
        if (breadCrumb == null || breadCrumb.isEmpty()) {
            return "";
        }
        String[] parts = breadCrumb.split(">");
        if (parts.length >= 2) {
            return parts[1].trim();
        }
        return "";
    }

    //huydq - SSV - 12/05 - begin///////////////////
    private void updaterReturnStatus(Long refId, int status, AdmAttachmentDTO admAttachmentDTO, String currentUser) {
        try {
            String action = "";
            if(Objects.equals(status, 2))
            {
                action = "Chờ phê duyệt phiếu tái nhập";
            }else{
                action = Objects.equals(status, 4) ?  "Đã phê duyệt phiếu tái nhập" : "Đã từ chối phiếu tái nhập";
            }
            Optional<RrReturnReceipt> returnReceipt = rrReturnReceiptRepository.
                    findByIdAndDeleted(Math.toIntExact(refId), 0);
            if(returnReceipt.isPresent()){
//                if (!allowedStatuses.contains(returnReceipt.get().getStatus())) {
//                    throw new ApplicationException("Trạng thái phiếu  không được phép trình kí");
//                }
                createTransferHistory(returnReceipt.get().getCode(), action, status, currentUser);
                if(status == GlobalConstant.STATUS_CHO_KTV_HO_XU)
                {
                    getFileResult(refId, ApprovalType.RETURN.getRefType(),returnReceipt.get().getCode(), admAttachmentDTO, currentUser);
                }

            }
            rrReturnReceiptRepository.updateStatus(refId, status);
            if (status == Status.WAITING_HO_TECHNICIAN.getValue()) {
                // Xử lý logic sau khi trình phê duyệt
                processAfterSubmitForApproval(refId.intValue());
                log.info("Đã xử lý logic sau khi trình phê duyệt cho phiếu trả kho ID: {}", refId);
            }

        } catch (Exception e) {
            log.error("Error updating return status for ID: {}", refId, e);
            throw e;
        }
    }
    //huydq - SSV - 12/05 - end///////////////////

    private void updaterDisposalDisposalUsageStatus(Long refId, int status, AdmAttachmentDTO admAttachmentDTO
                    , String currentUser, HttpServletRequest request) {
        if (Objects.isNull(refId)) {
            log.info("Xử lý MO luồng xuất dùng mã đề nghị => REFID NULL");
            return;
        }
        var entity = disposalUsageOrdersRepository.findAllByOrderId(refId);
        if (Objects.isNull(entity)) {
            log.info("Xử lý MO luồng xuất dùng theo ID "+ refId
                    +" => DisposalUsageOrders NULL");
        }
        log.info("Xử lý MO luồng xuất dùng mã đề nghị " + entity.getCode()
                + " Bắt đầu xử lý lệnh");
        try {
            entity.setStatus(status);
            entity.setUpdatedDTG(Instant.now());
            disposalUsageOrdersRepository.save(entity);
//            if (status == Status.UNIT_REJECTED.getValue()) {
//                // nếu từ chối thì cộng lại số lượng đã trừ vào trong kho;
//                returnQuantityToWarehouse(entity);
//                /// Cập nhật Status ID thẻ
//                // Đánh dấu ID thẻ
//                log.info("Từ chối luồng xuất dùng mã đề nghị " + entity.getCode()
//                        + ": Cập nhật status tag theo lệnh");
//                var soTagCapNhat = nativeQueryRepository.capNhatIdTheXuatDungTheoMaLenhXuatDung(entity.getCode(),
//                        GlobalConstant.INVENTORY_TAG_ACTIVE);
//                log.info("Từ chối luồng xuất dùng mã đề nghị " + entity.getCode()
//                        + ": Đã cập nhật status " + soTagCapNhat + " tag theo lệnh");
//            }
            String action = "";
            if(Objects.equals(status, 2))
            {
                action = "Chờ MO phê duyệt phiếu xuất dùng";
            }else{
                action = Objects.equals(status, 4) ?  "MO đã phê duyệt phiếu xuất dùng" : "MO đã đã từ chối phiếu xuất dùng";
            }
            if (status == GlobalConstant.STATUS_CHO_KTV_HO_XU) {
                getFileResult(refId, ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                        entity.getCode(), admAttachmentDTO, currentUser);
            }
            log.info("currentUser before log HIS: {}", currentUser);
            createTransferHistory(entity.getCode(), action, status, currentUser);

            if (status == Status.UNIT_REJECTED.getValue()) {
                log.info("ApprovalServiceImpl : Xử lý MO luồng xuất dùng mã đề nghị " + entity.getCode()
                        + " Bắt đầu TỪ CHỐI lệnh bị từ chối");
                String token = request.getHeader("Authorization");
                String resourceCode = request.getHeader("resourceCode");
                String resourceId = request.getHeader("resourceId");
                String clientMessageId = request.getHeader("clientMessageId");
                disposalUsageFacadeService.updaterDisposalDisposalUsageStatus(refId, entity.getCode(), currentUser,
                        token , resourceCode, resourceId, clientMessageId);
            }
        } catch (Exception e) {
            log.error("Error updating return status for ID: {}", refId, e);
            throw e;
        }
    }


    private void updateLiquidationStatus(Long refId, int status, AdmAttachmentDTO admAttachmentDTO, String currentUser) {
        try {
            if (Objects.nonNull(refId)) {
                String action = "";
                if(Objects.equals(status, 2))
                {
                    action = "Chờ phê duyệt phiếu thanh lý";
                }else{
                    action = Objects.equals(status, 4) ?  "Đã phê duyệt phiếu thanh lý" : "Đã từ chối phiếu thanh lý";
                }
                Optional<DisposalWhDisposalUsageOrders> disposalWhDisposalUsageOrders = disposalUsageOrdersRepository.
                        findByOrderIdAndDeleted(Math.toIntExact(refId), 0);
                if(disposalWhDisposalUsageOrders.isPresent()){
                    if (status == GlobalConstant.STATUS_CHO_PHE_DUYET){
                        sendApprovalLiquidation(refId);
                    }else if (status == Status.WAITING_HO_TECHNICIAN.getValue()) {
                        confirmApprovalLiquidation(refId);
                    }else if(status == Status.UNIT_REJECTED.getValue()){
                        refuseApprovalLiquidation(refId);
                    }
                    createTransferHistory(disposalWhDisposalUsageOrders.get().getCode(), action, status, currentUser);
                    if(status == GlobalConstant.STATUS_CHO_KTV_HO_XU)
                    {
                        getFileResult(refId, ApprovalType.LIQUIDATION.getRefType(),disposalWhDisposalUsageOrders.get().getCode(), admAttachmentDTO, currentUser);
                    }

                }


            }

        } catch (Exception e) {
            log.error("Error updating return status for ID: {}", refId, e);
            throw e;
        }
    }
    private void createTransferHistory(String code, String description,Integer status, String currentUser) {
        RrHistory rrHistory = new RrHistory();
        rrHistory.setRecordId(code);
        rrHistory.setChangeBy(StringUtils.isNotEmpty(currentUser) ?  currentUser : Utils.getCurrentUserName());
        rrHistory.setChangeDate(LocalDateTime.now());
        rrHistory.setDescription(description);
        rrHistory.setStatus(status);
        log.info("currentUser log HIS: {}", currentUser);
        rrHistoryRepository.save(rrHistory);
    }

    private int getInitialStatus(ApprovalType type) {
        switch (type) {
            case TRANSFER_RECEIPT:
                return Status.WAITING_TRANSFER_APPROVAL.getValue();
            default:
                return Status.WAITING_APPROVAL.getValue();
        }
    }

    private int getExternalInitialStatus(ApprovalType type) {
        switch (type) {
            case TRANSFER_TRANSFER:
                return Status.TRANSFERRING.getValue();
            default:
                return Status.WAITING_HO_TECHNICIAN.getValue();
        }
    }

    private int getApprovedStatus(ApprovalType type, Long refId) {
        switch (type) {
            case TRANSFER_TRANSFER:
                return Status.TRANSFERRING.getValue();
            case TRANSFER_RECEIPT:
                TransferDCTransferOrder transferOrder = dcTransferOrderRepository.findByDcTransferOrderID(refId.intValue());
                if(transferOrder != null) {
                    log.info("transferOrder.getTransferType(): {} ", transferOrder.getTransferType());
                    if ("CM001.001".equals(transferOrder.getTransferType())) {
                        return Status.CLOSED.getValue();
                    }
                }
                return Status.WAITING_HO_TECHNICIAN.getValue();
            default:
                return Status.WAITING_HO_TECHNICIAN.getValue();
        }
    }



    public void sendApprovalLiquidation(Long orderId) {
        DisposalWhDisposalUsageOrders disposalWhDisposalUsageOrders = disposalUsageOrdersRepository.findById(orderId).orElseThrow(()-> new ApplicationException("Không tìm thấy phiếu đề nghị"));
        if (disposalWhDisposalUsageOrders.getStatus() != GlobalConstant.STATUS_TAO_MOI
                && disposalWhDisposalUsageOrders.getStatus() != GlobalConstant.STATUS_DON_VI_TU_CHOI
                && disposalWhDisposalUsageOrders.getStatus() != GlobalConstant.STATUS_KSV_TU_CHOI
                && disposalWhDisposalUsageOrders.getStatus() != GlobalConstant.STATUS_NHAP
        ) {
            throw new ApplicationException("Phiếu đề nghị thanh lý đang ở trạng thái khác");
        }
/// Validate trước khi trình phê duyệt
        disposalLiquidationValidate.validateLiquidationBeforeApproval(disposalWhDisposalUsageOrders);

        disposalWhDisposalUsageOrders.setStatus(GlobalConstant.STATUS_CHO_PHE_DUYET);
        disposalWhDisposalUsageOrders.setSaveDraft(0);
        disposalUsageOrdersRepository.save(disposalWhDisposalUsageOrders);

        List<DisposalWhDisposalUsageDetails> disposalUsageDetailsList = disposalUsageDetailsRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(),GlobalConstant.NOT_DELETE);

        for (DisposalWhDisposalUsageDetails disposalUsageDetails : disposalUsageDetailsList) {

            DisposalInventory inventory = disposalInventoryRepository.findById(disposalUsageDetails.getInventoryId())
                    .orElseThrow(()-> new ApplicationException("Không tìm thấy kho hàng hóa"));

            inventory.setExportquantity((Objects.nonNull(inventory.getExportquantity())?inventory.getExportquantity():0)
                    + disposalUsageDetails.getDisposalQuantity());
            if (inventory.getExportquantity() > inventory.getQuantity()){
                throw new ApplicationException("Số lượng thanh lý vượt quá số lượng tồn kho");
            }
            disposalInventoryRepository.save(inventory);
            if (disposalUsageDetails.getTag() != null && !disposalUsageDetails.getTag().isEmpty()) {
                TransferInventoryTag inventoryTag =   transferInventoryTagRepository.findByTagAndStatusAndDeleted(disposalUsageDetails.getTag(),GlobalConstant.STATUS_TAG_ACTIVE,GlobalConstant.NOT_DELETE)
                        .orElseThrow(
                                ()-> new ApplicationException("Thẻ không hợp lệ: " + disposalUsageDetails.getTag()));
                inventoryTag.setStatus(GlobalConstant.STATUS_TAG_WAIT_APPROVAL);

                transferInventoryTagRepository.save(inventoryTag);

            }
        }

        List<DisposalWhPublicationDetail> publicationDetailList = disposalWhPublicationDetailRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(),GlobalConstant.NOT_DELETE);
        for (DisposalWhPublicationDetail detail : publicationDetailList) {

            DisposalInventory inventory = disposalInventoryRepository.findById(detail.getInventoryId())
                    .orElseThrow(()-> new ApplicationException("Không tìm thấy kho hàng hóa"));

            inventory.setExportquantity((Objects.nonNull(inventory.getExportquantity())?inventory.getExportquantity():0)
                    + detail.getQuantityUsed());
            if (inventory.getExportquantity() > inventory.getQuantity()){
                throw new ApplicationException("Số lượng thanh lý vượt quá số lượng tồn kho");
            }
            disposalInventoryRepository.save(inventory);

        }
        /// HoanNNT SSV - 19/4 - begin
        /// log lịch sử
        DisposalHistory historySendApproval = new DisposalHistory();
        historySendApproval.setRecordId(disposalWhDisposalUsageOrders.getCode());
        historySendApproval.setChangeDate(LocalDateTime.now());
        historySendApproval.setChangeBy(Utils.getCurrentUserName());
        historySendApproval.setStatus(Status.WAITING_APPROVAL.getValue());
        historySendApproval.setDescription(GlobalConstant.LOG_HISTORY_SEND_APPROVAL_LIQUIDATION);
        disposalHistoryRepository.save(historySendApproval);
        /// HoanNNT SSV - 19/4 - end

    }

    public void confirmApprovalLiquidation(Long orderId) {
        DisposalWhDisposalUsageOrders disposalWhDisposalUsageOrders = disposalUsageOrdersRepository.findById(orderId).orElseThrow(()-> new ApplicationException("Không tìm thấy phiếu đề nghị"));
//        if (disposalWhDisposalUsageOrders.getStatus() != GlobalConstant.STATUS_CHO_PHE_DUYET) {
//            throw new ApplicationException("Phiếu đề nghị thanh lý đang ở trạng thái khác");
//        }
        disposalWhDisposalUsageOrders.setStatus(GlobalConstant.STATUS_CHO_KTV_HO_XU);
        disposalWhDisposalUsageOrders.setUpdatedDTG(Instant.now());
        disposalWhDisposalUsageOrders.setSaveDraft(0);
        disposalUsageOrdersRepository.save(disposalWhDisposalUsageOrders);


        //List<DisposalWhDisposalUsageDetails> disposalUsageDetailsList = disposalUsageDetailsRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(),GlobalConstant.NOT_DELETE);
        //for (DisposalWhDisposalUsageDetails disposalUsageDetails : disposalUsageDetailsList) {
        //if (disposalUsageDetails.getTag() != null && !disposalUsageDetails.getTag().isEmpty()) {
        // TransferInventoryTag inventoryTag =   transferInventoryTagRepository.findByTagAndStatusAndDeleted(disposalUsageDetails.getTag(),GlobalConstant.STATUS_TAG_WAIT_APPROVAL,GlobalConstant.NOT_DELETE)
        // .orElseThrow(
        // ()-> new ApplicationException("Không tìm thấy thẻ: " + disposalUsageDetails.getTag()));
        //  inventoryTag.setStatus(GlobalConstant.STATUS_TAG_LIQUIDATION);

        // transferInventoryTagRepository.save(inventoryTag);

        //   }
        //}

        /// HoanNNT SSV - 19/4 - begin
        /// log lịch sử
        DisposalHistory historySendApproval = new DisposalHistory();
        historySendApproval.setRecordId(disposalWhDisposalUsageOrders.getCode());
        historySendApproval.setChangeDate(LocalDateTime.now());
        historySendApproval.setChangeBy(Utils.getCurrentUserName());
        historySendApproval.setStatus(Status.WAITING_HO_TECHNICIAN.getValue());
        historySendApproval.setDescription(GlobalConstant.LOG_HISTORY_MO_APPROVAL_LIQUIDATION);
        disposalHistoryRepository.save(historySendApproval);
        /// HoanNNT SSV - 19/4 - end

    }

    public void refuseApprovalLiquidation(Long orderId) {
        DisposalWhDisposalUsageOrders disposalWhDisposalUsageOrders = disposalUsageOrdersRepository.findById(orderId).orElseThrow(()-> new ApplicationException("Không tìm thấy phiếu đề nghị"));
//        if (disposalWhDisposalUsageOrders.getStatus() != GlobalConstant.STATUS_CHO_PHE_DUYET) {
//            throw new ApplicationException("Phiếu đề nghị thanh lý đang ở trạng thái khác");
//        }
        disposalWhDisposalUsageOrders.setStatus(GlobalConstant.STATUS_DON_VI_TU_CHOI);
        disposalUsageOrdersRepository.save(disposalWhDisposalUsageOrders);


        List<DisposalWhDisposalUsageDetails> disposalUsageDetailsList = disposalUsageDetailsRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(),GlobalConstant.NOT_DELETE);

        for (DisposalWhDisposalUsageDetails disposalUsageDetails : disposalUsageDetailsList) {

            DisposalInventory inventory = disposalInventoryRepository.findById(disposalUsageDetails.getInventoryId())
                    .orElseThrow(()-> new ApplicationException("Không tìm thấy kho hàng hóa"));

            inventory.setExportquantity(inventory.getExportquantity() - disposalUsageDetails.getDisposalQuantity());

            disposalInventoryRepository.save(inventory);
            if (disposalUsageDetails.getTag() != null && !disposalUsageDetails.getTag().isEmpty()) {
                TransferInventoryTag inventoryTag =   transferInventoryTagRepository.findByTagAndStatusAndDeleted(disposalUsageDetails.getTag(),GlobalConstant.STATUS_TAG_WAIT_APPROVAL,GlobalConstant.NOT_DELETE)
                        .orElseThrow(
                                ()-> new ApplicationException("Không tìm thấy thẻ: " + disposalUsageDetails.getTag()));
                inventoryTag.setStatus(GlobalConstant.STATUS_TAG_ACTIVE);

                transferInventoryTagRepository.save(inventoryTag);

            }
        }

        List<DisposalWhPublicationDetail> publicationDetailList = disposalWhPublicationDetailRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(),GlobalConstant.NOT_DELETE);
        for (DisposalWhPublicationDetail detail : publicationDetailList) {

            DisposalInventory inventory = disposalInventoryRepository.findById(detail.getInventoryId())
                    .orElseThrow(()-> new ApplicationException("Không tìm thấy kho hàng hóa"));

            inventory.setExportquantity(inventory.getExportquantity() - detail.getQuantityUsed());

            disposalInventoryRepository.save(inventory);

        }

        /// HoanNNT SSV - 19/4 - begin
        /// log lịch sử
        DisposalHistory historySendApproval = new DisposalHistory();
        historySendApproval.setRecordId(disposalWhDisposalUsageOrders.getCode());
        historySendApproval.setChangeDate(LocalDateTime.now());
        historySendApproval.setChangeBy(Utils.getCurrentUserName());
        historySendApproval.setStatus(Status.UNIT_REJECTED.getValue());
        historySendApproval.setDescription(GlobalConstant.LOG_HISTORY_MO_REJECT_LIQUIDATION);
        disposalHistoryRepository.save(historySendApproval);
        /// HoanNNT SSV - 19/4 - end

    }


//    private void returnQuantityToWarehouse (DisposalWhDisposalUsageOrders orders) {
//        // Hàm xử lý chức năng cộng lại số lượng đã bị trừ nếu MO từ chối luông xuất dùng
//        // lấy phôi thẻ theo code
//        var dataSave = nativeQueryRepository.findAllByCode(orders.getCode(), GlobalConstant.NOT_DELETE);
//        // Lấy ấn phẩm theo id phiếu
//        var dataPublication = disposalWhPublicationDetailRepository.findAllByOrderIDAndDeleted(orders.getOrderId(),
//                GlobalConstant.NOT_DELETE);
//        var listInventory = nativeQueryRepository.layFullHangHoaTrongKhoTuMaLenhXuatDung(orders.getCode());
//        if ((CollectionUtils.isNotEmpty(dataSave) || CollectionUtils.isNotEmpty(dataPublication))
//                && CollectionUtils.isNotEmpty(listInventory)) {
//            /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - begin
//            List <DcTransferDetailsPublicationDTO> listTransferPublication = nativeQueryRepository
//                    .layAnPhamDiKemTuDieuChuyenBangCodeXuatDung(orders.getCode());
//            /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - end
//            Map<Integer, DisposalInventory> mapInventoryXD = new HashMap<>();
//            if (CollectionUtils.isNotEmpty(dataSave)) {
//                // Check hàng hóa bị trừ
//                if (CollectionUtils.isNotEmpty(listInventory)) {
//                    var disposalDetailMappingInventoryId = dataSave.stream()
//                            .filter(Objects::nonNull)
//                            .filter(e -> Objects.nonNull(e.getInventoryId()))
//                            .collect(Collectors.groupingBy(DisposalUsageDetailsDto::getInventoryId));
//                    for (DisposalInventory item : listInventory) {
//                        if (disposalDetailMappingInventoryId.containsKey(item.getInventoryId())) {
//                            var disposalDetail = disposalDetailMappingInventoryId.get(item.getInventoryId());
//                            if (CollectionUtils.isNotEmpty(disposalDetail)) {
//                                item.setExportquantity((Objects.nonNull(item.getExportquantity()) ?
//                                        item.getExportquantity() : 0)
//                                        - disposalDetail.stream()
//                                        .filter(Objects::nonNull)
//                                        .mapToInt(DisposalUsageDetailsDto::getTotalUsedQuantity)
//                                        .sum());
//                            }
//                            mapInventoryXD.put(item.getInventoryId(), item);
//                        }
//                    }
//                    // Check ấn phẩm bị trừ (ấn phẩm đi kèm lấy từ DC)
//                    for (DisposalUsageDetailsDto dto : dataSave) {
//                        /// HoanNNT SSV - 22/05 - begin
//                        if (Strings.isNotBlank(orders.getDcTransferOrderID())
//                                && CollectionUtils.isNotEmpty(listTransferPublication)
//                                && Objects.nonNull(dto.getDCTransferDetailsID())) {
//                            var transferPublicationParent = listTransferPublication.stream()
//                                    .filter(Objects::nonNull)
//                                    .filter(transfer->
//                                            Objects.nonNull(transfer.getDcTransferDetailsId())
//                                                    && transfer.getDcTransferDetailsId().equals(dto.getDCTransferDetailsID()))
//                                    .toList();
//                            if (CollectionUtils.isNotEmpty(transferPublicationParent)) {
//                                for (DcTransferDetailsPublicationDTO item : transferPublicationParent) {
//                                    if (Objects.isNull(item.getToIdPublication())) {
//                                        continue;
//                                    }
//                                    mapInventoryXD.compute(item.getToIdPublication(), (id, el) -> {
//                                        if (Objects.isNull(el)) {
//                                            // Nếu không tồn tại trong listInventoryXD, thêm mới với số lượng bị trừ theo login
//                                            var inventoryOrigin = listInventory.stream()
//                                                    .filter(Objects::nonNull)
//                                                    .filter(e -> Objects.nonNull(e.getActive()) && GlobalConstant.INVENTORY_ACTIVE.equals(e.getActive()))
//                                                    .filter(e -> Objects.nonNull(e.getInventoryId()))
//                                                    .filter(e -> e.getInventoryId().equals(item.getToIdPublication()))
//                                                    .findFirst().orElse(null);
//                                            if (Objects.nonNull(inventoryOrigin)) {
//                                                inventoryOrigin.setExportQuantityDecimal(
//                                                        (Objects.nonNull(inventoryOrigin.getExportQuantityDecimal()) ?
//                                                                inventoryOrigin.getExportQuantityDecimal() : BigDecimal.ZERO)
//                                                                .subtract(((Objects.nonNull(dto.getTotalUsedQuantity()) ?
//                                                                        new BigDecimal(dto.getTotalUsedQuantity()) : BigDecimal.ZERO)
//                                                                        .multiply(Objects.nonNull(item.getRatio()) ?
//                                                                                item.getRatio() : BigDecimal.ZERO))));
//                                            }
//                                            return inventoryOrigin;
//                                        } else {
//                                            // Nếu tồn tại, trừ thêm theo login
//                                            el.setExportQuantityDecimal(
//                                                    (Objects.nonNull(el.getExportQuantityDecimal()) ?
//                                                            el.getExportQuantityDecimal() : BigDecimal.ZERO)
//                                                            .subtract(((Objects.nonNull(dto.getTotalUsedQuantity()) ?
//                                                                    new BigDecimal(dto.getTotalUsedQuantity()) : BigDecimal.ZERO)
//                                                                    .multiply(Objects.nonNull(item.getRatio()) ?
//                                                                            item.getRatio() : BigDecimal.ZERO))));
//                                            return el;
//                                        }
//                                    });
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//
//            if (CollectionUtils.isNotEmpty(dataPublication)) {
//                // Check ấn phẩm bị trừ
//                var dataPublicationMappingInventoryId = dataPublication.stream()
//                        .filter(Objects::nonNull)
//                        .filter(e -> Objects.nonNull(e.getInventoryId()))
//                        .collect(Collectors.toMap(DisposalWhPublicationDetail::getInventoryId,
//                                e -> e, (e1, e2) -> e1));
//                for (DisposalInventory item : listInventory) {
//                    if (dataPublicationMappingInventoryId.containsKey(item.getInventoryId())) {
//                        var publication = dataPublicationMappingInventoryId.get(item.getInventoryId());
//                        mapInventoryXD.compute(item.getInventoryId(), (id, el) -> {
//                            if (Objects.isNull(el)) {
//                                // Nếu không tồn tại trong listInventoryXD, thêm mới với số lượng bị trừ theo login
//                                if (Objects.nonNull(item.getExportquantity())) {
//                                    item.setExportquantity(item.getExportquantity()
//                                            - (Objects.nonNull(publication.getTotalPublications()) ?
//                                            publication.getTotalPublications() : 0));
//                                }
//                                return item;
//                            } else {
//                                // Nếu tồn tại, trừ thêm theo login
//                                if (Objects.nonNull(el.getExportquantity())) {
//                                    el.setExportquantity(el.getExportquantity()
//                                            - (Objects.nonNull(publication.getTotalPublications()) ?
//                                            publication.getTotalPublications() : 0));
//                                }
//                                return el;
//                            }
//                        });
//                    }
//                }
//            }
//            List<DisposalInventory> listInventoryXD = mapInventoryXD.values().stream().toList();
//            if (CollectionUtils.isNotEmpty(listInventoryXD)) {
//                listInventoryXD.forEach(el->{
//                    // Cộng thêm với trường hợp ấn phẩm đi kèm theo tỷ lệ có tỷ lệ lẻ
//                    // -> làm tròn trước khi công vào số tổng
//                    if (Objects.nonNull(el.getExportQuantityDecimal())) {
//                        el.setExportquantity((Objects.nonNull(el.getExportquantity()) ?
//                                el.getExportquantity() : 0)
//                                + el.getExportQuantityDecimal().setScale(0,RoundingMode.HALF_UP).intValueExact());
//                    }
//                    if (Objects.nonNull(el.getExportquantity()) && el.getExportquantity() < 0) {
//                        // phòng trường hợp tiếp quỹ sẽ có 2 tag khác nhau cùng inventoryId => Bị trừ 2 lần dẫn đến âm
//                        el.setExportquantity(0);
//                    }
//                });
////                disposalInventoryRepository.saveAll(listInventoryXD);
//                var soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheXuatDungTheoList(listInventoryXD);
//                log.info("Từ chối luồng xuất dùng mã đề nghị " + orders.getCode()
//                        + ": Đã cập nhật " + soTheCapNhat + " thẻ theo lệnh");
//            }
//        } else {
//            if (CollectionUtils.isEmpty(dataSave) && CollectionUtils.isEmpty(dataPublication)) {
//                log.info("No DisposalUsageOrder and Publication data found for Code: {}", orders.getCode());
//            }
//            if (CollectionUtils.isEmpty(listInventory)) {
//                log.info("No Inventory data found for Code: {}", orders.getCode());
//            }
//        }
//    }



    //huydq - SSV - 12/05 - begin///////////////////

    //tai nhap
    protected void processAfterSubmitForApproval(Integer returnReceiptId) {
        // Lấy thông tin phiếu trả kho
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findById(returnReceiptId)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu trả kho với ID: " + returnReceiptId));
        var warehouseId = rrWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
        var mappingByGL = warehouseId.stream()
                .filter(el->Strings.isNotBlank(el.getGLCode()))
                .collect(Collectors.toMap(RrWarehouse::getGLCode,e->e,(e1,e2)->{
                    if (Status.IS_ACTIVE.equals(e1.getStatus())) {
                        return e1;
                    }
                    return e2;
                }));
        // Lấy tất cả chi tiết của phiếu trả kho
        List<RrReturnReceiptDetail> receiptDetails = rrReturnReceiptDetailRepository.findByReturnReceiptIDAndDeleted(
                returnReceiptId,0);
        if(Objects.equals(returnReceipt.getTypeID(), "CM013.001")){
            List<RrInventory> inventorySave = new ArrayList<>();
            List<RrInventoryTag> lstTagSave = new ArrayList<>();
            RrInventory newInventory = new RrInventory();
            RrInventoryTag newTag = new RrInventoryTag();
            RrInventoryTagDTO tagFromXDDb = new RrInventoryTagDTO();
            var listTagInXD = nativeQueryRepository.listIdTheTaiNhapTuXuatDungTheoIDLenhTaiNhap(returnReceiptId);

            // Check ID thẻ có ở xuất dùng
            var listTagInXDMapping = listTagInXD.stream()
                    .filter(el->Strings.isNotBlank(el.getTag())
                            && Objects.nonNull(el.getDisposalUsageDetailsId()))
                    .collect(Collectors.toMap(el->el.getTag()+el.getDisposalUsageDetailsId().toString(),
                            e->e,(e1,e2)->e1));
            String key = "";
            for (var detail : receiptDetails) {
                ///inventory
                newInventory = new RrInventory();
                newInventory.setCommodityTypeCategoryID(detail.getCommodityTypeCategoryID());
                if (Objects.nonNull(mappingByGL.get(detail.getGlCode()))) {
                    newInventory.setWareHouseID(mappingByGL.get(detail.getGlCode()).getWarehouseId());
                }
                newInventory.setCommodityCodeL2(detail.getCommodityCode());
                newInventory.setQuantity(1); // Một thẻ tương ứng với 1 sản phẩm
                newInventory.setUnitPrice(detail.getPrice());
                newInventory.setTotalAmount(detail.getPrice());
                newInventory.setDeleted(GlobalConstant.NOT_DELETE); // Chưa active
                newInventory.setActive(0); // Chưa active
                newInventory.setCreatedDTG(LocalDateTime.now());
                newInventory.setExportQuantity(0);
                newInventory.setReturnReceiptDetailID(detail.getId());
                inventorySave.add(newInventory);
                //tag
                key = (Strings.isNotBlank(detail.getTagReturn())? detail.getTagReturn() : "")
                    +   (Objects.nonNull(detail.getDisposalUsageDetailsId())? detail.getDisposalUsageDetailsId().toString() : "");
                tagFromXDDb = listTagInXDMapping.get(key);
                newTag = new RrInventoryTag();
                newTag.setReturnReceiptDetailID(detail.getId());
                newTag.setTag(detail.getTagReturn());
                if (Objects.nonNull(tagFromXDDb)) {
                    newTag.setStatus("0"); // Status 0 - chưa sẵn sàng sử dụng
                    newTag.setDeleted(0);
                    newTag.setCreatedDTG(LocalDateTime.now());
                    newTag.setPrintLocation(tagFromXDDb.getPrintLocation());
                    newTag.setUnitPricePublication(tagFromXDDb.getUnitPricePublication());
                    newTag.setPersonalizedPrice(tagFromXDDb.getPersonalizedPrice());
                    newTag.setCustomerCode(tagFromXDDb.getCustomerCode());
                    newTag.setCustomerName(tagFromXDDb.getCustomerName());
                } else {
                    // ID thẻ không tồn tại trong disposal_usage_details
                    // Tạo mới bản ghi InventoryTags với active=false, status=0
                    // 2. Tạo mới bản ghi inventory tag
                    newTag.setStatus("0"); // Status 0 - chưa sẵn sàng sử dụng
                    newTag.setDeleted(0);
                    newTag.setCreatedDTG(LocalDateTime.now());
                }
                lstTagSave.add(newTag);
            }
            nativeQueryRepository.insertHangHoaVaoKhoTuLenhTaiNhap(inventorySave);
            nativeQueryRepository.insertIDTheVaoKhoTuLenhTaiNhap(lstTagSave);
            //Lay data tu db sau khi luu len
            var hangHoaDaLuu = nativeQueryRepository.layHangHoaTrongKhoTheoIdLenhTaiNhap(returnReceiptId);
            var mappingHangHoa = hangHoaDaLuu.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(RrInventory::getReturnReceiptDetailID,RrInventory::getInventoryId,
                            (e1,e2)->e1));
            var idTheDaLuu = nativeQueryRepository.layIdTheTrongKhoTheoIdLenhTaiNhap(returnReceiptId);
            // Lưu inventoryId vào detail để sử dụng khi phê duyệt
            receiptDetails.forEach(el->{
                if (Objects.nonNull(mappingHangHoa.get(el.getId()))) {
                    el.setInventoryID(mappingHangHoa.get(el.getId()));
                }
            });
            nativeQueryRepository.capNhatInventoryIdChoLenhTaiNhap(receiptDetails);
            // Lưu inventoryId vào tagNew để sử dụng khi phê duyệt
            idTheDaLuu.forEach(el->{
                if (Objects.nonNull(mappingHangHoa.get(el.getReturnReceiptDetailID()))) {
                    el.setInventoryID(mappingHangHoa.get(el.getReturnReceiptDetailID()));
                }
            });
            nativeQueryRepository.capNhatInventoryIdChoTagTheoLenhTaiNhap(idTheDaLuu);


//            for (RrReturnReceiptDetail detail : receiptDetails) {
//                processWithTagId(detail);
//            }
        }
        else {
            for (RrReturnReceiptDetail detail : receiptDetails) {
                processWithoutTagId(detail);
            }
        }
        log.info("Đã xử lý logic sau khi trình phê duyệt cho phiếu trả kho ID: {}", returnReceiptId);
    }

    //Xử lý chi tiết có ID thẻ
    private void processWithTagId(RrReturnReceiptDetail detail) {
        String tagId = detail.getTagReturn();
        Integer warehouseId = rrWarehouseRepository.findWarehouseIdByGlCode(detail.getGlCode());
        // 1. Tạo mới bản ghi inventory
        RrInventory newInventory = new RrInventory();
        newInventory.setCommodityTypeCategoryID(detail.getCommodityTypeCategoryID());
        newInventory.setWareHouseID(warehouseId);
        newInventory.setCommodityCodeL2(detail.getCommodityCode());
        newInventory.setQuantity(1); // Một thẻ tương ứng với 1 sản phẩm
        newInventory.setUnitPrice(detail.getPrice());
        newInventory.setTotalAmount(detail.getPrice());
        newInventory.setDeleted(GlobalConstant.NOT_DELETE); // Chưa active
        newInventory.setActive(0); // Chưa active
        newInventory.setCreatedDTG(LocalDateTime.now());
        newInventory.setExportQuantity(0);
        newInventory = rrInventoryRepository.save(newInventory);
        // Lưu inventoryId vào detail để sử dụng khi phê duyệt
        detail.setInventoryID(newInventory.getInventoryId());
        rrReturnReceiptDetailRepository.save(detail);
        // Kiểm tra xem ID thẻ có tồn tại trong disposal_usage_details không
        Optional<RrDisposalUsageDetail> disposalDetailOpt = rrDisposalUsageDetailRepository
                .findByIdAndDeleted(detail.getDisposalUsageDetailsId(), 0);
        if(disposalDetailOpt.isPresent()){
            Optional<RrDisposalUsageOrder> disposalUsageOrder = rrDisposalUsageOrderRepository.
                    findByCodeAndStatusAndDeleted(disposalDetailOpt.get().getCode(), 12, 0);
            if(disposalUsageOrder.isPresent()){
                // Tìm và cập nhật trạng thái tag trong bảng InventoryTags
                List<RrInventoryTag> tagList = rrInventoryTagRepository.findByTagAndStatusAndDeleted(tagId,"2",0);
                if(!tagList.isEmpty()){
                    RrInventoryTag tagOpt = tagList.stream()
                            .filter(e -> Objects.nonNull(e.getCreatedDTG()))
                            .max(Comparator.comparing(RrInventoryTag::getCreatedDTG)).orElse(new RrInventoryTag());
                    // Tạo mới bản ghi InventoryTags với active=false, status=0
                    // 2. Tạo mới bản ghi inventory tag
                    RrInventoryTag newTag = new RrInventoryTag();
                    newTag.setInventoryID(newInventory.getInventoryId());
                    newTag.setTag(tagId);
                    newTag.setStatus("0"); // Status 0 - chưa sẵn sàng sử dụng
                    newTag.setDeleted(0);
                    newTag.setCreatedDTG(LocalDateTime.now());
                    newTag.setPrintLocation(tagOpt.getPrintLocation());
                    newTag.setUnitPricePublication(tagOpt.getUnitPricePublication());
                    newTag.setPersonalizedPrice(tagOpt.getPersonalizedPrice());
                    newTag.setCustomerCode(tagOpt.getCustomerCode());
                    newTag.setCustomerName(tagOpt.getCustomerName());
                    rrInventoryTagRepository.save(newTag);
                    log.info("Đã cập nhật trạng thái thẻ ID {} sang 0", tagId);
                } else {
                    log.warn("Không tìm thấy thẻ {} trong bảng inventory tags", tagId);
                }
            }
        }else {
            // ID thẻ không tồn tại trong disposal_usage_details
            // Tạo mới bản ghi InventoryTags với active=false, status=0
            // 2. Tạo mới bản ghi inventory tag
            RrInventoryTag newTag = new RrInventoryTag();
            newTag.setInventoryID(newInventory.getInventoryId());
            newTag.setTag(tagId);
            newTag.setStatus("0"); // Status 0 - chưa sẵn sàng sử dụng
            newTag.setDeleted(0);
            newTag.setCreatedDTG(LocalDateTime.now());
            rrInventoryTagRepository.save(newTag);
            log.info("Đã tạo mới inventory và tag cho thẻ ID {}", tagId);
        }

    }
    //huydq - SSV - 12/05 - end///////////////////

    //Xử lý chi tiết không có ID thẻ
    private void processWithoutTagId(RrReturnReceiptDetail detail) {

        Optional<RrDisposalUsageDetail> disposalDetailOpt = rrDisposalUsageDetailRepository
                .findByIdAndDeleted(detail.getDisposalUsageDetailsId(), 0);

        if (disposalDetailOpt.isPresent()) {
            RrDisposalUsageDetail disposalDetail = disposalDetailOpt.get();

            // Lấy InventoryID từ disposalDetail
            Integer inventoryId = disposalDetail.getInventoryId();

            // Tạo mới bản ghi inventory dựa trên thông tin từ disposalDetail
            RrInventory newInventory = new RrInventory();
            newInventory.setCommodityTypeCategoryID(detail.getCommodityTypeCategoryID());
            newInventory.setWareHouseID(detail.getWareHouseId());
            newInventory.setCommodityCodeL2(detail.getCommodityCode());
            newInventory.setQuantity(detail.getQuantityReturn()); // Số lượng trả
            newInventory.setUnitPrice(detail.getPrice());
            newInventory.setTotalAmount(detail.getPrice().multiply(new BigDecimal(detail.getQuantityReturn())));
            newInventory.setActive(0); // Chưa active
            newInventory.setInventoryParentId(String.valueOf(inventoryId)); // Lưu ID gốc để tham chiếu
            newInventory.setCreatedDTG(LocalDateTime.now());
            newInventory.setExportQuantity(0);
            newInventory.setDeleted(0);
            newInventory = rrInventoryRepository.save(newInventory);

            // Cập nhật thông tin inventory vào detail
            detail.setInventoryID(newInventory.getInventoryId());
            detail.setDisposalUsageDetailsId(disposalDetail.getId());
            rrReturnReceiptDetailRepository.save(detail);

            log.info("Đã tạo mới inventory cho mặt hàng không có thẻ, với số lượng {}", detail.getQuantityReturn());
        } else {
            throw new ApplicationException("Không tìm thấy thông tin xuất kho tương ứng cho mặt hàng: " + detail.getCommodityCode());
        }
    }

    private List<MOFileCommonUploadRequest> uploadFileMO(BaseMoRequest request) {
        ItgMofficeApprovalRequest moRequest = request.getMoRequest();
        List<MOFileCommonUploadRequest> uploadRequests = moRequest.getRequestContentObject().getFiles();
        moRequest.getRequestContentObject().setFiles(null);
        List<MOFileCommonUploadRequest> fileMO = new ArrayList<>(uploadRequests.stream().filter(x -> x.getAttachmentId() == null).toList());
        List<MOFileCommonUploadRequest> uploadRequestsFilter = uploadRequests.stream().filter(x -> x.getAttachmentId() != null).toList();
        /// Map file với tên file HuyDQ - MBBB - 26/04 - begin
        Map<String, MOFileCommonUploadRequest> mapFileName = uploadRequests.stream()
                .filter(Objects::nonNull)
                .filter(e-> Strings.isNotBlank(e.getFileName()))
                .collect(Collectors.toMap(MOFileCommonUploadRequest::getFileName,e->e,(e1,e2)->e1));
        /// Map file với tên file HuyDQ - MBBB - 26/04 - end
        if (!uploadRequestsFilter.isEmpty()) {
            List<byte[]> listByte = new ArrayList<>();
            List<UploadFileDTO> uploadFileDTOS = new ArrayList<>();
            uploadRequestsFilter.forEach(x -> {
                UploadFileDTO uploadFileDTO = new UploadFileDTO();
                byte[] data = ecmClient.downloadFile(x.getAttachmentId());
                uploadFileDTO.setFileName(x.getFileName());
                uploadFileDTO.setArrayByte(data);
                uploadFileDTO.setContentType(null);
                uploadFileDTOS.add(uploadFileDTO);
                listByte.add(data);
            });
            List<MultipartFile> normalizedNameFiles = uploadFileDTOS.stream().map(e -> {
                return (MultipartFile) new MockMultipartFile(normalizeFileNameUpload(Objects.requireNonNull(e.getFileName())), normalizeFileNameUpload(Objects.requireNonNull(e.getFileName())), null, e.getArrayByte());
            }).toList();
            try {
                List<MOFileCommonUploadDTO> uploadDTOS = pamsMOfficeClient.uploadFile(normalizedNameFiles).getData();
                uploadDTOS.forEach(x -> {
                    MOFileCommonUploadRequest uploadRequest = new MOFileCommonUploadRequest();
                    uploadRequest.setUploadedPath(x.getUploadedPath());
                    uploadRequest.setFileName(x.getFileName());
//                if (x.getFileName().toLowerCase().endsWith(".pdf")) {
//                    uploadRequest.setFileType(1L);
//                } else if (x.getFileName().toLowerCase().endsWith(".xlsx")) {
//                    uploadRequest.setFileType(2L);
//                } else {
//                    uploadRequest.setFileType(0L); // Default type
//                }
//                uploadRequest.setFileType(0L); // Default type
                    /// HuyDQ - MBBB - 26/04 - begin
                    if (Strings.isNotBlank(x.getFileName()) &&
                            Objects.nonNull(mapFileName.get(x.getFileName()))) {
                        uploadRequest.setFileType(mapFileName.get(x.getFileName()).getFileType());
                    }
                    /// HuyDQ - MBBB - 26/04 - begin
                    uploadRequest.setIsSaveNewFile(false);
                    fileMO.add(uploadRequest);
                });
            } catch (Exception e) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_MO Error");
                log.error("Pams_MO Error: {}", e.getMessage());
                throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS MO: " +  e.getMessage());
            }
        }
        return fileMO;
    }

    public static String normalizeFileNameUpload(String source) {
        return source.replaceAll(ApprovalConstant.REGEX_SPECIAL_CHARACTER_ECM_NOT_ALLOW, StringUtils.EMPTY);
    }

    @Transactional
    public void calcExportAnPhamWaitApproval(List<DisposalInventory> listInventory,
                                             List<TransferDCTransferDetail> details,
                                             List<DcTransferDetailsPublicationEntity> listAnPham,
                                             Boolean isRollBack
    ) {
        List<DisposalInventory> inventoriesToUpdate = new ArrayList<>();
        for (TransferDCTransferDetail detail : details) {
            /// vì gom nhóm nên cùng hàng hóa -> cùng ấn phẩm và cùng số lượng ấn phẩm
            /// nên chỉ cần lặp 1 lần rồi nhân với size
            /// lấy list ấn phẩm
//            DisposalInventory iven = listInventory.stream()
//                    .filter(t -> t.getInventoryId().equals(detail.getInventoryID()))
//                    .findFirst()
//                    .orElse(null);

//            DisposalInventory iven = disposalInventoryRepository
//                    .findById(detail.getInventoryID())
//                    .orElse(null);
//
//
//
//            if(iven == null) {
//                log.error("Không timf thấy inventory của dcTransferDetailId = {}", detail.getDcTransferDetailsID());
//                continue;
//            }

            List<DcTransferDetailsPublicationEntity> lstAnPhamItem = listAnPham.stream()
                    .filter(t -> t.getDcTransferDetailsId().equals(detail.getDcTransferDetailsID()))
                    .toList();

            List<Integer> listPublicationId = listAnPham.stream()
                    .map(DcTransferDetailsPublicationEntity::getIdPublication)
                    .filter(Objects::nonNull)
                    .toList();

            List<Integer> listToPublicationId = listAnPham.stream()
                    .map(DcTransferDetailsPublicationEntity::getToIdPublication)
                    .filter(Objects::nonNull)
                    .toList();
            List<DisposalInventory> listAnPhamInventoryKhoDi =  disposalInventoryRepository.findAllByInventoryIdIn(listPublicationId);
            List<DisposalInventory> listAnPhamInventoryKhoDen = disposalInventoryRepository.findAllByInventoryIdIn(listToPublicationId);

            Map<Integer, DisposalInventory> mapAnPhamInventoryKhoDi = listAnPhamInventoryKhoDi.stream()
                    .collect(Collectors.toMap(DisposalInventory::getInventoryId, Function.identity()));
            Map<Integer, DisposalInventory> mapAnPhamInventoryKhoDen = listAnPhamInventoryKhoDen.stream()
                    .collect(Collectors.toMap(DisposalInventory::getInventoryId, Function.identity()));


            for (DcTransferDetailsPublicationEntity anpham : lstAnPhamItem) {
                if (Objects.isNull(anpham.getToIdPublication())) {
                    continue;
                }
                Integer anphamquantity = 0;
                if (anpham.getRatio() != null) {
                    BigDecimal result = BigDecimal.valueOf(detail.getDcQuantityTransfer())
//                            .divide(anpham.getRatio(), 10, RoundingMode.HALF_UP);
                            .multiply(anpham.getRatio());
                    BigDecimal roundedUp = result.setScale(0, RoundingMode.HALF_UP);
                    anphamquantity = roundedUp.intValue();
                }
                var anphamdi = mapAnPhamInventoryKhoDi.get(anpham.getIdPublication());
                var anphamden = mapAnPhamInventoryKhoDen.get(anpham.getToIdPublication());
//                int quantity = (int) Math.round(anpham.getRatio().doubleValue() * details.size());
                if(isRollBack) {
//                    iven.setQuantity(iven.getQuantity() + quantity);
                    /// neu bi tu choi -> quantity giam, export an pham giam
                    anphamdi.setExportquantity(anphamdi.getExportquantity() - anphamquantity);
                    anphamden.setQuantity(anphamden.getQuantity() - anphamquantity);
                } else {

                    anphamdi.setExportquantity(anphamdi.getExportquantity() + anphamquantity);
                    anphamden.setQuantity(anphamden.getQuantity() + anphamquantity);
                }
            }
            inventoriesToUpdate.addAll(listAnPhamInventoryKhoDi);
            inventoriesToUpdate.addAll(listAnPhamInventoryKhoDen);
//            disposalInventoryRepository.save(iven);

        }
        disposalInventoryRepository.saveAll(inventoriesToUpdate);
    }


    // Lay file tu MO ve
    private void getFileResult(Long refId, Integer refType, String code,AdmAttachmentDTO admAttachmentDTO
                                , String currentUser) {

        if (admAttachmentDTO == null) {
            log.info("No attachments found for refId={} and refType={}", refId, refType);
            return;
        }
        WhAttachmentEntity attachment = new WhAttachmentEntity();
        if (ApprovalType.INVENTORY.getRefType() == refType && Objects.nonNull(refId)) {
            var attachmentEntity = attachmentRepository.findByAttachmentIdAndDeleted(refId.intValue(),GlobalConstant.NOT_DELETE)
                    .orElse(null);
            if (Objects.nonNull(attachmentEntity)) {
                attachment.setCode(code);
                attachment.setRefId(attachmentEntity.getRefId() != null ? attachmentEntity.getRefId() : null);
                attachment.setFileNameECM(admAttachmentDTO.getDisplayName() != null ? admAttachmentDTO.getDisplayName() : "");
                attachment.setMimeType(admAttachmentDTO.getContentType() != null ? admAttachmentDTO.getContentType() : "");
                attachment.setCreatedBy(StringUtils.isNotEmpty(currentUser) ? currentUser : DEFAULT_USER);
                attachment.setFullName(StringUtils.isNotEmpty(currentUser) ? currentUser : DEFAULT_USER);

                if (admAttachmentDTO.getAttachmentId() != null) {
                    attachment.setAdmAttachmentId(admAttachmentDTO.getAttachmentId().intValue());
                }

                attachment.setFileName(admAttachmentDTO.getFileName() != null ? admAttachmentDTO.getFileName() : "");
                attachment.setDeleted(0);
                attachment.setCreatedDTGUTC(LocalDateTime.now());
                attachment.setStatus(Status.SYSTEM_FILE.getValue());
                attachment.setCreatorId(DEFAULT_USER);
                attachment.setFileApproval(1);
                attachment.setType(AttachmentType.FROM_MO);
                attachment.setEcmItemId(admAttachmentDTO.getEcmItemId());
            }
        } else {
            attachment.setCode(code);
            attachment.setRefId(admAttachmentDTO.getRefId() != null ? admAttachmentDTO.getRefId().intValue() : null);
            attachment.setFileNameECM(admAttachmentDTO.getDisplayName() != null ? admAttachmentDTO.getDisplayName() : "");
            attachment.setMimeType(admAttachmentDTO.getContentType() != null ? admAttachmentDTO.getContentType() : "");
            attachment.setCreatedBy(StringUtils.isNotEmpty(currentUser) ? currentUser : DEFAULT_USER);
            attachment.setFullName(StringUtils.isNotEmpty(currentUser) ? currentUser : DEFAULT_USER);

            if (admAttachmentDTO.getAttachmentId() != null) {
                attachment.setAdmAttachmentId(admAttachmentDTO.getAttachmentId().intValue());
            }

            attachment.setFileName(admAttachmentDTO.getFileName() != null ? admAttachmentDTO.getFileName() : "");
            attachment.setDeleted(0);
            attachment.setCreatedDTGUTC(LocalDateTime.now());
            attachment.setStatus(Status.SYSTEM_FILE.getValue());
            attachment.setCreatorId(DEFAULT_USER);
            attachment.setFileApproval(1);
            attachment.setType(AttachmentType.FROM_MO);
            attachment.setEcmItemId(admAttachmentDTO.getEcmItemId());
        }
        var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        if (CollectionUtils.isNotEmpty(fileCheck)) {
            var fileDelete = fileCheck.stream()
                    .filter(Objects::nonNull)
//                    .filter(f ->
//                            f.getFileName().trim().equalsIgnoreCase(attachment.getFileName().trim()) ||
//                                    f.getType() == AttachmentType.APPROVAL_REQUIRED_DOCUMENT
//                    )
                    .filter(f -> f.getFileName().trim().equalsIgnoreCase(attachment.getFileName().trim()))
                    .toList();
            if (CollectionUtils.isNotEmpty(fileDelete)) {
                fileDelete.forEach(f -> {
                    f.setDeleted(GlobalConstant.IS_DELETE);
                });
                attachmentRepository.saveAll(fileDelete);
            }
        }
        attachmentRepository.save(attachment);
    }
    private void saveFile(String fileName, String code,String contentType, Long refId,ApprovalType type, byte[] fileBytes) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                fileBytes);

        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(fileSave)
                .build();

        fileSevices.saveAttachment(code, null,
                (long) type.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    private String getCodeByRefType(Integer refType, Long refId) {
        switch (refType) {
            case 310:
                Optional<WhGoodsReceiptNoteEntity> whGoodsReceiptNoteEntity = goodsReceiptNoteRepository
                        .findByGoodsReceiptNoteIdAndDeleted(Math.toIntExact(refId), 0);
                return whGoodsReceiptNoteEntity.map(WhGoodsReceiptNoteEntity::getCode).orElse(null);

            case 311:
                Optional<TransferTransferOrder> transferOrder = transferOrderRepository
                        .findByTransferOrderIdAndDeleted(Math.toIntExact(refId), 0);
                return transferOrder.map(TransferTransferOrder::getCode).orElse(null);

            case 312:
                Optional<TransferDCTransferOrder> dcTransferOrder = dcTransferOrderRepository
                        .findByDcTransferOrderIDAndDeleted(Math.toIntExact(refId), 0);
                return dcTransferOrder.map(TransferDCTransferOrder::getCode).orElse(null);

            case 313:
                Optional<RrReturnReceipt> returnReceipt = rrReturnReceiptRepository
                        .findByIdAndDeleted(Math.toIntExact(refId), 0);
                return returnReceipt.map(RrReturnReceipt::getCode).orElse(null);

            case 314, 315:
                Optional<DisposalWhDisposalUsageOrders> disposalWhDisposalUsageOrders1 = disposalUsageOrdersRepository
                        .findByOrderIdAndDeleted(Math.toIntExact(refId), 0);
                return disposalWhDisposalUsageOrders1.map(DisposalWhDisposalUsageOrders::getCode).orElse(null);

            default:
                return null;
        }
    }


    @Transactional
    public void rollbackExportQuantityWithCommodityCode(Map<String, Integer> mapInventory, Integer warehouseId) {
        log.info("rollbackExportQuantityWithCommodityCode mapInventory lengthhhhhhhh: " + mapInventory.entrySet().size());
        for (Map.Entry<String, Integer> entry : mapInventory.entrySet()) {
//            String codeL2 = entry.getKey();
            int quantityToRollback = entry.getValue();
            log.info("rollbackExportQuantityWithCommodityCode mapInventorymapInventorymapInventory Key: {}, Value: {}", entry.getKey(), entry.getValue());
            log.info("rollbackExportQuantityWithCommodityCode quantityToRollback: " + quantityToRollback);


            String key = entry.getKey();
            String[] part = key.split("\\|");
            String codeL2 = part[0];
            String supplierName = null;
            if(part.length > 1) {
                supplierName = part[1];
            }


//            List<TransferInventory> inventories = transferInventoryRepository
//                    .findALlByCommodityCodeL2AndWareHouseIDOrderByInventoryIdAsc(codeL2, warehouseId);
////            int inventoryId = Integer.parseInt(key);
//
//            if(supplierName != null) {
//                inventories = transferInventoryRepository.findALlByCommodityCodeL2AndWareHouseIDAndSupplierNameOrderByInventoryIdAsc(
//                        codeL2,
//                        warehouseId,
//                        supplierName
//                );
//
//            }
            List<TransferInventory> inventories = new ArrayList<>();

            // nếu có nhà cung cấp
            if(Strings.isNotBlank(supplierName)) {
                try {
                    Integer supplierNameToId = Integer.parseInt(supplierName);
                    inventories.add(transferInventoryRepository.findByInventoryIdAndDeleted(supplierNameToId,
                            GlobalConstant.NOT_DELETE).orElse(new TransferInventory()));
                } catch (Exception e) {
                    continue;
                }
            } else {
                inventories = transferInventoryRepository.findALlByCommodityCodeL2AndWareHouseIDOrderByInventoryIdAsc(
                        codeL2, warehouseId);
            }



            log.info("rollbackExportQuantityWithCommodityCode inventories:" + inventories.toString());




            // Lấy inventory ban đầu để xác định commodityCodeL2
//            TransferInventory inventory = transferInventoryRepository.findById(inventoryId)
//                    .orElseThrow(() -> new ApplicationException("Không tìm thấy hàng hóa trong kho khi rollback"));
//
//            String commodityCodeL2 = inventory.getCommodityCodeL2();

            // Lấy tất cả inventory cùng commodityCodeL2 và warehouseId, sắp xếp theo inventoryId tăng dần
//            List<TransferInventory> inventories = transferInventoryRepository
//                    .findALlByCommodityCodeL2AndWareHouseIDOrderByInventoryIdAsc(commodityCodeL2, warehouseId);

            // Bắt đầu trừ dần exportQuantity
            for (TransferInventory inv : inventories) {
                if (quantityToRollback <= 0) break;
                int currentExport = inv.getExportQuantity() != null ? inv.getExportQuantity() : 0;
                if (currentExport == 0) continue;

                if (currentExport >= quantityToRollback) {
                    // đủ để rollback hết
                    inv.setExportQuantity(currentExport - quantityToRollback);
                    transferInventoryRepository.save(inv);
                    quantityToRollback = 0;
                    break;
                } else {
                    // rollback hết số export hiện có của inventory này rồi chuyển sang inventory khác
                    inv.setExportQuantity(0);
                    transferInventoryRepository.save(inv);
                    quantityToRollback -= currentExport;
                }
            }

            if (quantityToRollback > 0) {
                log.error("Rollback thất bại, số lượng cần trừ vượt quá exportQuantity hiện có, hàng hóa " + entry.getKey());
            }
        }
    }

    private void saveNewPublicationToInventory(
            List<TransferDCTransferDetail> dcTransferDetailList,
            Map<String, Integer> mapInventory,
            TransferDCTransferOrder dcTransferOrder,
            Boolean rollbackQuantity
    ) {
        List<TransferDCTransferDetail> clonedList = new ArrayList<>();
        List<TransferInventory> anPhamList = new ArrayList<>();
        for (TransferDCTransferDetail item : dcTransferDetailList) {
            TransferDCTransferDetail clone = new TransferDCTransferDetail();
            BeanUtils.copyProperties(item, clone);
            clonedList.add(clone);
        }

        // nhom hang hoa co cung key
        Map<String, TransferDCTransferDetail> groupedMap = new LinkedHashMap<>();
        for (TransferDCTransferDetail item : clonedList) {
            String key; // = item.getInventoryID() + "-" + item.getToWarehouseID() + "-" + item.getLocation();
            if (dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {
                key = item.getInventoryID() + "-" + item.getToWarehouseID() + "-" + item.getLocation();
            } else {
                key = item.getInventoryID() + "-" + item.getToWarehouseID();
            }


            if (groupedMap.containsKey(key)) {
                TransferDCTransferDetail existing = groupedMap.get(key);
                // Tăng quantityAssignment mỗi khi gặp item trùng
                existing.setQuantityAssignment(existing.getQuantityAssignment() + 1);
            } else {
                item.setQuantityAssignment(1); // Lần đầu gặp => số lượng là 1
                groupedMap.put(key, item);
            }
        }

        // Kết quả gom nhóm dcTransferDetailList ( gom lai hang hoa )
        List<TransferDCTransferDetail> groupedList = new ArrayList<>(groupedMap.values());

        List<Integer> lstDcTransferDetailsID = groupedList.stream()
                .filter(Objects::nonNull)
                .map(TransferDCTransferDetail::getDcTransferDetailsID)
                .filter(Objects::nonNull)
                .distinct().toList();
        var lstDcTransferDetailsIDPartition = ListUtils.partition(lstDcTransferDetailsID, 500);
        var listDetailsPublicationByDcId = lstDcTransferDetailsIDPartition.stream()
                .flatMap(ids ->
                        dcTransferDetailsPublicationRepository
                                .findAllByDcTransferDetailsIdInAndDeleted(ids,
                                        GlobalConstant.NOT_DELETE).stream())
                .toList();
        var groupDetailsPublicationByDcId = listDetailsPublicationByDcId.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(DcTransferDetailsPublicationEntity::getDcTransferDetailsId));

        Map<String, Integer> mapToPublicationSaved = new HashMap<>();
        List<DcTransferDetailsPublicationEntity> anPhamListFromDb = new ArrayList<>();

        var commondity = commodityTypeCategoryRepository.findAllByDeletedAndStatusAndApprovalStatus(
                GlobalConstant.NOT_DELETE, Status.IS_ACTIVE, ApprovalStatus.APPROVED);

        var mappingCommodityByCode = commondity.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getCode()))
                .collect(Collectors.toMap(WhCommodityTypeCategoryEntity::getCode,e->e,(e1,e2)->e1));

        for (TransferDCTransferDetail detail : groupedList) {
            List<DcTransferDetailsPublicationEntity> dbList = groupDetailsPublicationByDcId
                    .get(detail.getDcTransferDetailsID());
            anPhamListFromDb.addAll(dbList);
            dbList.forEach(t -> {
                String key = detail.getToWarehouseID()
                        + "-" + detail.getLocation()
                        + t.getCommondityCode52();

                WhCommodityTypeCategoryEntity found = mappingCommodityByCode.get(t.getCommondityCode52());

                String keyMap; // = item.getInventoryID() + "-" + item.getToWarehouseID() + "-" + item.getLocation();
                if (dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {
                    keyMap = detail.getInventoryID() + "-" + detail.getToWarehouseID() + "-" + detail.getLocation();
                } else {
                    keyMap = detail.getInventoryID() + "-" + detail.getToWarehouseID();
                }

                if(Objects.nonNull(found)){

                    /// luu de phuc vu gom an pham
                    TransferInventory newInven = new TransferInventory();
                    newInven.setCommodityCodeL2(t.getCommondityCode52());
                    newInven.setCommodityNameL2(t.getCommondityName52());
                    newInven.setInputCode(detail.getLocation()); // luu tam location de gom an pham
                    newInven.setWareHouseID(detail.getToWarehouseID()); // luu kho den
                    newInven.setUnitPrice(t.getPrice());
                    newInven.setCommodityTypeCategoryID(Math.toIntExact(found.getCommodityTypeCategoryId()));
//                    newInven.setTotalAmount(t.getRatio()); // luu tam ratio
                    newInven.setNameCardPortal(keyMap); // luu tam keymap
                    newInven.setCommodityCodeL1(key); // luu tam key
                    newInven.setInventoryId(t.getId()); // luu tam id dbList
                    BigDecimal existingRatio = t.getRatio() == null ? BigDecimal.ZERO : t.getRatio();
                    if (mapInventory != null) {
                        newInven.setTotalAmount(existingRatio.multiply(BigDecimal.valueOf(mapInventory.get(keyMap)))); // luu tam so luong truoc khi lam tron
                    } else {
                        newInven.setTotalAmount(BigDecimal.valueOf(0)); // luu tam so luong truoc khi lam tron

                    }
                    anPhamList.add(newInven);
                }
            });
        }

        // nhom hang hoa co cung key
        Map<String, TransferInventory> anPhamMap = new LinkedHashMap<>();
        for (TransferInventory item : anPhamList) {
            String key = item.getWareHouseID() + "-" + item.getCommodityCodeL2() + "-" + item.getInputCode();

            if (anPhamMap.containsKey(key)) {
                TransferInventory existing = anPhamMap.get(key);
                existing.setTotalAmount(existing.getTotalAmount().add(item.getTotalAmount()));


            } else {
                anPhamMap.put(key, item);
            }
        }
        // Kết quả gom nhóm an pham ( gom lai hang hoa )
        List<TransferInventory> resultAnPhamList = new ArrayList<>(anPhamMap.values());
        if(!rollbackQuantity) {
            List<TransferInventory> lstTransferInventoriesSave = new ArrayList<>();
            for (TransferInventory item: resultAnPhamList) {
//                if(rollbackQuantity) continue; /// dung chung ham de rollback lai exportquantity khi bi tu choi
                String key = item.getCommodityCodeL1();
                if(mapToPublicationSaved.containsKey(key)) {return;}
                Integer anphamquantity = 0;
                BigDecimal roundedUp = item.getTotalAmount().setScale(0, RoundingMode.HALF_UP);

                anphamquantity = roundedUp.intValue();
                TransferInventory anpham = new TransferInventory();
                anpham.setWareHouseID(item.getWareHouseID());
                anpham.setCommodityTypeCategoryID(item.getCommodityTypeCategoryID());
                anpham.setQuantity(anphamquantity);
                anpham.setCommodityCodeL2(item.getCommodityCodeL2());
                anpham.setCommodityNameL2(item.getCommodityNameL2());
                anpham.setUnitPrice(item.getUnitPrice());
                anpham.setActive(0);
                anpham.setDeleted(0);
                anpham.setExportQuantity(0);
                anpham.setDcFromToInventory(item.getInventoryId());
                anpham.setKeyMapping(key);

//                TransferInventory anphamData = transferInventoryRepository.save(anpham);
                lstTransferInventoriesSave.add(anpham);
//                List<DcTransferDetailsPublicationEntity> foundAnPham = anPhamListFromDb.stream().filter(t -> Objects.equals(t.getId(), item.getInventoryId())).toList();
//                if(!foundAnPham.isEmpty()) {
//                    foundAnPham.get(0).setToIdPublication(anphamData.getInventoryId());
//                    dcTransferDetailsPublicationRepository.save(foundAnPham.get(0));
//                    mapToPublicationSaved.put(key, anphamData.getInventoryId());
//                }
            }
            if (CollectionUtils.isNotEmpty(lstTransferInventoriesSave)) {
                transferInventoryRepository.saveAll(lstTransferInventoriesSave);
                lstTransferInventoriesSave.forEach(el->{
                    if (Objects.nonNull(el.getDcFromToInventory())) {
                        String key = el.getKeyMapping();
                        List<DcTransferDetailsPublicationEntity> foundAnPham = anPhamListFromDb.stream().filter(t -> Objects.equals(t.getId(),
                                el.getDcFromToInventory())).toList();
                        if(!foundAnPham.isEmpty()) {
                            foundAnPham.get(0).setToIdPublication(el.getInventoryId());
                            dcTransferDetailsPublicationRepository.save(foundAnPham.get(0));
                            if(mapToPublicationSaved.containsKey(key)) {return;}
                            mapToPublicationSaved.put(key, el.getInventoryId());
                        }
                    }
                });
            }
        }



        /// dung chung ham de rollback lai exportquantity khi bi tu choi
        if(!rollbackQuantity) {
            for (TransferDCTransferDetail detail : clonedList) {
                List<DcTransferDetailsPublicationEntity> dbList = dcTransferDetailsPublicationRepository
                        .findAllByDcTransferDetailsIdAndDeleted(detail.getDcTransferDetailsID(), 0);
                dbList.forEach(t -> {
                    if(t.getToIdPublication() != null) {return;}
                    String key = detail.getToWarehouseID()
                            + "-" + detail.getLocation()
                            + t.getCommondityCode52();
                    t.setToIdPublication(mapToPublicationSaved.get(key));

                });
            }
        }


        calcAnPhamExportQuantity(anPhamListFromDb, rollbackQuantity);




    }

    private void calcAnPhamExportQuantity(List<DcTransferDetailsPublicationEntity> anPhamListFromDb, Boolean rollback) {
        //cong so luong exportQuantity vao khi di
        Map<String, DcTransferDetailsPublicationEntity> mapPub = new HashMap<>();
        anPhamListFromDb.forEach(t -> {
            String key = t.getIdPublication().toString() + "-" + t.getToIdPublication().toString();
            if (!mapPub.containsKey(key)) {
                mapPub.put(key, t);
            }

        });
        List<DcTransferDetailsPublicationEntity> resultAnPhamList = new ArrayList<>(mapPub.values());

        for (DcTransferDetailsPublicationEntity item : resultAnPhamList) {
            if(item.getIdPublication() == null || item.getToIdPublication() == null) {continue;}
            Optional<TransferInventory> anphamkhodi = transferInventoryRepository.findByInventoryIdAndDeleted(item.getIdPublication(), 0);
            Optional<TransferInventory> anphamkhoden = transferInventoryRepository.findByInventoryIdAndDeleted(item.getToIdPublication(), 0);
            if(anphamkhoden.isPresent() && anphamkhodi.isPresent()) {
                if(!rollback) {
                    anphamkhodi.get().setExportQuantity(anphamkhodi.get().getExportQuantity() + anphamkhoden.get().getQuantity());
                } else {
                    anphamkhodi.get().setExportQuantity(anphamkhodi.get().getExportQuantity() - anphamkhoden.get().getQuantity());
                    anphamkhoden.get().setQuantity(0);
                    transferInventoryRepository.save(anphamkhoden.get());

                }
                transferInventoryRepository.save(anphamkhodi.get());

            }
        }
    }

    @Transactional
    public void sendDcTransferNoPersonalizedCard(int dcTransferOrderId) {
        LocalDateTime current = LocalDateTime.now();
        var transferOrder = dcTransferOrderRepository.findByDcTransferOrderID(dcTransferOrderId);
        /// Xử lý hàng hóa điều chuyển trong trường hợp thẻ không cá thể hóa
        List<TransferDCTransferDetail> dcTransferDetailList= dcTransferDetailRepository
                .findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(dcTransferOrderId,GlobalConstant.NOT_DELETE);
        // Lay ra idInventoty (Case the khong ca the hoa luu inventoryId o dang string InventoryIDStr)
        Map<Integer, List<Integer>> result = dcTransferDetailList.stream()
                .collect(Collectors.toMap(
                        TransferDCTransferDetail::getDcTransferDetailsID, // key là b
                        obj -> Arrays.stream(obj.getInventoryIDStr().split(";")) // value là list id
                                .filter(Strings::isNotBlank)
                                .map(pair -> pair.split(":")[0])
                                .filter(Strings::isNotBlank)
                                .map(Integer::parseInt)
                                .collect(Collectors.toList())
                ));
        List<Integer> allIds = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getInventoryIDStr()))
                .flatMap(obj -> Arrays.stream(obj.getInventoryIDStr().split(";"))) // tách từng cặp id:quantity
                .filter(Strings::isNotBlank)
                .map(pair -> pair.split(":")[0])                      // lấy phần id
                .filter(Strings::isNotBlank)
                .map(Integer::parseInt)                               // chuyển sang số nguyên
                .distinct()
                .toList();
        var listIdPartition = ListUtils.partition(allIds, 500);
        // Lay ra Inventory dung su dung tu listId da distinct
        var listInventory = listIdPartition.stream()
                .flatMap(ids ->
                        transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                GlobalConstant.NOT_DELETE, GlobalConstant.INVENTORY_ACTIVE).stream())
                .toList();

        List<TransferInventory> lstInventoryDC = new ArrayList<>();
        Map<Integer,Integer> inventoryIdBiDC = new HashMap<>();
        Map<String,Integer> inventoryCodeBiDC = new HashMap<>();
        /// Xử lý data (Clone data mới đẻ DC và lưu lại SL DC)
        for (TransferDCTransferDetail data : dcTransferDetailList) {
            List<Integer> lstInvId = result.get(data.getDcTransferDetailsID());
            Map<Integer, Integer> idToQuantity = Arrays.stream(data.getInventoryIDStr().split(";"))
                    .map(pair -> pair.split(":"))
                    .collect(Collectors.toMap(
                            arr -> Integer.parseInt(arr[0]),
                            arr -> Integer.parseInt(arr[1])
                    ));
            inventoryCodeBiDC.merge(data.getCommodityCodeL2(), data.getDcQuantityTransfer(),Integer::sum);
            for (var id : lstInvId) {
                var inventory = listInventory.stream().filter(Objects::nonNull).filter(el -> id.equals(el.getInventoryId()))
                        .findFirst().orElse(null);
                if (Objects.nonNull(inventory)) {
                    var quantityTransfer = idToQuantity.getOrDefault(id,BigDecimal.ZERO.intValue());
                    TransferInventory newInventory = new TransferInventory();
                    newInventory.setWareHouseID(data.getToWarehouseID());
                    newInventory.setCommodityTypeCategoryID(inventory.getCommodityTypeCategoryID());
                    Optional<WhCommodityTypeCategoryEntity> whCommodityTypeCategoryEntity = commodityTypeCategoryRepository
                            .findByCommodityTypeCategoryIdAndDeleted(Long.valueOf(inventory.getCommodityTypeCategoryID()), 0);
                    if(whCommodityTypeCategoryEntity.isPresent()){
                        newInventory.setCommodityCodeL1(getL1(whCommodityTypeCategoryEntity.get().getBreadCrumbCode()));
                        newInventory.setCommodityNameL1(getL1(whCommodityTypeCategoryEntity.get().getBreadCrumbName()));
                    }
                    newInventory.setQuantity(quantityTransfer);
                    newInventory.setCommodityCodeL2(inventory.getCommodityCodeL2());
                    newInventory.setCommodityNameL2(inventory.getCommodityNameL2());
                    newInventory.setUnitPrice(inventory.getUnitPrice());
                    newInventory.setInventoryParentId(inventory.getInventoryParentId());
                    newInventory.setActive(0);
                    newInventory.setDeleted(0);
                    newInventory.setExportQuantity(0);
                    newInventory.setNameCardPortal(inventory.getNameCardPortal());
                    if (Objects.nonNull(transferOrder)
                            && GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(transferOrder.getTransferBase())) {
                        // Chỉ lưu khi ĐIỀU CHUYỂN phôi lỗi/hỏng để phục vụ cho ĐIỀU CHUYỂN XUẤT DÙNG phôi lỗi/hỏng
                        newInventory.setTransferBaseError(data.getTransferBaseError());
                    }
                    newInventory.setGoodsReceiptNoteDetailID(inventory.getGoodsReceiptNoteDetailID());
                    newInventory.setCommodityTypeCategoryIDL1(inventory.getCommodityTypeCategoryIDL1());
                    newInventory.setCommodityTypeCategoryIDL2(inventory.getCommodityTypeCategoryIDL2());
                    newInventory.setDcTransferDetailsID(data.getDcTransferDetailsID());
                    newInventory.setCreatedBy(data.getCreatedBy());
                    newInventory.setCreatedDTG(current);
                    newInventory.setInputCode(transferOrder.getCode());
                    lstInventoryDC.add(newInventory);
                    // Luu lai id inInventorybi dieu chuyen cung voi so luong su dung DC
                    inventoryIdBiDC.merge(id, quantityTransfer, Integer::sum);
                }
            }
        }
        /// Đã chuẩn b xong data để lưu :
        // Inventory mới : lstInventoryDC
        // Inventory cũ bị trừ : inventoryIdBiDC (Map<Id, Số lượng bị trừ>)
        //// Check lại số lượng trước khi save vào db - VALIDATE
        var dataInventoryMap = listInventory.stream()
                .filter(Objects::nonNull)
                .filter(inv->Strings.isNotBlank(inv.getCommodityCodeL2()))
                .map(DcTransferMapper.INSTANCE::inventoryToTransferInventoryDTO)
                .collect(Collectors.toMap(TransferInventoryDTO::getCommodityCodeL2, e->e,(e1, e2)-> {
                    e1.setExportQuantity((Objects.nonNull(e1.getExportQuantity())?e1.getExportQuantity():BigDecimal.ZERO.intValue())
                    +(Objects.nonNull(e2.getExportQuantity())?e2.getExportQuantity():BigDecimal.ZERO.intValue()));
                    e1.setQuantity((Objects.nonNull(e1.getQuantity())?e1.getQuantity():BigDecimal.ZERO.intValue())
                            +(Objects.nonNull(e2.getQuantity())?e2.getQuantity():BigDecimal.ZERO.intValue()));
                    return e1;
                }));
        List<TransferInventoryDTO> lstDataInventoryApterMap = new ArrayList<>(dataInventoryMap.values());
        List<String> error = new ArrayList<>();
        for (TransferInventoryDTO dataMap : lstDataInventoryApterMap) {
            var slDieuChuyen = inventoryCodeBiDC.get(dataMap.getCommodityCodeL2());
            var slConLai = (Objects.nonNull(dataMap.getQuantity()) ? dataMap.getQuantity():BigDecimal.ZERO.intValue())
                    - (Objects.nonNull(dataMap.getExportQuantity())?dataMap.getExportQuantity():BigDecimal.ZERO.intValue());
            if (slDieuChuyen > slConLai) {
                error.add("Hàng hóa " + dataMap.getCommodityNameL2() + " chỉ còn lại "
                        + slConLai +" không đủ để diểu chuyển với số lượng " + slDieuChuyen);
            }
        }
        // Nếu bi validate => Trả ra cảnh bao
        if (CollectionUtils.isNotEmpty(error)) {
            throw new ApplicationException(String.join(";\n", error));
        }
        /// Nếu không bị validate => Lưu data DC (Đây là hàng hóa sinh ra sau đều chuyển, chưa active).
        transferInventoryRepository.saveAll(lstInventoryDC);
        /// Sau khi luu inventory moi => Cap nhat id inv moi vao data lenh (Sau khi luu thi lstInventoryDC da co id moi)
        for (TransferDCTransferDetail data : dcTransferDetailList) {
            var listToInventoryId = lstInventoryDC.stream()
                    .filter(el->data.getDcTransferDetailsID().equals(el.getDcTransferDetailsID()))
                    .map(TransferInventory::getInventoryId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(Object::toString)
                    .toList();
            String toInventoryIdStr = String.join(";",listToInventoryId);
            data.setToInventoryIDStr(toInventoryIdStr);
        }
        dcTransferDetailRepository.saveAll(dcTransferDetailList);
        /// Kiểm tra và trừ kho những hàng hóa đã đieu chuyển
        List<TransferInventory> lstInventoryBiDC = new ArrayList<>();
        for (TransferInventory inventoryBiDC : listInventory) {
            var soLuongDC = inventoryIdBiDC.getOrDefault(inventoryBiDC.getInventoryId(),BigDecimal.ZERO.intValue());
            inventoryBiDC.setExportQuantity((Objects.nonNull(inventoryBiDC.getExportQuantity())?
                    inventoryBiDC.getExportQuantity():BigDecimal.ZERO.intValue()) + soLuongDC);
            lstInventoryBiDC.add(inventoryBiDC);
        }
        transferInventoryRepository.saveAll(lstInventoryBiDC);
    }

    @Transactional
    public void rollbackExportQuantityWithCommodityCodeNoPersonalizedCard(int dcTransferOrderId) {
        /// Xử lý hàng hóa điều chuyển trong trường hợp thẻ không cá thể hóa
        List<TransferDCTransferDetail> dcTransferDetailList= dcTransferDetailRepository
                .findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(dcTransferOrderId,GlobalConstant.NOT_DELETE);
        /// BUOC 1 : Xử lý hàng hóa mới thêm chưa active
        // Lấy ra inventoryNew
        var listInventoryIdNew = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getToInventoryIDStr()))
                .flatMap(obj -> Arrays.stream(obj.getToInventoryIDStr().split(";"))) // tách từng bộ id
                .filter(Strings::isNotBlank)
                .map(Integer::parseInt)                               // chuyển sang số nguyên
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        var listInventoryIdNewPartition = ListUtils.partition(listInventoryIdNew, 500);
        // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
        var listInventoryNew = listInventoryIdNewPartition.stream()
                .flatMap(ids ->
                        transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                GlobalConstant.NOT_DELETE, GlobalConstant.INVENTORY_INACTIVE).stream())
                .toList();
        if (CollectionUtils.isNotEmpty(listInventoryNew)) {
            listInventoryNew.forEach(el->{
                el.setDeleted(GlobalConstant.IS_DELETE);
            });
            transferInventoryRepository.saveAll(listInventoryNew);
        }
        /// BUOC 2 : Xử lý hàng hóa cũ đã bị trừ (Cộng ngược lại trả hàng hóa về)
        // Lay ra idInventoty (Case the khong ca the hoa luu inventoryId o dang string InventoryIDStr)
        List<Integer> allIdsOld = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getInventoryIDStr()))
                .flatMap(obj -> Arrays.stream(obj.getInventoryIDStr().split(";"))) // tách từng cặp id:quantity
                .filter(Strings::isNotBlank)
                .map(pair -> pair.split(":")[0])                      // lấy phần id
                .filter(Strings::isNotBlank)
                .map(Integer::parseInt)                               // chuyển sang số nguyên
                .distinct()
                .toList();
        List<String> lstStrMappingInvIdAndQuantity = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getInventoryIDStr()))
                .flatMap(obj -> Arrays.stream(obj.getInventoryIDStr().split(";"))) // tách từng cặp id:quantity
                .filter(Strings::isNotBlank)
                .toList();
        var listIdOldPartition = ListUtils.partition(allIdsOld, 500);
        // Lay ra Inventory dung su dung tu listId da distinct
        var listInventoryOld = listIdOldPartition.stream()
                .flatMap(ids ->
                        transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                GlobalConstant.NOT_DELETE, GlobalConstant.INVENTORY_ACTIVE).stream())
                .toList();
        if (CollectionUtils.isNotEmpty(listInventoryOld)) {
            Map<Integer, Integer> mapInvIdAndQuantity = new HashMap<>();
            for (String item : lstStrMappingInvIdAndQuantity) {
                String[] parts = item.split(":");
                if (parts.length == 2) {
                    Integer id = Integer.parseInt(parts[0].trim());
                    Integer quantity = Integer.parseInt(parts[1].trim());

                    mapInvIdAndQuantity.merge(id, quantity, Integer::sum);
                }
            }
            for (TransferInventory inv : listInventoryOld) {
                var slDaDieuChuyen = mapInvIdAndQuantity.getOrDefault(inv.getInventoryId(),BigDecimal.ZERO.intValue());
                inv.setExportQuantity((Objects.nonNull(inv.getExportQuantity())?
                        inv.getExportQuantity():BigDecimal.ZERO.intValue()) - slDaDieuChuyen);
            }
            transferInventoryRepository.saveAll(listInventoryOld);
        }

    }

    private void updateInventoryAndInventoryTagsNoPersonalizedCard(List<TransferDCTransferDetail> dcTransferDetailList) {
        /// Active hàng hóa mới thêm chưa active
        // Lấy ra inventoryNew
        LocalDateTime current = LocalDateTime.now();
        var listInventoryIdNew = dcTransferDetailList.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getToInventoryIDStr()))
                .flatMap(obj -> Arrays.stream(obj.getToInventoryIDStr().split(";"))) // tách từng bộ id
                .map(Integer::parseInt)                               // chuyển sang số nguyên
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CollectionUtils.isNotEmpty(listInventoryIdNew)) {
            var listInventoryIdNewPartition = ListUtils.partition(listInventoryIdNew, 500);
            // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
            var listInventoryNew = listInventoryIdNewPartition.stream()
                    .flatMap(ids ->
                            transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                    0, 0).stream())
                    .toList();
            if (CollectionUtils.isNotEmpty(listInventoryNew)) {
                listInventoryNew.forEach(el->{
                    el.setUpdatedDTG(current);
                    if (Objects.isNull(el.getCreatedDTG())) {
                        el.setCreatedDTG(current);
                    }
                    el.setDeleted(0);
                    el.setActive(1);
                });
                transferInventoryRepository.saveAll(listInventoryNew);
            }
        }
    }


}
