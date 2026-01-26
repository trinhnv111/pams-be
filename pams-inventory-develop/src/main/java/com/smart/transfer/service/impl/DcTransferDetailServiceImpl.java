package com.smart.transfer.service.impl;

import com.smart.client.utils.Const;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.UserUtils;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryAPI;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import com.smart.report.model.response.InventoryReportResponse;
import com.smart.transfer.model.dto.DCInventoryBySupplierResponse;
import com.smart.transfer.model.dto.DCSupplierResponse;
import com.smart.transfer.model.request.DefectiveCardBlankTransferReportRequest;
import com.smart.transfer.model.response.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import jakarta.validation.constraints.NotNull;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.xlsx2pdf.Xlsx2PdfService;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.transfer.entity.*;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.mapper.DcTransferMapper;
import com.smart.transfer.model.dto.DcTransferDetailDTO;
import com.smart.transfer.model.dto.DcTransferDetailsV2DTO;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.service.DcTransferDetailService;
import com.smart.transfer.service.DcTransferDetailsPublicationService;
import com.smart.warehouse.model.request.AttachmentRequest;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DcTransferDetailServiceImpl implements DcTransferDetailService {

    private final DcTransferDetailsPublicationService dcTransferDetailsPublicationService;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    private final DcTransferDetailRepository dcTransferDetailRepository;

    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final TransferInventoryRepository transferInventoryRepository;
    private final TransferInventoryTagRepository transferInventoryTagRepository;
    private final TransferHistoryRepository transferHistoryRepository;
    private final DcTransferWarehouseRepository transferWarehouseRepository;
    private final FileSevices fileSevices;
    private final TransferDetailRepository transferDetailRepository;
    private final List<Integer> allowedStatuses = Arrays.asList(0, 1, 3, 5, 7, 11); ////huydq - SSV - 24/04
    final Xlsx2PdfService xlsx2PdfService;
    private final DcTransferDetailsPublicationRepository dcTransferDetailsPublicationRepository;
    private final UserUtils userUtils;     //huydq - SSV - 21/05
    final TransferCommodityTypeCategoryRepository transferCommodityTypeCategoryRepository;
    final TransferCommonRepository transferCommonRepository;
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final PamsInventoryCommonClient pamsInventoryCommonClient;



    @Override
    @Transactional(rollbackFor = ApplicationException.class,propagation = Propagation.REQUIRED)
    public DcTransferDetailDTO createDcTransferDetail(DcTransferDetailDTO transferDetailDTO) {
        return create(transferDetailDTO);
    }

    @Transactional(rollbackFor = ApplicationException.class, propagation = Propagation.REQUIRED)
    public DcTransferDetailDTO create(DcTransferDetailDTO transferDetailDTO) {
        if (transferDetailDTO.getDcTransferOrderID() == null) {
            throw new ApplicationException("Không được để trống dcTransferOrderID");
        }
        TransferDCTransferOrder dcTransferOrder= dcTransferOrderRepository.findById(transferDetailDTO.getDcTransferOrderID()).orElseThrow();
        if (Objects.equals(dcTransferOrder.getFromWarehouseID(), transferDetailDTO.getToWarehouseID())){
            throw new ApplicationException("Kho chuyển phải khác kho nhận");
        }
        //// Lấy thông tin hàng hóa trong case không cá thể hóa
        String inventoryIDStr = "";
        BigDecimal totalFee = BigDecimal.ZERO;
        if ((Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard())
            && Objects.nonNull(dcTransferOrder.getFromWarehouseID())
                && Strings.isNotBlank(transferDetailDTO.getCommodityCodeL2())) {
            List<InventoryDto.InventoryResponse> lstInventtoryPatitionNCC
                    = transferInventoryRepository
                    .getListInventoryPartitionNCCByCommodityCodeL2In(dcTransferOrder.getFromWarehouseID(),
                            List.of(transferDetailDTO.getCommodityCodeL2()), 0);
            /// map lai với hàng hóa dã trong lệnh để tránh lấy số lượng sai
            var transferDetailUse = dcTransferDetailRepository.findByDcTransferOrderID(dcTransferOrder.getDcTransferOrderID());
            if (CollectionUtils.isNotEmpty(transferDetailUse)) {
                var transferDetailUseByCode = transferDetailUse.stream()
                        .filter(Objects::nonNull)
                        .filter(el-> !el.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID())
                                && el.getDeleted().equals(GlobalConstant.NOT_DELETE))
                        .filter(el->Objects.nonNull(el.getCommodityCodeL2())
                                && el.getCommodityCodeL2().trim().equals(transferDetailDTO.getCommodityCodeL2()))
                        .toList();
                List<String> lstStrMappingInvIdAndQuantity = transferDetailUseByCode.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Strings.isNotBlank(el.getInventoryIDStr()))
                        .flatMap(obj -> Arrays.stream(obj.getInventoryIDStr().split(";"))) // tách từng cặp id:quantity
                        .filter(Strings::isNotBlank)
                        .toList();
                if (CollectionUtils.isNotEmpty(lstStrMappingInvIdAndQuantity)) {
                    Map<Integer, Integer> mapInvIdAndQuantity = new HashMap<>();
                    for (String item : lstStrMappingInvIdAndQuantity) {
                        String[] parts = item.split(":");
                        if (parts.length == 2) {
                            Integer id = Integer.parseInt(parts[0].trim());
                            Integer quantity = Integer.parseInt(parts[1].trim());

                            mapInvIdAndQuantity.merge(id, quantity, Integer::sum);
                        }
                    }
                    for (InventoryDto.InventoryResponse inv : lstInventtoryPatitionNCC) {
                        inv.setTransferInventoryDTO(DcTransferMapper.INSTANCE.inventoryToTransferInventoryDTO(inv.getTransferInventory()));
                        var slDaDieuChuyen = mapInvIdAndQuantity.getOrDefault(inv.getTransferInventoryDTO()
                                .getInventoryId(),BigDecimal.ZERO.intValue());
                        inv.getTransferInventoryDTO().setExportQuantity((Objects.nonNull(inv.getTransferInventoryDTO().getExportQuantity())?
                                inv.getTransferInventoryDTO().getExportQuantity():BigDecimal.ZERO.intValue()) + slDaDieuChuyen);
                    }
                }
            }
            for (InventoryDto.InventoryResponse inv : lstInventtoryPatitionNCC) {
                if (Objects.isNull(inv.getTransferInventoryDTO())) {
                    inv.setTransferInventoryDTO(DcTransferMapper.INSTANCE.inventoryToTransferInventoryDTO(inv.getTransferInventory()));
                }
            }
            if (Objects.nonNull(transferDetailDTO.getSupplierID())) {
                /// Tìm theo NCC đồng thời sort từ cũ nhất đến mới nhất
                List<InventoryDto.InventoryResponse> lstInventoryNCC = new ArrayList<>();
                if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
                    lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                            .filter(el -> Strings.isNotBlank(el.getTransferInventoryDTO().getTransferBaseError()))
                            .filter(el -> el.getTransferInventoryDTO().getTransferBaseError().trim()
                                    .equalsIgnoreCase(transferDetailDTO.getTransferBaseError()))
                            .filter(el -> Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                            .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                            .toList();
                } else {
                    lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                            .filter(el -> Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                            .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                            .toList();
                }
                if (CollectionUtils.isNotEmpty(lstInventoryNCC)) {
                    var quantitySum = lstInventoryNCC.stream()
                            .filter(Objects::nonNull)
                            .map(InventoryDto.InventoryResponse::getTransferInventory)
                            .map(TransferInventory::getQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    var exportQuantitySum = lstInventoryNCC.stream()
                            .filter(Objects::nonNull)
                            .map(InventoryDto.InventoryResponse::getTransferInventory)
                            .map(TransferInventory::getExportQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    transferDetailDTO.setSupplierName(lstInventoryNCC.getFirst().getSupplierName());
                    transferDetailDTO.setQuantity(quantitySum-exportQuantitySum);
                    var quantityRemain = transferDetailDTO.getDcQuantityTransfer();
                    for (var inventory : lstInventoryNCC) {
                        if (quantityRemain > 0) {
                            var quantityInventory = ((Objects.nonNull(inventory.getTransferInventoryDTO().getQuantity()) ?
                                    inventory.getTransferInventoryDTO().getQuantity() : 0)
                                    - (Objects.nonNull(inventory.getTransferInventoryDTO().getExportQuantity()) ?
                                    inventory.getTransferInventoryDTO().getExportQuantity() : 0));
                            if (quantityRemain <= quantityInventory) {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityRemain;
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = 0;
                            } else {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityInventory + ";";
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = quantityRemain - quantityInventory;
                            }
                        } else {
                            break;
                        }
                    }
                } else {
                    throw new ApplicationException("Nhà cung cấp " + transferDetailDTO.getSupplierName()
                    + " không có hàng hóa " + transferDetailDTO.getCommodityNameL2()
                    + " trong kho");
                }
            } else {
                if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
                    throw new ApplicationException("Điều chuyển xuất dùng phôi lỗi hỏng bắt buộc chọn nhà cung cấp");
                }
                /// Sort từ cũ nhất đến mới nhất
                var lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                        .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                        .toList();
                var quantitySum = lstInventtoryPatitionNCC.stream()
                        .filter(Objects::nonNull)
                        .map(InventoryDto.InventoryResponse::getTransferInventory)
                        .map(TransferInventory::getQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                var exportQuantitySum = lstInventtoryPatitionNCC.stream()
                        .filter(Objects::nonNull)
                        .map(InventoryDto.InventoryResponse::getTransferInventory)
                        .map(TransferInventory::getExportQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                transferDetailDTO.setQuantity(quantitySum-exportQuantitySum);
                if (CollectionUtils.isNotEmpty(lstInventoryNCC)) {
                    var quantityRemain = transferDetailDTO.getDcQuantityTransfer();
                    for (var inventory : lstInventoryNCC) {
                        if (quantityRemain > 0) {
                            var quantityInventory = ((Objects.nonNull(inventory.getTransferInventoryDTO().getQuantity()) ?
                                    inventory.getTransferInventoryDTO().getQuantity() : 0)
                                    - (Objects.nonNull(inventory.getTransferInventoryDTO().getExportQuantity()) ?
                                    inventory.getTransferInventoryDTO().getExportQuantity() : 0));
                            if (quantityRemain <= quantityInventory) {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityRemain;
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = 0;
                            } else {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityInventory + ";";
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = quantityRemain - quantityInventory;
                            }
                        } else {
                            break;
                        }
                    }
                }
            }
        }
        checkQuantityCreate(dcTransferOrder,transferDetailDTO, GlobalConstant.TRUE);
        int dcTransferOrderID = transferDetailDTO.getDcTransferOrderID();
        if(transferDetailDTO.getCardPrintingCost() == null){
            transferDetailDTO.setCardPrintingCost(BigInteger.ZERO);
        }

        TransferDCTransferDetail transferDCTransferDetail = DcTransferMapper.INSTANCE.toDCTransferDetail(transferDetailDTO);
        transferDCTransferDetail.setDcTransferOrderID(dcTransferOrderID);
        transferDCTransferDetail.setDeleted(GlobalConstant.NOT_DELETE);
        transferDCTransferDetail.setDcTransferDetailsID(null);
        transferDCTransferDetail.setInventoryID(transferDetailDTO.getInventoryID());
        if ((GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
                || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase()))) {
            if (Strings.isBlank(transferDetailDTO.getTransferBaseError())) {
                throw new ApplicationException("Thiếu thông tin Cơ sở điều chuyển phôi lỗi hỏng");
            } else {
                transferDCTransferDetail.setTransferBaseError(transferDetailDTO.getTransferBaseError());
            }
        } else {
            transferDCTransferDetail.setTransferBaseError(null);
        }
        if (Objects.nonNull(transferDCTransferDetail.getInventoryID()) && Strings.isBlank(inventoryIDStr)) {
            transferDCTransferDetail.setInventoryIDStr(transferDCTransferDetail.getInventoryID().toString());
        } else if (Strings.isNotBlank(inventoryIDStr)) {
            transferDCTransferDetail.setInventoryIDStr(inventoryIDStr);
        }
        transferDCTransferDetail.setInventoryQuantity(transferDetailDTO.getQuantity());
        /// 21/05/2025 Mkhai BEGINNNNNNNNNNNN
        /// Thêm vào để lưu thông tin cấu hình ấn phẩm cho XD
        if(transferDetailDTO.getListCommondityConfigDetail() == null){
            transferDetailDTO.setListCommondityConfigDetail("");
        } else {
            transferDCTransferDetail.setListCommondityConfigDetail(transferDetailDTO.getListCommondityConfigDetail());
        }
        transferDCTransferDetail.setSupplierName(transferDetailDTO.getSupplierName());
        transferDCTransferDetail.setSupplierID(transferDetailDTO.getSupplierID());


        /// 21/05/2025 Mkhai ENDDDDDDDDDDD

        if(dcTransferOrder.getPersonalizedCard()) {
            transferDCTransferDetail.setIsExportTransfer(transferDetailDTO.getIsExportTransfer());
        }
//        transferDCTransferDetail.setCodeIssuingUnits();

        // Mkhai fix bug trường hợp có id thẻ số lượng = 1
        if (transferDetailDTO.getTag() != null){
            transferDCTransferDetail.setTag(transferDetailDTO.getTag());
            transferDCTransferDetail.setDcQuantityTransfer(transferDetailDTO.getDcQuantityTransfer() != null ? transferDetailDTO.getDcQuantityTransfer() : 1);
        }else {
            transferDCTransferDetail.setDcQuantityTransfer(transferDetailDTO.getDcQuantityTransfer());
        }

        if ((Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard())) {
            transferDCTransferDetail.setTotalFee(totalFee);
        } else {
        transferDCTransferDetail.setTotalFee(transferDetailDTO.getTotalFee());
        }
//        transferInventory.ifPresent(inventory -> transferDCTransferDetail.setTotalFee(inventory.getUnitPrice()));
//        if(transferDetailDTO.getTag()!=null) {
//            // fix bug 17/4/2025 (MBBBBBBBBBB) - beginnnnnnnnnnnnnnnnn
//            try {
//
//                Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository
//                        .findByTagAndDeleted(transferDetailDTO.getTag(), GlobalConstant.NOT_DELETE);
//                if (tagOptional.isPresent()) {
//                    TransferInventoryTag tag = tagOptional.get();
//                    if (!tag.getInventoryId().equals(transferDetailDTO.getInventoryID())) {
//                        throw new ApplicationException("ID thẻ đã tồn tại ở kho khác");
//                    }
//                }
//            } catch (NonUniqueResultException | IncorrectResultSizeDataAccessException ex) {
//                throw new ApplicationException("ID thẻ đã tồn tại ở kho khác");
//            }
//            // fix bug 17/4/2025 (MBBBBBBBBBB) - endddđddddddddddd
//
//
//            // Mkhai fix bug 21/05/2025 - beginnnnnnnnnnnnnnnnn
//            try {
//                Optional<TransferDCTransferDetail> found = transferInventoryTagRepository.findByTagAndDeletedInDcTransferDetail(transferDetailDTO.getTag());
//                if (found.isPresent()) {
//                    throw new ApplicationException("ID thẻ đã tồn tại");
//                }
//            } catch (Exception ex) {
//                log.error(ex.getMessage());
//                throw new ApplicationException("ID thẻ đã tồn tại");
//            }
//            // Mkhai fix bug 21/05/2025- enddddddđddđdddddddddd
//
//
//        }


        TransferDCTransferDetail detail = dcTransferDetailRepository.save(transferDCTransferDetail);
        if(detail.getListCommondityConfigDetail() == null) {
            detail.setListCommondityConfigDetail("");
        }
        DcTransferDetailDTO dto= DcTransferMapper.INSTANCE.toDcTransferDetailDTO(detail);


        if (transferDetailDTO.getListPublications() != null
            && !transferDetailDTO.getListPublications().isEmpty()) {
            List<DcTransferDetailsPublicationEntity> res = new ArrayList<>();
            transferDetailDTO.getListPublications().forEach(t -> {
                TransferInventory anphamInventory = transferInventoryRepository
                        .findOldestByCommodityCodeL2AndWareHouseID(t.getCommondityCode52(), dcTransferOrder.getFromWarehouseID());
                if(anphamInventory == null && detail.getIsExportTransfer() != GlobalConstant.NOT_DELETE) {
                    throw new ApplicationException("Không tìm thấy hàng hóa với mã " + t.getCommondityCode52() + " trong kho");
                }
                DcTransferDetailsPublicationEntity entity = new DcTransferDetailsPublicationEntity();
                entity.setIdPublication(anphamInventory == null ? -1 : anphamInventory.getInventoryId());
                entity.setDcTransferDetailsId(detail.getDcTransferDetailsID());
                entity.setCommondityCode52(t.getCommondityCode52());
                entity.setCommondityName52(t.getCommondityName52());
//                entity.setCommonGroupCode(t.getCommonGroupCode());

                entity.setPrice(t.getPrice());
                entity.setRatio(t.getRatio());

                res.add(entity);
            });

            try {
                dcTransferDetailsPublicationRepository.saveAll(res);
            } catch (Exception ex) {
                throw new ApplicationException(ex.getMessage());
            }
        }


//        dcTransferDetailsPublicationService.savePublicationForDetail(
//                transferDetailDTO.getListPublications(),
//                dcTransferOrder.getFromWarehouseID(),
//                detail
//        );

        String text = "Thêm mới chi tiết điều chuyển";
//        if(transferDetailDTO.getScreen().equals(2)) {
//            text = "Chỉnh sửa chi tiết điều chuyển";
//        }
        createTransferHistory(dcTransferOrder.getCode(),text, 1);
        return dto;
    }

    @Override
    @Async
    public void saveListDcTransferDetail(List<DcTransferDetailDTO> dcTransferDetailDTOList, int dcTransferOrderID) {

        List<TransferDCTransferDetail> listSave = DcTransferMapper.INSTANCE.toListDCTransferDetail(dcTransferDetailDTOList);
        for (var entity : listSave) {
            entity.setDcTransferOrderID(dcTransferOrderID);
            entity.setDeleted(GlobalConstant.NOT_DELETE);
        }
        nativeQueryRepository.insertChiTietHangHoaLenhDieuChuyen(listSave);
    }



    @Override
    @Transactional
    public DcTransferDetailDTO updateDcTransferDetail(DcTransferDetailDTO transferDetailDTO) {
        if (transferDetailDTO.getDcTransferDetailsID() == null) {
            throw new ApplicationException("Không được để trống DcTransferDetailsID");
        }

        TransferDCTransferDetail dcTransferDetail = dcTransferDetailRepository.findById(transferDetailDTO.getDcTransferDetailsID()).orElseThrow();
        TransferDCTransferDetail clone = new TransferDCTransferDetail();
        BeanUtils.copyProperties(dcTransferDetail, clone);

        TransferDCTransferOrder dcTransferOrder =  dcTransferOrderRepository.findByDcTransferOrderID(
                dcTransferDetail.getDcTransferOrderID());
//        checkQuantityCreate(dcTransferOrder,transferDetailDTO, GlobalConstant.FALSE);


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

        //// Lấy thông tin hàng hóa trong case không cá thể hóa
        String inventoryIDStr = "";
        BigDecimal totalFee = BigDecimal.ZERO;
        if ((Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard())
                && Objects.nonNull(dcTransferOrder.getFromWarehouseID())
                && Strings.isNotBlank(transferDetailDTO.getCommodityCodeL2())) {
            List<InventoryDto.InventoryResponse> lstInventtoryPatitionNCC
                    = transferInventoryRepository
                    .getListInventoryPartitionNCCByCommodityCodeL2In(dcTransferOrder.getFromWarehouseID(),
                            List.of(transferDetailDTO.getCommodityCodeL2()), 0);
            /// map lai với hàng hóa dã trong lệnh để tránh lấy số lượng sai
            var transferDetailUse = dcTransferDetailRepository.findByDcTransferOrderID(dcTransferDetail.getDcTransferOrderID());
            if (CollectionUtils.isNotEmpty(transferDetailUse)) {
                var transferDetailUseByCode = transferDetailUse.stream()
                        .filter(Objects::nonNull)
                        .filter(el-> !el.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID())
                                    && el.getDeleted().equals(GlobalConstant.NOT_DELETE))
                        .filter(el->Objects.nonNull(el.getCommodityCodeL2())
                                && el.getCommodityCodeL2().trim().equals(transferDetailDTO.getCommodityCodeL2()))
                        .toList();
                List<String> lstStrMappingInvIdAndQuantity = transferDetailUseByCode.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Strings.isNotBlank(el.getInventoryIDStr()))
                        .flatMap(obj -> Arrays.stream(obj.getInventoryIDStr().split(";"))) // tách từng cặp id:quantity
                        .filter(Strings::isNotBlank)
                        .toList();
                if (CollectionUtils.isNotEmpty(lstStrMappingInvIdAndQuantity)) {
                    Map<Integer, Integer> mapInvIdAndQuantity = new HashMap<>();
                    for (String item : lstStrMappingInvIdAndQuantity) {
                        String[] parts = item.split(":");
                        if (parts.length == 2) {
                            Integer id = Integer.parseInt(parts[0].trim());
                            Integer quantity = Integer.parseInt(parts[1].trim());

                            mapInvIdAndQuantity.merge(id, quantity, Integer::sum);
                        }
                    }
                    for (InventoryDto.InventoryResponse inv : lstInventtoryPatitionNCC) {
                        inv.setTransferInventoryDTO(DcTransferMapper.INSTANCE.inventoryToTransferInventoryDTO(inv.getTransferInventory()));
                        var slDaDieuChuyen = mapInvIdAndQuantity.getOrDefault(inv.getTransferInventoryDTO()
                                .getInventoryId(),BigDecimal.ZERO.intValue());
                        inv.getTransferInventoryDTO().setExportQuantity((Objects.nonNull(inv.getTransferInventoryDTO().getExportQuantity())?
                                inv.getTransferInventoryDTO().getExportQuantity():BigDecimal.ZERO.intValue()) + slDaDieuChuyen);
                    }
                }
            }
            for (InventoryDto.InventoryResponse inv : lstInventtoryPatitionNCC) {
                if (Objects.isNull(inv.getTransferInventoryDTO())) {
                    inv.setTransferInventoryDTO(DcTransferMapper.INSTANCE.inventoryToTransferInventoryDTO(inv.getTransferInventory()));
                }
            }
            if (Objects.nonNull(transferDetailDTO.getSupplierID())) {
                /// Tìm theo NCC đồng thời sort từ cũ nhất đến mới nhất
                List<InventoryDto.InventoryResponse> lstInventoryNCC = new ArrayList<>();
                if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
                    lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                            .filter(el -> Strings.isNotBlank(el.getTransferInventoryDTO().getTransferBaseError()))
                            .filter(el -> el.getTransferInventoryDTO().getTransferBaseError().trim()
                                    .equalsIgnoreCase(transferDetailDTO.getTransferBaseError()))
                            .filter(el -> Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                            .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                            .toList();
                } else {
                    lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                            .filter(el -> Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                            .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                            .toList();
                }
                if (CollectionUtils.isNotEmpty(lstInventoryNCC)) {
                    var quantitySum = lstInventoryNCC.stream()
                            .filter(Objects::nonNull)
                            .map(InventoryDto.InventoryResponse::getTransferInventory)
                            .map(TransferInventory::getQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    var exportQuantitySum = lstInventoryNCC.stream()
                            .filter(Objects::nonNull)
                            .map(InventoryDto.InventoryResponse::getTransferInventory)
                            .map(TransferInventory::getExportQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    transferDetailDTO.setQuantity(quantitySum-exportQuantitySum);
                    transferDetailDTO.setSupplierName(lstInventoryNCC.getFirst().getSupplierName());
                    var quantityRemain = transferDetailDTO.getDcQuantityTransfer();
                    for (var inventory : lstInventoryNCC) {
                        if (quantityRemain > 0) {
                            var quantityInventory = ((Objects.nonNull(inventory.getTransferInventoryDTO().getQuantity()) ?
                                    inventory.getTransferInventoryDTO().getQuantity() : 0)
                                    - (Objects.nonNull(inventory.getTransferInventoryDTO().getExportQuantity()) ?
                                    inventory.getTransferInventoryDTO().getExportQuantity() : 0));
                            if (quantityRemain <= quantityInventory) {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityRemain;
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = 0;
                            } else {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityInventory + ";";
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = quantityRemain - quantityInventory;
                            }
                        } else {
                            break;
                        }
                    }
                } else {
                    throw new ApplicationException("Nhà cung cấp " + transferDetailDTO.getSupplierName()
                            + " không có hàng hóa " + transferDetailDTO.getCommodityNameL2()
                            + " trong kho");
                }
            } else {
                if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
                    throw new ApplicationException("Điều chuyển xuất dùng phôi lỗi hỏng bắt buộc chọn nhà cung cấp");
                }
                transferDetailDTO.setSupplierName(null);
                /// Sort từ cũ nhất đến mới nhất
                var lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                        .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                        .toList();
                var quantitySum = lstInventoryNCC.stream()
                        .filter(Objects::nonNull)
                        .map(InventoryDto.InventoryResponse::getTransferInventory)
                        .map(TransferInventory::getQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                var exportQuantitySum = lstInventoryNCC.stream()
                        .filter(Objects::nonNull)
                        .map(InventoryDto.InventoryResponse::getTransferInventory)
                        .map(TransferInventory::getExportQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                transferDetailDTO.setQuantity(quantitySum-exportQuantitySum);
                if (CollectionUtils.isNotEmpty(lstInventoryNCC)) {
                    var quantityRemain = transferDetailDTO.getDcQuantityTransfer();
                    for (var inventory : lstInventoryNCC) {
                        if (quantityRemain > 0) {
                            var quantityInventory = ((Objects.nonNull(inventory.getTransferInventoryDTO().getQuantity()) ?
                                    inventory.getTransferInventoryDTO().getQuantity() : 0)
                                    - (Objects.nonNull(inventory.getTransferInventoryDTO().getExportQuantity()) ?
                                    inventory.getTransferInventoryDTO().getExportQuantity() : 0));
                            if (quantityRemain <= quantityInventory) {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityRemain;
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = 0;
                            } else {
                                inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                        + ":" + quantityInventory + ";";
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                        .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                quantityRemain = quantityRemain - quantityInventory;
                            }
                        } else {
                            break;
                        }
                    }
                }
            }
        }

        dcTransferDetail.setUpdatedDTG(LocalDateTime.now());
        if (transferDetailDTO.getToWarehouseID() != null) {
            dcTransferDetail.setToWarehouseID(transferDetailDTO.getToWarehouseID());
        }
        if (transferDetailDTO.getToWarehouseName() != null) {
            dcTransferDetail.setToWarehouseName(transferDetailDTO.getToWarehouseName());
        }
        if (transferDetailDTO.getDcQuantityTransfer() != null) {
            dcTransferDetail.setDcQuantityTransfer(transferDetailDTO.getDcQuantityTransfer());
        }
        if (transferDetailDTO.getContractNo() != null) {
            dcTransferDetail.setContractNo(transferDetailDTO.getContractNo());
        }
        if (transferDetailDTO.getAssignmentCode() != null) {
            dcTransferDetail.setAssignmentCode(transferDetailDTO.getAssignmentCode());
        }
        if (transferDetailDTO.getQuantityAssignment() != null) {
            dcTransferDetail.setQuantityAssignment(transferDetailDTO.getQuantityAssignment());
        }
        if (transferDetailDTO.getLocation() != null) {
            dcTransferDetail.setLocation(transferDetailDTO.getLocation());
        }
        if (transferDetailDTO.getCardPrintingCost() != null) {
            dcTransferDetail.setCardPrintingCost(transferDetailDTO.getCardPrintingCost());
        } else {
            dcTransferDetail.setCardPrintingCost(BigInteger.ZERO);
        }

        if (transferDetailDTO.getUserManual() != null) {
            dcTransferDetail.setUserManual(transferDetailDTO.getUserManual());
        }
        if (transferDetailDTO.getEnvelope() != null) {
            dcTransferDetail.setEnvelope(transferDetailDTO.getEnvelope());
        }
        if (transferDetailDTO.getThermalAndEmbossingRibbons() != null) {
            dcTransferDetail.setThermalAndEmbossingRibbons(transferDetailDTO.getThermalAndEmbossingRibbons());
        }
        if (transferDetailDTO.getEmbossedCVVCardRibbon() != null) {
            dcTransferDetail.setEmbossedCVVCardRibbon(transferDetailDTO.getEmbossedCVVCardRibbon());
        }
        if (transferDetailDTO.getCvvNumberSecurityStamp() != null) {
            dcTransferDetail.setCvvNumberSecurityStamp(transferDetailDTO.getCvvNumberSecurityStamp());
        }
        if (transferDetailDTO.getSeal() != null) {
            dcTransferDetail.setSeal(transferDetailDTO.getSeal());
        }
        if (transferDetailDTO.getPackingBox() != null) {
            dcTransferDetail.setPackingBox(transferDetailDTO.getPackingBox());
        }
        if (transferDetailDTO.getTotalFee() != null) {
            dcTransferDetail.setTotalFee(transferDetailDTO.getTotalFee());
        }
        if (transferDetailDTO.getCommodityNameL2() != null) {
            dcTransferDetail.setCommodityNameL2(transferDetailDTO.getCommodityNameL2());
        }
        if (transferDetailDTO.getCommodityCodeL2() != null) {
            dcTransferDetail.setCommodityCodeL2(transferDetailDTO.getCommodityCodeL2());
        }
        if ((GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
                || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase()))) {
            if (Strings.isBlank(transferDetailDTO.getTransferBaseError())) {
                throw new ApplicationException("Thiếu thông tin Cơ sở điều chuyển phôi lỗi hỏng");
            } else {
                dcTransferDetail.setTransferBaseError(transferDetailDTO.getTransferBaseError());
            }
        } else {
            dcTransferDetail.setTransferBaseError(null);
        }

        dcTransferDetail.setInventoryQuantity(transferDetailDTO.getQuantity());
        if (transferDetailDTO.getInventoryID() != null) {
            dcTransferDetail.setInventoryID(transferDetailDTO.getInventoryID());
            dcTransferDetail.setInventoryIDStr(null);
        } else if (Strings.isNotBlank(inventoryIDStr)) {
            dcTransferDetail.setInventoryIDStr(inventoryIDStr);
            dcTransferDetail.setInventoryID(null);
            dcTransferDetail.setTotalFee(totalFee);
        }
        dcTransferDetail.setSupplierName(transferDetailDTO.getSupplierName());
        dcTransferDetail.setSupplierID(transferDetailDTO.getSupplierID());


        /// 21/05/2025 Mkhai BEGINNNNNNNNNNNN
        /// Thêm vào để lưu thông tin cấu hình ấn phẩm cho XD
        if (transferDetailDTO.getListCommondityConfigDetail() != null) {
            dcTransferDetail.setListCommondityConfigDetail(transferDetailDTO.getListCommondityConfigDetail());
        } else {
            dcTransferDetail.setListCommondityConfigDetail("");

        }
        /// 21/05/2025 Mkhai ENDDDDDDDDDDDD


        if(dcTransferOrder.getPersonalizedCard()) {
            if (transferDetailDTO.getIsExportTransfer() != null) {
                dcTransferDetail.setIsExportTransfer(transferDetailDTO.getIsExportTransfer());
            }
        }

        if(dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {
            Optional<TransferTransferDetail> transferDetail = transferDetailRepository.findById(dcTransferDetail.getTransferDetailsID());
            if(transferDetail.isPresent()) {
                dcTransferDetail.setCodeIssuingUnits(transferDetail.get().getCodeIssuingUnits());
            }
        }

        if (transferDetailDTO.getTag() != null) {
            dcTransferDetail.setTag(transferDetailDTO.getTag());
            if(dcTransferOrder.getPersonalizedCard() && dcTransferOrder.getType().equals(2)) {

            } else {
                dcTransferDetail.setDcQuantityTransfer(1);

            }
            if(transferDetailDTO.getTag()!=null) {


                try {
//                    Optional<TransferDCTransferDetail> found = dcTransferDetailRepository.findByTagAndDeleted(transferDetailDTO.getTag(), 0);
//                    if (found.isPresent()) {
//                        if (!Objects.equals(dcTransferDetail.getDcTransferDetailsID(), found.get().getDcTransferDetailsID())) {
//                            throw new ApplicationException("ID thẻ đã tồn tại");
//                        }
//                    }

                    List<TransferDCTransferDetail> found = dcTransferDetailRepository.findAllByTagAndDeleted(transferDetailDTO.getTag(), 0);
                        if (
                            !found.isEmpty()
                            ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
//                            && !Objects.equals(transferDetailDTO.getCommodityCodeL2(), GlobalConstant.THE_TIEP_QUY)
                            && !finalCodeTiepQuy.contains(transferDetailDTO.getCommodityCodeL2())
                            ///  không cần check trùng - end
                        ) {

                        List<Integer> ids = found.stream().map(TransferDCTransferDetail::getDcTransferDetailsID).toList();

                            if (!ids.contains(dcTransferDetail.getDcTransferDetailsID())) {
                                throw new ApplicationException("ID thẻ đã tồn tại");
                            }
                        }

                } catch (Exception ex) {
                    log.error(ex.getMessage());
                    throw new ApplicationException(ex.getMessage());
                }

                ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
                ///  Vì nếu không check trùng -> thẻ tiếp quỹ nhiêu bản ghi -> là List
                Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository.findFirstByTagAndDeleted(dcTransferDetail.getTag(),GlobalConstant.NOT_DELETE);
//                Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository.findByTagAndDeleted(dcTransferDetail.getTag(),GlobalConstant.NOT_DELETE);
                ///  không cần check trùng - end

                if (
                        tagOptional.isPresent()
                                ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
//                                && !Objects.equals(transferDetailDTO.getCommodityCodeL2(), GlobalConstant.THE_TIEP_QUY)
                                && !finalCodeTiepQuy.contains(transferDetailDTO.getCommodityCodeL2())
                    ///  không cần check trùng - end
                ) {

                    TransferInventoryTag tag = tagOptional.get();
                    if (!tag.getInventoryId().equals(transferDetailDTO.getInventoryID())) {
                        throw new ApplicationException("ID thẻ đã tồn tại ở kho khác");
                    }
                }
            }
        }
        dcTransferDetailRepository.save(dcTransferDetail);
        try {
            checkQuantityCreate(dcTransferOrder,transferDetailDTO, GlobalConstant.FALSE);
        } catch (Exception ex) {
            dcTransferDetailRepository.save(clone);
            throw new ApplicationException(ex.getMessage());
        }

        if(transferDetailDTO.getListPublications() == null) {
            transferDetailDTO.setListPublications(new ArrayList<>());
        }
        List<String> codeL2Public = transferDetailDTO.getListPublications()
                .stream().map(DcTransferDetailsPublicationEntity::getCommondityCode52)
                .toList();

        List<DcTransferDetailsPublicationEntity> listPublic = dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdNative(dcTransferDetail.getDcTransferDetailsID());
//        listPublic.forEach(t -> {
        for(DcTransferDetailsPublicationEntity t : listPublic) {
            TransferInventory anphamInventory = transferInventoryRepository
                    .findOldestByCommodityCodeL2AndWareHouseID(t.getCommondityCode52(), dcTransferOrder.getFromWarehouseID());

            if(anphamInventory == null && dcTransferDetail.getIsExportTransfer() != GlobalConstant.NOT_DELETE) {
                if(codeL2Public.contains(t.getCommondityCode52())) {
                    throw new ApplicationException("Không tìm thấy hàng hóa với mã " + t.getCommondityCode52() + " trong kho");
                } else {
                    dcTransferDetailsPublicationService.updatePublicationForDetail(transferDetailDTO.getListPublications(),dcTransferDetail);

                }

            }
        }

//        if(dcTransferOrder !=null){
//            createTransferHistory(dcTransferOrder.getCode(),"Chỉnh sửa chi tiết điều chuyển", 2);
//        }
        if(dcTransferDetail.getListCommondityConfigDetail() == null) {
            dcTransferDetail.setListCommondityConfigDetail("");
        }
        return DcTransferMapper.INSTANCE.toDcTransferDetailDTO(dcTransferDetail);
    }


    //BUG-C0425-0282
    //huydq - SSV - 24/04 - begin
    @Override
    @Transactional
    public void deleteDcTransferDetail(int dcTransferDetailID) {

        TransferDCTransferDetail dcTransferDetail = dcTransferDetailRepository.findById(dcTransferDetailID).orElseThrow();
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findByDcTransferOrderID(dcTransferDetail.getDcTransferOrderID());
//                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu điều chuyển với ID: " +
//                        dcTransferDetail.getDcTransferOrderID()));
        ///  26/04/2025 mkhai BEGINNNNNNN
        if(dcTransferOrder == null) {
            throw new ApplicationException("Không tìm thấy phiếu điều chuyển với ID: " +
                    dcTransferDetail.getDcTransferOrderID());
        }
        if(dcTransferOrder.getStatus() != 0 && dcTransferOrder.getDeleted() == 1) {
            throw new ApplicationException("Không tìm thấy phiếu điều chuyển với ID: " +
                    dcTransferDetail.getDcTransferOrderID());
        }
        ///  26/04/2025 mkhai ENDDDDDDD

        if (!allowedStatuses.contains(dcTransferOrder.getStatus())) {
            throw new ApplicationException("Phiếu điều chuyển có trạng thái không được phép xóa: " + dcTransferOrder.getStatus());
        }
        dcTransferDetail.setDeleted(GlobalConstant.IS_DELETE);
        dcTransferDetailRepository.save(dcTransferDetail);
        dcTransferDetailsPublicationRepository.deleteAllByDcTransferDetailsId(dcTransferDetail.getDcTransferDetailsID());

    }
    //huydq - SSV - 24/04 - end

    private void createTransferHistory(String code, String description,Integer status) {
        createTransferHistory(code, description,status, transferHistoryRepository);
    }

    static void createTransferHistory(String code, String description,Integer status, TransferHistoryRepository transferHistoryRepository) {
        TransferHistory transferHistory = new TransferHistory();
        transferHistory.setRecordId(code);
        transferHistory.setChangeBy(Utils.currentUserId());
        transferHistory.setChangeDate(LocalDateTime.now());
        transferHistory.setDescription(description);
        transferHistory.setStatus(status);
        transferHistoryRepository.save(transferHistory);
    }
    @Override
    public byte[] exportToExcelForAssignmentCardBranch(Integer dcTransferOrderId) {
        try {
            log.info("Bắt đầu xuất biên bản giao phôi in phần tần ra Excel cho dcTransferOrderId: {}", dcTransferOrderId);
            // Kiểm tra tồn tại của đơn điều chuyển
            TransferDCTransferOrder transferOrder = dcTransferOrderRepository.
                    findByDcTransferOrderIDAndDeleted(dcTransferOrderId,0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + dcTransferOrderId));
            // Lấy dữ liệu từ repository
            List<AssignmentCardBranch> details = dcTransferDetailRepository.findAssignmentCardBranchDetailsByOrderId(dcTransferOrderId);
            if (details.isEmpty()) {
                throw new ApplicationException("Không tìm thấy dữ liệu cho dcTransferOrderId: " + dcTransferOrderId);
            };
            Map<Integer, List<Integer>> result = details.stream()
                    .collect(Collectors.toMap(
                            AssignmentCardBranch::getDcTransferDetailsID, // key là b
                            obj -> Arrays.stream(obj.getInventoryIDStr().split(";")) // value là list id
                                    .filter(Strings::isNotBlank)
                                    .map(pair -> pair.split(":")[0])
                                    .filter(Strings::isNotBlank)
                                    .map(Integer::parseInt)
                                    .collect(Collectors.toList())
                    ));
            List<Integer> allIds = details.stream()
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
            var listInventory = listIdPartition.stream()
                    .flatMap(ids ->
                            transferInventoryRepository.findByInventoryIdInAndDeletedAndActive(ids,
                                    GlobalConstant.NOT_DELETE, GlobalConstant.INVENTORY_ACTIVE).stream())
                    .toList();

            //Map lại đơn giá cho báo cáo
            List<AssignmentCardBranchDto> listDataFilter = new ArrayList<>();
            for (AssignmentCardBranch data : details) {
                List<Integer> lstInvId = result.get(data.getDcTransferDetailsID());
                Map<Integer, Long> idToQuantity = Arrays.stream(data.getInventoryIDStr().split(";"))
                        .map(pair -> pair.split(":"))
                        .collect(Collectors.toMap(
                                arr -> Integer.parseInt(arr[0]),
                                arr -> Long.valueOf(arr[1])
                        ));
                for (var id : lstInvId) {
                    var clone = new AssignmentCardBranchDto(data);
                    var inv = listInventory.stream().filter(Objects::nonNull).filter(el -> id.equals(el.getInventoryId()))
                            .findFirst().orElse(null);
                    if (Objects.nonNull(inv)) {
                        var quantityTransfer = idToQuantity.getOrDefault(id,BigDecimal.ZERO.longValue());
                        clone.setUnitPrice(inv.getUnitPrice());
                        clone.setTotalAmount((Objects.nonNull(clone.getUnitPrice()) ?
                                clone.getUnitPrice() : BigDecimal.ZERO).multiply(
                                Objects.nonNull(clone.getDcQuantityTransfer()) ?
                                        BigDecimal.valueOf(clone.getDcQuantityTransfer()) : BigDecimal.ZERO));
                        clone.setDcQuantityTransfer(quantityTransfer);
                    }
                    listDataFilter.add(clone);
                }
            }
            // Nhóm dữ liệu theo toWarehouseId
            Map<String, List<AssignmentCardBranchDto>> groupedData = listDataFilter.stream()
                    .collect(Collectors.groupingBy(AssignmentCardBranchDto::getWarehouseId));
            log.info("Số lượng toWarehouseId: {}", groupedData.size());
            groupedData.forEach((warehouseId, data) ->
                    log.info("toWarehouseId: {}, toWarehouseName: {}", warehouseId, data.get(0).getWarehouseName()));

            // Lấy ngày hiện tại cho placeholders
            LocalDateTime now = LocalDateTime.now();
            String day = String.valueOf(now.getDayOfMonth());
            String month = String.valueOf(now.getMonthValue());
            String year = String.valueOf(now.getYear());

            // Tạo file Excel từ template
            byte[] excelBytes = generateExcelFromTemplateForAssignmentCardBranch(transferOrder, groupedData, day, month, year);
            String fileName = "Bien_ban_ban_giao_phoi_vat_tu_the_ve_CN_" + transferOrder.getCode() + ".xlsx";
            if(transferOrder.getType() == 1) {
                byte[] pdfBytes;
                try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(excelBytes)) {
                    pdfBytes = xlsx2PdfService.convertV2(excelInputStream);
                }
                saveFile(fileName, GlobalConstant.CONNTENT_TYPE_XLSX, excelBytes, dcTransferOrderId, transferOrder.getCode());
                String fileNamePDF = "Bien_ban_ban_giao_phoi_vat_tu_the_ve_CN_" + transferOrder.getCode() + ".pdf";
                saveFile(fileNamePDF, GlobalConstant.CONNTENT_TYPE_XLSX, pdfBytes, dcTransferOrderId, transferOrder.getCode());
            }


            return excelBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất biên bản giao phôi in phần tần ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất biên bản giao phôi in phần tần ra Excel: " + e.getMessage());
        }
    }

    private void setTextCell(
            Sheet sheet,
            int rowIndex,
            int colIndex,
            String value,
            CellStyle style) {

        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }

        cell.setCellValue(value != null ? value : "");

        if (style != null) {
            cell.setCellStyle(style);
        }
    }


    private byte[] generateExcelFromTemplateForAssignmentCardBranch(TransferDCTransferOrder dctransferOrder,
                                                                    Map<String, List<AssignmentCardBranchDto>> groupedData,
                                                                    String day, String month, String year)
            throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/Bien_ban_ban_giao_phoi_vat_tu_the_ve_CN.xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lưu sheet gốc để sao chép (chưa thay thế placeholder)
            Sheet templateSheet = workbook.getSheetAt(0);
            // Tạo một bản sao "sạch" của sheet gốc để sử dụng cho các sheet mới
            Sheet cleanTemplateSheet = workbook.cloneSheet(0);
            workbook.setSheetName(workbook.getSheetIndex(cleanTemplateSheet), "CleanTemplate");
            workbook.setSheetHidden(workbook.getSheetIndex(cleanTemplateSheet), true); // Ẩn sheet này

            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 11);


            CellStyle numericStyle = workbook.createCellStyle();
            numericStyle.setFont(timesNewRomanFont);
            numericStyle.setBorderTop(BorderStyle.THIN);
            numericStyle.setBorderBottom(BorderStyle.THIN);
            numericStyle.setBorderLeft(BorderStyle.THIN);
            numericStyle.setBorderRight(BorderStyle.THIN);
            numericStyle.setAlignment(HorizontalAlignment.RIGHT);
            numericStyle.setWrapText(true);

            CellStyle leftStyle = workbook.createCellStyle();
            leftStyle.setFont(timesNewRomanFont);
            leftStyle.setBorderTop(BorderStyle.THIN);
            leftStyle.setBorderBottom(BorderStyle.THIN);
            leftStyle.setBorderLeft(BorderStyle.THIN);
            leftStyle.setBorderRight(BorderStyle.THIN);
            leftStyle.setAlignment(HorizontalAlignment.LEFT);
            leftStyle.setWrapText(true);


            CellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setFont(timesNewRomanFont);
            centerStyle.setBorderTop(BorderStyle.THIN);
            centerStyle.setBorderBottom(BorderStyle.THIN);
            centerStyle.setBorderLeft(BorderStyle.THIN);
            centerStyle.setBorderRight(BorderStyle.THIN);
            centerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle bgHeaderStyle = workbook.createCellStyle();
            bgHeaderStyle.setFont(timesNewRomanFont);
            bgHeaderStyle.setBorderTop(BorderStyle.THIN);
            bgHeaderStyle.setBorderBottom(BorderStyle.THIN);
            bgHeaderStyle.setBorderLeft(BorderStyle.THIN);
            bgHeaderStyle.setBorderRight(BorderStyle.THIN);
            bgHeaderStyle.setAlignment(HorizontalAlignment.CENTER);



            Font timesNewRomanFont1 = workbook.createFont();
            timesNewRomanFont1.setFontName("Times New Roman");
            timesNewRomanFont1.setFontHeightInPoints((short) 11);
            timesNewRomanFont1.setBold(true);

            CellStyle leftStyleTNR = workbook.createCellStyle();
            leftStyleTNR.cloneStyleFrom(leftStyle);
            leftStyleTNR.setAlignment(HorizontalAlignment.LEFT);


            CellStyle numericStyleTNR = workbook.createCellStyle();
            numericStyleTNR.cloneStyleFrom(numericStyle); // giữ border, alignment right,...
            numericStyleTNR.setAlignment(HorizontalAlignment.RIGHT);


            CellStyle centerStyleTNR = workbook.createCellStyle();
            centerStyleTNR.cloneStyleFrom(centerStyle);


            // Lặp qua từng nhóm toWarehouseId
            int sheetIndex = 0;
            for (Map.Entry<String, List<AssignmentCardBranchDto>> entry : groupedData.entrySet()) {
                String warehouseId = entry.getKey();
                List<AssignmentCardBranchDto> warehouseData = entry.getValue();


                // Lấy warehouseName từ bản ghi đầu tiên
                String fullWarehouseName = warehouseData.get(0).getWarehouseName();
                String shortWarehouseName = extractShortWarehouseName(fullWarehouseName);
                log.info("toWarehouseId: {}, fullWarehouseName: {}, shortWarehouseName: {}",
                        warehouseId, fullWarehouseName, shortWarehouseName);

                // Tạo sheet mới
                Sheet sheet;
                if (sheetIndex == 0) {
                    sheet = templateSheet;
                    workbook.setSheetName(0, shortWarehouseName); // Đặt tên sheet
                } else {
                    // Sao chép từ bản sao "sạch" của sheet gốc
                    sheet = workbook.cloneSheet(workbook.getSheetIndex(cleanTemplateSheet));
                    workbook.setSheetName(workbook.getSheetIndex(sheet), shortWarehouseName);
                }
                sheetIndex++;
                log.info("Tạo sheet thứ {} với tên: {}", sheetIndex, shortWarehouseName);

                // Tạo placeholder map cho sheet này
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("{warehouseName}", shortWarehouseName);
                placeholders.put("{day}", day);
                placeholders.put("{month}", month);
                placeholders.put("{year}", year);

                // Thay thế các placeholder trong sheet
                replaceAllPlaceholders(sheet, placeholders);
                log.info("Đã thay thế placeholder cho sheet: {}, warehouseName: {}",
                        shortWarehouseName, shortWarehouseName);

                CellStyle boldLeft12 = getCellBoldNoBorder(
                        workbook,
                        HorizontalAlignment.LEFT,
                        false,
                        (short) 12
                );


                //Fill tên người ký bên bàn giao 1
                setTextCell(sheet, 7, 2, dctransferOrder.getFromWarehouseName(), boldLeft12);

                setTextCell(sheet, 8, 2, dctransferOrder.getTransferorFullNameUser(), boldLeft12);

                setTextCell(sheet, 9, 2, dctransferOrder.getTransferorPosition(), boldLeft12);


                //Fill tên người ký bên bàn giao 2
                setTextCell(sheet, 10, 2, dctransferOrder.getTransferorFullNameUser2(), boldLeft12);

                setTextCell(sheet, 11, 2, dctransferOrder.getTransferorPosition2(), boldLeft12);

                //Fill tên người ký bên nhận bàn giao 1
                setTextCell(sheet, 13, 2, dctransferOrder.getTransfereeFullNameUser(), boldLeft12);

                setTextCell(sheet, 14, 2, dctransferOrder.getTransfereePosition(), boldLeft12);

                //Fill tên người ký bên nhận bàn giao 2
                setTextCell(sheet, 15, 2, dctransferOrder.getTransfereeFullNameUser2(), boldLeft12);

                setTextCell(sheet, 16, 2, dctransferOrder.getTransfereePosition2(), boldLeft12);


                // Ghi dữ liệu vào bảng (bắt đầu từ hàng 22)
                int dataStartRow = 22; // Hàng 22 là hàng tiêu đề của bảng
                int rowNum = dataStartRow;
                int stt = 1;
                long totalQuantity = 0;
                BigDecimal totalAmount = BigDecimal.ZERO;

                // Lấy style từ hàng tiêu đề để áp dụng cho dòng tổng
                Row headerRow = sheet.getRow(dataStartRow - 1);
                CellStyle headerStyle = headerRow.getCell(0).getCellStyle();

                DecimalFormat formatter = new DecimalFormat("#,###");

                // Ghi dữ liệu chi tiết
                for (AssignmentCardBranchDto item : warehouseData) {
                    Row row = sheet.getRow(rowNum);
                    if (row == null) {
                        row = sheet.createRow(rowNum);
                    }
                    if (row.getHeightInPoints() < 20f) {
                        row.setHeightInPoints(20f);
                    }

                    // Cột 0 - STT
                    Cell cell0 = row.createCell(0);
                    cell0.setCellValue(stt++);
                    cell0.setCellStyle(centerStyleTNR);

                    // Cột 1,2,3,4 - text
                    Cell cell1 = row.createCell(1);
                    cell1.setCellValue(item.getNameL1());
                    cell1.setCellStyle(leftStyleTNR);

                    Cell cell2 = row.createCell(2);
                    cell2.setCellValue(item.getCardGroup());
                    cell2.setCellStyle(leftStyleTNR);

                    Cell cell3 = row.createCell(3);
                    cell3.setCellValue(item.getNameL2());
                    cell3.setCellStyle(leftStyleTNR);

                    Cell cell4 = row.createCell(4);
                    cell4.setCellValue(item.getUnit());
                    cell4.setCellStyle(leftStyleTNR);

                    // Cột 5 - số lượng (text có dấu phẩy)
                    Cell cell5 = row.createCell(5);
                    String formattedQty = formatter.format(item.getDcQuantityTransfer());
                    cell5.setCellValue(formattedQty);
                    cell5.setCellStyle(leftStyleTNR);

                    // Cột 6 - đơn giá
                    Cell cell6 = row.createCell(6);
                    String unitPriceStr = formatter.format(item.getUnitPrice().doubleValue());
                    cell6.setCellValue(unitPriceStr);
                    cell6.setCellStyle(numericStyleTNR);

                    // Cột 7 - thành tiền
                    Cell cell7 = row.createCell(7);
                    String totalAmountStr = formatter.format(item.getTotalAmount().doubleValue());
                    cell7.setCellValue(totalAmountStr);
                    cell7.setCellStyle(numericStyleTNR);

                    totalQuantity += item.getDcQuantityTransfer();
                    totalAmount = totalAmount.add(item.getTotalAmount());

                    rowNum++;
                }

                // Lấy DataFormat từ workbook
                DataFormat dataFormat = workbook.createDataFormat();

                // Style cho chữ "Tổng" căn giữa, giữ style header
                CellStyle totalLabelStyle = workbook.createCellStyle();
                totalLabelStyle.setFont(timesNewRomanFont);
                totalLabelStyle.cloneStyleFrom(headerStyle);
                totalLabelStyle.setAlignment(HorizontalAlignment.CENTER);
                totalLabelStyle.setFont(timesNewRomanFont);

                // Style cho số lượng căn trái với dấu phẩy
                CellStyle totalQuantityStyle = workbook.createCellStyle();

                totalQuantityStyle.cloneStyleFrom(headerStyle);
                totalQuantityStyle.setAlignment(HorizontalAlignment.LEFT);
                totalLabelStyle.setFont(timesNewRomanFont);
                totalQuantityStyle.setDataFormat(dataFormat.getFormat("#,##0"));  // định dạng số nguyên có dấu phẩy

                // Style cho tổng tiền căn phải với dấu phẩy
                CellStyle totalAmountStyle = workbook.createCellStyle();
                totalAmountStyle.cloneStyleFrom(headerStyle);
                totalAmountStyle.setAlignment(HorizontalAlignment.RIGHT);
                totalLabelStyle.setFont(timesNewRomanFont1);
                totalAmountStyle.setDataFormat(dataFormat.getFormat("#,##0"));  // hoặc "#,##0.00" nếu cần phần thập phân

                // Tạo dòng tổng
                Row totalRow = sheet.createRow(rowNum);

                // Ô "Tổng"
                Cell totalCell = totalRow.createCell(1);
                totalCell.setCellValue("Tổng");
                totalCell.setCellStyle(totalLabelStyle);

                // Ô tổng số lượng (số), căn trái và định dạng dấu phẩy
                Cell totalQuantityCell = totalRow.createCell(5);
                totalQuantityCell.setCellValue(totalQuantity);  // đặt giá trị số nguyên
                totalQuantityCell.setCellStyle(totalQuantityStyle);

                // Ô tổng tiền (double), căn phải và định dạng dấu phẩy
                Cell totalAmountCell = totalRow.createCell(7);
                totalAmountCell.setCellValue(totalAmount.doubleValue());
                totalAmountCell.setCellStyle(totalAmountStyle);

                // Áp style border cho các ô còn lại trong dòng tổng (nếu cần)
                for (int i = 0; i < 8; i++) {
                    if (i == 1 || i == 5 || i == 7) continue; // bỏ qua các ô đã set style đặc biệt

                    Cell cell = totalRow.getCell(i);
                    if (cell == null) {
                        cell = totalRow.createCell(i);
                    }
                    cell.setCellStyle(headerStyle);
                }



            }

            // Xóa sheet "CleanTemplate" sau khi sử dụng xong
            int cleanTemplateIndex = workbook.getSheetIndex("CleanTemplate");
            if (cleanTemplateIndex != -1) {
                workbook.removeSheetAt(cleanTemplateIndex);
                log.info("Đã xóa sheet CleanTemplate");
            }

            // Ghi workbook ra byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new IOException("Lỗi khi tạo file Excel từ template: " + e.getMessage(), e);
        }
    }
    @Override
    public byte[] exportToExcelForMaterialTransferReceipt(Integer dcTransferOrderId) {
        try {
            log.info("Bắt đầu xuất phiếu in gửi vật tư ra Excel cho dcTransferOrderId: {}", dcTransferOrderId);
            // Kiểm tra tồn tại của đơn điều chuyển
            TransferDCTransferOrder transferOrder = dcTransferOrderRepository.
                    findByDcTransferOrderIDAndDeleted(dcTransferOrderId,0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + dcTransferOrderId));
            // Lấy dữ liệu MaterialTransferReceipt (bao gồm thông tin người gửi và người nhận)
            List<MaterialTransferReceipt> receiptData = dcTransferDetailRepository.findMaterialTransferReceiptByOrderId(dcTransferOrderId);
            if (receiptData.isEmpty()) {
                throw new ApplicationException("Không tìm thấy dữ liệu phiếu in cho dcTransferOrderId: " + dcTransferOrderId);
            }

            // Lấy ngày hiện tại cho placeholders
            LocalDateTime now = LocalDateTime.now();
            String day = String.valueOf(now.getDayOfMonth());
            String month = String.valueOf(now.getMonthValue());
            String year = String.valueOf(now.getYear());

            // Tạo file Excel từ template
            byte[] excelBytes = generateExcelFromTemplateForMaterialTransferReceipt(receiptData, day, month, year);
            String fileName = "Phieu_In_gui_vat_tu_(2.2)_" + transferOrder.getCode() + ".xlsx";
            saveFile(fileName, GlobalConstant.CONNTENT_TYPE_XLSX, excelBytes, dcTransferOrderId, transferOrder.getCode());
            return excelBytes;
        } catch (Exception e) {
            log.error("Lỗi khi xuất phiếu in gửi vật tư ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất phiếu in gửi vật tư ra Excel: " + e.getMessage());
        }
    }

    private String getUniqueSheetName(Workbook workbook, String baseName) {
        String name = baseName;
        int index = 1;

        while (workbook.getSheet(name) != null) {
            name = baseName + " (" + index + ")";
            index++;
        }

        return name;
    }

    private byte[] generateExcelFromTemplateForMaterialTransferReceipt(List<MaterialTransferReceipt> receiptData,
                                                                       String day, String month, String year) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/Phieu_In_gui_vat_tu_(2.2).xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lưu sheet gốc để sao chép
            Sheet templateSheet = workbook.getSheetAt(0);
            Sheet cleanTemplateSheet = workbook.cloneSheet(0);
            workbook.setSheetName(workbook.getSheetIndex(cleanTemplateSheet), "CleanTemplate");
            workbook.setSheetHidden(workbook.getSheetIndex(cleanTemplateSheet), true);

            // Lặp qua từng MaterialTransferReceipt (mỗi bản ghi tương ứng với một ToWarehouseID)
            int sheetIndex = 0;
            for (MaterialTransferReceipt receipt : receiptData) {
                String fullWarehouseName = receipt.getWarehouseName();
                String shortWarehouseName = extractShortWarehouseName(fullWarehouseName);
                log.info("toWarehouseName: {}, shortWarehouseName: {}", fullWarehouseName, shortWarehouseName);

                // Tạo sheet mới
                Sheet sheet;
                if (sheetIndex == 0) {
                    sheet = templateSheet;
                    workbook.setSheetName(0, shortWarehouseName);
                } else {
                    sheet = workbook.cloneSheet(workbook.getSheetIndex(cleanTemplateSheet));
//                    workbook.setSheetName(workbook.getSheetIndex(sheet), shortWarehouseName);
                    String uniqueName = getUniqueSheetName(workbook, shortWarehouseName);
                    workbook.setSheetName(workbook.getSheetIndex(sheet), uniqueName);
                }
                sheetIndex++;
                log.info("Tạo sheet thứ {} với tên: {}", sheetIndex, shortWarehouseName);
                AdmEmpDTO sender = userUtils.getUser(Utils.getUserName());

                // Tạo placeholder map cho sheet này
                Map<String, String> placeholders = new HashMap<>();
//                placeholders.put("{CreatedFullName}", receipt.getCreatedFullName() != null ? receipt.getCreatedFullName() : "");
                placeholders.put("{CreatedFullName}", Utils.getUserName());
                placeholders.put("{phoneSender}",sender != null && sender.getMobile() != null ? sender.getMobile() : "");
                placeholders.put("{emailSender}", sender != null && sender.getEmail() != null ? sender.getEmail() : "");

                placeholders.put("{Location}", receipt.getLocation() != null ? receipt.getLocation() : "");
                placeholders.put("{warehouseName}", shortWarehouseName);
                placeholders.put("{day}", day);
                placeholders.put("{month}", month);
                placeholders.put("{year}", year);
                placeholders.put("{receiver}", receipt.getCreatedFullName() != null ? receipt.getCreatedFullName() : "");

                if( receipt.getCreatedFullName() != null) {
                    AdmEmpDTO receiver = userUtils.getUser(Utils.getUserName());
                    placeholders.put("{phoneReceiver}", receiver.getMobile());
                    placeholders.put("{emailReceiver}", receiver.getEmail());

                } else {
                    placeholders.put("{phoneReceiver}", "");
                    placeholders.put("{emailReceiver}", "");
                }





                // Thay thế các placeholder trong sheet
                replaceAllPlaceholders(sheet, placeholders);
                log.info("Đã thay thế placeholder cho sheet: {}, warehouseName: {}",
                        shortWarehouseName, shortWarehouseName);
            }

            // Xóa sheet "CleanTemplate"
            int cleanTemplateIndex = workbook.getSheetIndex("CleanTemplate");
            if (cleanTemplateIndex != -1) {
                workbook.removeSheetAt(cleanTemplateIndex);
                log.info("Đã xóa sheet CleanTemplate");
            }

            // Ghi workbook ra byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new IOException("Lỗi khi tạo file Excel từ template: " + e.getMessage(), e);
        }
    }
    @Override
    public byte[] exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(Integer dcTransferOrderId) {
        try {
            log.info("Bắt đầu xuất phiếu giao chuyển phát vật tư ra Excel cho dcTransferOrderId: {}", dcTransferOrderId);
            // Kiểm tra tồn tại của đơn điều chuyển
            TransferDCTransferOrder transferOrder = dcTransferOrderRepository.
                    findByDcTransferOrderIDAndDeleted(dcTransferOrderId,0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + dcTransferOrderId));
            // Lấy dữ liệu từ repository
            List<CardMaterialDeliveryDispatchDetail> details = dcTransferDetailRepository.findCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId);
            if (details.isEmpty()) {
                throw new ApplicationException("Không tìm thấy dữ liệu cho dcTransferOrderId: " + dcTransferOrderId);
            }

            // Nhóm dữ liệu theo ToWarehouseId
            Map<Integer, List<CardMaterialDeliveryDispatchDetail>> groupedData = details.stream()
                    .collect(Collectors.groupingBy(CardMaterialDeliveryDispatchDetail::getToWarehouseId));
            log.info("Số lượng toWarehouseId: {}", groupedData.size());
            groupedData.forEach((warehouseId, data) ->
                    log.info("toWarehouseId: {}, warehouseName: {}", warehouseId, data.get(0).getWarehouseName()));

            // Lấy ngày hiện tại cho placeholders
            LocalDateTime now = LocalDateTime.now();
            String day = String.valueOf(now.getDayOfMonth());
            String month = String.valueOf(now.getMonthValue());
            String year = String.valueOf(now.getYear());

            byte[] excelBytes = generateExcelFromTemplateForCardMaterialDeliveryDispatch(groupedData, day, month, year);
            String fileName = "In_phieu_giao_chuyen_phat_vat_tu_(2.5)_" + transferOrder.getCode() + ".xlsx";
            saveFile(fileName, GlobalConstant.CONNTENT_TYPE_XLSX, excelBytes, dcTransferOrderId, transferOrder.getCode());
            return excelBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất phiếu giao chuyển phát vật tư ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất phiếu giao chuyển phát vật tư ra Excel: " + e.getMessage());
        }
    }

    private byte[] generateExcelFromTemplateForCardMaterialDeliveryDispatch(Map<Integer, List<CardMaterialDeliveryDispatchDetail>> groupedData,
                                                                            String day, String month, String year) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/In_phieu_giao_chuyen_phat_vat_tu_(2.5).xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 11);

            Font boldTimesNewRoman = workbook.createFont();
            boldTimesNewRoman.setFontName("Times New Roman");
            boldTimesNewRoman.setFontHeightInPoints((short) 11);
            boldTimesNewRoman.setBold(true);

            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);

            // Tạo placeholder map cho ngày
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("{day}/{month}/{year}", day + "/" + month + "/" + year);

            // Thay thế placeholder ngày
            replaceAllPlaceholders(sheet, placeholders);
            log.info("Đã thay thế placeholder ngày: {}/{}/{}", day, month, year);

            // Ghi dữ liệu vào bảng (bắt đầu từ hàng 9)
            int dataStartRow = 9; // Hàng 9 là hàng đầu tiên của bảng
            int rowNum = dataStartRow;
            int stt = 1;

            Row headerRow = sheet.getRow(dataStartRow - 1);
            CellStyle headerStyle = headerRow.getCell(0).getCellStyle();
            headerStyle.setFont(timesNewRomanFont);
            CellStyle noBackgroundStyle = workbook.createCellStyle();
            noBackgroundStyle.cloneStyleFrom(headerStyle);
            // Chèn thêm hàng mới dựa trên số lượng ToWarehouseID
            int numberOfRowsToInsert = groupedData.size() - 1; // Số hàng cần chèn (trừ đi 1 vì hàng 9 đã có sẵn)
            if (numberOfRowsToInsert > 0) {
                sheet.shiftRows(dataStartRow, sheet.getLastRowNum(), numberOfRowsToInsert, true, false);
                log.info("Đã chèn thêm {} hàng mới từ hàng {} để tránh ghi đè", numberOfRowsToInsert, dataStartRow);
            }

            // Lặp qua từng nhóm ToWarehouseId
            for (Map.Entry<Integer, List<CardMaterialDeliveryDispatchDetail>> entry : groupedData.entrySet()) {
                Integer toWarehouseId = entry.getKey();
                List<CardMaterialDeliveryDispatchDetail> warehouseData = entry.getValue();

                // Lấy warehouseName từ bản ghi đầu tiên
                String warehouseName = warehouseData.get(0).getWarehouseName();
                String shortWarehouseName = extractShortWarehouseName(warehouseName);
                log.info("toWarehouseId: {}, warehouseName: {}, shortWarehouseName: {}",
                        toWarehouseId, warehouseName, shortWarehouseName);

                // Tạo hàng mới
                Row row = sheet.getRow(rowNum);
                if (row == null) {
                    row = sheet.createRow(rowNum);
                }

                // Ghi dữ liệu vào các cột
                // Cột A: TT (Số thứ tự)
                Cell cellTT = row.createCell(0);
                cellTT.setCellValue(stt++);
                cellTT.setCellStyle(noBackgroundStyle);

                // Cột B: Chi nhánh nhận (CN. WarehouseName)
                Cell cellBranch = row.createCell(1);
                cellBranch.setCellValue("CN. " + shortWarehouseName);
                cellBranch.setCellStyle(noBackgroundStyle);

                // Cột C: Ngày chuyển ({day}/{month}/{year})
                Cell cellDate = row.createCell(2);
                cellDate.setCellValue(day + "/" + month + "/" + year);
                cellDate.setCellStyle(noBackgroundStyle);

                // Cột D: SL bưu kiện (để trống)
                Cell cellParcelQuantity = row.createCell(3);
                cellParcelQuantity.setCellStyle(noBackgroundStyle);

                // Cột E: SL kiện hàng (để trống)
                Cell cellItemQuantity = row.createCell(4);
                cellItemQuantity.setCellStyle(noBackgroundStyle);

                // Cột F: Tên hàng hóa (DCQuantityTransfer CommodityNameL2, xuống dòng nếu có nhiều hàng hóa)
                Cell cellCommodity = row.createCell(5);
                StringBuilder commodityText = new StringBuilder();
                for (int i = 0; i < warehouseData.size(); i++) {
                    CardMaterialDeliveryDispatchDetail item = warehouseData.get(i);
                    commodityText.append(item.getDCQuantityTransfer()).append(" ").append(item.getCommodityNameL2());
                    if (i < warehouseData.size() - 1) {
                        commodityText.append("\n"); // Xuống dòng nếu không phải hàng hóa cuối cùng
                    }
                }
                cellCommodity.setCellValue(commodityText.toString());
                cellCommodity.setCellStyle(noBackgroundStyle);

                // Bật wrap text cho ô Tên hàng hóa để hiển thị xuống dòng
                CellStyle wrapStyle = workbook.createCellStyle();
                wrapStyle.setFont(timesNewRomanFont);
                wrapStyle.cloneStyleFrom(noBackgroundStyle);
                wrapStyle.setWrapText(true);
                cellCommodity.setCellStyle(wrapStyle);

                rowNum++;
            }

            // Ghi workbook ra byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new IOException("Lỗi khi tạo file Excel từ template: " + e.getMessage(), e);
        }
    }
    private String extractShortWarehouseName(String fullWarehouseName) {
        if (fullWarehouseName == null) {
            return "";
        }

        String shortName = fullWarehouseName;

        // Xử lý prefix "Kho Vật Tư Thẻ_CN. "
        String branchPrefix = "Kho Vật Tư Thẻ_CN. ";
        if (shortName.startsWith(branchPrefix)) {
            shortName = shortName.substring(branchPrefix.length());
            if (shortName.endsWith("_01")) {
                shortName = shortName.substring(0, shortName.length() - 3);
            }
            return shortName;
        }

        // Xử lý prefix "Kho vật tư thẻ_"
        String normalPrefix = "Kho vật tư thẻ_";
        if (shortName.startsWith(normalPrefix)) {
            shortName = shortName.substring(normalPrefix.length());
        }

        // Loại bỏ phần mô tả trong ngoặc (nếu có)
        int bracketIndex = shortName.indexOf(" (");
        if (bracketIndex != -1) {
            shortName = shortName.substring(0, bracketIndex);
        }

        return shortName;
    }

    private void replaceAllPlaceholders(Sheet sheet, Map<String, String> placeholders) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING) {
                    String cellValue = cell.getStringCellValue();
                    for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                        if (cellValue.contains(entry.getKey())) {
                            cellValue = cellValue.replace(entry.getKey(), entry.getValue());
                            cell.setCellValue(cellValue);
                        }
                    }
                }
            }
        }
    }
    //huydq_16_09_25_bg

    private Row cloneRow(Sheet sheet, Row sourceRow, int targetRowIndex) {
        // Dịch chuyển các hàng phía dưới xuống
        sheet.shiftRows(targetRowIndex, sheet.getLastRowNum(), 1);

        // Tạo hàng mới
        Row newRow = sheet.createRow(targetRowIndex);
        newRow.setHeight(sourceRow.getHeight());

        return newRow;
    }

    @Override
    @Transactional
    public byte[] exportToExcelByOrderId(Integer dcTransferOrderId) throws IOException {
        log.info("Bắt đầu xuất phiếu đề nghị xuất phôi ra Excel cho dcTransferOrderId: {}", dcTransferOrderId);

        // Kiểm tra tồn tại của đơn điều chuyển
        TransferDCTransferOrder transferOrder = dcTransferOrderRepository
                .findByDcTransferOrderIDAndDeleted(dcTransferOrderId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + dcTransferOrderId));
        if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferOrder.getTransferBase().trim())) {
            /// Nếu là điều chuyển xuất dùng thì đổi sang hàm khác
            return exportToExcelByOrderIdWithTransferBaseError(dcTransferOrderId, transferOrder.getCode());
        }

        // Lấy số thứ tự (index) từ query
        LocalDate startOfDay = transferOrder.getCreatedDTG().toLocalDate();
        LocalDate endOfDay = startOfDay.plusDays(1).minusDays(1);
        Integer index = dcTransferOrderRepository.countDCTransferOrderByCreatedDTG(startOfDay.atStartOfDay(), endOfDay.atStartOfDay().plusSeconds(86399));
        String indexText = "Lần " + (index != null ? index : 1);

        // Định dạng ngày tháng năm hiện tại
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String currentDate = LocalDate.now().format(dateFormatter); // Ngày hiện tại: 16/09/2025

        // Đọc file template Excel
        ClassPathResource resource = new ClassPathResource("template/export/template_export_card.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);

            // Thay thế placeholder cho index và ngày tháng
            replacePlaceholder(sheet, 7, 2, "{index}", indexText); // Ô C8
            replacePlaceholder(sheet, 7, 3, "{index}", indexText); // Ô D8

            //  CỐ ĐỊNH ĐỘ RỘNG CỘT J 
            sheet.setColumnWidth(9, 20 * 256); // cột J

            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 12);


            CellStyle baseBorderStyle = workbook.createCellStyle();
            baseBorderStyle.setFont(timesNewRomanFont);
            baseBorderStyle.setBorderTop(BorderStyle.THIN);
            baseBorderStyle.setBorderBottom(BorderStyle.THIN);
            baseBorderStyle.setBorderLeft(BorderStyle.THIN);
            baseBorderStyle.setBorderRight(BorderStyle.THIN);
            baseBorderStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle textStyle = workbook.createCellStyle();
            textStyle.cloneStyleFrom(baseBorderStyle);
            textStyle.setAlignment(HorizontalAlignment.LEFT);

            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.cloneStyleFrom(baseBorderStyle);
            dateStyle.setAlignment(HorizontalAlignment.CENTER);

            Row row2 = sheet.getRow(1);
            if (row2 == null) row2 = sheet.createRow(1);
            Cell j2Cell = row2.getCell(9);
            if (j2Cell == null) j2Cell = row2.createCell(9);
            j2Cell.setCellValue("Bảng Kê Ngày:");
            j2Cell.setCellStyle(textStyle);

            Row row3 = sheet.getRow(2);
            if (row3 == null) row3 = sheet.createRow(2);
            Cell j3Cell = row3.getCell(9);
            if (j3Cell == null) j3Cell = row3.createCell(9);
            j3Cell.setCellValue(currentDate);
            j3Cell.setCellStyle(dateStyle);

            Row row4 = sheet.getRow(3);
            if (row4 == null) row4 = sheet.createRow(3);
            Cell j4Cell = row4.getCell(9);
            if (j4Cell == null) j4Cell = row4.createCell(9);
            j4Cell.setCellValue("Giao nhận ngày:");
            j4Cell.setCellStyle(textStyle);

            Row row5 = sheet.getRow(4);
            if (row5 == null) row5 = sheet.createRow(4);
            Cell j5Cell = row5.getCell(9);
            if (j5Cell == null) j5Cell = row5.createCell(9);
            j5Cell.setCellValue(currentDate);
            j5Cell.setCellStyle(dateStyle);

            // Lấy tất cả chi tiết của đơn điều chuyển
            List<TransferDCTransferDetail> details = dcTransferDetailRepository.findByDcTransferOrderIDAndDeleted(dcTransferOrderId, 0);
            if (details.isEmpty()) {
                throw new ApplicationException("Không có dữ liệu để xuất");
            }

            // Lấy tất cả mã code từ details
            List<String> codes = details.stream()
                    .map(TransferDCTransferDetail::getCommodityCodeL2)
                    .filter(code -> code != null && !code.isEmpty())
                    .toList();

            // Tải trước dữ liệu TransferCommodityTypeCategory
            Map<String, TransferCommodityTypeCategory> categoryMap = transferCommodityTypeCategoryRepository
                    .findByCodeInAndDeleted(codes, GlobalConstant.NOT_DELETE)
                    .stream()
                    .collect(Collectors.toMap(TransferCommodityTypeCategory::getCode, category -> category));

            // Lấy tất cả cardGroup từ TransferCommodityTypeCategory
            Set<String> cardGroups = categoryMap.values().stream()
                    .map(TransferCommodityTypeCategory::getCardGroup)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // Tải trước dữ liệu TransferCommon
            Map<String, TransferCommon> commonMap = transferCommonRepository
                    .findByCommonCodeIn(cardGroups)
                    .stream()
                    .collect(Collectors.toMap(TransferCommon::getCommonCode, common -> common));

            // Nhóm chi tiết theo nhóm lớn, danh mục chính, loại thẻ và location
            Map<String, Map<String, Map<String, Map<String, Integer>>>> groupedDetails = new HashMap<>();
            for (TransferDCTransferDetail detail : details) {
                String code = detail.getCommodityCodeL2();
                String location = detail.getLocation() != null ? detail.getLocation().toLowerCase() : "";
                Integer quantity = detail.getDcQuantityTransfer();

                // Kiểm tra dữ liệu hợp lệ
                if (code == null || code.isEmpty() || quantity == null || !isValidLocation(location)) {
                    continue;
                }

                // Lấy thông tin từ categoryMap
                TransferCommodityTypeCategory category = categoryMap.get(code);
                String group = "";
                String categoryName = "";
                String cardType = "";
                if (category != null) {
                    categoryName = category.getProductTypeTE66();
                    cardType = category.getNameCardPortal();
                    String cardGroup = category.getCardGroup();
                    if (cardGroup != null) {
                        TransferCommon common = commonMap.get(cardGroup);
                        if (common != null) {
                            group = common.getCommonName();
                        }
                    }
                }

                groupedDetails.computeIfAbsent(group, k -> new HashMap<>())
                        .computeIfAbsent(categoryName, k -> new HashMap<>())
                        .computeIfAbsent(cardType, k -> new HashMap<>())
                        .merge(location, quantity, Integer::sum);
            }

            //  TẠO CÁC STYLE CHO DATA ROWS
            Font boldFont = workbook.createFont();
            boldFont.setFontName("Times New Roman");
            boldFont.setBold(true);

            Font normalFont = workbook.createFont();
            normalFont.setFontName("Times New Roman");
            normalFont.setBold(false);

            // Style cho nhóm lớn (in đậm, căn giữa)
            CellStyle groupHeaderStyle = workbook.createCellStyle();
            groupHeaderStyle.cloneStyleFrom(baseBorderStyle);
            groupHeaderStyle.setFont(boldFont);
            groupHeaderStyle.setAlignment(HorizontalAlignment.LEFT);


            // Style cho số thứ tự nhóm
            CellStyle groupIndexStyle = workbook.createCellStyle();
            groupIndexStyle.cloneStyleFrom(baseBorderStyle);
            groupIndexStyle.setFont(boldFont);
            groupIndexStyle.setAlignment(HorizontalAlignment.CENTER);

            // Style cho danh mục - text (in đậm, căn trái)
            CellStyle categoryTextStyle = workbook.createCellStyle();
            categoryTextStyle.cloneStyleFrom(baseBorderStyle);
            categoryTextStyle.setFont(boldFont);
            categoryTextStyle.setAlignment(HorizontalAlignment.LEFT);

            // Style cho danh mục - số (in đậm, căn phải)
            CellStyle categoryNumberStyle = workbook.createCellStyle();
            categoryNumberStyle.cloneStyleFrom(baseBorderStyle);
            categoryNumberStyle.setFont(boldFont);
            categoryNumberStyle.setAlignment(HorizontalAlignment.RIGHT);

            // Style cho loại thẻ - text (không in đậm, căn trái)
            CellStyle cardTypeTextStyle = workbook.createCellStyle();
            cardTypeTextStyle.cloneStyleFrom(baseBorderStyle);
            cardTypeTextStyle.setFont(normalFont);
            cardTypeTextStyle.setAlignment(HorizontalAlignment.LEFT);

            // Style cho loại thẻ - số lượng (không in đậm, căn phải)
            CellStyle cardTypeNumberStyle = workbook.createCellStyle();
            cardTypeNumberStyle.cloneStyleFrom(baseBorderStyle);
            cardTypeNumberStyle.setFont(normalFont);
            cardTypeNumberStyle.setAlignment(HorizontalAlignment.RIGHT);

            // Style cho hàng trống
            CellStyle emptyRowStyle = workbook.createCellStyle();
            emptyRowStyle.cloneStyleFrom(baseBorderStyle);

            // Bắt đầu chèn dữ liệu từ hàng 9 (index 8)
            int currentRow = 8; // Hàng 9
            int globalIndex = 1; // Số thứ tự toàn cục

            // Lấy hàng mẫu (hàng 9) để clone
            Row templateRow = sheet.getRow(8);
            if (templateRow == null) {
                throw new ApplicationException("Template không có hàng mẫu để clone tại hàng 9");
            }

            // Tính tổng toàn bộ MB và MK
            int totalMB = 0;
            int totalMK = 0;

            for (Map.Entry<String, Map<String, Map<String, Map<String, Integer>>>> groupEntry : groupedDetails.entrySet()) {
                String group = groupEntry.getKey();
                Map<String, Map<String, Map<String, Integer>>> categories = groupEntry.getValue();

                // Thêm hàng tiêu đề nhóm lớn
                Row groupRow = cloneRow(sheet, templateRow, currentRow++);
                Cell indexCell = groupRow.createCell(0);
                indexCell.setCellValue(globalIndex++);
                indexCell.setCellStyle(groupIndexStyle);

                Cell groupCell = groupRow.createCell(1);
                groupCell.setCellValue("THẺ " + group.toUpperCase());
                groupCell.setCellStyle(groupHeaderStyle);

                // Apply border cho các cell còn lại trong hàng nhóm
                for (int col = 2; col <= 9; col++) {
                    Cell cell = groupRow.createCell(col);
                    cell.setCellStyle(emptyRowStyle);
                }

                for (Map.Entry<String, Map<String, Map<String, Integer>>> categoryEntry : categories.entrySet()) {
                    String category = categoryEntry.getKey();
                    Map<String, Map<String, Integer>> cardTypes = categoryEntry.getValue();

                    //  FIX: KIỂM TRA XEM CÓ CẦN HIỂN THỊ HÀNG CATEGORY KHÔNG
                    boolean skipCategoryRow = category == null || category.trim().isEmpty();

                    int categoryTotalMB = 0;
                    int categoryTotalMK = 0;

                    // Tính tổng cho danh mục
                    for (Map.Entry<String, Map<String, Integer>> cardEntry : cardTypes.entrySet()) {
                        Map<String, Integer> quantities = cardEntry.getValue();
                        categoryTotalMB += quantities.getOrDefault("in ho", 0);
                        categoryTotalMK += quantities.getOrDefault("in outsource", 0);
                    }

                    // Cộng vào tổng toàn bộ
                    totalMB += categoryTotalMB;
                    totalMK += categoryTotalMK;

                    //  CHỈ TẠO HÀNG CATEGORY NẾU KHÔNG SKIP
                    if (!skipCategoryRow) {
                        // Thêm hàng danh mục chính với tổng
                        Row categoryRow = cloneRow(sheet, templateRow, currentRow++);

                        // Tên danh mục - căn trái
                        Cell catCell = categoryRow.createCell(1);
                        catCell.setCellValue(category);
                        catCell.setCellStyle(categoryTextStyle);

                        // Điền tổng vào ô bên cạnh danh mục - căn phải
                        Cell mbCell = categoryRow.createCell(2);
                        mbCell.setCellValue(categoryTotalMB == 0 ? "" : String.valueOf(categoryTotalMB));
                        mbCell.setCellStyle(categoryNumberStyle);

                        Cell mkCell = categoryRow.createCell(3);
                        mkCell.setCellValue(categoryTotalMK == 0 ? "" : String.valueOf(categoryTotalMK));
                        mkCell.setCellStyle(categoryNumberStyle);

                        // Apply border cho các cell còn lại
                        for (int col = 0; col <= 9; col++) {
                            if (col != 1 && col != 2 && col != 3) {
                                Cell cell = categoryRow.createCell(col);
                                cell.setCellStyle(emptyRowStyle);
                            }
                        }
                    }

                    // Thêm các loại thẻ
                    for (Map.Entry<String, Map<String, Integer>> cardEntry : cardTypes.entrySet()) {
                        String cardType = cardEntry.getKey();
                        Map<String, Integer> quantities = cardEntry.getValue();

                        Row row = cloneRow(sheet, templateRow, currentRow++);

                        // Tên loại thẻ - căn trái
                        Cell typeCell = row.createCell(1);
                        typeCell.setCellValue(cardType);
                        typeCell.setCellStyle(cardTypeTextStyle);

                        // Cột C (MB) - căn phải
                        int inHoQuantity = quantities.getOrDefault("in ho", 0);
                        Cell mbDataCell = row.createCell(2);
                        mbDataCell.setCellValue(inHoQuantity == 0 ? "" : String.valueOf(inHoQuantity));
                        mbDataCell.setCellStyle(cardTypeNumberStyle);

                        // Cột D (MK) - căn phải
                        int outsourceQuantity = quantities.getOrDefault("in outsource", 0);
                        Cell mkDataCell = row.createCell(3);
                        mkDataCell.setCellValue(outsourceQuantity == 0 ? "" : String.valueOf(outsourceQuantity));
                        mkDataCell.setCellStyle(cardTypeNumberStyle);

                        // Apply border cho các cell còn lại
                        for (int col = 0; col <= 9; col++) {
                            if (col != 1 && col != 2 && col != 3) {
                                Cell cell = row.createCell(col);
                                cell.setCellStyle(emptyRowStyle);
                            }
                        }
                    }
                }

                // Thêm khoảng cách giữa các nhóm lớn
                Row emptyRow = cloneRow(sheet, templateRow, currentRow++);
                for (int col = 0; col <= 9; col++) {
                    Cell cell = emptyRow.createCell(col);
                    cell.setCellStyle(emptyRowStyle);
                }
            }

            // Tìm và cập nhật hàng "TỔNG"
            boolean totalRowFound = false;
            Row totalRow = null;
            for (int i = currentRow; i <= sheet.getLastRowNum(); i++) {
                totalRow = sheet.getRow(i);
                if (totalRow != null) {
                    Cell cell = totalRow.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (cell.getCellType() == CellType.STRING && "TỔNG".equals(cell.getStringCellValue().trim())) {
                        totalRowFound = true;
                        break;
                    }
                }
            }

            if (!totalRowFound) {
                throw new ApplicationException("Không tìm thấy hàng TỔNG trong template");
            }

            // Cập nhật tổng
            totalRow.createCell(2).setCellValue(totalMB); // Cột C
            totalRow.getCell(2).setCellStyle(categoryNumberStyle);
            totalRow.createCell(3).setCellValue(totalMK); // Cột D
            totalRow.getCell(3).setCellStyle(categoryNumberStyle);

            /// Fill thông tin trình ký
            var indexRowChuKy1 = totalRow.getRowNum() + 7;
            var indexRowChuKy2 = totalRow.getRowNum() + 14;

            //  Style base chữ ký
            CellStyle signBaseStyle = workbook.createCellStyle();
            Font signFont = workbook.createFont();
            signFont.setBold(false);
            signBaseStyle.setFont(signFont);
            signBaseStyle.setAlignment(HorizontalAlignment.CENTER);
            signBaseStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            //  Row chữ ký
            Row rowChuKy1 = sheet.getRow(indexRowChuKy1);
            if (rowChuKy1 == null) {
                rowChuKy1 = sheet.createRow(indexRowChuKy1);
            }

            //  Row phía trên chữ ký (để clear borderBottom)
            Row rowTruocChuKy = sheet.getRow(indexRowChuKy1 - 1);

            //  Duyệt A–J: vừa clear row trên, vừa set style row chữ ký
            for (int col = 0; col <= 9; col++) {

                // 1. CLEAR borderBottom của row phía trên
                if (rowTruocChuKy != null) {
                    Cell cellTruoc = rowTruocChuKy.getCell(col);
                    if (cellTruoc != null) {
                        CellStyle clearStyle = workbook.createCellStyle();
                        clearStyle.cloneStyleFrom(cellTruoc.getCellStyle());
                        clearStyle.setBorderBottom(BorderStyle.NONE);
                        cellTruoc.setCellStyle(clearStyle);
                    }
                }

                //  2. Tạo cell chữ ký
                Cell cell = rowChuKy1.getCell(col);
                if (cell == null) {
                    cell = rowChuKy1.createCell(col);
                }

                CellStyle style = workbook.createCellStyle();
                style.cloneStyleFrom(signBaseStyle);

                // clear toàn bộ border trước
                style.setBorderTop(BorderStyle.NONE);
                style.setBorderBottom(BorderStyle.NONE);
                style.setBorderLeft(BorderStyle.NONE);
                style.setBorderRight(BorderStyle.NONE);

                // chỉ viền ngoài + viền dưới
                if (col == 0) {
                    style.setBorderLeft(BorderStyle.THIN);
                }
                if (col == 9) {
                    style.setBorderRight(BorderStyle.THIN);
                }
                style.setBorderBottom(BorderStyle.THIN);

                cell.setCellStyle(style);
            }

            //  Fill tên người ký

            // Đề nghị xuất phôi
            rowChuKy1.getCell(0).setCellValue(
                    Strings.isNotBlank(transferOrder.getRequestForIssuanceUser())
                            ? transferOrder.getRequestForIssuanceUser()
                            : ""
            );

            // Kiểm soát
            rowChuKy1.getCell(2).setCellValue(
                    Strings.isNotBlank(transferOrder.getControlledByUser())
                            ? transferOrder.getControlledByUser()
                            : ""
            );

            // TP/PP VH&HTKH
            rowChuKy1.getCell(4).setCellValue(
                    Strings.isNotBlank(transferOrder.getDeptManagerOperationsSupportUser())
                            ? transferOrder.getDeptManagerOperationsSupportUser()
                            : ""
            );

            // Bên xuất phôi
            rowChuKy1.getCell(6).setCellValue(
                    Strings.isNotBlank(transferOrder.getIssuingPartyUser())
                            ? transferOrder.getIssuingPartyUser()
                            : ""
            );

            // Bên nhận phôi, bàn giao thẻ
            rowChuKy1.getCell(7).setCellValue(
                    Strings.isNotBlank(transferOrder.getReceivingPartyUser())
                            ? transferOrder.getReceivingPartyUser()
                            : ""
            );

            // TP Nền tảng & Merchant
            rowChuKy1.getCell(9).setCellValue(
                    Strings.isNotBlank(transferOrder.getPlatformMerchantManagerUser())
                            ? transferOrder.getPlatformMerchantManagerUser()
                            : ""
            );


            //  ROW BAN LÃNH ĐẠO
            Row rowChuKy2 = sheet.getRow(indexRowChuKy2);
            if (rowChuKy2 == null) {
                rowChuKy2 = sheet.createRow(indexRowChuKy2);
            }

            //  Row phía trên
            Row rowTruocChuKy2 = sheet.getRow(indexRowChuKy2 - 1);

            //  Duyệt A–J
            for (int col = 0; col <= 9; col++) {

                //  1. Clear borderBottom row phía trên
                if (rowTruocChuKy2 != null) {
                    Cell cellTruoc = rowTruocChuKy2.getCell(col);
                    if (cellTruoc != null) {
                        CellStyle clearStyle = workbook.createCellStyle();
                        clearStyle.cloneStyleFrom(cellTruoc.getCellStyle());
                        clearStyle.setBorderBottom(BorderStyle.NONE);
                        cellTruoc.setCellStyle(clearStyle);
                    }
                }

                //  2. Cell row ban lãnh đạo
                Cell cell = rowChuKy2.getCell(col);
                if (cell == null) {
                    cell = rowChuKy2.createCell(col);
                }

                CellStyle style = workbook.createCellStyle();
                style.cloneStyleFrom(signBaseStyle); // CHỈ font + align

                // clear toàn bộ border
                style.setBorderTop(BorderStyle.NONE);
                style.setBorderBottom(BorderStyle.NONE);
                style.setBorderLeft(BorderStyle.NONE);
                style.setBorderRight(BorderStyle.NONE);

                // viền ngoài
                if (col == 0) {
                    style.setBorderLeft(BorderStyle.THIN);
                }
                if (col == 9) {
                    style.setBorderRight(BorderStyle.THIN);
                }


//                style.setBorderTop(BorderStyle.THIN);
                style.setBorderBottom(BorderStyle.THIN);

                cell.setCellStyle(style);
            }

            //  BAN LÃNH ĐẠO TTDVNH SỐ & THẺ
            rowChuKy2.getCell(0).setCellValue(
                    Strings.isNotBlank(transferOrder.getExecutiveBoardDigitalOpsCardCenterUser())
                            ? transferOrder.getExecutiveBoardDigitalOpsCardCenterUser()
                            : ""
            );
            // Lưu workbook ra mảng byte
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            byte[] excelBytes = outputStream.toByteArray();
            byte[] pdfBytes;
            try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(excelBytes)) {
                pdfBytes = xlsx2PdfService.convert(excelInputStream);
            }
            // Lưu file
            String fileNamePdf = "Đề nghị xuất phôi " + transferOrder.getCode() + ".pdf";
            saveFilePdf(fileNamePdf, GlobalConstant.CONNTENT_TYPE_PDF, pdfBytes, dcTransferOrderId, transferOrder.getCode());
            log.info("Hoàn thành xuất phôi thẻ ra PDF cho dcTransferOrderId: {}", dcTransferOrderId);

            // Lưu file
            String fileName = "Đề nghị xuất phôi " + transferOrder.getCode() + ".xlsx";
            saveFile(fileName, GlobalConstant.CONNTENT_TYPE_XLSX, excelBytes, dcTransferOrderId, transferOrder.getCode());

            log.info("Hoàn thành xuất phôi thẻ ra Excel cho dcTransferOrderId: {}", dcTransferOrderId);
            return pdfBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất phôi thẻ ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }
    //huydq_16_09_25_end



    // Hàm tạo style với viền
    private CellStyle createBorderedStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    // Hàm thay thế placeholder
    private void replacePlaceholder(Sheet sheet, int rowIndex, int colIndex, String placeholder, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        String cellValue = cell.getStringCellValue();
        if (cellValue.contains(placeholder)) {
            cell.setCellValue(cellValue.replace(placeholder, value));
        }
    }

    // Hàm kiểm tra location hợp lệ
    private boolean isValidLocation(String location) {
        return "in ho".equals(location) || "in outsource".equals(location);
    }

    // Hàm clone hàng với viền và căn giữa
    private Row cloneRowWithBorder(Sheet sheet, Row sourceRow, int targetRowIndex, CellStyle borderStyle) {
        // Dịch chuyển các hàng phía dưới xuống
        sheet.shiftRows(targetRowIndex, sheet.getLastRowNum(), 1);

        // Tạo hàng mới tại targetRowIndex
        Row newRow = sheet.createRow(targetRowIndex);
        newRow.setHeight(sourceRow.getHeight());

        // Sao chép định dạng và giá trị từ hàng mẫu, áp dụng viền và căn giữa
        for (int i = 0; i <= 9; i++) {
            Cell sourceCell = sourceRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            Cell newCell = newRow.createCell(i);
            CellStyle newStyle = sheet.getWorkbook().createCellStyle();
            newStyle.cloneStyleFrom(sourceCell.getCellStyle());
            newStyle.cloneStyleFrom(borderStyle); // Áp dụng viền và căn giữa
            newCell.setCellStyle(newStyle);
        }

        return newRow;
    }

    @Override
    public InventoryInforBBBGDto getBBCByGoodsReceiptNoteDetailID(Integer id) {

        return transferInventoryRepository.getBBGAndContractNoAndCreatedDTG(id);
    }


    @Override
    public InventoryInforBBBGDto.IStellaPrice getStellaPrice(Integer wareHouseId) {
        Object[] queryResult = (Object[]) transferInventoryRepository.getStellaPrice(wareHouseId);
        if (queryResult == null || queryResult.length == 0) {
            return new InventoryInforBBBGDto.IStellaPrice(0L, 0L);
        }
        Object[] row = (Object[]) queryResult[0];
        InventoryInforBBBGDto.IStellaPrice dto = new InventoryInforBBBGDto.IStellaPrice();

        dto.setStellaPrice(row[0] != null ? ((Number) row[0]).longValue() : 0L);
        dto.setNotStellaPrice(row[1] != null ? ((Number) row[1]).longValue() : 0L);

        return dto;

    }

    private void saveFile(String fileName, String contentType, byte[] content, long refId, String code) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(fileSave)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.TRANSFER_RECEIPT.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    private void saveFilePdf(String fileName, String contentType, byte[] content, long refId, String code) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_REQUIRED_DOCUMENT)
                .file(fileSave)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.TRANSFER_RECEIPT.getRefType(),
                Status.SYSTEM_FILE, request);
    }

    ///  05/05/2025 Mkhai BEGINNNNNNNN
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DcTransferDetailsV2DTO.saveListResponse createListDcTransferDetail(List<DcTransferDetailDTO> list) {
        DcTransferDetailsV2DTO.saveListResponse res = new DcTransferDetailsV2DTO.saveListResponse();
        if(list == null || list.isEmpty()) {
//            return new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 9999), 0);
            return res;
        }
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findById(list.getFirst().getDcTransferOrderID()).orElseThrow();

        // gom so luong dieu chuyen hang hoa
        Map<String, Integer> mapInventory = list.stream()
                .collect(Collectors.toMap(
                        t -> t.getInventoryID() + "-" + t.getToWarehouseID() + "-" + t.getLocation(),
                        DcTransferDetailDTO::getDcQuantityTransfer,
                        Integer::sum
                ));
        /// B1: clone List
        List<DcTransferDetailDTO> clonedList = new ArrayList<>();
        List<TransferInventory> anPhamList = new ArrayList<>();
        for (DcTransferDetailDTO item : list) {
            DcTransferDetailDTO clone = new DcTransferDetailDTO();
            BeanUtils.copyProperties(item, clone);
            clonedList.add(clone);
        }

        // B2: nhom hang hoa co cung key
        Map<String, DcTransferDetailDTO> groupedMap = new LinkedHashMap<>();
        for (DcTransferDetailDTO item : clonedList) {
            String key = item.getInventoryID() + "-" + item.getToWarehouseID() + "-" + item.getLocation();

            if (groupedMap.containsKey(key)) {
                DcTransferDetailDTO existing = groupedMap.get(key);
                // Tăng quantityAssignment mỗi khi gặp item trùng
                existing.setQuantityAssignment(existing.getQuantityAssignment() + 1);
            } else {
                item.setQuantityAssignment(1); // Lần đầu gặp => số lượng là 1
                groupedMap.put(key, item);
            }
        }
        // Kết quả gom nhóm dcTransferDetailList ( gom lai hang hoa )
        List<DcTransferDetailDTO> groupedList = new ArrayList<>(groupedMap.values());

        //B3: Lap qua hang hoa da gom de luu an pham
        for (DcTransferDetailDTO detail : groupedList) {

            detail.getListPublications().forEach(t -> {
                String key = detail.getToWarehouseID()
                        + "-" + detail.getLocation()
                        + t.getCommondityCode52();

                String keyMap =  detail.getInventoryID() + "-" + detail.getToWarehouseID() + "-" + detail.getLocation();

                /// luu de phuc vu gom an pham
                TransferInventory newInven = new TransferInventory();
                newInven.setCommodityCodeL2(t.getCommondityCode52());
                newInven.setCommodityNameL2(t.getCommondityName52());
                newInven.setInputCode(detail.getLocation()); // luu tam location de gom an pham
                newInven.setWareHouseID(detail.getToWarehouseID()); // luu kho den
                newInven.setUnitPrice(t.getPrice());
//                    newInven.setTotalAmount(t.getRatio()); // luu tam ratio
                newInven.setNameCardPortal(keyMap); // luu tam keymap
                newInven.setCommodityCodeL1(key); // luu tam key
                newInven.setInventoryId(t.getId()); // luu tam id dbList
                BigDecimal existingRatio = t.getRatio() == null ? BigDecimal.ZERO : t.getRatio();
                newInven.setTotalAmount(existingRatio.multiply(BigDecimal.valueOf(mapInventory.get(keyMap)))); // luu tam so luong truoc khi lam tron
                anPhamList.add(newInven);

            });
        }
        // Kết quả gom nhóm an pham ( gom lai hang hoa ) -> lay duoc so luong chua lam tron getTotalAmount()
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



        List<TransferDCTransferDetail> lstSave = new ArrayList<>();
        list.forEach(transferDetailDTO -> {
            if (transferDetailDTO.getDcTransferOrderID() == null) {
                throw new ApplicationException("Không được để trống dcTransferOrderID");
            }
//            if (Objects.equals(dcTransferOrder.getFromWarehouseID(), transferDetailDTO.getToWarehouseID())){
//                throw new ApplicationException("Kho chuyển phải khác kho nhận");
//            }
            int dcTransferOrderID = transferDetailDTO.getDcTransferOrderID();

            TransferDCTransferDetail transferDCTransferDetail = DcTransferMapper.INSTANCE.toDCTransferDetail(transferDetailDTO);
            transferDCTransferDetail.setDcTransferOrderID(dcTransferOrderID);
            transferDCTransferDetail.setDcTransferDetailsID(transferDetailDTO.getDcTransferDetailsID());
            transferDCTransferDetail.setDeleted(GlobalConstant.NOT_DELETE);
            transferDCTransferDetail.setDcTransferDetailsID(null);
            transferDCTransferDetail.setInventoryID(transferDetailDTO.getInventoryID());
            transferDCTransferDetail.setInventoryQuantity(transferDetailDTO.getQuantity());

            /// 21/05/2025 Mkhai BEGINNNNNNNNNNNN
            /// Thêm vào để lưu thông tin cấu hình ấn phẩm cho XD
            if (transferDetailDTO.getListCommondityConfigDetail() != null) {
                transferDCTransferDetail.setListCommondityConfigDetail(transferDetailDTO.getListCommondityConfigDetail());
            } else {
                transferDCTransferDetail.setListCommondityConfigDetail("");

            }

//            transferDCTransferDetail.setListCommondityConfigDetail(transferDetailDTO.getListCommondityConfigDetail());
            /// 21/05/2025 Mkhai ENDDDDDDDDDDD

            if(transferDetailDTO.getListMergeTransferOrderId() != null && !transferDetailDTO.getListMergeTransferOrderId().isEmpty()) {
                String str = String.join(",", transferDetailDTO.getListMergeTransferOrderId());
                transferDCTransferDetail.setListMergeTransferOrderId(str);

            }
            if (transferDetailDTO.getTag() != null){
                transferDCTransferDetail.setTag(transferDetailDTO.getTag());
                transferDCTransferDetail.setDcQuantityTransfer(transferDetailDTO.getDcQuantityTransfer());
            }else {
                transferDCTransferDetail.setDcQuantityTransfer(transferDetailDTO.getDcQuantityTransfer());
            }
            transferDCTransferDetail.setTotalFee(transferDetailDTO.getTotalFee());
            transferDCTransferDetail.setListPublications(transferDetailDTO.getListPublications());
            lstSave.add(transferDCTransferDetail);
        });

        List<TransferDCTransferDetail> detail = dcTransferDetailRepository.saveAll(lstSave);
        res.getListError().addAll(dcTransferDetailsPublicationService.savePublicationForDetail(
                dcTransferOrder.getFromWarehouseID(),
                detail,
                anPhamMap
        ));
        String text = "Thêm mới chi tiết điều chuyển";
        createTransferHistory(dcTransferOrder.getCode(),text, 1);

        Page<TransferDCTransferDetail> page = dcTransferDetailRepository
                .findAllByDcTransferOrderID(dcTransferOrder.getDcTransferOrderID(),"","","",  PageRequest.of(0, 9999));

//        return page;
        res.setData(page);
        return res;
    }
    ///  05/05/2025 Mkhai ENDDDDDDDDD


    @Override
    public List<DcTransferDetailsV2DTO.publicationForDetail> getListPublication(Integer dcTransferDetailsId, Integer wareHouseId, String printLocation)  {

        TransferDCTransferDetail detail = dcTransferDetailRepository.findByDcTransferDetailsIDAndDeleted(dcTransferDetailsId, 0);
        if(detail == null) {
            throw new ApplicationException("Không tìm thấy bản ghi với id " + dcTransferDetailsId);
        }


//        return printMaterialCommodityConfigDetailRepository.findByListPublicForDc(detail.getCommodityCodeL2(), printLocation, dcTransferDetailsId);
        List<Object[]> results = dcTransferDetailsPublicationRepository.findByListPublicForDc(detail.getCommodityCodeL2(), printLocation, dcTransferDetailsId);

        return results.stream().map(obj -> DcTransferDetailsV2DTO.publicationForDetail.builder()
                        .id((Integer) obj[0])
                        .commodityCode((String) obj[1])
                        .commodityCode52((String) obj[2])
                        .ratio((BigDecimal) obj[3])
                        .commonGroupCode((String) obj[4])
                        .commondityConfigCode((String) obj[5])
                        .printLocation((String) obj[6])
                        .unitPrice((BigDecimal) obj[7])
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public DcTransferDetailDTO updateDcTransferDetailCTHType2(DcTransferDetailDTO dto) {
        if (dto.getDcTransferOrderID() == null) {
            throw new ApplicationException("Không được để trống getDcTransferOrderID");
        }

        List<TransferDCTransferDetail> listDetails = dcTransferDetailRepository
                .findAllByTransferOrderIdCTHType2(
                        dto.getDcTransferOrderID(),
                        dto.getToWarehouseID(),
                        dto.getInventoryID(),
                        dto.getLocation(),
                        dto.getCommodityCodeL2()
                );

        listDetails.forEach(detail -> {
            detail.setIsExportTransfer(dto.getIsExportTransfer());
        });

        if (dto.getDcQuantityTransfer() == null) {
            throw new ApplicationException("Số lượng điều chuyển không đuợc để trống");

        }

        int inputQuantity = dto.getDcQuantityTransfer();
        int size = listDetails.size();
        if (inputQuantity < 0 || inputQuantity > size) {
            throw new ApplicationException("Số lượng nhập không hợp lệ");
        }
        // Đếm số lượng hiện tại của dcQuantityTransfer
        long currentSum = listDetails.stream()
                .mapToInt(d -> d.getDcQuantityTransfer() != null ? d.getDcQuantityTransfer() : 0)
                .sum();

        // RESET tất cả về 0
        listDetails.forEach(detail -> {
            detail.setIsExportTransfer(dto.getIsExportTransfer());
            detail.setDcQuantityTransfer(0);
        });

        if (inputQuantity > 0) {
            if (currentSum == 0) {
                // Trường hợp tăng: gán từ đầu → lên
                for (int i = 0; i < inputQuantity; i++) {
                    listDetails.get(i).setDcQuantityTransfer(1);
                }
            } else {
                // Trường hợp giảm: giữ lại đầu tiên, reset phần cuối
                for (int i = 0; i < inputQuantity; i++) {
                    listDetails.get(i).setDcQuantityTransfer(1);
                }
            }
        }

        dcTransferDetailRepository.saveAll(listDetails);
        TransferDCTransferOrder dcTransferOrder =  dcTransferOrderRepository.findByDcTransferOrderID(dto.getDcTransferOrderID());
        dcTransferDetailsPublicationService.updateListDetailPublicationForDetail(
                dto.getListPublications(),
                dcTransferOrder.getFromWarehouseID(),
                listDetails
        );

        DcTransferDetailDTO res = new DcTransferDetailDTO();
        res.setIsExportTransfer(dto.getIsExportTransfer());
        return res;
    }

    @Override
    @Transactional
    public Boolean deleteDcTransferDetailCTHType2(DcTransferDetailDTO dto) {
        if (dto.getDcTransferOrderID() == null) {
            throw new ApplicationException("Không được để trống getDcTransferOrderID");
        }

        List<TransferDCTransferDetail> listDetails = dcTransferDetailRepository
                .findAllByTransferOrderIdCTHType2(
                        dto.getDcTransferOrderID(),
                        dto.getToWarehouseID(),
                        dto.getInventoryID(),
                        dto.getLocation(),
                        dto.getCommodityCodeL2()
                );

        listDetails.forEach(detail -> {
            detail.setDeleted(1);
            dcTransferDetailRepository.save(detail);
        });

        return true;
    }


    @Override
    public List<DcTransferDetailsV2DTO.getListNccResponse> getListNcc(DcTransferDetailsV2DTO.getListNccRequest request) {
        if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(request.getTransferBase())) {
            return dcTransferDetailRepository.getListNccWithTransferBaseError(request);
        } else {
            return dcTransferDetailRepository.getListNcc(request);
        }
    }


    @Override
    public TransferDCTransferDetail getByTag(DcTransferDetailsV2DTO.getByTag request, List<String> codeTiepQuy) {
        DcTransferDetailsV2DTO.getByTagResponse found = dcTransferDetailRepository.getByTag(request);
        if (CollectionUtils.isEmpty(codeTiepQuy)) {
            /// Lay code the tiep quy de check
            var lstTiepQuy = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(GlobalConstant.TIEP_QUY_LIKE,
                    GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                    GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(lstTiepQuy)) {
                codeTiepQuy = lstTiepQuy.stream()
                        .filter(Objects::nonNull)
                        .map(DisposalCommodityTypeCategory::getCode)
                        .filter(Strings::isNotBlank)
                        .distinct().toList();
            }
        }
        List<String> finalCodeTiepQuy = codeTiepQuy;
//        try {
//            found = dcTransferDetailRepository.getByTag(request);
//        } catch (NonUniqueResultException | IncorrectResultSizeDataAccessException ex) {
//            throw new ApplicationException("Có nhiều hơn 1 bản ghi có Id thẻ là " + request.getTag());
//        }
        if(found == null) {
            throw new ApplicationException("Id thẻ " + request.getTag() + " không tồn tại");
        }
        if(found.getDcOrderStatus() != Status.CLOSED.getValue()) {
            throw new ApplicationException("Id thẻ chưa được điều chuyển ");
        }
        if(
            !Objects.equals(found.getDetail().getToWarehouseID(), request.getFromWareHouseId())
            ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
//            && !Objects.equals(found.getDetail().getCommodityCodeL2(), GlobalConstant.THE_TIEP_QUY)
            && !finalCodeTiepQuy.contains(found.getDetail().getCommodityCodeL2())
            ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - end
        ) {

            throw new ApplicationException("Id thẻ " + request.getTag() + " đã tồn tại ở kho khác");

        }



        return found.getDetail();

    }


    private void checkQuantityCreate(
            TransferDCTransferOrder dcTransferOrder,
            DcTransferDetailDTO transferDetailDTO,
            int isCreate
    ) {
        if(dcTransferOrder.getType() == GlobalConstant.TRUE && dcTransferOrder.getPersonalizedCard()) {
            return;
        }
        List<TransferDCTransferDetail> details = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(dcTransferOrder.getDcTransferOrderID(), GlobalConstant.FALSE);


        Integer quantityTransfer = transferDetailDTO.getDcQuantityTransfer() == null ? 0 : transferDetailDTO.getDcQuantityTransfer();
        TransferInventory inv = null;
        TransferInventory invSuplierName = null;

        List<TransferInventory> listIven = transferInventoryRepository.findALlByCommodityCodeL2AndWareHouseIDAndDeletedAndActive(
                transferDetailDTO.getCommodityCodeL2(),
                dcTransferOrder.getFromWarehouseID(),
                GlobalConstant.FALSE,
                GlobalConstant.TRUE

        );
        listIven = listIven.stream()
                .filter(Objects::nonNull)
                .filter(el->((Objects.nonNull(el.getQuantity()) ? el.getQuantity() : 0)
                - (Objects.nonNull(el.getExportQuantity()) ? el.getExportQuantity() : 0))>0)
                .toList();
        // Tổng quantity và ex của iven có trong kho
        var totalQuantityListInven = listIven.stream()
                .filter(t -> t.getQuantity() > t.getExportQuantity())
                .mapToInt(TransferInventory::getQuantity)
                .sum();
        var totalExQuantityListInven = listIven.stream()
                .filter(t -> t.getQuantity() > t.getExportQuantity())
                .mapToInt(TransferInventory::getExportQuantity)
                .sum();

        if(Objects.nonNull(transferDetailDTO.getSupplierID())) {
            List<InventoryDto.InventoryResponse> invenRes = transferInventoryRepository.getListInventoryPartitionNCCByCommodityCodeL2In(
                    dcTransferOrder.getFromWarehouseID(),
                    List.of(transferDetailDTO.getCommodityCodeL2()), 1
            );
            List<TransferInventory> inven = invenRes.stream()
                    .filter(Objects::nonNull)
                    .filter(el->((Objects.nonNull(el.getTransferInventory().getQuantity())
                            ? el.getTransferInventory().getQuantity() : 0)
                            - (Objects.nonNull(el.getTransferInventory().getExportQuantity())
                            ? el.getTransferInventory().getExportQuantity() : 0))>0)
                    .map(InventoryDto.InventoryResponse::getTransferInventory)
                    .toList();
            List<TransferInventory> invenSuplierName = invenRes.stream()
                    .filter(Objects::nonNull)
                    .filter(el-> Objects.nonNull(el.getSupplierID())
                            && el.getSupplierID().equals(transferDetailDTO.getSupplierID()))
                    .map(InventoryDto.InventoryResponse::getTransferInventory)
                    .toList();
            {
                TransferInventory item = invenSuplierName.get(0); // đại diện thôi
                invenSuplierName.forEach(el->{
                    if (Objects.isNull(el.getQuantity())) {
                        el.setQuantity(0);
                    }
                    if (Objects.isNull(el.getExportQuantity())) {
                        el.setExportQuantity(0);
                    }
                });
                invSuplierName = new TransferInventory();
                BeanUtils.copyProperties(item, invSuplierName);
                var total = invenSuplierName.stream()
                        .filter(t -> t.getQuantity() > t.getExportQuantity())
                        .mapToInt(TransferInventory::getQuantity)
                        .sum();
                var totalEx = invenSuplierName.stream()
                        .filter(t -> t.getQuantity() > t.getExportQuantity())
                        .mapToInt(TransferInventory::getExportQuantity)
                        .sum();
                invSuplierName.setQuantity(total);
                invSuplierName.setExportQuantity(totalEx);

                int totalQuantityDetail = details.stream()
                        .filter(detail -> !detail.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID()))
                        .filter(detail ->
                                Objects.equals(detail.getCommodityCodeL2(), transferDetailDTO.getCommodityCodeL2()) &&
                                        Objects.equals(detail.getSupplierID(), transferDetailDTO.getSupplierID())
                        )
                        .mapToInt(detail -> detail.getDcQuantityTransfer() != null ? detail.getDcQuantityTransfer() : 0)
                        .sum();
                if(total - totalEx < totalQuantityDetail + transferDetailDTO.getDcQuantityTransfer()) {
                    throw new ApplicationException("Số lượng điều chuyển không được vượt quá số lượng tồn kho (phải là số nguyên dương)");

                }


            }

            if(!inven.isEmpty()) {
                TransferInventory item = inven.get(0); // đại diện thôi
                inv = new TransferInventory();
                BeanUtils.copyProperties(item, inv);
                var total = inven.stream()
                        .filter(t -> t.getQuantity() > t.getExportQuantity())
                        .mapToInt(TransferInventory::getQuantity)
                        .sum();
                var totalEx = inven.stream()
                        .filter(t -> t.getQuantity() > t.getExportQuantity())
                        .mapToInt(TransferInventory::getExportQuantity)
                        .sum();
                /// tổng của tất cả không kể nhà cung cấp
                inv.setQuantity(total);
                inv.setExportQuantity(totalEx);


                /// tổng số lượng dcTransferDetail cùng mã hàng hoá đã có sẵn trong list ngoại trừ bản ghi hện tại
                int quantityNotContainDto = details.stream()
                        .filter(detail -> !detail.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID()))
                        .filter(detail -> detail.getCommodityCodeL2().equals(transferDetailDTO.getCommodityCodeL2()))
                        .mapToInt(detail -> detail.getDcQuantityTransfer() != null ? detail.getDcQuantityTransfer() : 0)
                        .sum();

                if(quantityNotContainDto + transferDetailDTO.getDcQuantityTransfer() > total - totalEx) {
                    throw new ApplicationException("Số lượng điều chuyển không được vượt quá số lượng tồn kho (phải là số nguyên dương)");
                }


            }
        } else {

            if(!listIven.isEmpty()) {
                TransferInventory item = listIven.get(0); // đại diện thôi
                inv = new TransferInventory();
                BeanUtils.copyProperties(item, inv);

                inv.setQuantity(totalQuantityListInven);
                inv.setExportQuantity(totalExQuantityListInven);
            }
        }
        if(inv == null) {
            return;
        }

        Stream<TransferDCTransferDetail> stream = details.stream()
                .filter(detail -> !detail.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID()))
                .filter(detail -> detail.getCommodityCodeL2().equals(transferDetailDTO.getCommodityCodeL2()));

        if (transferDetailDTO.getSupplierID() != null) {
            stream = stream.filter(detail ->
                    Objects.equals(detail.getCommodityCodeL2(), transferDetailDTO.getCommodityCodeL2()) &&
                            Objects.equals(detail.getSupplierID(), transferDetailDTO.getSupplierID()));
        }
        int totalExportQuantity = stream
                .mapToInt(detail -> detail.getDcQuantityTransfer() != null ? detail.getDcQuantityTransfer() : 0)
                .sum();


//        int totalExportQuantity = details.stream()
//                .filter(detail -> !detail.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID()))
//                .mapToInt(detail -> detail.getDcQuantityTransfer() != null ? detail.getDcQuantityTransfer() : 0)
//                .sum();
        /// Kiểm tra số lượng nhập vào có lớn hơn số tồn không
        if(totalExportQuantity + quantityTransfer > totalQuantityListInven - totalExQuantityListInven ) {
            throw new ApplicationException("Số lượng điều chuyển không được vượt quá số lượng tồn kho (phải là số nguyên dương)");
        }
//        int availableQuantity = inv.getQuantity() - inv.getExportQuantity();
//        if (totalExportQuantity + quantityTransfer > availableQuantity) {
//            throw new ApplicationException("Số lượng điều chuyển không được vượt quá số lượng tồn kho (phải là số nguyên dương)");
//        }

        for (TransferDCTransferDetail detail : details) {
            if (
                    Objects.equals(detail.getCommodityCodeL2(), inv.getCommodityCodeL2())
                            && Objects.equals(detail.getSupplierID(), transferDetailDTO.getSupplierID())
            ) {
                int quantity = inv.getQuantity() - inv.getExportQuantity() - detail.getDcQuantityTransfer() - quantityTransfer;
                if(isCreate == 0) {
                    quantity = inv.getQuantity() - inv.getExportQuantity() - totalExportQuantity - quantityTransfer;

                }
                if (quantity < 0) {
                    throw new ApplicationException("Số lượng điều chuyển không được vượt quá số lượng tồn kho (phải là số nguyên dương)");
                }
            }
        }

    }


    @Value("${custom.opn.dctransfer.stop-step}")
    private boolean stopStep;
    @Override
    public Boolean checkNextStep(Integer hasError,Integer dcTransferOrderId) {
        if (dcTransferOrderId == null) {
            throw new ApplicationException("DcTransferOrder ID không được để trống");
        }


        List<TransferDCTransferDetail> listDetail = dcTransferDetailRepository.findByDcTransferOrderID(dcTransferOrderId);
        boolean isNotCheckAll = listDetail.stream()
                .anyMatch(t -> t.getIsExportTransfer() != null && t.getIsExportTransfer() == 1);

        if (stopStep && hasError.equals(GlobalConstant.TRUE) && isNotCheckAll) {
            return false;
        }
        return true;


    }


    @Override
    public Map<String, List<DcTransferDetailsV2DTO.publicationForDetail>> getMapListPublication(List<Integer> listIds) {
        if(listIds == null || listIds.isEmpty()) {
            return Map.of();
        }
        ///  lấy bản ghi đại diện để lấy transferorder
        TransferDCTransferDetail detail = dcTransferDetailRepository.findByDcTransferDetailsIDAndDeleted(listIds.get(0), GlobalConstant.FALSE);
        if (detail == null) {
            throw new ApplicationException("Không tìm thấy transferOrder");
        }
        TransferDCTransferOrder order = dcTransferOrderRepository.findByDcTransferOrderID(detail.getDcTransferOrderID());
        if (order == null) {
            throw new ApplicationException("Không tìm thấy transferOrder");
        }



        // Lấy danh sách các chi tiết dựa trên listIds
        List<TransferDCTransferDetail> detailList = dcTransferDetailRepository
                .findAllByDcTransferDetailsIDInAndDeleted(listIds, GlobalConstant.FALSE);

        // Chuẩn hóa danh sách key hợp lệ theo format: "commodityCodeL2|printCode|dcTransferDetailsId"
        Set<String> expectedKeys = detailList.stream()
                .map(transferDetail -> {
                    String printCode = transferDetail.getLocation().equalsIgnoreCase("In Outsource")
                            ? "CM019.002"
                            : "CM019.001";
                    return buildKey(printCode, transferDetail.getDcTransferDetailsID());
                })
                .collect(Collectors.toSet());

        // Gọi query 1 lần để lấy toàn bộ dữ liệu cần xử lý
        List<Object[]> rawResults = dcTransferDetailsPublicationRepository.findByMapListPublicForDc(
                detailList.stream()
                        .map(TransferDCTransferDetail::getDcTransferDetailsID)
                        .distinct()
                        .toList()
        );

        // Lọc các bản ghi hợp lệ theo key
        List<Object[]> filteredResults = rawResults.stream()
                .filter(row -> {
                    String commodityCode = (String) row[1];
                    String printLocation = (String) row[6];
                    Integer dcTransferDetailsId = (Integer) row[8];
                    String key = buildKey(printLocation, dcTransferDetailsId);
                    return expectedKeys.contains(key);
                })
                .toList();

        // Chuyển dữ liệu thành Map<String, List<publicationForDetail>>
        return filteredResults.stream()
                .collect(Collectors.groupingBy(
                        row -> {
                            String commodityCode = (String) row[1];
                            String printLocation = (String) row[6];
                            Integer dcTransferDetailsId = (Integer) row[8];
                            return buildKey(printLocation, dcTransferDetailsId);
                        },
                        Collectors.mapping(
                                row -> new DcTransferDetailsV2DTO.publicationForDetail(
                                        (Integer) row[0],            // id
                                        (String) row[1],             // commodityCode
                                        (String) row[2],             // commodityCode52
                                        (BigDecimal) row[3],         // ratio
                                        (String) row[4],             // commonGroupCode
                                        (String) row[5],             // commondityConfigCode
                                        (String) row[6],             // printLocation
                                        (BigDecimal) row[7]             // unitPrice
                                ),
                                Collectors.toList()
                        )
                ));

    }
    private String buildKey(String printCode, Integer detailId) {
        return printCode + "|" + detailId;
    }


    @Transactional(rollbackFor = ApplicationException.class, propagation = Propagation.REQUIRED)
    public List<DcTransferDetailDTO> saveAll(List<DcTransferDetailDTO> list, Integer dcTransferOrderID) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        if (dcTransferOrderID == null) {
            throw new ApplicationException("Không được để trống dcTransferOrderID");
        }
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository
                .findById(dcTransferOrderID)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu điều chuyển"));

        boolean hasNullFromWarehouse = list.stream()
                .anyMatch(item -> item.getToWarehouseID() == null);

        if (hasNullFromWarehouse) {
            throw new ApplicationException("Đơn vị nhận không được để trống");
        }

        boolean hasNullInventory = list.stream()
                .anyMatch(item -> item.getCommodityCodeL2() == null);

        if (hasNullInventory) {
            throw new ApplicationException("Tên hàng hóa không được để trống");
        }

        boolean hasNullQuantity = list.stream()
                .anyMatch(item -> Objects.isNull(item.getDcQuantityTransfer()));

        if (hasNullQuantity) {
            throw new ApplicationException("Số lượng điều chuyển không được để trống");
        }



        List<TransferDCTransferDetail> detailsToSave = new ArrayList<>();
        List<DcTransferDetailsPublicationEntity> publicationsToSave = new ArrayList<>();


        //  lấy các bản ghi cũ cần cập nhật theo ID
        Map<Integer, TransferDCTransferDetail> existingMap = new HashMap<>();
        List<Integer> updateIds = list.stream()
                .map(DcTransferDetailDTO::getDcTransferDetailsID)
                .filter(Objects::nonNull)
                .toList();
        if (!updateIds.isEmpty()) {
            List<TransferDCTransferDetail> existing = dcTransferDetailRepository.findAllByDcTransferDetailsIDInAndDeleted(updateIds, GlobalConstant.FALSE);
            existingMap = existing.stream()
                    .collect(Collectors.toMap(TransferDCTransferDetail::getDcTransferDetailsID, Function.identity()));
        }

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
        if ((Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard())
                && Objects.nonNull(dcTransferOrder.getFromWarehouseID())) {
            var lstCommodityCodeL2 = list.stream()
                    .filter(Objects::nonNull)
                    .map(DcTransferDetailDTO::getCommodityCodeL2)
                    .filter(Strings::isNotBlank)
                    .toList();
            List<InventoryDto.InventoryResponse> lstInventtoryPatitionNCC
                    = transferInventoryRepository
                    .getListInventoryPartitionNCCByCommodityCodeL2In(dcTransferOrder.getFromWarehouseID(),
                            lstCommodityCodeL2, 0);
            for (InventoryDto.InventoryResponse inv : lstInventtoryPatitionNCC) {
                if (Objects.isNull(inv.getTransferInventoryDTO())) {
                    inv.setTransferInventoryDTO(DcTransferMapper.INSTANCE.inventoryToTransferInventoryDTO(inv.getTransferInventory()));
                }
            }
            /// map lai với hàng hóa dã trong lệnh để tránh lấy số lượng sai
            var transferDetailUse = dcTransferDetailRepository.findByDcTransferOrderID(dcTransferOrder.getDcTransferOrderID());
            for (DcTransferDetailDTO transferDetailDTO : list) {
                transferDetailDTO.setInventoryID(null);
                if (CollectionUtils.isNotEmpty(transferDetailUse)) {
                    var transferDetailUseByCode = transferDetailUse.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> !el.getDcTransferDetailsID().equals(transferDetailDTO.getDcTransferDetailsID())
                                    && el.getDeleted().equals(GlobalConstant.NOT_DELETE))
                            .filter(el -> Objects.nonNull(el.getCommodityCodeL2())
                                    && el.getCommodityCodeL2().trim().equals(transferDetailDTO.getCommodityCodeL2()))
                            .toList();
                    List<String> lstStrMappingInvIdAndQuantity = transferDetailUseByCode.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Strings.isNotBlank(el.getInventoryIDStr()))
                            .flatMap(obj -> Arrays.stream(obj.getInventoryIDStr().split(";"))) // tách từng cặp id:quantity
                            .filter(Strings::isNotBlank)
                            .toList();
                    if (CollectionUtils.isNotEmpty(lstStrMappingInvIdAndQuantity)) {
                        Map<Integer, Integer> mapInvIdAndQuantity = new HashMap<>();
                        for (String item : lstStrMappingInvIdAndQuantity) {
                            String[] parts = item.split(":");
                            if (parts.length == 2) {
                                Integer id = Integer.parseInt(parts[0].trim());
                                Integer quantity = Integer.parseInt(parts[1].trim());

                                mapInvIdAndQuantity.merge(id, quantity, Integer::sum);
                            }
                        }
                        for (InventoryDto.InventoryResponse inv : lstInventtoryPatitionNCC) {
                            inv.setTransferInventoryDTO(DcTransferMapper.INSTANCE.inventoryToTransferInventoryDTO(inv.getTransferInventory()));
                            var slDaDieuChuyen = mapInvIdAndQuantity.getOrDefault(inv.getTransferInventoryDTO()
                                    .getInventoryId(), BigDecimal.ZERO.intValue());
                            inv.getTransferInventoryDTO().setExportQuantity((Objects.nonNull(inv.getTransferInventoryDTO().getExportQuantity()) ?
                                    inv.getTransferInventoryDTO().getExportQuantity() : BigDecimal.ZERO.intValue()) + slDaDieuChuyen);
                        }
                    }
                }
                String inventoryIDStr = "";
                BigDecimal totalFee = BigDecimal.ZERO;
                if (Objects.nonNull(transferDetailDTO.getSupplierID())) {
                    List<InventoryDto.InventoryResponse> lstInventoryNCC = new ArrayList<>();
                    if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
                        lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                                .filter(Objects::nonNull)
                                .filter(el->Strings.isNotBlank(el.getTransferInventoryDTO().getCommodityCodeL2())
                                        && el.getTransferInventoryDTO().getCommodityCodeL2()
                                        .trim().equals(transferDetailDTO.getCommodityCodeL2()))
                                .filter(el -> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                                .filter(el -> Strings.isNotBlank(el.getTransferInventoryDTO().getTransferBaseError()))
                                .filter(el -> el.getTransferInventoryDTO().getTransferBaseError().trim()
                                        .equalsIgnoreCase(transferDetailDTO.getTransferBaseError()))
                                .filter(el -> Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                                .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                                .toList();
                    } else {
                        lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                                .filter(Objects::nonNull)
                                .filter(el->Strings.isNotBlank(el.getTransferInventoryDTO().getCommodityCodeL2())
                                        && el.getTransferInventoryDTO().getCommodityCodeL2()
                                        .trim().equals(transferDetailDTO.getCommodityCodeL2()))
                                .filter(el -> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                                .filter(el -> Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                                .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                                .toList();
                    }
                    if (CollectionUtils.isNotEmpty(lstInventoryNCC)) {
                        transferDetailDTO.setSupplierName(lstInventoryNCC.getFirst().getSupplierName());
                        var quantityRemain = transferDetailDTO.getDcQuantityTransfer();
                        for (var inventory : lstInventoryNCC) {
                            if (quantityRemain > 0) {
                                var quantityInventory = ((Objects.nonNull(inventory.getTransferInventoryDTO().getQuantity()) ?
                                        inventory.getTransferInventoryDTO().getQuantity() : 0)
                                        - (Objects.nonNull(inventory.getTransferInventoryDTO().getExportQuantity()) ?
                                        inventory.getTransferInventoryDTO().getExportQuantity() : 0));
                                if (quantityRemain <= quantityInventory) {
                                    inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                            + ":" + quantityRemain;
                                    totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                            .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                    quantityRemain = 0;
                                } else {
                                    inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                            + ":" + quantityInventory + ";";
                                    totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                            .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                    quantityRemain = quantityRemain - quantityInventory;
                                }
                            } else {
                                break;
                            }
                        }
                    }
                } else {
                    if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
                        throw new ApplicationException("Điều chuyển xuất dùng phôi lỗi hỏng bắt buộc chọn nhà cung cấp");
                    }
                    /// Sort từ cũ nhất đến mới nhất
                    var lstInventoryNCC = lstInventtoryPatitionNCC.stream()
                            .filter(Objects::nonNull)
                            .filter(el->Strings.isNotBlank(el.getTransferInventoryDTO().getCommodityCodeL2())
                                    && el.getTransferInventoryDTO().getCommodityCodeL2()
                                    .trim().equals(transferDetailDTO.getCommodityCodeL2()))
                            .filter(el->Objects.nonNull(el.getTransferInventoryDTO().getCreatedDTG()))
                            .sorted(Comparator.comparing(el -> el.getTransferInventoryDTO().getCreatedDTG()))
                            .toList();
                    if (CollectionUtils.isNotEmpty(lstInventoryNCC)) {
                        var quantityRemain = transferDetailDTO.getDcQuantityTransfer();
                        for (var inventory : lstInventoryNCC) {
                            if (quantityRemain > 0) {
                                var quantityInventory = ((Objects.nonNull(inventory.getTransferInventoryDTO().getQuantity()) ?
                                        inventory.getTransferInventoryDTO().getQuantity() : 0)
                                        - (Objects.nonNull(inventory.getTransferInventoryDTO().getExportQuantity()) ?
                                        inventory.getTransferInventoryDTO().getExportQuantity() : 0));
                                if (quantityRemain <= quantityInventory) {
                                    inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                            + ":" + quantityRemain;
                                    totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                            .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                    quantityRemain = 0;
                                } else {
                                    inventoryIDStr += inventory.getTransferInventoryDTO().getInventoryId()
                                            + ":" + quantityInventory + ";";
                                    totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                            .multiply(inventory.getTransferInventoryDTO().getUnitPrice()));
                                    quantityRemain = quantityRemain - quantityInventory;
                                }
                            } else {
                                break;
                            }
                        }
                    }
                }
                transferDetailDTO.setInventoryIDStr(inventoryIDStr);
                transferDetailDTO.setTotalFee(totalFee);
            }
        }
        for (DcTransferDetailDTO dto : list) {
            TransferDCTransferDetail dcTransferDetail;
            boolean isUpdate = dto.getDcTransferDetailsID() != null && existingMap.containsKey(dto.getDcTransferDetailsID());
            if (Objects.equals(dcTransferOrder.getFromWarehouseID(), dto.getToWarehouseID())) {
                throw new ApplicationException("Hàng hóa: " + dto.getCommodityNameL2() + " - Kho chuyển phải khác kho nhận");
            }

            if (isUpdate) {
                ///  nếu là cập nhật
                dcTransferDetail = existingMap.get(dto.getDcTransferDetailsID());
                dcTransferDetail.setUpdatedDTG(LocalDateTime.now());
                Optional.ofNullable(dto.getToWarehouseID()).ifPresent(dcTransferDetail::setToWarehouseID);
                Optional.ofNullable(dto.getToWarehouseName()).ifPresent(dcTransferDetail::setToWarehouseName);
                Optional.ofNullable(dto.getDcQuantityTransfer()).ifPresent(dcTransferDetail::setDcQuantityTransfer);
                Optional.ofNullable(dto.getContractNo()).ifPresent(dcTransferDetail::setContractNo);
                Optional.ofNullable(dto.getAssignmentCode()).ifPresent(dcTransferDetail::setAssignmentCode);
                Optional.ofNullable(dto.getQuantityAssignment()).ifPresent(dcTransferDetail::setQuantityAssignment);
                Optional.ofNullable(dto.getLocation()).ifPresent(dcTransferDetail::setLocation);
//                Optional.ofNullable(dto.getCardPrintingCost()).ifPresent(dcTransferDetail::setCardPrintingCost);
                dcTransferDetail.setCardPrintingCost(
                        Optional.ofNullable(dto.getCardPrintingCost()).orElse(BigInteger.ZERO)
                );
                if ((GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
                        || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase()))) {
                    if (Strings.isBlank(dto.getTransferBaseError())) {
                        throw new ApplicationException("Thiếu thông tin Cơ sở điều chuyển phôi lỗi hỏng");
                    } else {
                        dcTransferDetail.setTransferBaseError(dto.getTransferBaseError());
                    }
                } else {
                    dcTransferDetail.setTransferBaseError(null);
                }
                Optional.ofNullable(dto.getUserManual()).ifPresent(dcTransferDetail::setUserManual);
                Optional.ofNullable(dto.getEnvelope()).ifPresent(dcTransferDetail::setEnvelope);
                Optional.ofNullable(dto.getThermalAndEmbossingRibbons()).ifPresent(dcTransferDetail::setThermalAndEmbossingRibbons);
                Optional.ofNullable(dto.getEmbossedCVVCardRibbon()).ifPresent(dcTransferDetail::setEmbossedCVVCardRibbon);
                Optional.ofNullable(dto.getCvvNumberSecurityStamp()).ifPresent(dcTransferDetail::setCvvNumberSecurityStamp);
                Optional.ofNullable(dto.getSeal()).ifPresent(dcTransferDetail::setSeal);
                Optional.ofNullable(dto.getPackingBox()).ifPresent(dcTransferDetail::setPackingBox);
                Optional.ofNullable(dto.getTotalFee()).ifPresent(dcTransferDetail::setTotalFee);
                Optional.ofNullable(dto.getCommodityNameL2()).ifPresent(dcTransferDetail::setCommodityNameL2);
                Optional.ofNullable(dto.getCommodityCodeL2()).ifPresent(dcTransferDetail::setCommodityCodeL2);
                Optional.ofNullable(dto.getListCommondityConfigDetail()).ifPresent(dcTransferDetail::setListCommondityConfigDetail);
                if ((Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard())){                    dcTransferDetail.setInventoryQuantity(dto.getQuantity());
                    dcTransferDetail.setInventoryIDStr(dto.getInventoryIDStr());
                    dcTransferDetail.setTotalFee(dto.getTotalFee());
                    dcTransferDetail.setInventoryID(null);
                } else {
                    dcTransferDetail.setInventoryID(dto.getInventoryID());
                    dcTransferDetail.setInventoryIDStr(null);
                }
                if (dto.getInventoryID() != null) {
                    dcTransferDetail.setInventoryQuantity(dto.getQuantity());
                }
                dcTransferDetail.setSupplierName(dto.getSupplierName());
                dcTransferDetail.setSupplierID(dto.getSupplierID());
                if (dcTransferOrder.getPersonalizedCard()) {
                    if (dto.getIsExportTransfer() != null) {
                        dcTransferDetail.setIsExportTransfer(dto.getIsExportTransfer());
                    }
                }
                if (dto.getTag() != null) {
                    List<TransferDCTransferDetail> found = dcTransferDetailRepository
                            .findAllByTagAndDeleted(dto.getTag(), 0)
                            ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
//                            .stream().filter(t -> !Objects.equals(t.getCommodityCodeL2(), GlobalConstant.THE_TIEP_QUY))
                            .stream().filter(t -> !finalCodeTiepQuy.contains(t.getCommodityCodeL2()))
                            .toList();
                    /// không cần check trùng - end

                    if (!found.isEmpty() && found.stream()
                            .map(TransferDCTransferDetail::getDcTransferDetailsID)
                            .noneMatch(id -> id.equals(dcTransferDetail.getDcTransferDetailsID()))) {
                        throw new ApplicationException("ID thẻ đã tồn tại");
                    }
                    ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
                    ///  Vì nếu không check trùng -> thẻ tiếp quỹ nhiêu bản ghi -> là List
                    Optional<TransferInventoryTag> tagOpt = transferInventoryTagRepository.findFirstByTagAndDeleted(dcTransferDetail.getTag(),GlobalConstant.NOT_DELETE);
//                    Optional<TransferInventoryTag> tagOpt = transferInventoryTagRepository.findByTagAndDeleted(dto.getTag(), GlobalConstant.NOT_DELETE);
                    ///  không cần check trùng - end

                    if (tagOpt.isPresent() && !tagOpt.get().getInventoryId().equals(dto.getInventoryID())) {
                        ///  Nếu là thẻ tiếp quỹ thì không cần check trùng - start
//                        if(Objects.equals(dto.getCommodityCodeL2(), GlobalConstant.THE_TIEP_QUY)) {
                        if(finalCodeTiepQuy.contains(dto.getCommodityCodeL2())) {
                            throw new ApplicationException("ID thẻ đã tồn tại ở kho khác");
                        } /// không cần check trùng - end
//                        throw new ApplicationException("ID thẻ đã tồn tại ở kho khác");

                    }
                }
                if(dto.getListPublications() == null) {
                    dto.setListPublications(new ArrayList<>());
                }
                List<String> codeL2Public = dto.getListPublications()
                        .stream().map(DcTransferDetailsPublicationEntity::getCommondityCode52)
                        .toList();
                List<DcTransferDetailsPublicationEntity> listPublic = dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdNative(dcTransferDetail.getDcTransferDetailsID());
                ///  chỉ xóa những ấn phẩm không có trong listPublicDto
                List<DcTransferDetailsPublicationEntity> filteredList = listPublic.stream()
                        .filter(item -> !codeL2Public.contains(item.getCommondityCode52()))
                        .toList();




                for(DcTransferDetailsPublicationEntity t : filteredList) {
                    try {
                        dcTransferDetailsPublicationRepository.deleteByDcTransferDetailsIdAndCommondityCode52Native(dcTransferDetail.getDcTransferDetailsID(), t.getCommondityCode52());

                    } catch (Exception e) {
                        throw new ApplicationException(e.getMessage());
                    }
                }


            } else {
//                    TransferDCTransferDetail transferDCTransferDetail = DcTransferMapper.INSTANCE.toDCTransferDetail(dto);
                dcTransferDetail = DcTransferMapper.INSTANCE.toDCTransferDetail(dto);
//                    dcTransferDetail
                dcTransferDetail.setDcTransferOrderID(dto.getDcTransferOrderID());
                dcTransferDetail.setDeleted(GlobalConstant.NOT_DELETE);
                dcTransferDetail.setDcTransferDetailsID(null); // vì insert mới
                dcTransferDetail.setInventoryID(dto.getInventoryID());
                dcTransferDetail.setInventoryQuantity(dto.getQuantity());

                if (dto.getListCommondityConfigDetail() == null) {
                    dto.setListCommondityConfigDetail("");
                }

                dto.setSupplierName(dto.getSupplierName());
                dcTransferDetail.setListCommondityConfigDetail(dto.getListCommondityConfigDetail());

                if (dcTransferOrder.getPersonalizedCard()) {
                    dcTransferDetail.setIsExportTransfer(dto.getIsExportTransfer());
                }

                if (dto.getTag() != null) {
                    dcTransferDetail.setTag(dto.getTag());
                    dcTransferDetail.setDcQuantityTransfer(
                            dto.getDcQuantityTransfer() != null ? dto.getDcQuantityTransfer() : 1
                    );
                } else {
                    dcTransferDetail.setDcQuantityTransfer(dto.getDcQuantityTransfer());
                }

                dcTransferDetail.setTotalFee(dto.getTotalFee());
            }
            if ((GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
                    || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase()))) {
                if (Strings.isBlank(dto.getTransferBaseError())) {
                    throw new ApplicationException("Thiếu thông tin Cơ sở điều chuyển phôi lỗi hỏng");
                } else {
                    dcTransferDetail.setTransferBaseError(dto.getTransferBaseError());
                }
            } else {
                dcTransferDetail.setTransferBaseError(null);
            }
            dcTransferDetail.setSupplierName(dto.getSupplierName());
            dcTransferDetail.setSupplierID(dto.getSupplierID());
            detailsToSave.add(dcTransferDetail);

            // Xử lý list publications nếu có
            if (dto.getListPublications() != null && !dto.getListPublications().isEmpty()) {
                for (DcTransferDetailsPublicationEntity t : dto.getListPublications()) {
                    if(dto.getDcTransferDetailsID() != null) {
                        continue;
                    }
                    TransferInventory anphamInventory = transferInventoryRepository
                            .findOldestByCommodityCodeL2AndWareHouseID(t.getCommondityCode52(), dcTransferOrder.getFromWarehouseID());

                    if (anphamInventory == null && dto.getIsExportTransfer() != GlobalConstant.NOT_DELETE) {
                        throw new ApplicationException("Không tìm thấy hàng hóa với mã " + t.getCommondityCode52() + " trong kho");
                    }

                    DcTransferDetailsPublicationEntity entity = new DcTransferDetailsPublicationEntity();
                    entity.setIdPublication(anphamInventory == null ? -1 : anphamInventory.getInventoryId());
                    // Chưa có ID detail, sẽ gán sau khi saveAll
                    entity.setCommondityCode52(t.getCommondityCode52());
                    entity.setCommondityName52(t.getCommondityName52());
                    entity.setPrice(t.getPrice());
                    entity.setRatio(t.getRatio());
                    entity.setDeleted(GlobalConstant.NOT_DELETE);

                    publicationsToSave.add(entity);
                }
            }

            //  Tất cả dữ liệu hợp lệ → bắt đầu lưu

        }

        List<TransferDCTransferDetail> savedDetails = dcTransferDetailRepository.saveAll(detailsToSave);

        ///  validate
        savedDetails.forEach(dto -> {
            DcTransferDetailDTO item = DcTransferMapper.INSTANCE.toDcTransferDetailDTO(dto);

            checkQuantityCreate(dcTransferOrder,item, GlobalConstant.FALSE);
        });


        //  Gán lại ID detail vào từng publication trước khi lưu
        int index = 0;
        for (DcTransferDetailDTO transferDetailDTO : list) {
//            if(transferDetailDTO.getDcTransferDetailsID() != null) {
//                continue;
//            }
            if (transferDetailDTO.getListPublications() != null && !transferDetailDTO.getListPublications().isEmpty()) {
                TransferDCTransferDetail savedDetail = savedDetails.get(index);
                for (DcTransferDetailsPublicationEntity t : transferDetailDTO.getListPublications()) {
                    for (DcTransferDetailsPublicationEntity pub : publicationsToSave) {
                        if (pub.getCommondityCode52().equals(t.getCommondityCode52())) {
                            pub.setDcTransferDetailsId(savedDetail.getDcTransferDetailsID());
                        }
                    }
                }
            }
            index++;
        }

        if (!publicationsToSave.isEmpty()) {
            dcTransferDetailsPublicationRepository.saveAll(publicationsToSave);
        }


        boolean allNull = list.stream()
                .allMatch(item -> item.getDcTransferDetailsID() == null);
        if(allNull) {
            String text = "Thêm mới chi tiết điều chuyển";
            createTransferHistory(dcTransferOrder.getCode(), text, 1);
        }



        // Trả về danh sách DTO đã lưu
        List<DcTransferDetailDTO> result = new ArrayList<>();
        for (int i = 0; i < savedDetails.size(); i++) {
            TransferDCTransferDetail savedDetail = savedDetails.get(i);
            DcTransferDetailDTO item = DcTransferMapper.INSTANCE.toDcTransferDetailDTO(savedDetail);
            DcTransferDetailDTO original = list.get(i);

            if (original.getListPublications() != null && !original.getListPublications().isEmpty()) {
                final Integer detailId = savedDetail.getDcTransferDetailsID();

                List<DcTransferDetailsPublicationEntity> matchedPublications = publicationsToSave.stream()
                        .filter(p -> Objects.equals(p.getDcTransferDetailsId(), detailId))
                        .collect(Collectors.toList());

                item.setListPublications(matchedPublications);
            }

            result.add(item);
        }

        return result;

    }

    @Override
    public List<DCSupplierResponse> getListNccTheoKho(Integer warehouseId, String transferBase) {
        if (Objects.nonNull(warehouseId)) {
            return nativeQueryRepository.getListNccTheoKho(warehouseId, transferBase);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DCInventoryBySupplierResponse> getListHangHoaTheoNccVaKho(Integer warehouseId, List<Integer> supplierID,
                                                                          String transferBase) {
        if (Objects.nonNull(warehouseId) || CollectionUtils.isNotEmpty(supplierID)) {
            return nativeQueryRepository.getListHangHoaTheoNccVaKho(warehouseId,supplierID,transferBase);
        }
        return new ArrayList<>();
    }

    @Override
    public byte[] exportToExcelByOrderIdWithTransferBaseError(Integer dcTransferOrderId, String code) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/Bang_ke_phoi_an_pham_the_loi_hong_Copy.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            ///
            var dataBaoCao = nativeQueryRepository.getDataBaoCaoDieuChuyenXuatDungPhoiLoiHong(dcTransferOrderId);
            TransferDCTransferOrder transferOrder = dcTransferOrderRepository
                    .findByDcTransferOrderIDAndDeleted(dcTransferOrderId, 0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + dcTransferOrderId));
            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);
            int rowIndex = 8;
            int index = 0;
            // Thay thế ngày tháng năm vào ô A6
            // Định dạng ngày tháng năm hiện tại
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String currentDate = LocalDate.now().format(dateFormatter);

            CellStyle noBorderStyle = cellStyleDate(workbook);


            Row rowDate = sheet.getRow(5);
            if (rowDate == null) {
                rowDate = sheet.createRow(5);
            }

            // Cột F (index = 5) → "Bảng Kê Ngày:"
            Cell cellLabel = rowDate.getCell(5);
            if (cellLabel == null) {
                cellLabel = rowDate.createCell(5);
            }
            cellLabel.setCellStyle(noBorderStyle);
            cellLabel.setCellValue("Bảng Kê Ngày:");

            // Cột G (index = 6) → currentDate
            Cell cellDate = rowDate.getCell(6);
            if (cellDate == null) {
                cellDate = rowDate.createCell(6);
            }
            cellDate.setCellStyle(noBorderStyle);
            cellDate.setCellValue(currentDate);

            var sizeShiftRow = 0;

            if (CollectionUtils.isNotEmpty(dataBaoCao)) {
                sheet.shiftRows(rowIndex, sheet.getLastRowNum(), dataBaoCao.size());
                sizeShiftRow = dataBaoCao.size();
                Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
                try {
                    CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
                    requestApi.setType(1);
                    var response = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi);
                    if (response != null && response.getData() != null) {
                        var lstHhLevel1 = response.getData();
                        mapLstHhLevel1 = lstHhLevel1.stream()
                                .filter(Objects::nonNull)
                                .filter(el -> el.getCommodityTypeCategoryID() != null)
                                .collect(Collectors.toMap(
                                        CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                                        e -> e,
                                        (e1, e2) -> e1
                                ));
                    }
                    CellStyle styleSTT = normalCellStyle(workbook, HorizontalAlignment.CENTER, 1);
                    CellStyle styleChu = normalCellStyle(workbook);
                    CellStyle styleSo = normalCellStyle(workbook, HorizontalAlignment.LEFT, 2);

                    CellStyle styleAlignRight = workbook.createCellStyle();
                    styleAlignRight.cloneStyleFrom(styleSo);
                    styleAlignRight.setAlignment(HorizontalAlignment.RIGHT);

                    for (DataBaoCaoPhoiLoiHongResponse rowData : dataBaoCao) {
                        Row row = sheet.createRow(rowIndex);
                        index++;
                        Cell cellStt = row.createCell(0);
                        Cell cellLoaiSanPham = row.createCell(1);
                        Cell cellCardGroup = row.createCell(2);
                        Cell cellCodeL1 = row.createCell(3);
                        Cell cellNameL1 = row.createCell(4);
                        Cell cellCodeL2 = row.createCell(5);
                        Cell cellNameL2 = row.createCell(6);
                        Cell cellPhoiLoi = row.createCell(7);
                        Cell cellPhoiInHong = row.createCell(8);
                        Cell cellPhoiInTest = row.createCell(9);
                        Cell cellPhoiHongTrongQuaTrinhDongGoi = row.createCell(10);
                        Cell cellPhoiThayDoiMauMa = row.createCell(11);
                        Cell cellPhoiKhac = row.createCell(12);
                        Cell cellTongCong = row.createCell(13);

                        cellStt.setCellStyle(styleSTT);
                        cellLoaiSanPham.setCellStyle(styleChu);
                        cellCardGroup.setCellStyle(styleChu);
                        cellCodeL1.setCellStyle(styleChu);
                        cellNameL1.setCellStyle(styleChu);
                        cellCodeL2.setCellStyle(styleChu);
                        cellNameL2.setCellStyle(styleChu);
                        cellPhoiLoi.setCellStyle(styleAlignRight);
                        cellPhoiInHong.setCellStyle(styleAlignRight);
                        cellPhoiInTest.setCellStyle(styleAlignRight);
                        cellPhoiHongTrongQuaTrinhDongGoi.setCellStyle(styleAlignRight);
                        cellPhoiThayDoiMauMa.setCellStyle(styleAlignRight);
                        cellPhoiKhac.setCellStyle(styleAlignRight);
                        cellTongCong.setCellStyle(styleAlignRight);

                        cellStt.setCellValue(index);
                        var key = Strings.isNotBlank(rowData.getCodeL2()) && rowData.getCodeL2().length()>2 ?
                                rowData.getCodeL2().substring(0, 2) : "";
                        cellLoaiSanPham.setCellValue(key);
                        if(Strings.isNotBlank(key)) {
                            switch (key) {
                                case GlobalConstant.CODE_PHOI_THE -> cellLoaiSanPham.setCellValue("Phôi thẻ");
                                case GlobalConstant.CODE_AN_PHAM -> cellLoaiSanPham.setCellValue("Ấn phẩm");
                                case GlobalConstant.CODE_PHOI_THE_53 -> cellLoaiSanPham.setCellValue("Hóa đơn");
                                default -> cellLoaiSanPham.setCellValue("Vật tư");
                            }
                        }
                        cellCardGroup.setCellValue(Strings.isNotBlank(rowData.getCardGroup()) ? rowData.getCardGroup() : "");
                        cellCodeL2.setCellValue(rowData.getCodeL2() != null ? rowData.getCodeL2() : "");
                        cellNameL2.setCellValue(rowData.getNameL2() != null ? rowData.getNameL2() : "");
                        if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                            var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                            cellCodeL1.setCellValue(Strings.isNotBlank(dataMap.getCode()) ? dataMap.getCode() : "");
                            cellNameL1.setCellValue(Strings.isNotBlank(dataMap.getName()) ? dataMap.getName() : "");
                        } else {
                            cellCodeL1.setCellValue("");
                            cellNameL1.setCellValue("");
                        }
                        cellPhoiLoi.setCellValue(Objects.nonNull(rowData.getPhoiLoi())?rowData.getPhoiLoi()
                                .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        cellPhoiInHong.setCellValue(Objects.nonNull(rowData.getPhoiInHong())?rowData.getPhoiInHong()
                                .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        cellPhoiInTest.setCellValue(Objects.nonNull(rowData.getPhoiInTest())?rowData.getPhoiInTest()
                                .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        cellPhoiHongTrongQuaTrinhDongGoi.setCellValue(Objects.nonNull(rowData.getPhoiHongTrongQuaTrinhDongGoi())?
                                rowData.getPhoiHongTrongQuaTrinhDongGoi().setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        cellPhoiThayDoiMauMa.setCellValue(Objects.nonNull(rowData.getPhoiThayDoiMauMa())?
                                rowData.getPhoiThayDoiMauMa().setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        cellPhoiKhac.setCellValue(Objects.nonNull(rowData.getPhoiKhac())?rowData.getPhoiKhac()
                                .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        cellTongCong.setCellValue(Objects.nonNull(rowData.getTongCong())?rowData.getTongCong()
                                .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                        rowIndex++;
                    }
                    var tongPhoiLoi = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getPhoiLoi)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var tongPhoiInHong = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getPhoiInHong)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var tongPhoiInTest = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getPhoiInTest)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var tongPhoiHongTrongQuaTrinhDongGoi = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getPhoiHongTrongQuaTrinhDongGoi)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var tongPhoiThayDoiMauMa = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getPhoiThayDoiMauMa)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var tongPhoiKhac = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getPhoiKhac)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    var tongCong = dataBaoCao.stream().filter(Objects::nonNull)
                            .map(DataBaoCaoPhoiLoiHongResponse::getTongCong)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    Row rowTongCongCuoi = sheet.getRow(rowIndex);
                    if (Objects.isNull(rowTongCongCuoi)) {
                        rowTongCongCuoi = sheet.createRow(rowIndex);
                    }
                    // Phôi lỗi
                    Cell cellTongCongPhoiLoi = rowTongCongCuoi.getCell((7));
                    if (Objects.isNull(cellTongCongPhoiLoi)) {
                        cellTongCongPhoiLoi = rowTongCongCuoi.createCell((7));
                    }
                    cellTongCongPhoiLoi.setCellStyle(styleAlignRight);
                    cellTongCongPhoiLoi.setCellValue(tongPhoiLoi.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    // Phôi in hỏng
                    Cell cellTongCongPhoiInHong = rowTongCongCuoi.createCell(8);
                    if (Objects.isNull(cellTongCongPhoiInHong)) {
                        cellTongCongPhoiInHong = rowTongCongCuoi.createCell((8));
                    }
                    cellTongCongPhoiInHong.setCellStyle(styleAlignRight);
                    cellTongCongPhoiInHong.setCellValue(tongPhoiInHong.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    // Phôi in test
                    Cell cellTongCongPhoiInTest = rowTongCongCuoi.createCell(9);
                    if (Objects.isNull(cellTongCongPhoiInTest)) {
                        cellTongCongPhoiInTest = rowTongCongCuoi.createCell((9));
                    }
                    cellTongCongPhoiInTest.setCellStyle(styleAlignRight);
                    cellTongCongPhoiInTest.setCellValue(tongPhoiInTest.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    // Phôi Hỏng trong quá trình đóng gói
                    Cell cellTongCongPhoiHongTrongQuaTrinhDongGoi = rowTongCongCuoi.createCell(10);
                    if (Objects.isNull(cellTongCongPhoiHongTrongQuaTrinhDongGoi)) {
                        cellTongCongPhoiHongTrongQuaTrinhDongGoi = rowTongCongCuoi.createCell((10));
                    }
                    cellTongCongPhoiHongTrongQuaTrinhDongGoi.setCellStyle(styleAlignRight);
                    cellTongCongPhoiHongTrongQuaTrinhDongGoi.setCellValue(tongPhoiHongTrongQuaTrinhDongGoi
                            .setScale(2, RoundingMode.HALF_UP).doubleValue());
                    // Phôi thay đổi mẫu mã
                    Cell cellTongCongPhoiThayDoiMauMa = rowTongCongCuoi.createCell(11);
                    if (Objects.isNull(cellTongCongPhoiThayDoiMauMa)) {
                        cellTongCongPhoiThayDoiMauMa = rowTongCongCuoi.createCell((11));
                    }
                    cellTongCongPhoiThayDoiMauMa.setCellStyle(styleAlignRight);
                    cellTongCongPhoiThayDoiMauMa.setCellValue(tongPhoiThayDoiMauMa.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    // Phôi khác
                    Cell cellTongCongPhoiKhac = rowTongCongCuoi.createCell(12);
                    if (Objects.isNull(cellTongCongPhoiKhac)) {
                        cellTongCongPhoiKhac = rowTongCongCuoi.createCell((12));
                    }
                    cellTongCongPhoiKhac.setCellStyle(styleAlignRight);
                    cellTongCongPhoiKhac.setCellValue(tongPhoiKhac.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    // Tổng cộng
                    Cell cellTongCong = rowTongCongCuoi.createCell(13);
                    if (Objects.isNull(cellTongCong)) {
                        cellTongCong = rowTongCongCuoi.createCell((13));
                    }


                    cellTongCong.setCellStyle(styleAlignRight);
                    cellTongCong.setCellValue(tongCong.setScale(2, RoundingMode.HALF_UP).doubleValue());

                } catch (Exception e) {
                    MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
                    log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON: {}", e.getMessage(), e);
                }
            }
            // Fill tên vào ô chữ ký
            int newRowIndex = 11 + sizeShiftRow + 6;

            Row row12New = sheet.getRow(newRowIndex);
            if (row12New == null) {
                row12New = sheet.createRow(newRowIndex);
            }
            Cell cellG12New = row12New.getCell(6); // G = index 6
            if (Objects.isNull(cellG12New)) {
                cellG12New = row12New.createCell(6); // G = index 6
            }
            cellG12New.setCellValue(Strings.isNotBlank(transferOrder.getCreateTableUser())?
                    transferOrder.getCreateTableUser() : "");
            cellG12New.setCellStyle(getCellBoldNoBorder(workbook,null, true , (short) 12));

            Cell cellL12New = row12New.getCell(11); // L = index 11
            if (Objects.isNull(cellL12New)) {
                cellL12New = row12New.createCell(11); // L = index 11
            }
            cellL12New.setCellValue(Strings.isNotBlank(transferOrder.getControlledByUser())?
                    transferOrder.getControlledByUser() : "");
            cellL12New.setCellStyle(getCellBoldNoBorder(workbook,null, true , (short) 12));

            // Lưu workbook ra mảng byte
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            byte[] excelBytes = outputStream.toByteArray();
            byte[] pdfBytes;
            try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(excelBytes)) {
                pdfBytes = xlsx2PdfService.convert(excelInputStream);
            }
            // Lưu file
            String fileNamePdf = "Điều chuyển xuất dùng phôi lỗi hỏng " + code + ".pdf";
            saveFilePdf(fileNamePdf, GlobalConstant.CONNTENT_TYPE_PDF, pdfBytes, dcTransferOrderId, code);
            log.info("Hoàn thành xuất phôi thẻ ra PDF cho dcTransferOrderId: {}", dcTransferOrderId);

            // Lưu file
            String fileName = "Điều chuyển xuất dùng phôi lỗi hỏng " + code + ".xlsx";
            saveFile(fileName, GlobalConstant.CONNTENT_TYPE_XLSX, excelBytes, dcTransferOrderId, code);

            log.info("Hoàn thành xuất phôi thẻ ra Excel cho dcTransferOrderId: {}", dcTransferOrderId);
            return pdfBytes;
        } catch (Exception e) {
            log.error("Lỗi khi xuất phôi thẻ ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }


    @Override
    public byte[] exportDefectiveCardBlankTransferToExcel(DefectiveCardBlankTransferReportRequest request) throws IOException {

        // Validate warehouseIds
        if (CollectionUtils.isEmpty(request.getWarehouseIds())) {
            throw new ApplicationException("Danh sách kho không được để trống khi xuất báo cáo phôi lỗi hỏng");
        }

        // Format dates cho query - sử dụng format chuẩn cho SQL Server
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String startDate;
        String endDate;
        
        try {

            startDate = request.getStartDate().toLocalDate().atStartOfDay().format(formatter); // đầu ngày
            endDate = request.getEndDate().toLocalDate().atTime(LocalTime.MAX).format(formatter); // cuối ngày
        } catch (Exception e) {
            log.error("Lỗi khi format ngày tháng: {}", e.getMessage(), e);
            throw new ApplicationException("Lỗi định dạng ngày tháng: " + e.getMessage());
        }

        List<Integer> warehouseIds = request.getWarehouseIds();
        
        log.info("Bắt đầu xuất báo cáo phôi lỗi hỏng cho {} kho, từ ngày: {}, đến ngày: {}", 
                 warehouseIds.size(), startDate, endDate);

        ClassPathResource resource = new ClassPathResource("template/export/Bang_ke_phoi_an_pham_the_loi_hong.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Validate workbook có ít nhất 1 sheet
            if (workbook.getNumberOfSheets() == 0) {
                throw new ApplicationException("Template Excel không hợp lệ: không có sheet nào");
            }

            // Query dữ liệu cho tất cả các kho
            List<DataBaoCaoPhoiLoiHongResponse> allDataBaoCao = nativeQueryRepository.
                    getDefectiveCardBlankUsageTransferReportDataForMultipleWarehouses(warehouseIds, startDate, endDate);

//
//            if (allDataBaoCao == null) {
//                allDataBaoCao = new ArrayList<>();
//            }

            // Group dữ liệu theo warehouseId - null safe
            Map<Integer, List<DataBaoCaoPhoiLoiHongResponse>> dataByWarehouse = allDataBaoCao.stream()
                .filter(Objects::nonNull)
                .filter(data -> data.getWarehouseId() != null)
                .collect(Collectors.groupingBy(DataBaoCaoPhoiLoiHongResponse::getWarehouseId));

//            // Nếu không có dữ liệu, tạo sheet trống cho tất cả các kho
//            if (dataByWarehouse.isEmpty()) {
//                for (Integer warehouseId : warehouseIds) {
//                    dataByWarehouse.put(warehouseId, new ArrayList<>());
//                }
//            }


            Sheet sheet = workbook.getSheetAt(0);
            workbook.setSheetName(0, "Tổng_hợp_các_kho");


            List<DataBaoCaoPhoiLoiHongResponse> mergedData = new ArrayList<>();
            for (Integer warehouseId : warehouseIds) {
                List<DataBaoCaoPhoiLoiHongResponse> data =
                        dataByWarehouse.getOrDefault(warehouseId, new ArrayList<>());
                mergedData.addAll(data);
            }

            fillSheetForWarehouse(workbook, sheet, mergedData, warehouseIds, startDate, endDate);


            // Lưu workbook ra mảng byte (Excel)
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            byte[] excelBytes = outputStream.toByteArray();

            return excelBytes;
        } catch (Exception e) {
            log.error("Lỗi khi xuất phôi thẻ ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }

    @Override
    public List<DcTransferDetailDTO> apiValidateDataInDb(Integer dcTransferOrderId) {
        if (Objects.isNull(dcTransferOrderId)) {
            throw new ApplicationException("Không nhận diện dcTransferOrderId");
        }
        var dcTransferOrder = dcTransferOrderRepository.findByDcTransferOrderID(dcTransferOrderId);
        if (Objects.isNull(dcTransferOrder)) {
            throw new ApplicationException("Không tìm thấy lệnh với ID "+dcTransferOrderId+" trong hệ thống");
        }
        var dcTransferDetails = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(dcTransferOrderId,
                GlobalConstant.NOT_DELETE);
        if (CollectionUtils.isEmpty(dcTransferDetails)) {
            return new ArrayList<>();
        }
        // Validate theo lệnh điều chuyển phôi lỗi hỏng/điều chuyển xuất dùng phôi lỗi hỏng
        if (GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
         || GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())) {
            var itemError = dcTransferDetails.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isBlank(el.getTransferBaseError())
                            || Strings.isBlank(el.getCommodityCodeL2())
                            || Objects.isNull(el.getToWarehouseID())
                            || Objects.isNull(el.getDcQuantityTransfer())
                            || el.getDcQuantityTransfer() < 1
                            || (el.getCommodityCodeL2().startsWith(GlobalConstant.CODE_PHOI_THE)
                                && !GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_1.equalsIgnoreCase(el.getTransferBaseError())
                                && !GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_2.equalsIgnoreCase(el.getTransferBaseError())
                                && !GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_3.equalsIgnoreCase(el.getTransferBaseError()))
                            || (!el.getCommodityCodeL2().startsWith(GlobalConstant.CODE_PHOI_THE)
                                && !GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_4.equalsIgnoreCase(el.getTransferBaseError())
                                && !GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_5.equalsIgnoreCase(el.getTransferBaseError())
                                && !GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_6.equalsIgnoreCase(el.getTransferBaseError())))
                    .toList();
            if (CollectionUtils.isNotEmpty(itemError)) {
                return DcTransferMapper.INSTANCE.toListDcTransferDetailDTO(itemError);
            }
        } // Các case khác else if từ đây tránh ảnh hưởng code !
        return new ArrayList<>();
    }


    private void fillSheetForWarehouse(Workbook workbook, Sheet sheet, List<DataBaoCaoPhoiLoiHongResponse> dataBaoCao,
                                       List<Integer> warehouseId, String startDate, String endDate) {
        if (workbook == null || sheet == null) {
            log.error("Workbook hoặc Sheet null, không thể fill dữ liệu");
            return;
        }
        
        int rowIndex = 8;
        int index = 0;

        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String fromDate = "";
            String toDate = "";

            try {
                if (startDate != null && endDate != null) {
                    fromDate = LocalDateTime.parse(startDate, inputFormatter)
                            .format(displayFormatter);
                    toDate = LocalDateTime.parse(endDate, inputFormatter)
                            .format(displayFormatter);
                }
            } catch (Exception e) {
                log.warn("Không parse được startDate/endDate để hiển thị header", e);
            }

            int headerRowIndex = 5;

            Row rowDate = sheet.getRow(headerRowIndex);
            if (rowDate == null) {
                rowDate = sheet.createRow(headerRowIndex);
            }

            CellStyle noBorderStyle = cellStyleDate(workbook);

            // Cột F (5) - Từ ngày
            Cell cellFromLabel = rowDate.getCell(5);
            if (cellFromLabel == null) {
                cellFromLabel = rowDate.createCell(5);
            }
            cellFromLabel.setCellStyle(noBorderStyle);
            cellFromLabel.setCellValue("Từ ngày");

            // Cột G (6) - startDate
            Cell cellFromDate = rowDate.getCell(6);
            if (cellFromDate == null) {
                cellFromDate = rowDate.createCell(6);
            }
            cellFromDate.setCellStyle(noBorderStyle);
            cellFromDate.setCellValue(fromDate);

            // Cột H (7) - Đến ngày
            Cell cellToLabel = rowDate.getCell(7);
            if (cellToLabel == null) {
                cellToLabel = rowDate.createCell(7);
            }
            cellToLabel.setCellStyle(noBorderStyle);
            cellToLabel.setCellValue("Đến ngày");

            // Cột I (8) - endDate
            Cell cellToDate = rowDate.getCell(8);
            if (cellToDate == null) {
                cellToDate = rowDate.createCell(8);
            }
            cellToDate.setCellStyle(noBorderStyle);
            cellToDate.setCellValue(toDate);


        } catch (Exception e) {
            log.error("Lỗi khi set header cho sheet kho {}: {}", warehouseId, e.getMessage());
            // Continue processing even if header fails
        }

        if (CollectionUtils.isNotEmpty(dataBaoCao)) {
            // Shift rows - with bounds checking
            try {
                int lastRowNum = sheet.getLastRowNum();
                if (lastRowNum >= rowIndex) {
                    sheet.shiftRows(rowIndex, lastRowNum, dataBaoCao.size());
                }
            } catch (IllegalArgumentException e) {
                log.warn("Không thể shift rows cho sheet kho {}: {}", warehouseId, e.getMessage());
                // Continue without shifting
            }

            Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
            try {
                CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
                requestApi.setType(1);
                var response = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi);
                if (response != null && response.getData() != null) {
                    var lstHhLevel1 = response.getData();
                    mapLstHhLevel1 = lstHhLevel1.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> el.getCommodityTypeCategoryID() != null)
                            .collect(Collectors.toMap(
                                    CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                                    e -> e,
                                    (e1, e2) -> e1
                            ));
                }
                CellStyle styleSTT = normalCellStyle(workbook, HorizontalAlignment.CENTER, 1);
                CellStyle styleChu = normalCellStyle(workbook);
                CellStyle styleSo = normalCellStyle(workbook, HorizontalAlignment.LEFT, 2);
                
                for (DataBaoCaoPhoiLoiHongResponse rowData : dataBaoCao) {
                    // Skip null items
                    if (rowData == null) {
                        continue;
                    }
                    
                    Row row = sheet.createRow(rowIndex);
                    index++;
                    Cell cellStt = row.createCell(0);
                    Cell cellLoaiSanPham = row.createCell(1);
                    Cell cellCardGroup = row.createCell(2);
                    Cell cellCodeL1 = row.createCell(3);
                    Cell cellNameL1 = row.createCell(4);
                    Cell cellCodeL2 = row.createCell(5);
                    Cell cellNameL2 = row.createCell(6);
                    Cell cellNameCardPortal = row.createCell(7);
                    Cell cellPhoiLoi = row.createCell(8);
                    Cell cellPhoiInHong = row.createCell(9);
                    Cell cellPhoiInTest = row.createCell(10);
                    Cell cellPhoiHongTrongQuaTrinhDongGoi = row.createCell(11);
                    Cell cellPhoiThayDoiMauMa = row.createCell(12);
                    Cell cellPhoiKhac = row.createCell(13);
                    Cell cellTongCong = row.createCell(14);

                    cellStt.setCellStyle(styleSTT);
                    cellLoaiSanPham.setCellStyle(styleChu);
                    cellCardGroup.setCellStyle(styleChu);
                    cellCodeL1.setCellStyle(styleChu);
                    cellNameL1.setCellStyle(styleChu);
                    cellCodeL2.setCellStyle(styleChu);
                    cellNameL2.setCellStyle(styleChu);
                    cellNameCardPortal.setCellStyle(styleChu);
                    cellPhoiLoi.setCellStyle(styleSo);
                    cellPhoiInHong.setCellStyle(styleSo);
                    cellPhoiInTest.setCellStyle(styleSo);
                    cellPhoiHongTrongQuaTrinhDongGoi.setCellStyle(styleSo);
                    cellPhoiThayDoiMauMa.setCellStyle(styleSo);
                    cellPhoiKhac.setCellStyle(styleSo);
                    cellTongCong.setCellStyle(styleSo);

                    cellStt.setCellValue(index);
                    var key = Strings.isNotBlank(rowData.getCodeL2()) && rowData.getCodeL2().length() > 2 ?
                            rowData.getCodeL2().substring(0, 2) : "";
                    cellLoaiSanPham.setCellValue(key);
                    if (Strings.isNotBlank(key)) {
                        switch (key) {
                            case GlobalConstant.CODE_PHOI_THE -> cellLoaiSanPham.setCellValue("Phôi thẻ");
                            case GlobalConstant.CODE_AN_PHAM -> cellLoaiSanPham.setCellValue("Ấn phẩm");
                            case GlobalConstant.CODE_PHOI_THE_53 -> cellLoaiSanPham.setCellValue("Hóa đơn");
                            default -> cellLoaiSanPham.setCellValue("Vật tư");
                        }
                    }
                    cellCardGroup.setCellValue(Strings.isNotBlank(rowData.getCardGroup()) ? rowData.getCardGroup() : "");
                    cellCodeL2.setCellValue(rowData.getCodeL2() != null ? rowData.getCodeL2() : "");
                    cellNameL2.setCellValue(rowData.getNameL2() != null ? rowData.getNameL2() : "");
                    cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
                    if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                        var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                        cellCodeL1.setCellValue(Strings.isNotBlank(dataMap.getCode()) ? dataMap.getCode() : "");
                        cellNameL1.setCellValue(Strings.isNotBlank(dataMap.getName()) ? dataMap.getName() : "");
                    } else {
                        cellCodeL1.setCellValue("");
                        cellNameL1.setCellValue("");
                    }
                    cellPhoiLoi.setCellValue(Objects.nonNull(rowData.getPhoiLoi()) ? rowData.getPhoiLoi()
                            .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    cellPhoiInHong.setCellValue(Objects.nonNull(rowData.getPhoiInHong()) ? rowData.getPhoiInHong()
                            .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    cellPhoiInTest.setCellValue(Objects.nonNull(rowData.getPhoiInTest()) ? rowData.getPhoiInTest()
                            .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    cellPhoiHongTrongQuaTrinhDongGoi.setCellValue(Objects.nonNull(rowData.getPhoiHongTrongQuaTrinhDongGoi()) ?
                            rowData.getPhoiHongTrongQuaTrinhDongGoi().setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    cellPhoiThayDoiMauMa.setCellValue(Objects.nonNull(rowData.getPhoiThayDoiMauMa()) ?
                            rowData.getPhoiThayDoiMauMa().setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    cellPhoiKhac.setCellValue(Objects.nonNull(rowData.getPhoiKhac()) ? rowData.getPhoiKhac()
                            .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    cellTongCong.setCellValue(Objects.nonNull(rowData.getTongCong()) ? rowData.getTongCong()
                            .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0D);
                    rowIndex++;
                }
                
                // Tính tổng cộng - null safe với defensive programming
                BigDecimal tongPhoiLoi = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getPhoiLoi)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tongPhoiInHong = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getPhoiInHong)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tongPhoiInTest = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getPhoiInTest)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tongPhoiHongTrongQuaTrinhDongGoi = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getPhoiHongTrongQuaTrinhDongGoi)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tongPhoiThayDoiMauMa = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getPhoiThayDoiMauMa)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tongPhoiKhac = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getPhoiKhac)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tongCong = dataBaoCao.stream()
                        .filter(Objects::nonNull)
                        .map(DataBaoCaoPhoiLoiHongResponse::getTongCong)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                Row rowTongCongCuoi = sheet.getRow(rowIndex);
                if (Objects.isNull(rowTongCongCuoi)) {
                    rowTongCongCuoi = sheet.createRow(rowIndex);
                }
                
                // Phôi lỗi
                Cell cellTongCongPhoiLoi = rowTongCongCuoi.getCell(8);
                if (Objects.isNull(cellTongCongPhoiLoi)) {
                    cellTongCongPhoiLoi = rowTongCongCuoi.createCell(8);
                }
                cellTongCongPhoiLoi.setCellStyle(styleSo);
                cellTongCongPhoiLoi.setCellValue(tongPhoiLoi.setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                // Phôi in hỏng
                Cell cellTongCongPhoiInHong = rowTongCongCuoi.getCell(9);
                if (Objects.isNull(cellTongCongPhoiInHong)) {
                    cellTongCongPhoiInHong = rowTongCongCuoi.createCell(9);
                }
                cellTongCongPhoiInHong.setCellStyle(styleSo);
                cellTongCongPhoiInHong.setCellValue(tongPhoiInHong.setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                // Phôi in test
                Cell cellTongCongPhoiInTest = rowTongCongCuoi.getCell(10);
                if (Objects.isNull(cellTongCongPhoiInTest)) {
                    cellTongCongPhoiInTest = rowTongCongCuoi.createCell(10);
                }
                cellTongCongPhoiInTest.setCellStyle(styleSo);
                cellTongCongPhoiInTest.setCellValue(tongPhoiInTest.setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                // Phôi Hỏng trong quá trình đóng gói
                Cell cellTongCongPhoiHongTrongQuaTrinhDongGoi = rowTongCongCuoi.getCell(11);
                if (Objects.isNull(cellTongCongPhoiHongTrongQuaTrinhDongGoi)) {
                    cellTongCongPhoiHongTrongQuaTrinhDongGoi = rowTongCongCuoi.createCell(11);
                }
                cellTongCongPhoiHongTrongQuaTrinhDongGoi.setCellStyle(styleSo);
                cellTongCongPhoiHongTrongQuaTrinhDongGoi.setCellValue(tongPhoiHongTrongQuaTrinhDongGoi
                        .setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                // Phôi thay đổi mẫu mã
                Cell cellTongCongPhoiThayDoiMauMa = rowTongCongCuoi.getCell(12);
                if (Objects.isNull(cellTongCongPhoiThayDoiMauMa)) {
                    cellTongCongPhoiThayDoiMauMa = rowTongCongCuoi.createCell(12);
                }
                cellTongCongPhoiThayDoiMauMa.setCellStyle(styleSo);
                cellTongCongPhoiThayDoiMauMa.setCellValue(tongPhoiThayDoiMauMa.setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                // Phôi khác
                Cell cellTongCongPhoiKhac = rowTongCongCuoi.getCell(13);
                if (Objects.isNull(cellTongCongPhoiKhac)) {
                    cellTongCongPhoiKhac = rowTongCongCuoi.createCell(13);
                }
                cellTongCongPhoiKhac.setCellStyle(styleSo);
                cellTongCongPhoiKhac.setCellValue(tongPhoiKhac.setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                // Tổng cộng
                Cell cellTongCong = rowTongCongCuoi.getCell(14);
                if (Objects.isNull(cellTongCong)) {
                    cellTongCong = rowTongCongCuoi.createCell(14);
                }
                cellTongCong.setCellStyle(styleSo);
                cellTongCong.setCellValue(tongCong.setScale(2, RoundingMode.HALF_UP).doubleValue());

            } catch (Exception e) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
                log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON: {}", e.getMessage(), e);
            }
        }
    }


    private void checkQuantitySaveAll(List<DcTransferDetailDTO> list, TransferDCTransferOrder dcTransferOrder) {
        List<String> codeLv2 = list.stream()
                .map(DcTransferDetailDTO::getCommodityCodeL2)
                .distinct().toList();
        List<TransferInventory> inventories = transferInventoryRepository
                .findALlByCommodityCodeL2InAndWareHouseIDAndDeletedAndActive(
                        codeLv2,
                        dcTransferOrder.getFromWarehouseID(),
                        GlobalConstant.FALSE,
                        GlobalConstant.TRUE
                );

        Map<String, Integer> sumAvailableQuantityByCodeL2 = inventories.stream()
                .collect(Collectors.groupingBy(
                        TransferInventory::getCommodityCodeL2,
                        Collectors.summingInt(inv -> inv.getQuantity() - inv.getExportQuantity())
                ));

        Map<String, Integer> sumTotalByCodeL2DTO = list.stream()
                .collect(Collectors.groupingBy(
                        DcTransferDetailDTO::getCommodityCodeL2,
                        Collectors.summingInt(DcTransferDetailDTO::getDcQuantityTransfer)
                ));

        for (Map.Entry<String, Integer> entry : sumAvailableQuantityByCodeL2.entrySet()) {
            String key = entry.getKey();
            Integer value = entry.getValue();
            if(sumTotalByCodeL2DTO.containsKey(key)) {
                if(sumTotalByCodeL2DTO.get(key) >= value) {
                    throw new ApplicationException("Số lượng điều chuyển mã hàng hóa " + key + " không được vượt quá số lượng tồn kho (phải là số nguyên dương)");
                }
            }

        }




    }

    @NotNull
    private static CellStyle normalCellStyle(Workbook workbook, HorizontalAlignment alignment, Integer setFormat) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setAlignment(alignment);
        cellStyle.setWrapText(true);

        DataFormat format = workbook.createDataFormat();
        if (setFormat != null) {
            if (setFormat == 2) {
                cellStyle.setDataFormat(format.getFormat("#,##0"));
            }
            if (setFormat == 1) {
                cellStyle.setDataFormat(format.getFormat("#,##"));

            }
        }


        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }

    @NotNull
    private static CellStyle normalCellStyle(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }

    @NotNull
    private static CellStyle cellStyleDate(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 14);
        font.setFontName("Times New Roman");
        font.setBold(true);
        cellStyle.setFont(font);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        return cellStyle;
    }

    private static CellStyle getCellBoldNoBorder(Workbook workbook , HorizontalAlignment horizontalAlignment,
                                                 boolean bold, short fontHeight) {
        // Tạo CellStyle và gắn Font
        Font font = workbook.createFont();
        font.setBold(bold);
        font.setFontName("Times New Roman");             // Tên font (tùy chọn)
        font.setFontHeightInPoints(fontHeight); // Cỡ chữ 12
        CellStyle cellBoldNoBorderStyle = workbook.createCellStyle();
        // Căn giữa theo chiều ngang
        if (Objects.nonNull(horizontalAlignment)) {
            cellBoldNoBorderStyle.setAlignment(horizontalAlignment);
        } else {
            cellBoldNoBorderStyle.setAlignment(HorizontalAlignment.CENTER);
        }
        // Căn giữa theo chiều dọc
        cellBoldNoBorderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellBoldNoBorderStyle.setFont(font);
        return cellBoldNoBorderStyle;
    }
}



