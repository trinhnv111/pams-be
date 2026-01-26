package com.smart.disposal_usage.service.impl;

import com.microsoft.sqlserver.jdbc.SQLServerException;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.model.dto.DcTransferDetailsPublicationDTO;
import com.smart.transfer.repository.DcTransferDetailRepository;
import com.smart.warehouse.repository.AttachmentRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Utils;
import com.smart.constants.Constant;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.approval_process.service.ApprovalService;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.rest_client.model.moffice.MOFileCommonUploadRequest;
import com.smart.common.utils.FileSevices;
import com.smart.disposal_usage.model.constant.Excel;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.*;
import com.smart.disposal_usage.model.entity.*;
import com.smart.disposal_usage.model.mapper.*;
import com.smart.disposal_usage.model.request.DataSendApproval;
import com.smart.disposal_usage.model.request.DisposalUsageDetailsSearchParam;
import com.smart.disposal_usage.model.response.IIventoryAndWareHouseName;
import com.smart.disposal_usage.model.response.ImportExcelExportUsingResponse;
import com.smart.disposal_usage.model.response.KeyAndValue;
import com.smart.disposal_usage.repository.*;
import com.smart.disposal_usage.service.*;
import com.smart.disposal_usage.service.validate.DisposalUsageDetailsValidate;
import com.smart.disposal_usage.util.NumberUtils;
import com.smart.disposal_usage.util.ReadingExcel;
import com.smart.disposal_usage.util.WriteExcel;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.entity.TransferInventoryTag;
import com.smart.transfer.repository.DcTransferDetailsPublicationRepository;
import com.smart.transfer.repository.TransferInventoryTagRepository;
import com.smart.warehouse.entity.WhWarehouseEntity;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.WarehouseRepository;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;





@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalDisposalDisposalUsageDetailsServiceImpl implements DisposalDisposalUsageDetailsService {

    private final DisposalCommonService disposalCommonService;
    private final WarehouseRepository warehouseRepository;
    private final DisposalDisposalUsageDetailsRepository disposalUsageDetailsRepository;
    private final DisposalWarehouseRepository disposalWarehouseRepository;
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;
    private final DisposalWhPublicationDetailRepository whPublicationDetailRepository;
    private final ReadingExcel readingExcel;
    private final NativeQueryRepository nativeQueryRepository;
    private final DisposalInventoryRepository disposalInventoryRepository;
    private final DisposalDisposalUsageOrdersService disposalDisposalUsageOrdersService;
    private final DisposalAttachmentService disposalAttachmentService;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final DisposalWarehouseService disposalWarehouseService;
    private final ApprovalService approvalService;
    private final WriteExcel writeExcel;
    private final DisposalCommonRepository disposalCommonRepository;
    private final DisposalUsageDetailsValidate disposalUsageDetailsValidate;
    private final FileSevices fileSevices;
    private final InventoryService inventoryService;
//    private final PdfUtils pdfUtils;
    private final DisposalWhPublicationDetailRepository disposalWhPublicationDetailRepository;
    private final DisposalWhPublicationService publicationService;
    private final TransferInventoryTagRepository transferInventoryTagRepository;
    private final DisposalInventoryTagRepository disposalInventoryTagRepository;
    private final DisposalHistoryRepository disposalHistoryRepository;
    private final DcTransferDetailsPublicationRepository dcTransferDetailsPublicationRepository;/// HoanNNT SSV - 22/05 - begin
    private final DcTransferDetailRepository dcTransferDetailRepository;
    private final ApplicationContext context;
    private final AttachmentRepository attachmentRepository;
    private final DisposalUsageFacadeService disposalUsageFacadeService;

    @Override
    public Page<InventoryDto> getListInventoryByWarehouseIdAndKey(DisposalUsageDetailsSearchParam requestParam) {
        if (Strings.isBlank(requestParam.getWareHouseID())) {
            throw new ApplicationException("Vui lòng chọn kho trước");
        }
        Sort sort = Sort.by(Sort.Direction.DESC, "createdDTG");
        Pageable pageable = PageRequest.of(requestParam.getPage(), requestParam.getSize(), sort);
        var specification = createSpecificationInventory(requestParam, GlobalConstant.CODE_PHOI_THE);
//        var result = nativeQueryRepository.getPageInventoryDtoWithParam(requestParam, pageable);
//        var total = nativeQueryRepository.getPageSizeInventoryDtoWithParam(requestParam, pageable);
        var entity = disposalInventoryRepository.findAll(specification, pageable);
        var result = entity.map(InvInventoryMapper.INSTANCE::toDto);
        // Lấy data option và data join từ bảng khác
        var commonLoaiXuat = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_LOAI_XUAT);
        var optionLoaiXuat = OptionSelectBoxMapper.INSTANCE.toListOptionSelectBox(commonLoaiXuat);
        var warehouse = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
        List<OptionSelectBox> optionWarehouse = new ArrayList<>();
        if (Objects.nonNull(warehouse) && !warehouse.isEmpty()) {
            var dataFilter = warehouse.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getGLCode()))
                    .filter(el->!el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                    .distinct()
                    .toList();
            for (var data : dataFilter) {
                var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                var textLabel = parts.length >= 3 ? parts[1] :
                        parts.length >= 1 ? parts[0] : String.valueOf(data.getName());
                OptionSelectBox option = new OptionSelectBox();
                option.setValue(data.getGLCode());
                option.setLabel(data.getGLCode() + " - " + textLabel);
                optionWarehouse.add(option);
            }
        }
        // lấy FeeCode từ CommondityTypeCategory
        var listCommodityTypeCategoryID = entity.stream()
                .filter(Objects::nonNull)
                .filter(e -> Objects.nonNull(e.getCommodityTypeCategoryID()))
                .map(DisposalInventory::getCommodityTypeCategoryID).distinct()
                .toList();
        var listCategoryID = ListUtils.partition(listCommodityTypeCategoryID, 500);
        var commodityTypeCategory = listCategoryID.stream()
                .flatMap(ids -> disposalCommodityTypeCategoryRepository.findByIdIn(ids).stream())
                .toList();
        Map<Long, String> mappingFeeCode = new HashMap<>();
        if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
            mappingFeeCode = commodityTypeCategory.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getFeeCode()))
                    .collect(Collectors.toMap(DisposalCommodityTypeCategory::getId,
                            DisposalCommodityTypeCategory::getFeeCode, (e1, e2) -> e1));
        }
        // lấy NameCardPortal từ CommondityTypeCategory
        Map<Long, String> mappingCardPortal = new HashMap<>();
        if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
            mappingCardPortal = commodityTypeCategory.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getNameCardPortal()))
                    .collect(Collectors.toMap(DisposalCommodityTypeCategory::getId,
                            DisposalCommodityTypeCategory::getNameCardPortal, (e1, e2) -> e1));
        }
        // lấy ContractNo từ Assignment
        var listGoodsReceiptNoteDetailID = entity.stream()
                .filter(Objects::nonNull)
                .filter(e -> Objects.nonNull(e.getGoodsReceiptNoteDetailID()))
                .map(DisposalInventory::getGoodsReceiptNoteDetailID).distinct()
                .toList();
        var listGoodsReceiptID = ListUtils.partition(listGoodsReceiptNoteDetailID, 500);
        var contractNo = listGoodsReceiptID.stream()
                .flatMap(ids -> nativeQueryRepository.getListContractNo(ids).stream())
                .toList();
        Map<String, String> mappingContractNo = new HashMap<>();
        if (CollectionUtils.isNotEmpty(contractNo)) {
            mappingContractNo = contractNo.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getValue()))
                    .collect(Collectors.toMap(KeyAndValue::getKey, KeyAndValue::getValue, (e1, e2) -> e1));
        }
        /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - begin
        var listInventoryPublication = getAccompanyingPublicationByWarehouseIds(
                List.of(Integer.parseInt(requestParam.getWareHouseID())));
        var mappingPub = listInventoryPublication.stream()
                .collect(Collectors.toMap(InventoryDto::getInventoryId,e->e,(e1,e2)->e1));
        /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - end
        // mapping
        if (result.getTotalElements() > 0) {
            Map<Long, String> finalMappingFeeCode = mappingFeeCode;
            Map<String, String> finalMappingContractNo = mappingContractNo;
            Map<Long, String> finalMappingCardPortal = mappingCardPortal;
            result.forEach(el -> {
                el.setOptiondisposalType(optionLoaiXuat);
                el.setOptioncostReceivingUnitCode(optionWarehouse);
                if (Objects.nonNull(el.getCommodityTypeCategoryID())) {
                    if (Strings.isNotBlank(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()))) {
                        el.setFeeCode(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()));
                    }
                    if (Strings.isNotBlank(finalMappingCardPortal.get((long) el.getCommodityTypeCategoryID()))) {
                        el.setNameCardPortal(finalMappingCardPortal.get((long) el.getCommodityTypeCategoryID()));
                    }
                }
                if (Objects.nonNull(el.getGoodsReceiptNoteDetailID())) {
                    el.setContractNo(finalMappingContractNo.get(el.getGoodsReceiptNoteDetailID().toString()));
                }
                if (Objects.nonNull(mappingPub.get(el.getInventoryId()))) {
                    el.setPrintLocation(mappingPub.get(el.getInventoryId()).getPrintLocation());
                    el.setPrintLocationText(mappingPub.get(el.getInventoryId()).getPrintLocationText());
                    el.setPersonalizedPrice(mappingPub.get(el.getInventoryId()).getPersonalizedPrice());
                    el.setTotalUnitPricePublication(mappingPub.get(el.getInventoryId()).getTotalUnitPricePublication());
                }
            });
        }

        return result;
    }

    private Specification<DisposalInventory> createSpecificationInventory(DisposalUsageDetailsSearchParam req,
                                                                          String code) {
        final Specification<DisposalInventory> byDelete =
                (root, query, builder)
                        -> builder.equal(root.get("deleted"), GlobalConstant.NOT_DELETE);
        final Specification<DisposalInventory> byActive =
                (root, query, builder)
                        -> builder.equal(root.get("active"), GlobalConstant.INVENTORY_ACTIVE);
        final Specification<DisposalInventory> byQuantity =
                (root, query, builder) -> builder.greaterThan(
                                builder.diff(builder.coalesce(root.get("quantity"),0),
                                        builder.coalesce(root.get("exportquantity"),0)),0);
        final Specification<DisposalInventory> beCommodityCodeL2 =
                (root, query, builder) -> builder.notLike(root.get("commodityCodeL2")
                        , GlobalConstant.CODE_AN_PHAM + GlobalConstant.PERCENT);
        final Specification<DisposalInventory> beCommodityCodeL2Publication =
                (root, query, builder) -> builder.like(root.get("commodityCodeL2")
                        , GlobalConstant.CODE_AN_PHAM + GlobalConstant.PERCENT);
        final Specification<DisposalInventory> byKeyWord =
                (root, query, builder) ->
                        Strings.isBlank(req.getKeyword())
                                ? null
                                : builder.like(root.get("commodityNameL2"),
                                GlobalConstant.PERCENT + req.getKeyword()
                                        + GlobalConstant.PERCENT);
        final Specification<DisposalInventory> byKeyWord2 =
                (root, query, builder) ->
                        Strings.isBlank(req.getKeyword())
                                ? null
                                : builder.like(root.get("commodityCodeL2"),
                                GlobalConstant.PERCENT + req.getKeyword()
                                        + GlobalConstant.PERCENT);
        final Specification<DisposalInventory> byKeyWord3 =
                (root, query, builder) ->
                        Strings.isBlank(req.getKeyword())
                                ? null
                                : builder.like(root.get("commodityNameL1"),
                                GlobalConstant.PERCENT + req.getKeyword()
                                        + GlobalConstant.PERCENT);
        final Specification<DisposalInventory> byKeyWord4 =
                (root, query, builder) ->
                        Strings.isBlank(req.getKeyword())
                                ? null
                                : builder.like(root.get("commodityCodeL1"),
                                GlobalConstant.PERCENT + req.getKeyword()
                                        + GlobalConstant.PERCENT);
        final Specification<DisposalInventory> byWareHouseID =
                (root, query, builder) ->
                        Strings.isBlank(req.getWareHouseID())
                                ? null
                                : builder.equal(root.get("warehouseID"), req.getWareHouseID());
//        final Specification<DisposalInventory> byException =
//                (root, query, builder) ->
//                        builder.or(builder.equal(root.get("commodityCodeL2"), GlobalConstant.CODE_HOA_DON_ATM),
//                                builder.equal(root.get("commodityCodeL2"), GlobalConstant.CODE_HOA_DON_POS),
//                                builder.equal(root.get("commodityCodeL2"), GlobalConstant.CODE_HOA_DON_ATM_OLD),
//                                builder.equal(root.get("commodityCodeL2"), GlobalConstant.CODE_HOA_DON_POS_OLD));
        log.debug("createSpec request {}", req);
        if (GlobalConstant.CODE_PHOI_THE.equalsIgnoreCase(code)) {
            var lstHdAtm = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                    GlobalConstant.HD_ATM_LIKE,
                    GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                    GlobalConstant.NOT_DELETE);
            List<String> codeHdAtm = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(lstHdAtm)) {
                codeHdAtm = lstHdAtm.stream()
                        .filter(Objects::nonNull)
                        .map(DisposalCommodityTypeCategory::getCode)
                        .filter(Strings::isNotBlank).toList();
            }
            var lstHdPos = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                    GlobalConstant.HD_POS_LIKE,
                    GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                    GlobalConstant.NOT_DELETE);
            List<String> codeHdPos = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(lstHdPos)) {
                codeHdPos = lstHdPos.stream()
                        .filter(Objects::nonNull)
                        .map(DisposalCommodityTypeCategory::getCode)
                        .filter(Strings::isNotBlank).toList();
            }

            List<String> finalCodeHdAtm = codeHdAtm;
            List<String> finalCodeHdPos = codeHdPos;
            final Specification<DisposalInventory> byException = (root, query, builder) -> {
                Predicate atmPredicate = root.get("commodityCodeL2").in(finalCodeHdAtm);
                Predicate posPredicate = root.get("commodityCodeL2").in(finalCodeHdPos);
                return builder.or(atmPredicate, posPredicate);
            };
            return byDelete
                    .and(byActive)
                    .and(byQuantity)
                    .and(beCommodityCodeL2.or(byException))
                    .and(byKeyWord.or(byKeyWord2.or(byKeyWord3.or(byKeyWord4))))
                    .and(byWareHouseID);
        } else {
            return byDelete
                    .and(byActive)
                    .and(byQuantity)
                    .and(beCommodityCodeL2Publication)
                    .and(byKeyWord.or(byKeyWord2.or(byKeyWord3.or(byKeyWord4))))
                    .and(byWareHouseID);
        }
    }

    @Override
    public DisposalUsageDetailsDto createDisposalUsageDetails(DisposalUsageDetailsDto dto) {
        // 24/04/2025 BUG-C0425-0261 BEGINNNNNNNNNNN
        DisposalWhDisposalUsageOrders order = disposalUsageOrdersRepository.findByCodeAndDeleted(dto.getCode(), 0);

        if(order == null) {
            throw new ApplicationException("Disposal usage order not found");
        }
        if(order.getStatus() != 1 && order.getStatus() != 3) {
            throw new ApplicationException("Bản ghi không được thêm/sửa");
        }
        // 24/04/2025 BUG-C0425-0261 ENDDDDDDDD

        if (dto.getInventoryId() == null) {
            throw new ApplicationException("Bản ghi không có Id hàng hóa"); /// HoanNNT SSV - 17/05 - begin
        } else {
            if (Strings.isNotBlank(dto.getCode())) { /// HoanNNT SSV - 17/05
                var disposalDetailCheck = disposalUsageDetailsRepository.findAllByCodeAndDeletedAndInventoryId(
                        dto.getCode(), GlobalConstant.NOT_DELETE, dto.getInventoryId()
                );
                if (CollectionUtils.isNotEmpty(disposalDetailCheck)) {
                    var totalUsedQuantityWithInventory = disposalDetailCheck.stream()
                            .filter(Objects::nonNull)
                            .filter(e->Objects.nonNull(e.getId())
                                    && (!e.getId().equals(dto.getId()) && !e.getId().equals(dto.getIdDisposalUsageDetails())))
                            .map(DisposalWhDisposalUsageDetails::getDisposalQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    if ((Objects.nonNull(dto.getQuantity()) ? dto.getQuantity() : 0 )
                            - (Objects.nonNull(dto.getExportquantity()) ? dto.getExportquantity() : 0 )
                            < (dto.getDisposalQuantity() + totalUsedQuantityWithInventory)) {
                        throw new ApplicationException("Số lượng tồn kho nhỏ hơn tổng số lượng cần xuất kho trong đề nghị");
                    }
                } /// HoanNNT SSV - 17/05 - end
            }
        }
        DisposalInventory disposalInventory = disposalInventoryRepository.findById(dto.getInventoryId()).orElseThrow(() -> new ApplicationException("Lỗi không tìm thấy inventory"));
        if (dto.getDisposalQuantity() == null || dto.getDisposalQuantity() <= 0) {
            throw new ApplicationException("Số lượng hủy phải lớn hơn 0");
        }
        if (dto.getDisposalQuantity() > (disposalInventory.getQuantity() - disposalInventory.getExportquantity())) {
            throw new ApplicationException("Số lượng thanh lý phải nhỏ hơn hoặc bằng số lượng tồn kho");
        }
        if (Strings.isBlank(dto.getCostReceivingUnitCode())) {
            throw new ApplicationException("Mã đơn vị nhận chi phí không được để trống");
        } else if (dto.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
            throw new ApplicationException("Mã Đơn vị nhận không thể là HO");
        }
        if (Strings.isNotBlank(dto.getTag())) {
            var dataTag = nativeQueryRepository.findAllByWarehouseCodeAndActiveAndTag(
                    dto.getWarehouseCode(), dto.getTag());
            if (Objects.isNull(dataTag)) {
                throw new ApplicationException("ID thẻ không tồn tại trong kho");
            } else if (!GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActiveTag())/// HoanNNT - SSV - 17/05 - fix bugx mantis
                    || !GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActive())) {
                throw new ApplicationException("ID thẻ đang được trình phê duyệt");
            }
            if (Objects.nonNull(dto.getDisposalQuantity()) && dto.getDisposalQuantity() >1) {
                throw new ApplicationException("Chỉ được thanh lý số lượng 1 ID thẻ duy nhất");
            }
        }

        /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
        if(dto.getContent() != null && dto.getContent().length() > 495) {
            throw new ApplicationException("Ghi chú không được lớn hơn 495 ký tự");
        }

//        DisposalWhDisposalUsageDetails disposalUsageDetails = DisposalUsageDetailsMapper.INSTANCE.toEntity(dto);
                // 22/04/2025 BEGINNNNNNNNNNN
//        DisposalWhDisposalUsageDetails disposalUsageDetails = DisposalUsageDetailsMapper.INSTANCE.toEntity(dto);
        DisposalWhDisposalUsageDetails disposalUsageDetails = createDto(dto);
        // 22/04/2025 ENDDDDDDDDDDDDDDDDDDD
        disposalUsageDetails.setCode(dto.getCode());
        disposalUsageDetails.setCreatedBy("");
        disposalUsageDetails.setDeleted(GlobalConstant.NOT_DELETE);
        disposalUsageDetails.setCreatedDTG(LocalDateTime.now());
        /// HoanNNT - SSV - 26/04 - xóa check id inventory + lưu amount - begin
        disposalUsageDetails.setInventoryId(dto.getInventoryId());
        disposalUsageDetails.setCommodityCodeL0(disposalInventory.getCommodityCodeL0());
        disposalUsageDetails.setCommodityCodeL1(disposalInventory.getCommodityCodeL1());
        disposalUsageDetails.setCommodityCodeL2(disposalInventory.getCommodityCodeL2());
        disposalUsageDetails.setCommodityNameL1(disposalInventory.getCommodityNameL1());
        disposalUsageDetails.setCommodityNameL2(disposalInventory.getCommodityNameL2());
        disposalUsageDetails.setCommodityTypeCategoryID(disposalInventory.getCommodityTypeCategoryID());
        disposalUsageDetails.setCommodityTypeCategoryIDL1(Objects.nonNull(disposalInventory.getCommodityTypeCategoryIDL1()) ?
                Math.toIntExact(disposalInventory.getCommodityTypeCategoryIDL1()):null);
        disposalUsageDetails.setCommodityTypeCategoryIDL2(Objects.nonNull(disposalInventory.getCommodityTypeCategoryIDL2()) ?
                Math.toIntExact(disposalInventory.getCommodityTypeCategoryIDL2()):null);
        if (Objects.nonNull(disposalInventory.getWarehouseID())) {
            disposalUsageDetails.setWarehouseID(disposalInventory.getWarehouseID());
            var wareHouse = warehouseRepository.findById(disposalInventory.getWarehouseID()).orElse(null);
            if (Objects.nonNull(wareHouse)) {
                disposalUsageDetails.setWarehouseCode(wareHouse.getCode());
                disposalUsageDetails.setWarehouseName(wareHouse.getName());
            }
        }
        if (Objects.nonNull(disposalUsageDetails.getWithPublication()) && disposalUsageDetails.getWithPublication()) {
            disposalUsageDetails.setTotalAmount((Objects.nonNull(disposalUsageDetails.getDisposalQuantity()) ?
                    BigDecimal.valueOf(disposalUsageDetails.getDisposalQuantity()) : BigDecimal.ZERO)
                    .multiply(
                            (Objects.nonNull(disposalUsageDetails.getUnitPrice()) ? disposalUsageDetails.getUnitPrice() : BigDecimal.ZERO).add(
                                    Objects.nonNull(disposalUsageDetails.getTotalUnitPricePublication()) ?
                                            disposalUsageDetails.getTotalUnitPricePublication() : BigDecimal.ZERO)
                                    .add(Objects.nonNull(disposalUsageDetails.getPersonalizedPrice()) ? new BigDecimal(disposalUsageDetails.getPersonalizedPrice()) : BigDecimal.ZERO)
                    )
            );
        } else {
            disposalUsageDetails.setTotalAmount((Objects.nonNull(disposalUsageDetails.getDisposalQuantity()) ?
                    BigDecimal.valueOf(disposalUsageDetails.getDisposalQuantity()) : BigDecimal.ZERO)
                    .multiply((Objects.nonNull(disposalUsageDetails.getUnitPrice()) ? disposalUsageDetails.getUnitPrice() : BigDecimal.ZERO)
                            .add(Objects.nonNull(disposalUsageDetails.getPersonalizedPrice()) ? new BigDecimal(disposalUsageDetails.getPersonalizedPrice()) : BigDecimal.ZERO)));
        }
        // 26/04/2025 HoanNNT - fix bugs mantis - begin
        if (Strings.isNotBlank(disposalInventory.getInventoryParentId())) {
            disposalUsageDetails.setWithPublication(dto.getWithPublication());
        } else {
            disposalUsageDetails.setWithPublication(null);
        }
        // 26/04/2025 HoanNNT - fix bugs mantis - end
        /// HoanNNT - SSV - 26/04 - xóa check id inventory + lưu amount - end
        disposalUsageDetailsRepository.save(disposalUsageDetails);
        return DisposalUsageDetailsMapper.INSTANCE.toDto(disposalUsageDetails);
    }

    @Transactional
    @Override
    public DisposalUsageDetailsDto updateDisposalUsageDetails(Long disposalUsageDetailsId, DisposalUsageDetailsDto dto) {
        /// HoanNNT SSV - 18/4 - begin
        if (dto.getInventoryId() == null) {
            throw new ApplicationException("Lỗi không tìm thấy inventory");
        } else {
            if (Strings.isNotBlank(dto.getCode())) { /// HoanNNT SSV - 17/05
                var disposalDetailCheck = disposalUsageDetailsRepository.findAllByCodeAndDeletedAndInventoryId(
                        dto.getCode(), GlobalConstant.NOT_DELETE, dto.getInventoryId()
                );
                if (CollectionUtils.isNotEmpty(disposalDetailCheck)) {
                    var totalUsedQuantityWithInventory = disposalDetailCheck.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Objects.nonNull(e.getId())
                                    && (!e.getId().equals(dto.getId()) && !e.getId().equals(dto.getIdDisposalUsageDetails())))
                            .map(DisposalWhDisposalUsageDetails::getDisposalQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    if ((Objects.nonNull(dto.getQuantity()) ? dto.getQuantity() : 0 )
                            - (Objects.nonNull(dto.getExportquantity()) ? dto.getExportquantity() : 0 )
                            < ((Objects.nonNull(dto.getDisposalQuantity()) ? dto.getDisposalQuantity() : 0 )
                            + totalUsedQuantityWithInventory)) {
                        throw new ApplicationException("Số lượng tồn kho nhỏ hơn tổng số lượng cần xuất kho trong đề nghị");
                    }
                } /// HoanNNT SSV - 17/05 - end
            }
        }
        DisposalInventory disposalInventory = disposalInventoryRepository.findById(dto.getInventoryId()).orElseThrow(() -> new ApplicationException("Lỗi không tìm thấy inventory"));
        if (dto.getDisposalQuantity() == null || dto.getDisposalQuantity() <= 0) {
            throw new ApplicationException("Số lượng hủy phải lớn hơn 0");
        } else if (dto.getDisposalQuantity() > (disposalInventory.getQuantity() - disposalInventory.getExportquantity())) {
            throw new ApplicationException("Số lượng thanh lý phải nhỏ hơn hoặc bằng số lượng tồn kho");
        }
        if (Strings.isBlank(dto.getCostReceivingUnitCode())) {
            throw new ApplicationException("Mã đơn vị nhận chi phí không được để trống");
        } else if (dto.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
            throw new ApplicationException("Mã Đơn vị nhận không thể là HO");
        }
        if (Strings.isNotBlank(dto.getTag())) {
            var dataTag = nativeQueryRepository.findAllByWarehouseCodeAndActiveAndTag(
                    dto.getWarehouseCode(), dto.getTag());
            if (Objects.isNull(dataTag)) {
                throw new ApplicationException("ID thẻ không tồn tại trong kho");
            } else if (!GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActiveTag())/// HoanNNT - SSV - 17/05 - fix bugx mantis
                    || !GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActive())) {
                throw new ApplicationException("ID thẻ trong trạng thái không hoạt động");
            }
            if (Objects.nonNull(dto.getDisposalQuantity()) && dto.getDisposalQuantity() >1) {
                throw new ApplicationException("Chỉ được thanh lý số lượng 1 ID thẻ duy nhất");
            }
            dto.setDisposalQuantity(1); /// HoanNNT SSV - 26/4 - fix bug mantis - end
        }
        /// HoanNNT SSV - 18/4 - end
        DisposalWhDisposalUsageDetails detail = disposalUsageDetailsRepository.findById(disposalUsageDetailsId).orElseThrow(() -> new ApplicationException(" not found")); // 26/04/2025 HoanNNT - fix bugs mantis

        ///  22/04/2025 BEGINNNNNN
        DisposalWhDisposalUsageOrders orders = disposalUsageOrdersRepository.findByCodeAndDeleted(detail.getCode(), 0);
        if(orders == null) {
            throw new ApplicationException("not found"); // 26/04/2025 HoanNNT - fix bugs mantis
        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        if (orders.getStatus() != 1 && orders.getStatus() != 3) {
            throw new ApplicationException("Không được sửa bản ghi");  // 26/04/2025 HoanNNT - fix bugs mantis

        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        ///  22/04/2025 ENDDDDDD
        detail.setUpdatedDTG(LocalDateTime.now());
        if (dto.getTag() != null) {
            detail.setTag(dto.getTag());
        }

        if (dto.getDisposalQuantity() != null) {
            if (dto.getDisposalQuantity() <= 0) {
                throw new ApplicationException("Số lượng phải lớn hơn 0");
            }
            detail.setDisposalQuantity(dto.getDisposalQuantity());
            detail.setPersonalizedPrice(dto.getPersonalizedPrice());
            detail.setUnitPrice(dto.getUnitPrice());
            detail.setTotalUnitPricePublication(dto.getTotalUnitPricePublication());
            if (Objects.nonNull(detail.getUnitPrice())) {
                detail.setTotalAmount((Objects.nonNull(dto.getDisposalQuantity()) ? BigDecimal.valueOf(dto.getDisposalQuantity()) : BigDecimal.ZERO)
                        .multiply(
                                (Objects.nonNull(dto.getUnitPrice()) ? dto.getUnitPrice() : BigDecimal.ZERO).add(
                                                Objects.nonNull(dto.getTotalUnitPricePublication()) ?
                                                        dto.getTotalUnitPricePublication() : BigDecimal.ZERO)
                                        .add(Objects.nonNull(dto.getPersonalizedPrice()) ? new BigDecimal(dto.getPersonalizedPrice()) : BigDecimal.ZERO)
                        )
                );
            }
        } else {
            throw new ApplicationException("Số lượng không được để trống");
        }
        if (dto.getContent() != null) {
            detail.setContent(dto.getContent());
        }
        if (dto.getCostReceivingUnitCode() != null) {
            detail.setCostReceivingUnitCode(dto.getCostReceivingUnitCode());
        }
        if (dto.getReceivingUnit() != null) {
            detail.setReceivingUnit(dto.getReceivingUnit());
        }

        /// 26/04/2025 HoanNNT - fix bugs mantis - begin
        if (Strings.isNotBlank(disposalInventory.getInventoryParentId())) {
            detail.setWithPublication(dto.getWithPublication());
        } else {
            detail.setWithPublication(null);
        }
        /// 26/04/2025 HoanNNT - fix bugs mantis - end
        disposalUsageDetailsRepository.save(detail);

        return DisposalUsageDetailsMapper.INSTANCE.toDto(detail);
    }

    @Transactional
    @Override
    public void deleteDisposalUsageDetails(Long disposalUsageDetailsId) {
        DisposalWhDisposalUsageDetails detail = disposalUsageDetailsRepository.findById(disposalUsageDetailsId).orElseThrow(() -> new RuntimeException(" not found"));
        ///  22/04/2025 BEGINNNNNN
        DisposalWhDisposalUsageOrders orders = disposalUsageOrdersRepository.findByCodeAndDeleted(detail.getCode(), 0);
        if(orders == null) {
            throw new ApplicationException("not found"); // 26/04/2025 HoanNNT - fix bugs mantis
        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        if (orders.getStatus() != 1) {
            throw new ApplicationException("Không được xóa bản ghi"); // 26/04/2025 HoanNNT - fix bugs mantis

        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        ///  22/04/2025 ENDDDDDDDDDDDDD
        detail.setDeleted(GlobalConstant.IS_DELETE);
        disposalUsageDetailsRepository.save(detail); ///  07/05/2025 - HOANNNT - MBBB -fix mantis
    }


    public ExportDocumentDto createFileWordExcel(List<DisposalUsageDetailsDto> liquidationDetailDto, /// HoanNNT - MBB - 23/04
                                                 DisposalWhDisposalUsageOrders disposalWhDisposalUsageOrders,
                                                 LiquidationDetailDto liquidationDto) {
        String code = disposalWhDisposalUsageOrders.getCode();
        Long orderId = NumberUtils.integerToLong(disposalWhDisposalUsageOrders.getOrderId());

        //huydq - SSV - 05/05 - fix bug pentest - begin
        List<DisposalWhDisposalUsageDetails> details = disposalUsageDetailsRepository.findDetailByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(), 0);
        List<DisposalWhPublicationDetail> publication = disposalWhPublicationDetailRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(), 0);
        if(CollectionUtils.isEmpty(details) && CollectionUtils.isEmpty(publication)) {
            throw new ApplicationException("not found");
        }
        //huydq - SSV - 05/05 - fix bug pentest - end



        try {
            byte[] documentBytes = createWordFile(liquidationDetailDto,publication, liquidationDto); /// HoanNNT - MBB - 23/04
            byte[] workBookBytes = createExcelFile(liquidationDetailDto,publication, liquidationDto); /// HoanNNT - MBB - 23/04
//            byte[] documentBytesPdf = pdfUtils.convertToPdf(documentBytes);
//            byte[] workBookBytesPdf = pdfUtils.convertToPdf(workBookBytes);

            List<Map<String, Object>> mapList = new ArrayList<>();
            String fileExcelName = "Đề nghị hạch toán_" + code + ".xlsx";
            String fileWordName = "Tờ trình đề nghị thanh lý_" + code + ".docx";

            saveFile(fileExcelName, GlobalConstant.CONNTENT_TYPE_XLSX, workBookBytes, orderId, code);
            saveFile(fileWordName, GlobalConstant.CONNTENT_TYPE_DOCX, documentBytes, orderId, code);

            mapList.add(new HashMap<>() {{
                put("fileName", fileExcelName);
                put("fileContent", Base64.getEncoder().encodeToString(workBookBytes));

            }});
            mapList.add(new HashMap<>() {{
                put("fileName", fileWordName);
                put("fileContent", Base64.getEncoder().encodeToString(documentBytes));
            }});
//            mapList.add(new HashMap<>() {{
//                put("fileName", fileExcelPdfName);
//                put("fileContent", Base64.getEncoder().encodeToString(fileExcelPdfName));
//            }});
//            mapList.add(new HashMap<>() {{
//                put("fileName", fileWordPdfName);
//                put("fileContent", Base64.getEncoder().encodeToString(fileWordPdfName));
//            }});


            ExportDocumentDto exportDocumentDto = new ExportDocumentDto();
            exportDocumentDto.setMapList(mapList);
            exportDocumentDto.setCode(code);
            return exportDocumentDto;
        } catch (Exception e) {
            log.error(e.getMessage());
            return null;
        }
    }

    void saveFile(String fileName, String contentType, byte[] content, long refId, String code) {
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
                (long) ApprovalType.LIQUIDATION.getRefType(),
                Status.SYSTEM_FILE, request);
    }

    @Override
    @Transactional
    public void importFileExcel(MultipartFile file, String code, String type) {
        // 24/04/2025 BUG-C0425-0261 BEGINNNNNNNNNNN
        DisposalWhDisposalUsageOrders order = disposalUsageOrdersRepository.findByCodeAndDeleted(code, 0);

        if(order == null) {
            throw new ApplicationException("Disposal usage order not found");
        }
        if(order.getStatus() != 1 && order.getStatus() != 3) {
            throw new ApplicationException("Bản ghi không được thêm/sửa");
        }
        // 24/04/2025 BUG-C0425-0261 ENDDDDDDDD

        if (!isFileSizeValid(file)) {
            throw new ApplicationException("Dung lượng file không quá 10MB");
        }
        if (!isFileFormatValid(file)) {
            throw new ApplicationException("File import không đúng định dạng");
        }

        List<DisposalUsageDetailsDto> disposalUsageDetailsDtos = readFile(file);
        saveDisposalUsageDetails(disposalUsageDetailsDtos, code);

        if (type.equalsIgnoreCase(GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT)) {
            List<PublicationDetailLiquidationDto> publicationDetailDtos = readPublicationFile(file);
            publicationService.savePublicationDetails(publicationDetailDtos, code);
        }
    }

    public void saveDisposalUsageDetails(List<DisposalUsageDetailsDto> disposalUsageDetailsDtos, String code) {
        for (DisposalUsageDetailsDto usageDetailsDto : disposalUsageDetailsDtos) {
            DisposalWhDisposalUsageDetails detail = DisposalUsageDetailsMapper.INSTANCE.toEntity(usageDetailsDto);
            detail.setCode(code);
            detail.setDeleted(GlobalConstant.NOT_DELETE);
            if (detail.getInventoryId() != null) {
                BigDecimal unitPrice = disposalInventoryRepository.findUnitPriceByInventoryId(detail.getInventoryId());
                detail.setUnitPrice(unitPrice);
//                Optional<DisposalInventory> disposalInventory = disposalInventoryRepository.findByInventoryId(detail.getInventoryId());
//                if(disposalInventory.isPresent())
//                {
//                    Optional<DisposalInventory> disposalInventoryParent = disposalInventoryRepository.
//                            findByInventoryId(Integer.parseInt(disposalInventory.get().getInventoryParentId()));
//
//                }
            }
            disposalUsageDetailsRepository.save(detail);
        }

    }

    private List<PublicationDetailLiquidationDto> readPublicationFile(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(1);
            List<PublicationDetailLiquidationDto> dtoList = new ArrayList<>();
            HashMap<Integer, Integer> inventoryMap = new HashMap<>();
            int physicalRowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                Cell cellCode = row.getCell(1);
                Cell cellCodePublication = row.getCell(3);
                Cell cellQuantityUsed = row.getCell(4);
                Cell cellParentCodeL2 = row.getCell(5);
                Cell cellGlCodeReceive = row.getCell(6);
                Cell cellReceivingUnit = row.getCell(7);

                if (isCellEmpty(cellCode) && isCellEmpty(cellCodePublication) && isCellEmpty(cellQuantityUsed) && isCellEmpty(cellParentCodeL2) && isCellEmpty(cellGlCodeReceive) && isCellEmpty(cellReceivingUnit)) {
                    break;
                }

                String warehouseCode;
                String parentCodeL2 = "";
                double quantityUsed = 0;
                String codePublication = "";
                String glCodeReceive;
                String receivingUnit = "";
                String errorRowNumber = "Dòng " + (i+1) + " sheet 2: "; /// HoanNNT SSV - 18/4
                if (isCellEmpty(cellCodePublication)) {
                    throw new ApplicationException(errorRowNumber +"Mã ấn phẩm không được để trống"); /// HoanNNT SSV - 18/4
                } else {
                    codePublication = getValueString(cellCodePublication);
                }
                if (isCellEmpty(cellQuantityUsed)) {
                    throw new ApplicationException(errorRowNumber +"Số lượng thanh lý không được để trống"); /// HoanNNT SSV - 18/4
                } else {
                    /// HoanNNT SSV - 18/4 - begin
                    String quantityUsedString = getValueString(cellQuantityUsed);
                    try {
                        quantityUsed = Integer.parseInt(getValueString(cellQuantityUsed).trim());
                    } catch (Exception e) {
                        throw new ApplicationException(errorRowNumber +"Số lượng thanh lý phải là số tự nhiên lớn hơn 0"); /// HoanNNT SSV - 18/4
                    }
                    if (quantityUsed <= 0) {
                        throw new ApplicationException(errorRowNumber +"Số lượng thanh lý phải lớn hơn 0"); /// HoanNNT SSV - 18/4
                    }
                    /// HoanNNT SSV - 18/4 - end
                }
                if (!isCellEmpty(cellCode)) {
                    warehouseCode = getValueString(cellCode);
                } else {
                    throw new ApplicationException(errorRowNumber +"Mã kho không được để trống"); /// HoanNNT SSV - 18/4
                }
                if (isCellEmpty(cellReceivingUnit)) {
                    throw new ApplicationException(errorRowNumber +"Đơn vị nhận không được để trống"); /// HoanNNT SSV - 18/4
                } else {
                    receivingUnit = getValueString(cellReceivingUnit);
                }
                if (!isCellEmpty(cellParentCodeL2)) {
                    parentCodeL2 = getValueString(cellParentCodeL2);
                    /// HoanNNT SSV - 18/4 - begin
                    List<DisposalInventory> inventories = disposalInventoryRepository.findAllByCommodityCodeL2(parentCodeL2);
                    if (CollectionUtils.isEmpty(inventories)) {
                        throw new ApplicationException(errorRowNumber +"Mã HHDV cấp 2 không tồn tại trong hệ thống");
                    }
                    /// HoanNNT SSV - 18/4 - end
                } else {
                    throw new ApplicationException(errorRowNumber +"Mã HHDV cấp 2 không được để trống"); /// HoanNNT SSV - 18/4
                }
                if (!isCellEmpty(cellGlCodeReceive)) {
                    glCodeReceive = getValueString(cellGlCodeReceive);
                }  else {
                    glCodeReceive = ""; /// HoanNNT SSV - 18/4
                    throw new ApplicationException(errorRowNumber +"Mã Đơn vị nhận chi phí không được để trống"); /// HoanNNT SSV - 18/4
                }

                DisposalWarehouse disposalWarehouse = disposalWarehouseRepository.findByCodeOrGlCode(warehouseCode, warehouseCode).orElseThrow(
                        () -> new ApplicationException(errorRowNumber +"Mã kho không tồn tại: " + warehouseCode) /// HoanNNT SSV - 18/4
                );
                /// HoanNNT SSV - 18/4 - begin
                DisposalWarehouse disposalWarehouseReceive = disposalWarehouseRepository.findByCodeOrGlCode(glCodeReceive, glCodeReceive).orElseThrow(
                        () -> new ApplicationException(errorRowNumber +"Mã Đơn vị nhận chi phí không tồn tại: " + glCodeReceive) /// HoanNNT SSV - 18/4
                );
                /// HoanNNT SSV - 18/4 - end
                int amount = (int) quantityUsed;


                List<DisposalInventory> inventories = disposalInventoryRepository.findByCommodityCodeL2AndWarehouseIDAndActiveOrderByCreatedDTGAsc(codePublication, disposalWarehouse.getId(), GlobalConstant.INVENTORY_ACTIVE);
                List<GoodsInventoryDTO> inventoryList = InventoryMapper.INSTANCE.toListDto(inventories);
                if (inventoryList.isEmpty()) {
                    throw new ApplicationException(errorRowNumber +"Mã hàng hóa không tồn tại trong kho: " + codePublication); /// HoanNNT SSV - 18/4

                } else {
                    for (GoodsInventoryDTO inventory : inventoryList) {
                        if (inventoryMap.containsKey(inventory.getInventoryId())) {
                            // Cập nhật Quantity với giá trị từ inventoryMap
                            inventory.setQuantity(inventoryMap.get(inventory.getInventoryId()));
                        }
                    }
                    for (int k = 0; k < inventoryList.size(); k++) {
                        if (amount <= 0) break;

                        GoodsInventoryDTO inventory = inventoryList.get(k);
                        int countTag = transferInventoryTagRepository.countQuantityCard(inventory.getInventoryId());
                        PublicationDetailLiquidationDto dto = new PublicationDetailLiquidationDto();
                        if (k == inventoryList.size() - 1) {
                            if (amount > inventory.getQuantity() - inventory.getExportQuantity() - countTag) {
                                throw new ApplicationException(errorRowNumber +"Số lượng điều chuyển không được lớn hơn số lượng tồn kho, mã hàng hóa: " + codePublication); /// HoanNNT SSV - 18/4
                            }

                            dto.setQuantityUsed(amount);
                            inventoryMap.put(inventory.getInventoryId(), inventory.getQuantity() - amount);
                            amount = 0;
                        } else {
                            dto.setQuantityUsed(Math.min(amount, inventory.getQuantity() - (inventory.getExportQuantity() == null ? 0 : inventory.getExportQuantity()) - countTag));
                            amount -= dto.getQuantityUsed() < 0 ? 0 : dto.getQuantityUsed();
                            inventoryMap.put(inventory.getInventoryId(), inventory.getQuantity() - dto.getQuantityUsed());
                        }
                        if (inventory.getQuantity() - inventory.getExportQuantity() - countTag <= 0) {
                            inventoryMap.put(inventory.getInventoryId(), inventory.getExportQuantity() + countTag);
                            continue;
                        }

                        dto.setCommodityCodeL2(codePublication);
                        dto.setCommodityNameL2(inventory.getCommodityNameL2());
                        dto.setInventoryId(inventory.getInventoryId());
                        dto.setCreatedDTG(LocalDateTime.now());
                        dto.setReceivingUnit(receivingUnit);
                        dto.setParentCommodityCodeL2(parentCodeL2);
                        dto.setWarehouseId(disposalWarehouse.getId());
                        dto.setCostReceivingUnitCode(glCodeReceive);
                        dtoList.add(dto);

                    }
                }
            }
            return dtoList;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }
    }

    @Override
    public DisposalUsageOrdersDto sendApproval(DataSendApproval requestParam, String action,
                                                   HttpServletRequest httpRequest) throws SQLServerException {
        var current = LocalDateTime.now();
        var currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        DisposalWhDisposalUsageOrders order = new DisposalWhDisposalUsageOrders();
        if (Strings.isNotBlank(requestParam.getCode())) {
            order = disposalUsageOrdersRepository.findFirstByCode(requestParam.getCode());
            if (Objects.isNull(order)) {
                return null;
            }
        }
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0274 - PENTEST - begin
        if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
            throw new ApplicationException("Trạng thái phiếu không được trình ký");
        }
        var dataSave = nativeQueryRepository.findAllByCode(requestParam.getCode(), GlobalConstant.NOT_DELETE); /// HoanNNT - MBB - 08/05
        var dataPublication = disposalWhPublicationDetailRepository.findAllByCodeAndDeleted(order.getCode(),
                GlobalConstant.NOT_DELETE);
        /// validate Object BaseMoRequest MB
        if (requestParam.getObjRequest().getMoRequest() != null
                && requestParam.getObjRequest().getMoRequest().getRequestContentObject() != null
                && requestParam.getObjRequest().getMoRequest().getRequestContentObject().getFiles() != null) {

            List<MOFileCommonUploadRequest> files = requestParam.getObjRequest()
                    .getMoRequest().getRequestContentObject().getFiles();
            if (CollectionUtils.isEmpty(files)) {
                throw new ApplicationException("Thiếu File trình ký");
            } else if (files.stream().noneMatch(el->el.getFileType()==0)) {
                throw new ApplicationException("Thiếu File trình ký");
            }
            for (MOFileCommonUploadRequest file : files) {
                if (file.getFileType() != null && (file.getFileType() == 0
                        || file.getFileType() == 1)) {
                    String fileName = file.getFileName();
                    String uploadPathFile = file.getUploadedPath();
                    if (Strings.isNotBlank(uploadPathFile) && !uploadPathFile.toLowerCase().endsWith(".pdf")) {
                        throw new ApplicationException("File trình ký và file phụ lục chỉ chấp nhận file PDF");
                    } else if (Strings.isBlank(fileName) || !fileName.toLowerCase().endsWith(".pdf")) {
                        throw new ApplicationException("File trình ký và file phụ lục chỉ chấp nhận file PDF");
                    }
                }
            }
        }
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0274 - PENTEST - end
        /// Map lại với data truyền vào
        var inventoryInWarehouse = nativeQueryRepository.layFullHangHoaTrongKhoTuMaLenhXuatDung(requestParam.getCode());
        if (CollectionUtils.isNotEmpty(dataSave) || CollectionUtils.isNotEmpty(dataPublication) ) {
            // Lấy lại số lượng ton kho ngay tại thời điểm trình
            Map<Integer, DisposalInventory> inventoryInWarehouseMapping = inventoryInWarehouse.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getInventoryId()))
                    .map(el-> {
                        el.setRemainQuantity((Objects.nonNull(el.getQuantity()) ? el.getQuantity() : 0)
                            - (Objects.nonNull(el.getExportquantity()) ? el.getExportquantity() : 0));
                        return el;
                    })
                    .collect(Collectors.toMap(DisposalInventory::getInventoryId,e->e,(e1,e2)->e1));
            for (DisposalUsageDetailsDto dataDb : dataSave) {
                var dataInWarehouse = inventoryInWarehouseMapping.get(dataDb.getInventoryId());
                if (Objects.nonNull(dataInWarehouse)) {
                    dataDb.setRemainQuantity(dataInWarehouse.getRemainQuantity());
                }
            }
            for (DisposalWhPublicationDetail dataDb : dataPublication) {
                var dataInWarehouse = inventoryInWarehouseMapping.get(dataDb.getInventoryId());
                if (Objects.nonNull(dataInWarehouse)) {
                    dataDb.setQuantity(dataInWarehouse.getRemainQuantity());
                }
            }
        }
        /// validate
        disposalUsageDetailsValidate.validateListInventory(dataSave);
        disposalUsageDetailsValidate.validateListPublication(dataPublication);
        /// HoanNNT - SSV - 15/05 - end
        boolean checkUsingTransfer = false ;
        if (Objects.nonNull(order) && Strings.isNotBlank(order.getDcTransferOrderID())) {
            checkUsingTransfer = true ;
        }
        /// set Data submit
        order.setDeleted(GlobalConstant.NOT_DELETE);
        order.setStatus(GlobalConstant.STATUS_CHO_PHE_DUYET);
        order.setUpdatedDTG(Instant.now());
        order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
        disposalUsageOrdersRepository.save(order);
        /// HoanNNT-Mbbbb-21/4 - begin
        /// log lịch sử
        /// checkHis
        var lstHis = disposalHistoryRepository.findAllByRecordId(order.getCode());
        if (lstHis.stream().noneMatch(el-> Status.CREATED.getValue() == el.getStatus())) {/// HoanNNT - SSVN - 17-05
            DisposalHistory historyCreate = new DisposalHistory();
            historyCreate.setRecordId(requestParam.getCode());
            historyCreate.setChangeDate(current);
            historyCreate.setChangeBy(currentUser);
            historyCreate.setStatus(Status.CREATED.getValue());
            historyCreate.setDescription(GlobalConstant.LOG_HISTORY_CREATE_EXPORT_USING);
            disposalHistoryRepository.save(historyCreate);
        }
        /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - begin
        List <DcTransferDetailsPublicationDTO> listTransferPublication = nativeQueryRepository
                .layAnPhamDiKemTuDieuChuyenBangCodeXuatDung(requestParam.getCode());
        /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - end
        /// HoanNNT-Mbbbb-21/4 - end
        // Nếu Trình phê duyệt thì trừ luôn số lượng tông kho
        if (GlobalConstant.ACTION_TRINH_PHE_DUYET.equalsIgnoreCase(action)) {
            Map<Integer, DisposalInventory> mapInventoryXD = new HashMap<>();
            Map<Integer, DisposalInventory> mapInventoryXDForRollBack = new HashMap<>();
            if (CollectionUtils.isNotEmpty(dataSave)) {
                // Check hàng hóa bị trừ
                if (CollectionUtils.isNotEmpty(inventoryInWarehouse)) {
                    var disposalDetailMappingInventoryId = dataSave.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Objects.nonNull(e.getInventoryId()))
                            .collect(Collectors.groupingBy(DisposalUsageDetailsDto::getInventoryId));
                    for (DisposalInventory item : inventoryInWarehouse) {
                        if (disposalDetailMappingInventoryId.containsKey(item.getInventoryId())) {
                            var disposalDetail = disposalDetailMappingInventoryId.get(item.getInventoryId());
                            mapInventoryXDForRollBack.put(item.getInventoryId(), InventoryMapper.INSTANCE.cloneEntity(item));
                            if (CollectionUtils.isNotEmpty(disposalDetail)) {
                                item.setExportquantity((Objects.nonNull(item.getExportquantity()) ?
                                        item.getExportquantity() : 0)
                                        + disposalDetail.stream()
                                        .filter(Objects::nonNull)
                                        .mapToInt(DisposalUsageDetailsDto::getTotalUsedQuantity)
                                        .sum());
                            }
                            mapInventoryXD.put(item.getInventoryId(), item);
                        }
                    }
                    Map<Integer,List<DcTransferDetailsPublicationDTO>> mapPub = new HashMap<>();
                    if (CollectionUtils.isNotEmpty(listTransferPublication)) {
                        mapPub = listTransferPublication.stream()
                                .filter(Objects::nonNull)
                                .filter(el->Objects.nonNull(el.getDcTransferDetailsId()))
                                .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getDcTransferDetailsId));
                    }
                    Map<Integer,DisposalInventory> mapingInventory = inventoryInWarehouse.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Objects.nonNull(e.getActive()) && GlobalConstant.INVENTORY_ACTIVE.equals(e.getActive()))
                            .filter(e -> Objects.nonNull(e.getInventoryId()))
                            .collect(Collectors.toMap(DisposalInventory::getInventoryId,e->e,(e1,e2)->e1));
                    // Check ấn phẩm bị trừ (ấn phẩm đi kèm lấy từ DC)
                    for (DisposalUsageDetailsDto dto : dataSave) {
                        /// HoanNNT SSV - 22/05 - begin
                        if (Objects.nonNull(order) && Strings.isNotBlank(order.getDcTransferOrderID())
                                && CollectionUtils.isNotEmpty(listTransferPublication)
                                && Objects.nonNull(dto.getDCTransferDetailsID())) {
                            var transferPublicationParent = mapPub.get(dto.getDCTransferDetailsID());
                            if (CollectionUtils.isNotEmpty(transferPublicationParent)) {
                                for (DcTransferDetailsPublicationDTO item : transferPublicationParent) {
                                    if (Objects.isNull(item.getToIdPublication())) {
                                        continue;
                                    }
                                    mapInventoryXDForRollBack.compute(item.getToIdPublication(), (id, el) -> {
                                        if (Objects.isNull(el)) {
                                            // Nếu không tồn tại trong listInventoryXD, thêm mới
                                            var inventoryOrigin = mapingInventory.get(item.getToIdPublication());
                                            return InventoryMapper.INSTANCE.cloneEntity(inventoryOrigin);
                                        }
                                        return el;
                                    });
                                    mapInventoryXD.compute(item.getToIdPublication(), (id, el) -> {
                                        if (Objects.isNull(el)) {
                                            // Nếu không tồn tại trong listInventoryXD, thêm mới với số lượng bị trừ theo login
                                            var inventoryOrigin = mapingInventory.get(item.getToIdPublication());
                                            if (Objects.nonNull(inventoryOrigin)) {
                                                inventoryOrigin.setExportQuantityDecimal(
                                                        (Objects.nonNull(inventoryOrigin.getExportQuantityDecimal()) ?
                                                                inventoryOrigin.getExportQuantityDecimal() : BigDecimal.ZERO)
                                                                .add(((Objects.nonNull(dto.getTotalUsedQuantity()) ?
                                                                        new BigDecimal(dto.getTotalUsedQuantity()) : BigDecimal.ZERO)
                                                                        .multiply(Objects.nonNull(item.getRatio()) ?
                                                                                item.getRatio() : BigDecimal.ZERO))));
                                            }
                                            return inventoryOrigin;
                                        } else {
                                            // Nếu tồn tại, trừ thêm theo login
                                            el.setExportQuantityDecimal(
                                                    (Objects.nonNull(el.getExportQuantityDecimal()) ?
                                                            el.getExportQuantityDecimal() : BigDecimal.ZERO)
                                                            .add(((Objects.nonNull(dto.getTotalUsedQuantity()) ?
                                                            new BigDecimal(dto.getTotalUsedQuantity()) : BigDecimal.ZERO)
                                                            .multiply(Objects.nonNull(item.getRatio()) ?
                                                                    item.getRatio() : BigDecimal.ZERO))));
                                            return el;
                                        }
                                    });
                                }
                            }
                            /// HoanNNT SSV - 22/05 - end
                        }
                    }
                }       /// HoanNNT SSV - 22/05 - end
                // Đánh dấu ID thẻ
                var soTagCapNhat = nativeQueryRepository.capNhatIdTheXuatDungTheoMaLenhXuatDung(requestParam.getCode(),
                        GlobalConstant.INVENTORY_TAG_SEND_APPROVAL_EXPORT_USING);
                log.info("Phê duyệt luồng xuất dùng mã đề nghị " + requestParam.getCode()
                        + ": Đã cập nhật " + soTagCapNhat + " tag theo lệnh");
            }

            if (CollectionUtils.isNotEmpty(dataPublication)) {
                // Check ấn phẩm bị trừ
                var dataPublicationMappingInventoryId = dataPublication.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Objects.nonNull(e.getInventoryId()))
                        .collect(Collectors.toMap(DisposalWhPublicationDetail::getInventoryId,
                                e -> e, (e1, e2) -> e1));
                for (DisposalInventory item : inventoryInWarehouse) {
                    if (dataPublicationMappingInventoryId.containsKey(item.getInventoryId())) {
                        mapInventoryXDForRollBack.compute(item.getInventoryId(), (id, el) -> {
                            if (Objects.isNull(el)) {
                                // Nếu không tồn tại trong listInventoryXD, thêm mới
                                return InventoryMapper.INSTANCE.cloneEntity(item);
                            }
                            return el;
                        });
                        var publication = dataPublicationMappingInventoryId.get(item.getInventoryId());
                        mapInventoryXD.compute(item.getInventoryId(), (id, el) -> {
                            if (Objects.isNull(el)) {
                                // Nếu không tồn tại trong listInventoryXD, thêm mới với số lượng bị trừ theo login
                                item.setExportQuantityDecimal(
                                        (Objects.nonNull(item.getExportQuantityDecimal()) ?
                                                item.getExportQuantityDecimal() : BigDecimal.ZERO)
                                                .add(((Objects.nonNull(publication.getTotalPublications()) ?
                                                        new BigDecimal(publication.getTotalPublications()) : BigDecimal.ZERO))));
                                return item;
                            } else {
                                // Nếu tồn tại, trừ thêm theo login
                                el.setExportQuantityDecimal(
                                        (Objects.nonNull(el.getExportQuantityDecimal()) ?
                                                el.getExportQuantityDecimal() : BigDecimal.ZERO)
                                                .add(((Objects.nonNull(publication.getTotalPublications()) ?
                                                        new BigDecimal(publication.getTotalPublications()) : BigDecimal.ZERO))));
                                return el;
                            }
                        });
                    }
                }
            }
            List<DisposalInventory> listInventoryXD = mapInventoryXD.values().stream().toList();
            if (CollectionUtils.isNotEmpty(listInventoryXD)) {
                listInventoryXD.forEach(el->{
                    // Cộng thêm với trường hợp ấn phẩm đi kèm theo tỷ lệ có tỷ lệ lẻ
                    // -> làm tròn trước khi công vào số tổng
                    if (Objects.nonNull(el.getExportQuantityDecimal())) {
                        el.setExportquantity((Objects.nonNull(el.getExportquantity()) ?
                                el.getExportquantity() : 0)
                                + el.getExportQuantityDecimal().setScale(0,RoundingMode.HALF_UP).intValueExact());
                    }
                });
//                disposalInventoryRepository.saveAll(listInventoryXD);
                var soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheXuatDungTheoList(listInventoryXD);
                log.info("Phê duyệt luồng xuất dùng mã đề nghị " + requestParam.getCode()
                        + ": Đã cập nhật " + soTheCapNhat + " thẻ theo lệnh");
            }

            // Trình ký MO
            if (Objects.nonNull(requestParam.getObjRequest())) {
                if (Objects.nonNull(requestParam.getObjRequest().getExRequest())) {
                    requestParam.getObjRequest().getExRequest().setRefId(NumberUtils.integerToLong(order.getOrderId()));
                }
                if (Objects.nonNull(requestParam.getObjRequest().getMoRequest())) {
                    requestParam.getObjRequest().getMoRequest().setRefId(NumberUtils.integerToLong(order.getOrderId()));
                }
                try {
                    approvalService.approveStart(requestParam.getObjRequest(),
                            ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(), httpRequest);
                } catch (Exception e) {
                    log.error("Trình ký MO failed: "+ e.getMessage());
                    log.error(e.getMessage(), e);
                    // Rollback số liệu
                    order = disposalUsageOrdersRepository.findFirstByCode(requestParam.getCode());
                    order.setStatus(Status.CREATED.getValue());
                    disposalUsageOrdersRepository.save(order);
                    log.error("Trình ký MO failed, Rollback Lệnh Complete");
                    // Đánh dấu ID thẻ
                    var soTagCapNhat = nativeQueryRepository.capNhatIdTheXuatDungTheoMaLenhXuatDung(requestParam.getCode(),
                            GlobalConstant.INVENTORY_TAG_ACTIVE);
                    log.error("Trình ký MO failed, Rollback "+soTagCapNhat+" ID thẻ Complete");
                    //Rollback SlHH
                    List<DisposalInventory> listInventoryRollback = mapInventoryXDForRollBack.values().stream().toList();
                    var soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheXuatDungTheoList(listInventoryRollback);
                    log.error("Trình ký MO failed, Rollback Số lượng "+soTheCapNhat+" thẻ Complete");

                }
            }
        }
        return DisposalUsageOrdersMapper.INSTANCE.toDto(order);
    }


    @Override
    public DisposalWhDisposalUsageOrders importExportUsing(String importType, MultipartFile file, String currentCode,
                                                            String currentUser, HttpServletRequest request)
            throws ApplicationException {
        currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        if (!isFileSizeValid(file)) {
            throw new ApplicationException("Dung lượng file không quá 10MB");
        }
        if (!isFileFormatValid(file)) {
            throw new ApplicationException("File import không đúng format");
        }
        DisposalWhDisposalUsageOrders order = null;
        if (Strings.isNotBlank(currentCode)) {
            /// nếu đã có code => order đã được tạo => find order
            order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
            if (Objects.isNull(order)) {
                /// nếu không có order => tạo order
                order = createDisposalWhDisposalUsageOrders(currentUser, GlobalConstant.ACTION_LUU_NHAP, null);
            }
        } else {
            /// nếu chưa có code => action đang là bước lưu nháp (chưa hình thành lệnh) => tạo order nháp
            order = createDisposalWhDisposalUsageOrders(currentUser, GlobalConstant.ACTION_LUU_NHAP, null);
        }
        order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_INPROCESS);
        order.setLogError(null);
        disposalUsageOrdersRepository.save(order);
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0278 - PENTEST - begin
        if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
            throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc thêm thông tin");
        }
        byte[] fileBytes;
        String fileName = file.getOriginalFilename();
        String token = request.getHeader("Authorization");
        String resourceCode = request.getHeader("resourceCode");
        String resourceId = request.getHeader("resourceId");
        String clientMessageId = request.getHeader("clientMessageId");
        try {
            fileBytes = file.getBytes();
        } catch (IOException e) {
            throw new ApplicationException("Có lỗi khi cố đọc file, vui lòng kiểm tra lại");
        }
//        if (Objects.nonNull(fileBytes) && fileBytes.length > 0) {
//            context.getBean(DisposalDisposalDisposalUsageDetailsServiceImpl.class).readingFileExportUsing(importType,
//                    fileBytes, order.getCode(), currentUser, fileName, token, resourceCode, resourceId, clientMessageId);
//        }
        // Call luôn ngầm
        disposalUsageFacadeService.startImportNormalCard(importType, fileBytes, order.getCode(),
                currentUser, fileName, token, resourceCode, resourceId, clientMessageId);
        return order;
    }

    @Override
    public Page<InventoryDto> getListDataByCode(DisposalUsageDetailsSearchParam requestParam) {
        if (Objects.nonNull(requestParam)
                && Strings.isNotBlank(requestParam.getCode())) {
            Sort sort = Sort.by(Sort.Direction.DESC, "createdDTG");
            Pageable pageable = PageRequest.of(requestParam.getPage(), requestParam.getSize(), sort);
            var specification = createSpecificationWhDisposalUsageDetails(requestParam);
            var pageEntity = disposalUsageDetailsRepository.findAll(specification, pageable);
            var order = disposalUsageOrdersRepository.findByCodeAndDeleted(requestParam.getCode(),/// HoanNNT SSV - 22/05 - begin
                    GlobalConstant.NOT_DELETE);
            if (!pageEntity.isEmpty()) {
                var inventoryDtoList = pageEntity.stream()
                        .map(InvInventoryMapper.INSTANCE::toDto).toList();

                // Lấy list common content hỗ trợ ô select bõ trên FE
                List<CommonDto> listReasonUsing = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG);
                var commonLoaiXuat = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_LOAI_XUAT);
                var commonContent = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG);
                var optionLoaiXuat = OptionSelectBoxMapper.INSTANCE.toListOptionSelectBox(commonLoaiXuat);
                var commonPrintLocation = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_NOI_IN); /// HoanNNT SSV - 18/4
                var optionContentXuatDung = OptionSelectBoxMapper.INSTANCE
                        .toListOptionSelectBox(commonContent.stream()
                                .filter(option ->
                                        GlobalConstant.COMMON_GROUP_1.equals(option.getCommonGroup()))
                                .toList());
                var optionContentXuatHuy = OptionSelectBoxMapper.INSTANCE
                        .toListOptionSelectBox(commonContent.stream()
                                .filter(option ->
                                        GlobalConstant.COMMON_GROUP_2.equals(option.getCommonGroup()))
                                .toList());
                var mappingLoaiXuat = commonLoaiXuat.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Strings.isNotBlank(e.getCommonCode()) && Strings.isNotBlank(e.getCommonName()))
                        .collect(Collectors.toMap(CommonDto::getCommonCode, CommonDto::getCommonName, (e1, e2) -> e1));
                var mappingContent = commonContent.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Strings.isNotBlank(e.getCommonCode()) && Strings.isNotBlank(e.getCommonName()))
                        .collect(Collectors.toMap(CommonDto::getCommonCode, CommonDto::getCommonName, (e1, e2) -> e1));
                /// HoanNNT SSV - 18/4 - begin
                var mappingPrintLocation = commonPrintLocation.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Strings.isNotBlank(e.getCommonCode()) && Strings.isNotBlank(e.getCommonName()))
                        .collect(Collectors.toMap(CommonDto::getCommonCode, CommonDto::getCommonName, (e1, e2) -> e1));
                /// HoanNNT SSV - 18/4 - end
                var warehouse = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
                List<OptionSelectBox> optionWarehouse = new ArrayList<>();
                if (Objects.nonNull(warehouse) && !warehouse.isEmpty()) {
                    var dataFilter = warehouse.stream()
                            .filter(Objects::nonNull)
                            .filter(el->Strings.isNotBlank(el.getGLCode()))
                            .filter(el->!el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                            .distinct()
                            .toList();
                    for (var data : dataFilter) {
                        var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                        var textLabel = parts.length >= 3 ? parts[1] :
                                parts.length >= 1 ? parts[0] : String.valueOf(data.getName());
                        OptionSelectBox option = new OptionSelectBox();
                        option.setValue(data.getGLCode());
                        option.setLabel(data.getGLCode() + " - " + textLabel);
                        optionWarehouse.add(option);
                    }
                }

                if (CollectionUtils.isNotEmpty(inventoryDtoList)) {
//                    List<String> commodityCode = inventoryDtoList.stream()
//                            .filter(Objects::nonNull)
//                            .map(InventoryDto::getCommodityCodeL2)
//                            .filter(Strings::isNotBlank)
//                            .distinct()
//                            .toList();
//                    var listInventoryPublication = getAccompanyingPublicationByCommondityCode(commodityCode);
                    /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - end
                    /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - begin
                    List <DcTransferDetailsPublicationEntity> listTransferPublication = new ArrayList<>();
                    var listTransferDetailsID = inventoryDtoList.stream()
                            .filter(Objects::nonNull)
                            .map(InventoryDto::getDCTransferDetailsID)
                            .filter(Objects::nonNull)
                            .distinct().toList();
                    if (CollectionUtils.isNotEmpty(listTransferDetailsID)) {
                        var listTransferDetailsIDPartition = ListUtils.partition(listTransferDetailsID, 500);
                        listTransferPublication = listTransferDetailsIDPartition.stream()
                                .flatMap(ids -> dcTransferDetailsPublicationRepository
                                        .findAllByDcTransferDetailsIdInAndDeleted(ids,
                                                GlobalConstant.NOT_DELETE).stream())
                                .toList();
                    }
                    /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - end
                    // lấy FeeCode từ CommondityTypeCategory
                    var commodityTypeCategory = disposalCommodityTypeCategoryRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
                    // lấy NameCardPortal từ CommondityTypeCategory
                    Map<Long, String> mappingCardPortal = new HashMap<>();
                    Map<String, String> mappingCardPortal2 = new HashMap<>(); /// HOANNNT - SSVN - 26/4 fix bug mantis
                    if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
                        mappingCardPortal = commodityTypeCategory.stream()
                                .filter(Objects::nonNull)
                                .filter(el -> Strings.isNotBlank(el.getNameCardPortal()))
                                .collect(Collectors.toMap(DisposalCommodityTypeCategory::getId,
                                        DisposalCommodityTypeCategory::getNameCardPortal, (e1, e2) -> e1));
                        /// HOANNNT - SSVN - 26/4 fix bug mantis - begin
                        mappingCardPortal2 = commodityTypeCategory.stream()
                                .filter(Objects::nonNull)
                                .filter(el -> Strings.isNotBlank(el.getNameCardPortal()))
                                .collect(Collectors.toMap(DisposalCommodityTypeCategory::getCode,
                                        DisposalCommodityTypeCategory::getNameCardPortal, (e1, e2) -> e1));
                    }
                    Map<Long, String> finalMappingCardPortal = mappingCardPortal;
                    Map<String, String> finalMappingCardPortal2 = mappingCardPortal2;
                    /// HOANNNT - SSVN - 26/4 fix bug mantis - end
                    List<DcTransferDetailsPublicationEntity> finalListTransferPublication = listTransferPublication;/// HoanNNT SSV - 22/05 - begin
                    inventoryDtoList.forEach(el -> {
                        el.setOptiondisposalType(optionLoaiXuat);
                        el.setOptioncontentNotFilter(listReasonUsing);
                        if (GlobalConstant.COMMON_CODE_XUAT_DUNG.equalsIgnoreCase(el.getDisposalType())) {
                            el.setOptioncontent(optionContentXuatDung);
                        } else if (GlobalConstant.COMMON_CODE_XUAT_HUY.equalsIgnoreCase(el.getDisposalType())) {
                            el.setOptioncontent(optionContentXuatHuy);
                        }
                        el.setOptioncostReceivingUnitCode(optionWarehouse);
                        if (Strings.isNotBlank(el.getDisposalType())
                                && Strings.isNotBlank(mappingLoaiXuat.get(el.getDisposalType()))) {
                            el.setDisposalTypeName(mappingLoaiXuat.get(el.getDisposalType()));
                        }
                        if (Strings.isNotBlank(el.getContent())
                                && Strings.isNotBlank(mappingContent.get(el.getContent()))) {
                            el.setContentText(mappingContent.get(el.getContent()));
                        }
                        /// HoanNNT SSV - 18/4 - begin
                        if (Strings.isNotBlank(el.getPrintLocation())
                                && Strings.isNotBlank(mappingPrintLocation.get(el.getPrintLocation()))) {
                            el.setPrintLocationText(mappingPrintLocation.get(el.getPrintLocation()));
                        }
                        /// HoanNNT SSV - 18/4 - end
                        /// HoanNNT SSV - 22/05 - begin
                        if (Objects.nonNull(order) && Strings.isNotBlank(order.getDcTransferOrderID())
                                && CollectionUtils.isNotEmpty(finalListTransferPublication)
                                && Objects.nonNull(el.getDCTransferDetailsID())) {
                            var transferPublicationParent = finalListTransferPublication.stream()
                                    .filter(Objects::nonNull)
                                    .filter(transfer->
                                            Objects.nonNull(transfer.getDcTransferDetailsId())
                                                    && transfer.getDcTransferDetailsId().equals(el.getDCTransferDetailsID()))
                                    .toList();
                            if (CollectionUtils.isNotEmpty(transferPublicationParent)) {
                                el.setParents(
                                        transferPublicationParent.stream()
                                                .map(InventoryDto::new) ///HoanNNT -- SSV -- 14/05
                                                .toList());
                                el.setParentFilter(el.getParents());
                            }
                        }
//                        else if (Strings.isNotBlank(el.getCommodityCodeL2())) { ///HoanNNT -- MBB -- 22/07 - begin
//                            el.setParents(listInventoryPublication.stream()
//                                    .filter(e -> Strings.isNotBlank(e.getCommodityCode()) && Objects.nonNull(e.getWareHouseID()))
//                                    .filter(e -> el.getCommodityCodeL2().contains(e.getCommodityCode())
//                                            && e.getWareHouseID().equals(el.getWareHouseID()))
//                                    .toList());
//                            if (CollectionUtils.isNotEmpty(el.getParents()) && Strings.isNotBlank(el.getPrintLocation())) {
//                                el.setParentFilter(el.getParents().stream()
//                                        .filter(e -> Strings.isNotBlank(e.getPrintLocation()))
//                                        .filter(e -> e.getPrintLocation().equalsIgnoreCase(el.getPrintLocation()))
//                                        .toList());
//                            }
//                        }
                        ///HoanNNT -- MBB -- 22/07 - end
                        el.setRemainQuantity(el.getQuantity());
                        if (Objects.nonNull(el.getCommodityTypeCategoryID())) {
                            if (Strings.isNotBlank(finalMappingCardPortal.get(el.getCommodityTypeCategoryID()))) {
                                el.setNameCardPortal(finalMappingCardPortal.get(el.getCommodityTypeCategoryID()));
                            }
                        }
                        if (Strings.isBlank(el.getNameCardPortal()) &&
                                Strings.isNotBlank(finalMappingCardPortal2.get(el.getCommodityCodeL2()))) {/// HOANNNT - SSVN - 26/4 fix bug mantis
                            el.setNameCardPortal(finalMappingCardPortal2.get(el.getCommodityCodeL2()));/// HOANNNT - SSVN - 26/4 fix bug mantis
                        }
                        if (Strings.isNotBlank(el.getCostReceivingUnitCode())) {
                            var glView = optionWarehouse.stream().filter(Objects::nonNull)
                                    .filter(gl -> el.getCostReceivingUnitCode().trim().equalsIgnoreCase(gl.getValue().trim()))
                                    .findFirst().orElse(null);
                            if (Objects.nonNull(glView)) {
                                el.setCostReceivingUnitCodeView(glView.getLabel());
                            }
                        }
                    });
                }
                return new PageImpl<>(inventoryDtoList, pageable, pageEntity.getTotalElements());
            }
        }
        return null;
    }


    @Override
    public void deleteByCode(String code) {
        if (Strings.isBlank(code)) {
            throw new ApplicationException("Không nhận diện được mã đề nghị"); // 26/04/2025 HoanNNT - fix bugs mantis
        }
        List<DisposalWhDisposalUsageDetails> list = disposalUsageDetailsRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        List<DisposalWhPublicationDetail> listPublicationDetails = disposalUsageOrdersRepository.findPublicationDetailBydisposalUsageOrdersCode(code);

        for (DisposalWhDisposalUsageDetails disposalUsageDetails : list) {
            disposalUsageDetails.setDeleted(GlobalConstant.IS_DELETE);
        }
        for (DisposalWhPublicationDetail publicationDetail : listPublicationDetails) {
            publicationDetail.setDeleted(GlobalConstant.IS_DELETE);
        }
        disposalWhPublicationDetailRepository.saveAll(listPublicationDetails);
        disposalUsageDetailsRepository.saveAll(list);

    }


    @Override
    public byte[] exportReport(String startTime, String endTime, String codes) throws IOException {
        List<String> listCode = List.of(codes.split(","));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        LocalDateTime startDate = LocalDateTime.parse(startTime + " 00:00", formatter);
        LocalDateTime endDate = LocalDateTime.parse(endTime + " 23:59", formatter);


        List<IExportWarehouseDTO> list = disposalUsageDetailsRepository.findWarehouseExport(startDate, endDate, listCode);

        String filePath = "template/BC_QL_PHOI_AN_PHAM.xlsx";

        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();


        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("BC xuat kho");
        int rowIndex = 11;
        int index = 0;
        int startData = rowIndex + 1;


        sheet.getRow(5).getCell(4).setCellValue("Từ ngày " + startTime + " đến ngày " + endTime);

        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 10);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);

        for (IExportWarehouseDTO rowData : list) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;

            Object[] cellValues = {
                    index,
                    rowData.getCommodityCodeL1(),
                    rowData.getCommodityNameL1(),
                    rowData.getCommodityCodeL2(),
                    rowData.getCommodityNameL2(),
                    rowData.getCode(),
                    rowData.getUpdatedDTG(),
                    rowData.getUnit(),
                    rowData.getUnitPrice(),
                    rowData.getTotal(),
                    rowData.getTotalAmount() == null ? 0 : rowData.getTotalAmount().intValue()
            };
            for (int i = 0; i < cellValues.length; i++) {
                Cell cell = row.createCell(i);
                cell.setCellStyle(cellStyle);
                if (cellValues[i] instanceof String) {
                    cell.setCellValue((String) cellValues[i]);
                } else if (cellValues[i] instanceof Integer) {
                    cell.setCellValue((Integer) cellValues[i]);
                }
            }
        }
        sheet.getRow(rowIndex).getCell(10).setCellFormula("SUM(K" + startData + ":K" + rowIndex + ")");

        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    @Override
    public List<InventoryDto> getListForCheck(String warehouseId) {
        if (Strings.isNotBlank(warehouseId)) {
            try {
                int warehouseIdInt = Integer.parseInt(warehouseId);
                var inventoryEntity = disposalInventoryRepository.findByWarehouseIDAndActive(warehouseIdInt,
                        GlobalConstant.INVENTORY_ACTIVE);
                if (CollectionUtils.isNotEmpty(inventoryEntity)) {
                    // lấy ContractNo từ Assignment
                    var listGoodsReceiptNoteDetailID = inventoryEntity.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Objects.nonNull(e.getGoodsReceiptNoteDetailID()))
                            .map(DisposalInventory::getGoodsReceiptNoteDetailID).distinct()
                            .toList();
                    var listGoodsReceiptID = ListUtils.partition(listGoodsReceiptNoteDetailID, 500);
                    var contractNo = listGoodsReceiptID.stream()
                            .flatMap(ids -> nativeQueryRepository.getListContractNo(ids).stream())
                            .toList();
                    Map<String, String> mappingContractNo = new HashMap<>();
                    if (CollectionUtils.isNotEmpty(contractNo)) {
                        mappingContractNo = contractNo.stream()
                                .filter(Objects::nonNull)
                                .filter(el -> Strings.isNotBlank(el.getValue()))
                                .collect(Collectors.toMap(KeyAndValue::getKey, KeyAndValue::getValue, (e1, e2) -> e1));
                    }
                    var dtos = InvInventoryMapper.INSTANCE.toListDto(inventoryEntity);

                    Map<String, String> finalMappingContractNo = mappingContractNo;
                    dtos.forEach(el -> {
                        if (Objects.nonNull(el.getGoodsReceiptNoteDetailID())) {
                            el.setContractNo(finalMappingContractNo.get(el.getGoodsReceiptNoteDetailID().toString()));
                        }
                    });
                    return dtos;
                }
            } catch (Exception e) {
                //todo
            }
        }
        return new ArrayList<>();
    }

    @Override
    @Transactional
    public ExportDocumentDto exportDocumentAndSaveDraftLiquidation(LiquidationDetailDto liquidationDto) {
        /// HoanNNT - MBB - BUG-C0425-0264 - 23/04 - begin
        if (liquidationDto.getCode() != null && !liquidationDto.getCode().isEmpty()) {
            DisposalWhDisposalUsageOrders disposalWhDisposalUsageOrders = disposalUsageOrdersRepository.findByCodeAndDeleted(liquidationDto.getCode(), GlobalConstant.NOT_DELETE);
            List<IDisposalUsageDetails>  disposalWhDisposalUsageDetailsList =  disposalUsageOrdersRepository.findListBydisposalUsageOrdersCode(liquidationDto.getCode());
            if (Objects.isNull(disposalWhDisposalUsageOrders)) {
                throw new ApplicationException("Không tìm thấy mã đề nghị " + liquidationDto.getCode() + ", vui lòng kiểm tra lại.");
            }
            if (CollectionUtils.isEmpty(disposalWhDisposalUsageDetailsList)) {
                throw new ApplicationException("Không tìm thấy hàng hóa theo mã đề nghị " + liquidationDto.getCode() + ", vui lòng kiểm tra lại.");
            }
            var liquidationDetailsDto = disposalWhDisposalUsageDetailsList.stream()
                    .map(DisposalUsageDetailsDto::new)
                    .toList();

            return createFileWordExcel(liquidationDetailsDto, disposalWhDisposalUsageOrders, liquidationDto);
        }
        return null;
        /// HoanNNT - MBB - BUG-C0425-0264 - 23/04 - end
    }

    @Override
    public byte[] getTemplateLiquidation() {
        ClassPathResource resource = new ClassPathResource("template/template_thanh_ly.xlsx");
        if (!resource.exists()) {
            return new byte[0];
        }
        List<DisposalCommodityTypeCategory> list = disposalCommodityTypeCategoryRepository.findByLevelAndStatusAndDeleted(GlobalConstant.LEVEL_3,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,GlobalConstant.NOT_DELETE);
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.createSheet("List code l2");
            Row headerRow = sheet.createRow(Constant.NUMBER_ZERO);
            for (Excel.CommodityCodeL2Enum header : Excel.CommodityCodeL2Enum.values()) {
                Cell cell = headerRow.createCell(header.getRowNumber());
                cell.setCellValue(header.getDescription());
                cell.setCellStyle(createHeaderCellStyle(workbook));
            }

            int rowNum = Constant.NUMBER_ONE;
            for (DisposalCommodityTypeCategory data : list) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(Excel.CommodityCodeL2Enum.STT.getRowNumber()).setCellValue((double) rowNum - 1);
                row.createCell(Excel.CommodityCodeL2Enum.CODE.getRowNumber()).setCellValue(data.getCode());
                row.createCell(Excel.CommodityCodeL2Enum.NAME.getRowNumber()).setCellValue(data.getName());

                for (int i = Constant.NUMBER_ZERO; i < Excel.CommodityCodeL2Enum.values().length; i++) {
                    row.getCell(i).setCellStyle(createCellStyle(workbook));
                }
            }
            for (Excel.CommodityCodeL2Enum header : Excel.CommodityCodeL2Enum.values()) {
                sheet.autoSizeColumn(header.getRowNumber());
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new ApplicationException("Có lỗi xảy ra");
        }
    }

    @Override
    public void exportFileExportUsing(String code, String type) {
        var order = submitTransferOrder(code); /// HoanNNT fix bugs ảnh hưởng bởi pentest BUG-C0425-0279
        if (Objects.isNull(order)) {
            throw new ApplicationException("Không tìm thấy mã lệnh " + code);
        }
        if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
            throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc xóa file");
        }
        // Generate file
        if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equals(type)) {
            /// xóa đề nghị hạch toán hóa đơn 2 file còn lại tự đè
            var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(fileCheck)) {
                var fileDelete = fileCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(f -> f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_HOA_DON.trim())
                                || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_HOA_DON_PDF.trim())
                                || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS.trim())
                                || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS_PDF.trim()))
                        .toList();
                if (CollectionUtils.isNotEmpty(fileDelete)) {
                    fileDelete.forEach(f -> {
                        f.setDeleted(GlobalConstant.IS_DELETE);
                    });
                    attachmentRepository.saveAll(fileDelete);
                }
            }
            // File Đề nghị hạch toán
            writeExcel.exportRecommendAccounting(order.getCode(), NumberUtils.integerToLong(order.getOrderId()), type);
            // File Bảng kê phân bổ số lượng
            writeExcel.exportQuantityAllocation(order.getCode(), NumberUtils.integerToLong(order.getOrderId()), type);
            // File Phân bổ theo chi nhánh
            writeExcel.exportAllocationTableByIssuingBranch(order.getCode(), NumberUtils.integerToLong(order.getOrderId()), type);
            // File Phân bổ theo khối
            writeExcel.exportAllocationTableByUnit(order.getCode(), NumberUtils.integerToLong(order.getOrderId()));
            // File tổng hợp gửi kinh doanh
            writeExcel.exportDataSummaryFileSendBusiness(order.getCode(), NumberUtils.integerToLong(order.getOrderId()));
        } else if (GlobalConstant.TRINH_PHE_DUYET_VAT_TU.equals(type)) {
            /// xóa đề nghị hạch toán, khối và kinh doanh, 2 file còn lại tự đè
            var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(fileCheck)) {
                var fileDelete = fileCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(f -> f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_PDF.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI_PDF.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH_PDF.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH_PDF.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG.trim())
                        || f.getFileName().trim().equalsIgnoreCase(GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG_PDF.trim()))
                        .toList();
                if (CollectionUtils.isNotEmpty(fileDelete)) {
                    fileDelete.forEach(f -> {
                        f.setDeleted(GlobalConstant.IS_DELETE);
                    });
                    attachmentRepository.saveAll(fileDelete);
                }
            }
            // File Đề nghị hạch toán
            writeExcel.exportRecommendAccounting(order.getCode(), NumberUtils.integerToLong(order.getOrderId()), type);
//            // File Bảng kê phân bổ số lượng
//            writeExcel.exportQuantityAllocation(order.getCode(), NumberUtils.integerToLong(order.getOrderId()), type);
            // File Phân bổ theo chi nhánh
            writeExcel.exportBangTongHoCapPhatATMPOSVeCN(order.getCode(), NumberUtils.integerToLong(order.getOrderId()), type);

        }

    }

    @Override
    public Resource downloadTemplateCustom(String originComponentType, String importType) {
        try {
            StringBuilder path = new StringBuilder();
            path.append("template/");
            String fileName = "";
            switch (originComponentType) {
                case GlobalConstant.COMPONENT_TYPE_EXPORT_USING: {
                    fileName = switch (importType) {
                        case GlobalConstant.IMPORT_TYPE_IMPORT_BY_SET -> "template_import_by_set.xlsx";
                        case GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT -> "template_import_by_odd_lot.xlsx";
                        default -> "";
                    };
                    break;
                }
                default: {
                    break;
                }
            }
            Resource resource = null;
            // generate Data cho file
            switch (originComponentType) {
                case GlobalConstant.COMPONENT_TYPE_EXPORT_USING: {
                    resource = switch (importType) {
                        case GlobalConstant.IMPORT_TYPE_IMPORT_BY_SET ->
                                writeExcel.generateDataToTemplateImportBySet(path.append(fileName).toString());
                        case GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT ->
                                writeExcel.generateDataToTemplateImportByOddLot(path.append(fileName).toString());
                        default -> null;
                    };
                    break;
                }
                default: {
                    break;
                }
            }
            if (Objects.isNull(resource) || !resource.exists()) {
                return null;
            }
            return resource;
        } catch (Exception e) {
            throw new ApplicationException(e.getMessage());
        }
    }

    @Override
    public Page<InventoryDto> getListPublicationDetailByWarehouseIdAndKey(DisposalUsageDetailsSearchParam requestParam) {

        Sort sort = Sort.by(Sort.Direction.DESC, "createdDTG");
        Pageable pageable = PageRequest.of(requestParam.getPage(), GlobalConstant.MAX_PAGE_SIZE, sort);
        var specification = createSpecificationInventory(requestParam, GlobalConstant.CODE_AN_PHAM);
//        var result = nativeQueryRepository.getPageInventoryDtoWithParam(requestParam, pageable);
//        var total = nativeQueryRepository.getPageSizeInventoryDtoWithParam(requestParam, pageable);
        var entity = disposalInventoryRepository.findAll(specification, pageable);
        var result = entity.map(InvInventoryMapper.INSTANCE::toDto);
        // Lấy data option và data join từ bảng khác
        var commonLoaiXuat = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_LOAI_XUAT);
        var optionLoaiXuat = OptionSelectBoxMapper.INSTANCE.toListOptionSelectBox(commonLoaiXuat);
        var warehouse = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
        List<OptionSelectBox> optionWarehouse = new ArrayList<>();
        if (Objects.nonNull(warehouse) && !warehouse.isEmpty()) {
            var dataFilter = warehouse.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getGLCode()))
                    .filter(el->!el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                    .distinct()
                    .toList();
            for (var data : dataFilter) {
                var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                var textLabel = parts.length >= 3 ? parts[1] :
                        parts.length >= 1 ? parts[0] : String.valueOf(data.getName());
                OptionSelectBox option = new OptionSelectBox();
                option.setValue(data.getGLCode());
                option.setLabel(data.getGLCode() + " - " + textLabel);
                optionWarehouse.add(option);
            }
        }
        // lấy ContractNo từ Assignment
        var listGoodsReceiptNoteDetailID = entity.stream()
                .filter(Objects::nonNull)
                .map(DisposalInventory::getGoodsReceiptNoteDetailID)
                .filter(Objects::nonNull).distinct()
                .toList();
        var listGoodsReceiptID = ListUtils.partition(listGoodsReceiptNoteDetailID, 500);
        var contractNo = listGoodsReceiptID.stream()
                .flatMap(ids -> nativeQueryRepository.getListContractNo(ids).stream())
                .toList();
        Map<String, String> mappingContractNo = new HashMap<>();
        if (CollectionUtils.isNotEmpty(contractNo)) {
            mappingContractNo = contractNo.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getValue()))
                    .collect(Collectors.toMap(KeyAndValue::getKey, KeyAndValue::getValue, (e1, e2) -> e1));
        }
        // mapping
        if (result.getTotalElements() > 0) {
            Map<String, String> finalMappingContractNo = mappingContractNo;
            result.forEach(el -> {
                el.setOptiondisposalType(optionLoaiXuat);
                el.setOptioncostReceivingUnitCode(optionWarehouse);
                if (Objects.nonNull(el.getGoodsReceiptNoteDetailID())) {
                    el.setContractNo(finalMappingContractNo.get(el.getGoodsReceiptNoteDetailID().toString()));
                }
            });
        }

        return result;
    }

    /**
     * Hàm lưu chi tiết hàng hóa trong lệnh xuất dùng
     *
     * @param dto
     * @param action
     * @param currentUser
     * @return
     */
    @Override
    @Transactional
    public DisposalUsageDetailsDto saveDisposalUsageDetails(DisposalUsageDetailsDto dto, String action,
                                                            String currentUser) {
        currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        var current = LocalDateTime.now();
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - begin
        if (Objects.isNull(dto.getInventoryId())) {
            throw new ApplicationException("Không xác định được hàng hóa trong kho do thiếu ID");
        }
        var inventoryOrigin = disposalInventoryRepository.findByInventoryId(dto.getInventoryId())
                .orElseThrow(()-> new ApplicationException("Không xác định được hàng hóa trong kho")
                );
        dto.setRemainQuantity((Objects.nonNull(inventoryOrigin.getQuantity()) ? inventoryOrigin.getQuantity() : 0)
                - (Objects.nonNull(inventoryOrigin.getExportquantity()) ? inventoryOrigin.getExportquantity() : 0));
        dto.setCommodityCodeL0(inventoryOrigin.getCommodityCodeL0());
        dto.setCommodityCodeL1(inventoryOrigin.getCommodityCodeL1());
        dto.setCommodityCodeL2(inventoryOrigin.getCommodityCodeL2());
        dto.setCommodityNameL1(inventoryOrigin.getCommodityNameL1());
        dto.setCommodityNameL2(inventoryOrigin.getCommodityNameL2());
        dto.setCommodityTypeCategoryID(Objects.nonNull(inventoryOrigin.getCommodityTypeCategoryID()) ?
                Math.toIntExact(inventoryOrigin.getCommodityTypeCategoryID()) : null);
        dto.setCommodityTypeCategoryIDL1(Objects.nonNull(inventoryOrigin.getCommodityTypeCategoryIDL1()) ?
                Math.toIntExact(inventoryOrigin.getCommodityTypeCategoryIDL1()) : null);
        dto.setCommodityTypeCategoryIDL2(Objects.nonNull(inventoryOrigin.getCommodityTypeCategoryIDL2()) ?
                Math.toIntExact(inventoryOrigin.getCommodityTypeCategoryIDL2()) : null);
        if (Objects.nonNull(inventoryOrigin.getWarehouseID())) {
            dto.setWarehouseID(inventoryOrigin.getWarehouseID());
            var warehouse = warehouseRepository.findByIdAndDeletedIs(inventoryOrigin.getWarehouseID(),
                    GlobalConstant.NOT_DELETE).orElse(null);
            if (Objects.nonNull(warehouse)) {
                dto.setWarehouseCode(warehouse.getCode());
                dto.setWarehouseName(warehouse.getName());
            } else {
                dto.setWarehouseCode(null);
                dto.setWarehouseName(null);
            }
        }
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - end
        DisposalWhDisposalUsageDetails dataInDb = null;
        if (Objects.nonNull(dto.getId())) {
            dataInDb = disposalUsageDetailsRepository.findAllByIdAndDeleted(dto.getId(), GlobalConstant.NOT_DELETE);
        } else if (Objects.nonNull(dto.getIdDisposalUsageDetails())) {
            dataInDb = disposalUsageDetailsRepository.findAllByIdAndDeleted(dto.getIdDisposalUsageDetails(), GlobalConstant.NOT_DELETE);
        }
        if (Objects.nonNull(dataInDb)) {
            dto.setDCTransferDetailsID(dataInDb.getDCTransferDetailsID());
        }
        /// HoanNNT - SSV - 15/05 - begin
        dto.setUnitPrice(inventoryOrigin.getUnitPrice());
        if (Objects.nonNull(dto.getDCTransferDetailsID())) {
            var transferPubliction = dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdAndDeleted(dto.getDCTransferDetailsID(),
                    GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(transferPubliction)) {
                dto.setTotalUnitPricePublication(transferPubliction.stream()
                        .filter(Objects::nonNull)
                        .map(elP-> (Objects.nonNull(elP.getPrice()) ? elP.getPrice() : BigDecimal.ZERO))
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
            }
        }
        if (Objects.isNull(dto.getPersonalizedPrice())) {
            if (GlobalConstant.COMMON_CODE_IN_OUTSOURCE.equalsIgnoreCase(dto.getPrintLocation())) {
                var personalizedPrice = disposalCommonService.getPersonalizationPrice(Long.valueOf(dto.getWarehouseID()),dto.getCommodityNameL2());
                if (Objects.nonNull(personalizedPrice)) {
                    dto.setPersonalizedPrice(personalizedPrice.setScale(0, RoundingMode.HALF_UP).toBigInteger());
                }
            }
        }
//        else {
//            dto.setTotalUnitPricePublication(BigDecimal.ZERO);
//        }
//        dto.setPersonalizedPrice(BigInteger.ZERO);
//        if (GlobalConstant.COMMON_CODE_IN_OUTSOURCE.equalsIgnoreCase(dto.getPrintLocation())) {
//            var personalizedPrice = disposalCommonService.getPersonalizationPrice(Long.valueOf(dto.getWarehouseID()),dto.getCommodityNameL2());
//            if (Objects.nonNull(personalizedPrice)) {
//                dto.setPersonalizedPrice(personalizedPrice.setScale(0, RoundingMode.HALF_UP).toBigInteger());
//            }
//        }
        /// HoanNNT - SSV - 15/05 - end
        boolean checkUsingTransfer = false ;
        if (Strings.isNotBlank(dto.getCode())) {
            var order = disposalUsageOrdersRepository.findFirstByCode(dto.getCode());
            if (Objects.nonNull(order) && Strings.isNotBlank(order.getDcTransferOrderID())) {
                checkUsingTransfer = true ;
            }
        }
        if (!checkUsingTransfer) {
//            if ( Objects.nonNull(dto.getWarehouseID()) && Strings.isNotBlank(dto.getPrintLocation())
//                    && Objects.nonNull(dto.getWithPublication()) && dto.getWithPublication()) {
//                var disposalUsageDetailMapPublicationDto = nativeQueryRepository
//                        .getDisposalUsageDetailMapPublicationDtoForDetails(dto.getPrintLocation(), dto.getWarehouseID(),
//                                dto.getCommodityCodeL2());
//                if (CollectionUtils.isNotEmpty(disposalUsageDetailMapPublicationDto)) {
//                    disposalUsageDetailMapPublicationDto
//                            .replaceAll(el -> {
//                                el.setSlXuat(dto.getTotalUsedQuantity());
//                                el.setTenThe(dto.getCommodityCodeL2());
//                                return el;
//                            });
//                    disposalUsageDetailsValidate.validateWithPublication(disposalUsageDetailMapPublicationDto);
//                }
//            }
        }
        /// validate
        disposalUsageDetailsValidate.validateInventory(dto);
        log.info("PASS VALIDATE");
        if (GlobalConstant.ACTION_TAO_MOI.equalsIgnoreCase(action)
                || GlobalConstant.ACTION_LUU_NHAP.equalsIgnoreCase(action)) {
            var entity = DisposalUsageDetailsMapper.INSTANCE.toEntity(dto);
            DisposalWhDisposalUsageOrders order = new DisposalWhDisposalUsageOrders();
            if (Strings.isBlank(dto.getCode())) {
                order = createDisposalWhDisposalUsageOrders(currentUser, action, null);
            } else {
                order = disposalUsageOrdersRepository.findFirstByCode(dto.getCode());
                if (Objects.isNull(order)) {
                    order = createDisposalWhDisposalUsageOrders(currentUser, action, null);
                }
            }
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - begin
            if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc thêm hàng hóa");
            }
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - end
            if (Strings.isBlank(entity.getCode())) {
                entity.setCode(order.getCode());
                entity.setCreatedBy(currentUser);
                entity.setCreatedDTG(current);
                entity.setUpdatedBy(currentUser);/// HoanNNT - SSVN - 24/04 - BUG-C0425-0275
                entity.setUpdatedDTG(current);/// HoanNNT - SSVN - 24/04 - BUG-C0425-0275
            }

            /// HoanNNT - SSVN - 07/05 - BUG-C0425-0273 - PENTEST - begin
//            if (Objects.nonNull(entity.getWithPublication()) && entity.getWithPublication()) {
                entity.setTotalAmount((Objects.nonNull(entity.getTotalUsedQuantity()) ? BigDecimal.valueOf(entity.getTotalUsedQuantity()) : BigDecimal.ZERO)
                        .multiply(
                                (Objects.nonNull(entity.getUnitPrice()) ? entity.getUnitPrice() : BigDecimal.ZERO)
                                        .add(Objects.nonNull(entity.getTotalUnitPricePublication()) ? entity.getTotalUnitPricePublication() : BigDecimal.ZERO)
                                        .add(Objects.nonNull(entity.getPersonalizedPrice()) ? new BigDecimal(entity.getPersonalizedPrice()) : BigDecimal.ZERO)
                        )
                );
//            } else {
//                entity.setTotalAmount((Objects.nonNull(entity.getTotalUsedQuantity()) ? BigDecimal.valueOf(entity.getTotalUsedQuantity()) : BigDecimal.ZERO)
//                        .multiply((Objects.nonNull(entity.getUnitPrice()) ? entity.getUnitPrice() : BigDecimal.ZERO)
//                                   .add(Objects.nonNull(entity.getPersonalizedPrice()) ? new BigDecimal(entity.getPersonalizedPrice()) : BigDecimal.ZERO)));
//            }
            /// HoanNNT - SSVN - 07/05 - BUG-C0425-0273 - PENTEST - end
            entity.setDeleted(GlobalConstant.NOT_DELETE);
            disposalUsageDetailsRepository.save(entity);
            dto.setCode(entity.getCode());
            dto.setId(entity.getId());
        } else if (GlobalConstant.ACTION_CHINH_SUA.equalsIgnoreCase(action)) {
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - begin
            if (Strings.isBlank(dto.getCode())) {
                throw new ApplicationException("Hàng hóa không được chỉnh sửa do bản ghi chưa ghi nhận mã phiếu nào");
            }
            var order = disposalUsageOrdersRepository.findFirstByCode(dto.getCode());
            if (Objects.isNull(order)) {
                throw new ApplicationException("Hàng hóa không được chỉnh sửa do mã phiếu không tồn tại trong hệ thống");
            }
            if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc thêm hàng hóa");
            }
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - end
            DisposalWhDisposalUsageDetails entity = null;
            if (Objects.nonNull(dto.getId())) {
                entity = disposalUsageDetailsRepository.findAllByIdAndDeleted(dto.getId(), GlobalConstant.NOT_DELETE);
            }
            if (Objects.nonNull(entity)) {
                // cập nhật những trường thông tin được phép chỉnh sửa
                entity.setUpdatedBy(currentUser);
                entity.setUpdatedDTG(current);
                entity.setTag(dto.getTag());
                entity.setDisposalType(dto.getDisposalType());
                entity.setContent(dto.getContent());
                entity.setTotalUsedQuantity(dto.getTotalUsedQuantity());
                entity.setCostReceivingUnitCode(dto.getCostReceivingUnitCode());
                entity.setReceivingUnit(dto.getReceivingUnit());
                entity.setTotalUnitPricePublication(dto.getTotalUnitPricePublication());
                entity.setPersonalizedPrice(dto.getPersonalizedPrice());
                /// HoanNNT - SSVN - 07/05 - BUG-C0425-0273 - PENTEST - begin
//                if (Objects.nonNull(entity.getWithPublication()) && entity.getWithPublication()) {
                    entity.setTotalAmount((Objects.nonNull(entity.getTotalUsedQuantity()) ? BigDecimal.valueOf(entity.getTotalUsedQuantity()) : BigDecimal.ZERO)
                            .multiply(
                                    (Objects.nonNull(entity.getUnitPrice()) ? entity.getUnitPrice() : BigDecimal.ZERO).add(
                                            Objects.nonNull(entity.getTotalUnitPricePublication()) ? entity.getTotalUnitPricePublication() : BigDecimal.ZERO)
                                            .add((Objects.nonNull(entity.getPersonalizedPrice()) ?
                                                    new BigDecimal(entity.getPersonalizedPrice()) : BigDecimal.ZERO))
                            )
                    );
//                } else {
//                    entity.setTotalAmount((Objects.nonNull(entity.getTotalUsedQuantity()) ? BigDecimal.valueOf(entity.getTotalUsedQuantity()) : BigDecimal.ZERO)
//                            .multiply((Objects.nonNull(entity.getUnitPrice()) ? entity.getUnitPrice() : BigDecimal.ZERO)));
//                }
                /// HoanNNT - SSVN - 07/05 - BUG-C0425-0273 - PENTEST - end
                disposalUsageDetailsRepository.save(entity);
                dto.setCode(entity.getCode());
                dto.setId(entity.getId());
            }
        }
        return dto;
    }

    /**
     * Hàm lưu lệnh xuất dùng
     *
     * @param currentUser
     * @param action
     * @return
     */
    private DisposalWhDisposalUsageOrders createDisposalWhDisposalUsageOrders(String currentUser, String action,
                                                                              List<Integer> transferOrderId) {
        currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        DisposalWhDisposalUsageOrders order = new DisposalWhDisposalUsageOrders();

        order.setCreatedDTG(Instant.now());
        order.setCreatedBy(currentUser);
        order.setCreatorId(currentUser);
        order.setCreatedFullName(currentUser);
        order.setCode(generateCode(GlobalConstant.CODE_XUAT_DUNG));
        order.setUpdatedDTG(Instant.now());
        if (CollectionUtils.isNotEmpty(transferOrderId)) {
            order.setDcTransferOrderID(String.join(GlobalConstant.VIRGULE,transferOrderId.stream()   ///CR_022
                    .filter(Objects::nonNull).distinct().map(String::valueOf).toList()));
        }

        order.setWarehouseType(GlobalConstant.WAREHOUSE_TYPE_XUAT_DUNG);
        order.setStatus(GlobalConstant.STATUS_TAO_MOI);
        /// HoanNNT fix bug anh huong boi pentest 25/04 - begin
        order.setDeleted(GlobalConstant.NOT_DELETE);
        if (GlobalConstant.ACTION_TAO_MOI.equalsIgnoreCase(action)) {
            order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
        } else {
            order.setSaveDraft(GlobalConstant.SAVE_DRAFT);
        }
        /// HoanNNT fix bug anh huong boi pentest 25/04 - begin
        order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
        disposalUsageOrdersRepository.save(order);
        return order;
    }

    /**
     * Hàm lưu chi tiết ấn phẩm trong lệnh xuất dùng
     *
     * @param dto
     * @param action
     * @param currentUser
     * @return
     */
    @Override
    @Transactional
    public WhPublicationDetailDto saveWhPublicationDetailDto(@NotNull WhPublicationDetailDto dto, String action, String currentUser) {
        var current = LocalDateTime.now();
        currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - begin
        if (Objects.isNull(dto.getInventoryId())) {
            throw new ApplicationException("Không xác định được hàng hóa trong kho do thiếu ID");
        }
        var inventoryOrigin = disposalInventoryRepository.findByInventoryId(dto.getInventoryId())
                .orElseThrow(()-> new ApplicationException("Không xác định được hàng hóa trong kho")
                );
        dto.setRemainQuantity((Objects.nonNull(inventoryOrigin.getQuantity()) ? inventoryOrigin.getQuantity() : 0)
                - (Objects.nonNull(inventoryOrigin.getExportquantity()) ? inventoryOrigin.getExportquantity() : 0));
        dto.setQuantity(dto.getRemainQuantity());
        dto.setCommodityCodeL2(inventoryOrigin.getCommodityCodeL2());
        dto.setCommodityNameL2(inventoryOrigin.getCommodityNameL2());
        /// HoanNNT - SSVN - 24/04 - BUG-D0425-0096 - PENTEST - begin
        if (Objects.nonNull(inventoryOrigin.getWarehouseID())) {
            dto.setWarehouseID(Long.valueOf(inventoryOrigin.getWarehouseID()));
            var warehouse = warehouseRepository.findByIdAndDeletedIs(inventoryOrigin.getWarehouseID(),
                    GlobalConstant.NOT_DELETE).orElse(null);
            if (Objects.nonNull(warehouse)) {
                dto.setWarehouseCode(warehouse.getCode());
                dto.setWarehouseName(warehouse.getName());
            } else {
                dto.setWarehouseCode(null);
                dto.setWarehouseName(null);
            }
        }
        if (Strings.isNotBlank(dto.getParentCommodityCodeL2())) {
            var commondity = disposalCommodityTypeCategoryRepository.findByCodeAndDeleted(dto.getParentCommodityCodeL2(),
                    GlobalConstant.NOT_DELETE).orElseThrow(()-> new ApplicationException("Không tìm thấy hàng hóa "
                    + dto.getParentCommodityNameL2() +" trong danh mục hệ thống"));
            if (Objects.nonNull(commondity)) {
                if (Objects.nonNull(commondity.getIsActive()) && commondity.getIsActive()) {
                    throw new ApplicationException("Hàng hóa "
                            + commondity.getName() +" trong danh mục hệ thống KHÔNG HOẠT ĐỘNG");
                }
                dto.setParentCommodityNameL2(commondity.getName());
            } else {
                dto.setParentCommodityCodeL2(null);
            }
        }
        /// HoanNNT - SSVN - 24/04 - BUG-D0425-0096 - PENTEST - end
        /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - end
        ///  validate
        disposalUsageDetailsValidate.validatePublication(dto);
        log.info("PASS VALIDATE");
        if (GlobalConstant.ACTION_TAO_MOI.equalsIgnoreCase(action)
                || GlobalConstant.ACTION_LUU_NHAP.equalsIgnoreCase(action)) {
            DisposalWhDisposalUsageOrders order = new DisposalWhDisposalUsageOrders();
            if (Strings.isBlank(dto.getCode())) {
                order = createDisposalWhDisposalUsageOrders(currentUser, action, null);
            } else {
                order = disposalUsageOrdersRepository.findFirstByCode(dto.getCode());
                if (Objects.isNull(order)) {
                    order = createDisposalWhDisposalUsageOrders(currentUser, action, null);
                }
            }
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - begin
            if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc thêm ấn phẩm");
            }
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - end
            var entity = WhPublicationDetailMapper.INSTANCE.toEntity(dto);
            entity.setCreatedBy(currentUser);
            entity.setCreatedDTG(current);
            entity.setUpdatedBy(currentUser);/// HoanNNT - SSVN - 24/04 - BUG-C0425-0275
            entity.setUpdatedDTG(current);/// HoanNNT - SSVN - 24/04 - BUG-C0425-0275
            entity.setOrderID(order.getOrderId());
            entity.setCode(order.getCode());
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - begin
            entity.setTotalAmount((Objects.nonNull(entity.getTotalPublications()) ? BigDecimal.valueOf(entity.getTotalPublications()) : BigDecimal.ZERO)
                    .multiply((Objects.nonNull(entity.getUnitPrice()) ? entity.getUnitPrice() : BigDecimal.ZERO)));
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - end
            entity.setDeleted(GlobalConstant.NOT_DELETE);
            whPublicationDetailRepository.save(entity);
            dto.setCode(entity.getCode());
            dto.setId(entity.getId());
        } else if (GlobalConstant.ACTION_CHINH_SUA.equalsIgnoreCase(action)) {
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - begin
            if (Strings.isBlank(dto.getCode())) {
                throw new ApplicationException("Ấn phẩm không được chỉnh sửa do bản ghi chưa ghi nhận mã phiếu nào");
            }
            var order = disposalUsageOrdersRepository.findFirstByCode(dto.getCode());
            if (Objects.isNull(order)) {
                throw new ApplicationException("Ấn phẩm không được chỉnh sửa do mã phiếu không tồn tại trong hệ thống");
            }
            if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                throw new ApplicationException("Trạng thái phiếu không được chỉnh sửa hoặc thêm ấn phẩm");
            }
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - end
            DisposalWhPublicationDetail entity = null;
            if (Objects.nonNull(dto.getId())) {
                entity = whPublicationDetailRepository.findAllByIdAndDeleted(dto.getId(), GlobalConstant.NOT_DELETE);
            }
            if (Objects.nonNull(entity)) {
                // cập nhật những trường thông tin được phép chỉnh sửa
                entity.setUpdatedBy(currentUser);
                entity.setUpdatedDTG(current);
                entity.setDisposalType(dto.getDisposalType());
                entity.setReasonUsing(dto.getReasonUsing());
                entity.setTotalPublications(dto.getTotalPublications());
                entity.setCostReceivingUnitCode(dto.getCostReceivingUnitCode());
                entity.setParentCommodityCodeL2(dto.getParentCommodityCodeL2());
                entity.setParentCommodityNameL2(dto.getParentCommodityNameL2());
                entity.setReceivingUnit(dto.getReceivingUnit());
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - begin
                entity.setTotalAmount((Objects.nonNull(entity.getTotalPublications()) ? BigDecimal.valueOf(entity.getTotalPublications()) : BigDecimal.ZERO)
                        .multiply((Objects.nonNull(entity.getUnitPrice()) ? entity.getUnitPrice() : BigDecimal.ZERO)));
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0273 - PENTEST - end
                whPublicationDetailRepository.save(entity);
                dto.setCode(entity.getCode());
                dto.setId(entity.getId());
            }
        }
        return dto;
    }

    @Override
    public DisposalWhDisposalUsageOrders submitTransferOrder(String code) {
        if (Strings.isBlank(code)) {
            return null;
        }
        var disposalUsageOrders = disposalUsageOrdersRepository.findFirstByCode(code);
        if (Objects.nonNull(disposalUsageOrders)) {
            var currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
            /// log lịch sử
            if (Objects.nonNull(disposalUsageOrders.getSaveDraft())
                    && GlobalConstant.SAVE_DRAFT == disposalUsageOrders.getSaveDraft()) {/// HoanNNT - SSVN - 17-05
                DisposalHistory historyCreate = new DisposalHistory();
                historyCreate.setRecordId(code);
                historyCreate.setChangeDate(LocalDateTime.now());
                historyCreate.setChangeBy(currentUser);
                historyCreate.setStatus(Status.CREATED.getValue());
                historyCreate.setDescription(GlobalConstant.LOG_HISTORY_CREATE_EXPORT_USING);
                disposalHistoryRepository.save(historyCreate);
            }
            /// set Data submit
            disposalUsageOrders.setDeleted(GlobalConstant.NOT_DELETE);
            disposalUsageOrders.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT); /// HoanNNT fix bug anh huong boi pentest 25/04 - begin
            disposalUsageOrders.setLogError(null);
            disposalUsageOrders.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
            disposalUsageOrders.setUpdatedDTG(Instant.now());
            disposalUsageOrdersRepository.save(disposalUsageOrders);
        }
        return disposalUsageOrders;
    }

    @Override
    public void deleteDetails(List<Integer> ids, String type) {
        if (CollectionUtils.isEmpty(ids) || Strings.isBlank(type)) {
            throw new ApplicationException("Không xác định được thao tác");
        }
        if (GlobalConstant.CODE_PHOI_THE.equalsIgnoreCase(type)) {
            var listIdDelete = ListUtils.partition(ids, 500);
            var listDelete = new ArrayList<>(listIdDelete.stream()
                    .map(disposalUsageDetailsRepository::findAllByIdIn)
                    .flatMap(List::stream)
                    .toList());
            if (CollectionUtils.isNotEmpty(listDelete)) {
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - begin
                if (Strings.isNotBlank(listDelete.getFirst().getCode())) {
                    var order = disposalUsageOrdersRepository.findFirstByCode(listDelete.getFirst().getCode());
                    if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                            && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                            && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                        throw new ApplicationException("Trạng thái phiếu không được thay đổi thông tin chi tiết");
                    }
                }
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - end
                listDelete.replaceAll(el -> {
                    el.setDeleted(GlobalConstant.IS_DELETE);
                    return el;
                });
                disposalUsageDetailsRepository.saveAll(listDelete);
            }
        } else if (GlobalConstant.CODE_AN_PHAM.equalsIgnoreCase(type)) {
            var listIdDelete = ListUtils.partition(ids, 500);
            var listDelete = new ArrayList<>(listIdDelete.stream()
                    .map(disposalWhPublicationDetailRepository::findAllByIdIn)
                    .flatMap(List::stream)
                    .toList());
            if (CollectionUtils.isNotEmpty(listDelete)) {
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - begin
                if (Strings.isNotBlank(listDelete.getFirst().getCode())) {
                    var order = disposalUsageOrdersRepository.findFirstByCode(listDelete.getFirst().getCode());
                    if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                            && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                            && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                        throw new ApplicationException("Trạng thái phiếu không được thay đổi thông tin chi tiết");
                    }
                }
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0272 - PENTEST - end
                listDelete.replaceAll(el -> {
                    el.setDeleted(GlobalConstant.IS_DELETE);
                    return el;
                });
                disposalWhPublicationDetailRepository.saveAll(listDelete);
            } else {
                throw new ApplicationException("Không xác định được thao tác");
            }
        }
    }

    @Override
    public List<InventoryDto> getAccompanyingPublicationByWarehouseIds(List<Integer> warehouseIds) {
        /// HoanNNT - SSV - 14/05
        if (CollectionUtils.isNotEmpty(warehouseIds)) {
            var listCommodityCodePatition = ListUtils.partition(warehouseIds.stream()
                    .filter(Objects::nonNull).distinct().toList(), 500);

            var result = listCommodityCodePatition.stream()
                    .flatMap(code -> nativeQueryRepository
                            .getAccompanyingPublicationByWarehouseIds(warehouseIds)
                            .stream())
                    .toList();
            return result;
        }
        return new ArrayList<>();
    }

    /// CR_049 - BEGIN
    @Override
    public void exportDataExportUsingToExcel(String code, HttpServletRequest request) {
        var currentUser = Utils.getUserName();
        String token = request.getHeader("Authorization");
        String resourceCode = request.getHeader("resourceCode");
        String resourceId = request.getHeader("resourceId");
        String clientMessageId = request.getHeader("clientMessageId");
        context.getBean(DisposalDisposalDisposalUsageDetailsServiceImpl.class).exportDataExportUsingToExcelAsync(code,
                currentUser, token, resourceCode, resourceId, clientMessageId);
    }
    /// CR_049 - END


    private CellStyle createCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createHeaderCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private boolean isFileSizeValid(MultipartFile file) {
        return file.getSize() <= 10 * 1024 * 1024;  // 10MB
    }

    private boolean isFileFormatValid(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));
    }

    public byte[] convertWorkbookToByteArray(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } finally {
            outputStream.close();
        }
    }

    private List<DisposalUsageDetailsDto> readFile(MultipartFile file) {
        ///  lấy data warehouseLst để map với data excel lấy GL code và ReceivingUnit
        var warehouseLst = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            List<DisposalUsageDetailsDto> dtoList = new ArrayList<>();
            HashMap<Integer, Integer> inventoryMap = new HashMap<>();
            int physicalRowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 2; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                Cell cellWarehouseCode = row.getCell(1);
                Cell cellCodeL2 = row.getCell(3);
                ///  HoanNNT 26/04 - fix bug mantis - nhảy lên 1 dòng do chèn thêm tên HHDV cấp 2 - begin
                Cell cellTag = row.getCell(5);
                Cell cellDisposalQuantity = row.getCell(6);
                Cell cellReceivingUnit = row.getCell(7);
                Cell cellContent = row.getCell(8);
                ///  HoanNNT 26/04 - fix bug mantis - nhảy lên 1 dòng do chèn thêm tên HHDV cấp 2 - end

                if (isCellEmpty(cellWarehouseCode) && isCellEmpty(cellCodeL2) && isCellEmpty(cellTag) && isCellEmpty(cellDisposalQuantity) && isCellEmpty(cellReceivingUnit) && isCellEmpty(cellContent)) {
                    break;
                }
                String errorRowNumber = "Dòng " + (i+1) + " sheet 1: "; /// HoanNNT SSV - 18/4
                String warehouseCode;
                String idCard;
                double disposalQuantity = 0;

                String commodityCodeL2 = "";
                String content = "";
                String costReceivingUnitCode;
                if (isCellEmpty(cellWarehouseCode)) {
                    warehouseCode = ""; /// HoanNNT SSV - 18/4
                    throw new ApplicationException(errorRowNumber + "Không được trống mã kho"); /// HoanNNT SSV - 18/4
                } else {
                    warehouseCode = getValueString(cellWarehouseCode);
                }
                if (isCellEmpty(cellCodeL2)) {
                    throw new ApplicationException(errorRowNumber + "Không được trống mã cấp 2"); /// HoanNNT SSV - 18/4
                } else {
                    commodityCodeL2 = getValueString(cellCodeL2).trim();
                }
                if (!isCellEmpty(cellTag)) {
                    idCard = getValueString(cellTag);
                } else {
                    idCard = "";
                }
                if (isCellEmpty(cellDisposalQuantity)) {
                    throw new ApplicationException(errorRowNumber + "Không được trống số lượng"); /// HoanNNT SSV - 18/4
                } else if (cellDisposalQuantity.getCellType() == CellType.NUMERIC) {
                    disposalQuantity = Integer.parseInt(getValueString(cellDisposalQuantity));
                }
                if (!isCellEmpty(cellContent)) {
                    content = getValueString(cellContent);
                    /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
                    if(content.length() > 495) {
                        throw new ApplicationException("Ghi chú không được lớn hơn 495 ký tự");
                    }
                }
                if (!isCellEmpty(cellReceivingUnit)) {
                    costReceivingUnitCode = getValueString(cellReceivingUnit);
                    if (costReceivingUnitCode.contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
                        throw new ApplicationException(errorRowNumber + "Mã Đơn vị nhận không thể là HO");
                    }
                } else {
                    costReceivingUnitCode = ""; /// HoanNNT SSV - 18/4
                    throw new ApplicationException(errorRowNumber + "Không được trống mã Đơn vị nhận chi phí"); /// HoanNNT SSV - 18/4
                }

                int amount = (int) disposalQuantity;

                /// HoanNNT SSV - 18/4 - begin
                DisposalWarehouse disposalWarehouse = disposalWarehouseRepository.findByCodeOrGlCode(warehouseCode, warehouseCode).orElseThrow(
                        () -> new ApplicationException(errorRowNumber +"Mã kho không tồn tại: " + warehouseCode) /// HoanNNT SSV - 18/4
                );

                DisposalWarehouse disposalWarehouseReceive = disposalWarehouseRepository.findByCodeOrGlCode(costReceivingUnitCode, costReceivingUnitCode).orElseThrow(
                        () -> new ApplicationException(errorRowNumber +"Mã Đơn vị nhận chi phí không tồn tại: " + costReceivingUnitCode) /// HoanNNT SSV - 18/4
                );
                /// HoanNNT SSV - 18/4 - end

                List<DisposalInventory> inventories = disposalInventoryRepository.findByCommodityCodeL2AndWarehouseIDAndActiveOrderByCreatedDTGAsc(commodityCodeL2, disposalWarehouse.getId(), GlobalConstant.INVENTORY_ACTIVE);

                if (!idCard.isEmpty()) {
                    TransferInventoryTag inventoryTag = transferInventoryTagRepository.findByTagAndStatusAndDeleted(idCard, GlobalConstant.STATUS_TAG_ACTIVE, GlobalConstant.NOT_DELETE)
                            .orElseThrow(
                                    () -> new ApplicationException(errorRowNumber + "Thẻ không tồn tại trong kho: " + idCard)); /// HoanNNT SSV - 18/4
                    DisposalInventory disposalInventory = inventories.stream().filter(
                            inventory -> Objects.equals(inventory.getInventoryId(), inventoryTag.getInventoryId())).findFirst().orElseThrow(
                            () -> new ApplicationException(errorRowNumber + "ID thẻ đã tồn tại ở kho khác: " + idCard)); /// HoanNNT SSV - 18/4
                    if (!GlobalConstant.INVENTORY_TAG_ACTIVE.equals(inventoryTag.getStatus())){
                        throw new ApplicationException("ID thẻ trong trạng thái không hoạt động");/// HoanNNT - SSV - 17/05 - fix bugx mantis
                    }
                    DisposalUsageDetailsDto dto = new DisposalUsageDetailsDto();
                    dto.setDisposalQuantity(1);
                    dto.setTag(idCard);
                    dto.setCommodityCodeL2(commodityCodeL2);
                    dto.setCommodityNameL2(disposalInventory.getCommodityNameL2());
                    dto.setInventoryId(disposalInventory.getInventoryId());
                    dto.setCreatedDTG(LocalDateTime.now());
                    dto.setCostReceivingUnitCode(costReceivingUnitCode);
                    dto.setCommodityTypeCategoryID(Integer.parseInt(String.valueOf(disposalInventory.getCommodityTypeCategoryID())));
                    dto.setWarehouseID(disposalInventory.getWarehouseID());
                    dto.setContent(content);
                    /// HoanNNT - SSV - 04/06
                    if (Strings.isNotBlank(dto.getCostReceivingUnitCode())) {
                        var data = warehouseLst.stream()
                                .filter(wh -> Strings.isNotBlank(wh.getGLCode()))
                                .filter(wh ->
                                        wh.getGLCode().equalsIgnoreCase(dto.getCostReceivingUnitCode()))
                                .findFirst().orElse(null);
                        if (Objects.nonNull(data)) {
                            var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                            dto.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                    parts.length >= 1 ? parts[0] : String.valueOf(data.getOrganizationId()));
                        }
                    }
                    dtoList.add(dto);

                } else {

                    List<GoodsInventoryDTO> inventoryList = InventoryMapper.INSTANCE.toListDto(inventories);
                    if (inventoryList.isEmpty()) {
                        throw new ApplicationException(errorRowNumber + "Mã hàng hóa không tồn tại trong kho: " + commodityCodeL2); /// HoanNNT SSV - 18/4

                    } else {
                        for (GoodsInventoryDTO inventory : inventoryList) {
                            if (inventoryMap.containsKey(inventory.getInventoryId())) {
                                // Cập nhật Quantity với giá trị từ inventoryMap
                                inventory.setQuantity(inventoryMap.get(inventory.getInventoryId()));
                            }
                        }
                        for (int k = 0; k < inventoryList.size(); k++) {
                            if (amount <= 0) break;

                            GoodsInventoryDTO inventory = inventoryList.get(k);
                            int countTag = transferInventoryTagRepository.countQuantityCard(inventory.getInventoryId());
                            DisposalUsageDetailsDto dto = new DisposalUsageDetailsDto();
                            if (k == inventoryList.size() - 1) {
                                if (amount > inventory.getQuantity() - inventory.getExportQuantity() - countTag) {
                                    throw new ApplicationException(errorRowNumber + "Số lượng thanh lý không được lớn hơn số lượng tồn kho, mã hàng hóa: " + commodityCodeL2); /// HoanNNT SSV - 18/4
                                }

                                dto.setDisposalQuantity(amount);
                                inventoryMap.put(inventory.getInventoryId(), inventory.getQuantity() - amount);
                                amount = 0;
                            } else {
                                dto.setDisposalQuantity(Math.min(amount, inventory.getQuantity() - (inventory.getExportQuantity() == null ? 0 : inventory.getExportQuantity()) - countTag));
                                amount -= dto.getDisposalQuantity() < 0 ? 0 : dto.getDisposalQuantity();
                                inventoryMap.put(inventory.getInventoryId(), inventory.getQuantity() - dto.getDisposalQuantity());
                            }
                            if (inventory.getQuantity() - inventory.getExportQuantity() - countTag <= 0) {
                                inventoryMap.put(inventory.getInventoryId(), inventory.getExportQuantity() + countTag);
                                continue;
                            }

                            dto.setCommodityCodeL2(commodityCodeL2);
                            dto.setCommodityNameL2(inventory.getCommodityNameL2());
                            dto.setInventoryId(inventory.getInventoryId());
                            dto.setCreatedDTG(LocalDateTime.now());
                            dto.setCostReceivingUnitCode(costReceivingUnitCode);
                            dto.setCommodityTypeCategoryID(inventory.getCommodityTypeCategoryID());
                            dto.setWarehouseID(inventory.getWarehouseID());
                            dto.setContent(content);
                            /// HoanNNT - SSV - 04/06
                            if (Strings.isNotBlank(dto.getCostReceivingUnitCode())) {
                                var data = warehouseLst.stream()
                                        .filter(wh -> Strings.isNotBlank(wh.getGLCode()))
                                        .filter(wh ->
                                                wh.getGLCode().equalsIgnoreCase(dto.getCostReceivingUnitCode()))
                                        .findFirst().orElse(null);
                                if (Objects.nonNull(data)) {
                                    var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                                    dto.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                            parts.length >= 1 ? parts[0] : String.valueOf(data.getOrganizationId()));
                                }
                            }
                            dtoList.add(dto);
                        }
                    }
                }


            }
            return dtoList;
        } catch (Exception e) {
            throw new ApplicationException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }
    }


    private String getValueString(Cell cell) {
        if (Objects.isNull(cell)) {
            return Strings.EMPTY;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return String.valueOf(cell.getCellFormula());
            default:
                return Strings.EMPTY;
        }

    }

    public boolean isCellEmpty(Cell cell) {
        if (cell == null) {
            return true;
        }

        if (cell.getCellType() == CellType.BLANK) {
            return true;
        }

        if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty()) {
            return true;
        }

        return false;
    }

    public String generateCode(String code) {
        String warehouseCode = "HO";
        LocalDateTime current = LocalDateTime.now();
        StringBuilder currentCode = new StringBuilder();
        Date date = Date.from(current.atZone(ZoneId.systemDefault()).toInstant());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        var year = String.valueOf(calendar.get(Calendar.YEAR));
        var month = String.format("%03d", calendar.get(Calendar.MONTH) + 1);
        currentCode.append(code);
        currentCode.append(GlobalConstant.DOT);
        currentCode.append(month);
        currentCode.append(GlobalConstant.DOT);
        currentCode.append(year);
        currentCode.append(GlobalConstant.DOT);

        currentCode.append(warehouseCode);

        currentCode.append(GlobalConstant.DOT);
        // Kiểm tra số code trong tháng này
        Integer countServiceRequest = disposalUsageOrdersRepository.countCodeBySuffCode(currentCode.toString());
        //Increment +1
        if (countServiceRequest != null) {
            countServiceRequest = countServiceRequest + 1;
        } else {
            countServiceRequest = 1;
        }
        //Gen string
        String endString = String.format("%05d", countServiceRequest);
        currentCode.append(endString);
        return currentCode.toString();
    }

    private Specification<DisposalWhDisposalUsageDetails> createSpecificationWhDisposalUsageDetails(DisposalUsageDetailsSearchParam req) {
        final Specification<DisposalWhDisposalUsageDetails> byDelete =
                (root, query, builder) ->
                        builder.equal(root.get("deleted"), GlobalConstant.NOT_DELETE);
        final Specification<DisposalWhDisposalUsageDetails> byCode =
                (root, query, builder) ->
                        Strings.isBlank(req.getCode())
                                ? null
                                : builder.equal(root.get("code"), req.getCode());
        log.debug("createSpec request {}", req);
        if (GlobalConstant.SCREEN_ACTION_CREATE.equalsIgnoreCase(req.getAction())) {
            return byCode;
        } else {
            return byDelete
                    .and(byCode);
        }
    }


    public byte[] createExcelFile(List<DisposalUsageDetailsDto> list,
                                  List<DisposalWhPublicationDetail> publication,
                                  LiquidationDetailDto liquidationDto) throws IOException {

        String filePath = "template/de_nghi_hach_toan_thanh_ly.xlsx";

        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();

        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Sheet5");
        int rowIndex = 13;
        int index = 0;
        int startData = rowIndex + 1;

        // Tạo font Times New Roman
        Font timesNewRomanFont = workbook.createFont();
        timesNewRomanFont.setFontName("Times New Roman");
        timesNewRomanFont.setFontHeightInPoints((short) 11);

        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setFont(timesNewRomanFont);

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        var sizeShiftRow = 0;
        if (CollectionUtils.isNotEmpty(list) || CollectionUtils.isNotEmpty(publication)) {
            sizeShiftRow = (CollectionUtils.isNotEmpty(list)?list.size():0)
                    +(CollectionUtils.isNotEmpty(publication)?publication.size():0);
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), sizeShiftRow);
        }
        for (DisposalUsageDetailsDto rowData : list) {
            Row row = sheet.createRow(rowIndex++);
            index++;

            Object[] cellValues = {
                    index,
                    rowData.getCommodityCodeL2(),
                    rowData.getCommodityNameL2(),
                    rowData.getDisposalQuantity(),
                    rowData.getUnitPrice() == null ? 0 : rowData.getUnitPrice().intValue(),
                    rowData.getUnitPrice() == null || rowData.getDisposalQuantity() == null ? 0 : rowData.getUnitPrice().multiply(BigDecimal.valueOf(rowData.getDisposalQuantity())).intValue(),
                    "",
                    ""
            };
            for (int i = 0; i < cellValues.length; i++) {
                Cell cell = row.createCell(i);
                cell.setCellStyle(cellStyle);
                if (cellValues[i] instanceof String) {
                    cell.setCellValue((String) cellValues[i]);
                } else if (cellValues[i] instanceof Integer) {
                    cell.setCellValue((Integer) cellValues[i]);
                }
            }

        }

        for (DisposalWhPublicationDetail rowData : publication) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;

            Object[] cellValues = {
                    index,
                    rowData.getCommodityCodeL2(),
                    rowData.getCommodityNameL2(),
                    rowData.getQuantityUsed(),
                    rowData.getUnitPrice() == null ? 0 : rowData.getUnitPrice().intValue(),
                    rowData.getUnitPrice() == null || rowData.getQuantityUsed() == null ? 0 : rowData.getUnitPrice().multiply(BigDecimal.valueOf(rowData.getQuantityUsed())).intValue(),
                    "",
                    ""
            };
            for (int i = 0; i < cellValues.length; i++) {
                Cell cell = row.createCell(i);
                cell.setCellStyle(cellStyle);
                if (cellValues[i] instanceof String) {
                    cell.setCellValue((String) cellValues[i]);
                } else if (cellValues[i] instanceof Integer) {
                    cell.setCellValue((Integer) cellValues[i]);
                }
            }

        }

        if(sheet.getRow(rowIndex) == null) {
            sheet.createRow(rowIndex);
        }
        if(sheet.getRow(rowIndex).getCell(5) == null) {
            sheet.getRow(rowIndex).createCell(5);
        }


        sheet.getRow(rowIndex).getCell(5).setCellFormula("SUM(F" + startData + ":F" + rowIndex + ")");
        // Fill tên vào ô chữ ký
        int newRowIndex = 19 + sizeShiftRow + 5;

        if(sheet.getRow(newRowIndex) == null) {
            sheet.createRow(newRowIndex);
        }

        Row row19New = sheet.getRow(newRowIndex);

        if(row19New.getCell(2) == null) {
            row19New.createCell(2);
        }
        if(row19New.getCell(3) == null) {
            row19New.createCell(3);
        }
        if(row19New.getCell(6) == null) {
            row19New.createCell(6);
        }

        Cell cellC19New = row19New.getCell(2); // C = index 2
        if (Objects.isNull(cellC19New)) {
            cellC19New = row19New.createCell(2); // C = index 2
        }
        cellC19New.setCellValue(Strings.isNotBlank(liquidationDto.getFormCreatorUser())?
                liquidationDto.getFormCreatorUser() : "");
        cellC19New.setCellStyle(getCellBoldNoBorder(workbook));

        Cell cellD19New = row19New.getCell(3); // D = index 3
        if (Objects.isNull(cellD19New)) {
            cellD19New = row19New.createCell(3); // D = index 3
        }
        cellD19New.setCellValue(Strings.isNotBlank(liquidationDto.getDigitalOperationCardServiceCenterUser())?
                liquidationDto.getDigitalOperationCardServiceCenterUser() : "");
        cellD19New.setCellStyle(getCellBoldNoBorder(workbook));

        Cell cellG19New = row19New.getCell(6); // G = index 6
        if (Objects.isNull(cellG19New)) {
            cellG19New = row19New.createCell(6); // G = index 6
        }
        cellG19New.setCellValue(Strings.isNotBlank(liquidationDto.getDirectorOperationsDivisionUser())?
                liquidationDto.getDirectorOperationsDivisionUser() : "");
        cellG19New.setCellStyle(getCellBoldNoBorder(workbook));

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

    public byte[] createWordFile(List<DisposalUsageDetailsDto> list, List<DisposalWhPublicationDetail> publication,
                                 LiquidationDetailDto liquidationDto) throws IOException {

        String filePath = "template/THANH_LY_TO_TRINH.docx";

        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();

        InputStream inputStream = new ByteArrayInputStream(byteData);
        XWPFDocument document = new XWPFDocument(inputStream);
        List<XWPFTable> tables = document.getTables();

        var value = Strings.isNotBlank(liquidationDto.getDirectorDigitalOpsCardCenterUser()) ?
                liquidationDto.getDirectorDigitalOpsCardCenterUser() : GlobalConstant.DEFAULT_GD_TTVH_SO_VA_THE;
        if (!tables.isEmpty()) {

            XWPFTable table = tables.get(1);
            int rowsToRemove = table.getNumberOfRows();
            for (int i = rowsToRemove - 1; i > 0; i--) {
                table.removeRow(i);
            }

            for (DisposalUsageDetailsDto data : list) {
                XWPFTableRow newRow = table.createRow();
                newRow.getCell(0).setText(data.getCommodityNameL2());
                newRow.getCell(1).setText(String.valueOf(data.getDisposalQuantity()));
                newRow.getCell(2).setText("Không có kế hoạch sử dụng");
            }
            /// them publication
            for (DisposalWhPublicationDetail data : publication) {
                XWPFTableRow newRow = table.createRow();
                newRow.getCell(0).setText(data.getCommodityNameL2());
                newRow.getCell(1).setText(String.valueOf(data.getQuantityUsed()));
                newRow.getCell(2).setText("Không có kế hoạch sử dụng");
            }
            XWPFTable tableChuKy = tables.get(2);
            tables.get(2).getRow(2).getCell(1).setText(value);
        }

        XWPFParagraph emptyParagraph = document.createParagraph();
        for (int i = 0; i < 4; i++) {
            emptyParagraph.createRun().addBreak();
        }
        XWPFTable newTable = document.createTable();
        XWPFTableRow headerRow = newTable.getRow(0);

        headerRow.getCell(0).setText("STT");
        headerRow.addNewTableCell().setText("Mã HHDV");
        headerRow.addNewTableCell().setText("Tên HHDV cấp 2");
        headerRow.addNewTableCell().setText("ID thẻ");
        headerRow.addNewTableCell().setText("Nhóm thẻ");
        headerRow.addNewTableCell().setText("Tổ chức phát hành thẻ");
        headerRow.addNewTableCell().setText("Số lượng tồn kho");
        headerRow.addNewTableCell().setText("Số lượng thanh lý");
        headerRow.addNewTableCell().setText("Đơn giá");
        headerRow.addNewTableCell().setText("Thành tiền");
        headerRow.addNewTableCell().setText("Ghi chú");

        int i = 1;
        BigDecimal sumTotalAmount = BigDecimal.ZERO;
        for (DisposalUsageDetailsDto data : list) {

            XWPFTableRow newRow = newTable.createRow();
            newRow.getCell(0).setText(String.valueOf(i++));
            newRow.getCell(1).setText(data.getCommodityNameL2());
            newRow.getCell(2).setText(data.getCommodityCodeL2());
            newRow.getCell(3).setText(data.getTag());
            newRow.getCell(4).setText(data.getCardGroup());
            newRow.getCell(5).setText(data.getCardIssuer());
            newRow.getCell(6).setText(data.getQuantity() == null ? "0" : data.getQuantity().toString());
            newRow.getCell(7).setText(data.getDisposalQuantity() == null ? "0" : data.getDisposalQuantity().toString());
            newRow.getCell(8).setText(data.getUnitPrice() == null ? "0" : data.getUnitPrice().toString());
            BigDecimal totalAmount = data.getUnitPrice() == null || data.getDisposalQuantity() == null ? BigDecimal.valueOf(0) : data.getUnitPrice().multiply(BigDecimal.valueOf(data.getDisposalQuantity()));
            newRow.getCell(9).setText(totalAmount.toString());
            newRow.getCell(10).setText("");
            sumTotalAmount = sumTotalAmount.add(totalAmount);
        }
        for (DisposalWhPublicationDetail data : publication) {

            XWPFTableRow newRow = newTable.createRow();
            newRow.getCell(0).setText(String.valueOf(i++));
            newRow.getCell(1).setText(data.getCommodityNameL2());
            newRow.getCell(2).setText(data.getCommodityCodeL2());
            newRow.getCell(3).setText("");
            newRow.getCell(4).setText("");
            newRow.getCell(5).setText("");
            newRow.getCell(6).setText(data.getQuantity() == null ? "0" : data.getQuantity().toString());
            newRow.getCell(7).setText(data.getQuantityUsed() == null ? "0" : data.getQuantityUsed().toString());
            newRow.getCell(8).setText(data.getUnitPrice() == null ? "0" : data.getUnitPrice().toString());
            BigDecimal totalAmount = data.getUnitPrice() == null || data.getQuantityUsed() == null ? BigDecimal.valueOf(0) : data.getUnitPrice().multiply(BigDecimal.valueOf(data.getQuantityUsed()));
            newRow.getCell(9).setText(totalAmount.toString());
            newRow.getCell(10).setText("");
            sumTotalAmount = sumTotalAmount.add(totalAmount);
        }

        for (XWPFParagraph paragraph : document.getParagraphs()) {
            String text = paragraph.getText();

            if (text.contains("$SumTotalAmount")) {
                text = text.replace("$SumTotalAmount", sumTotalAmount.toString());
                for (XWPFRun run : paragraph.getRuns()) {
                    run.setText("", 0);
                }
                paragraph.createRun().setText(text);
            }
        }

        byte[] documentBytes = convertDocumentToByteArray(document);
        document.close();
        inputStream.close();
        return documentBytes;
    }


    public static byte[] convertDocumentToByteArray(XWPFDocument document) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            document.write(baos);
            return baos.toByteArray();
        }
    }

    private List<InventoryDto> saveDataInventoryFromExcel(List<InventoryDto> list, String code,
                                                          String currentUser) {
        if (CollectionUtils.isNotEmpty(list)) {
            var current = LocalDateTime.now();
            var disposalUsageDetailsDto = DisposalUsageDetailsMapper.INSTANCE
                    .inventoryToDisposalUsageDetails(list);
            disposalUsageDetailsDto.replaceAll(el->{
                el.setIsCheck(el.getWithPublication());
                return el;
            });
            var dataSave = DisposalUsageDetailsMapper.INSTANCE.toListEntity(disposalUsageDetailsDto);
            dataSave.replaceAll(el -> {
                el.setCode(code);
                el.setCreatedBy(currentUser);
                el.setCreatedDTG(current);
                el.setDeleted(GlobalConstant.NOT_DELETE);
                return el;
            });
//            disposalUsageDetailsRepository.saveAll(dataSave);
            var result = nativeQueryRepository.insertChiTietHangHoaLenhXuatDung(dataSave);
            log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + code
                    + "Đã tạo "+result+" hàng hóa vào trong lệnh từ file Excel");
            return list;
        }
        return null;
    }

    private List<WhPublicationDetailDto> saveDataPublicationFromExcel(List<WhPublicationDetailDto> list,
                                                                      String code, String currentUser, Integer orderId) {
        if (CollectionUtils.isNotEmpty(list)) {
            var current = LocalDateTime.now();
            var dataSave = WhPublicationDetailMapper.INSTANCE.toListEntity(list);
            dataSave.replaceAll(el -> {
                el.setCode(code);
                el.setCreatedBy(currentUser);
                el.setCreatedDTG(current);
                el.setDeleted(GlobalConstant.NOT_DELETE);
                el.setOrderID(orderId);
                return el;
            });
            disposalWhPublicationDetailRepository.saveAll(dataSave);
            return list;
        }
        return null;
    }

    private void mapDataPublicationDbToDataExcel (WhPublicationDetailDto el,
                                                  InventoryDto dataDb,
                                                  DisposalCommodityTypeCategory dataDbParent,
                                                  Integer remainQuantity,
                                                  Integer totalPublications,
                                                  Map<String, String> finalMappingContractNo,
                                                  Map<String, String> mappingCommonLoaiXuat,
                                                  Map<String, String> mappingReasonUsing,
                                                  List<WhWarehouseEntity> warehouseLst,
                                                  boolean dataSave) {
        if (Strings.isNotBlank(el.getDisposalTypeName())
                && Strings.isNotBlank(mappingCommonLoaiXuat.get(el.getDisposalTypeName().trim().toUpperCase()))) {
            el.setDisposalType(mappingCommonLoaiXuat.get(el.getDisposalTypeName().trim().toUpperCase()));
        }
        if (Strings.isNotBlank(el.getReasonUsingText())
                && Strings.isNotBlank(mappingReasonUsing.get(el.getReasonUsingText().trim().toUpperCase()))) {
            el.setReasonUsing(mappingReasonUsing.get(el.getReasonUsingText().trim().toUpperCase()));
        }
        if (GlobalConstant.COMMON_CODE_XUAT_HUY.equalsIgnoreCase(el.getDisposalType())) {
            el.setCostReceivingUnitCode(GlobalConstant.COST_RECEIVING_UNIT_CODE_DEFAULT_VN0010001);
        }
        if (Strings.isNotBlank(el.getCostReceivingUnitCode())) {
            var data = warehouseLst.stream().filter(wh ->
                            wh.getGLCode().equalsIgnoreCase(el.getCostReceivingUnitCode()))
                    .findFirst().orElse(null);
            if (Objects.nonNull(data)) { /// HoanNNT SSV - 12/05
                var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);
                el.setReceivingUnit(parts.length >= 3 ? parts[1] :
                        parts.length >= 1 ? parts[0] : String.valueOf(data.getOrganizationId()));
            }
        }
        if (Objects.nonNull(dataDb)) {
            if (totalPublications > dataDb.getRemainQuantity()) {
                el.setTotalPublications(dataDb.getRemainQuantity());
            } else {
                el.setTotalPublications(totalPublications);
            }
            el.setInventoryId(dataDb.getInventoryId());
            el.setCommodityNameL2(dataDb.getCommodityNameL2());
            el.setQuantity(dataDb.getQuantity());
            el.setExportquantity(dataDb.getExportquantity());
            el.setRemainQuantity(remainQuantity);
            el.setUnitPrice(dataDb.getUnitPrice());
            if (Strings.isBlank(el.getWarehouseCode())
                    || (Strings.isNotBlank(dataDb.getWarehouseCode())
                    && !dataDb.getWarehouseCode().equalsIgnoreCase(el.getWarehouseCode()))) {
                el.setWarehouseID(null);
            } else {
                if (Objects.nonNull(dataDb.getWareHouseID())) {
                    el.setWarehouseID(Long.valueOf(dataDb.getWareHouseID()));
                }
                el.setWarehouseCode(dataDb.getWarehouseCode());
                el.setWarehouseName(dataDb.getWarehouseName());
            }
            el.setTotalAmount((Objects.nonNull(el.getTotalPublications()) ?
                    BigDecimal.valueOf(el.getTotalPublications()) : BigDecimal.valueOf(0))
                    .multiply(Objects.nonNull(el.getUnitPrice()) ?
                            el.getUnitPrice() : BigDecimal.valueOf(0)));
            if (Objects.nonNull(dataDb.getGoodsReceiptNoteDetailID())) {
                el.setContractNo(finalMappingContractNo.get(dataDb.getGoodsReceiptNoteDetailID().toString()));
            }
        }
        if (dataSave) {
            dataDb.setRemainQuantity(dataDb.getRemainQuantity()-totalPublications);/// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel
        }
        if (Objects.nonNull(dataDbParent)) {
            el.setParentCommodityNameL2(dataDbParent.getName());
        }
    }

    // 22/04/2025 BEGINNNNNNNNNNN
    private DisposalWhDisposalUsageDetails createDto(DisposalUsageDetailsDto dtos) {
        DisposalWhDisposalUsageDetails disposalWhDisposalUsageDetails = new DisposalWhDisposalUsageDetails();
        // 24/04/2025 BUG-C0425-0260 BEGINNNNNNNNNNN
        IIventoryAndWareHouseName infor = disposalInventoryRepository.findWarehouseNameAndInventory(dtos.getInventoryId());
        if(infor == null) {
            throw new ApplicationException("Không tìm thấy inventory với id " + dtos.getInventoryId());
        }

        disposalWhDisposalUsageDetails.setWarehouseID(Math.toIntExact(infor.getWareHouseId()));
        disposalWhDisposalUsageDetails.setCommodityNameL2(infor.getCommodityNameL2());
        disposalWhDisposalUsageDetails.setCommodityCodeL2(infor.getCommodityCodeL2());
        // 24/04/2025 BUG-C0425-0260 ENDDDDDDDDDDDDDD

        disposalWhDisposalUsageDetails.setId( dtos.getIdDisposalUsageDetails() );
        disposalWhDisposalUsageDetails.setCodeFee( dtos.getFeeCode() );
        disposalWhDisposalUsageDetails.setWithPublication( dtos.getIsCheck() );
        disposalWhDisposalUsageDetails.setQuantity( dtos.getRemainQuantity() );
        disposalWhDisposalUsageDetails.setCode( dtos.getCode() );
        if ( dtos.getCommodityTypeCategoryID() != null ) {
            disposalWhDisposalUsageDetails.setCommodityTypeCategoryID( dtos.getCommodityTypeCategoryID().longValue() );
        }
        disposalWhDisposalUsageDetails.setInventoryId( dtos.getInventoryId() );
        disposalWhDisposalUsageDetails.setCommodityTypeCategoryIDL1( dtos.getCommodityTypeCategoryIDL1() );
        disposalWhDisposalUsageDetails.setCommodityNameL1( dtos.getCommodityNameL1() );
        disposalWhDisposalUsageDetails.setCommodityCodeL1( dtos.getCommodityCodeL1() );
        disposalWhDisposalUsageDetails.setCommodityTypeCategoryIDL2( dtos.getCommodityTypeCategoryIDL2() );
        disposalWhDisposalUsageDetails.setQuantityUsed( dtos.getQuantityUsed() );
        disposalWhDisposalUsageDetails.setUnitPrice( dtos.getUnitPrice() );
        disposalWhDisposalUsageDetails.setTotalAmount( dtos.getTotalAmount() );
        disposalWhDisposalUsageDetails.setCostReceivingUnitCode( dtos.getCostReceivingUnitCode() );
        disposalWhDisposalUsageDetails.setReceivingUnit( dtos.getReceivingUnit() );
        disposalWhDisposalUsageDetails.setContent( dtos.getContent() );
        disposalWhDisposalUsageDetails.setCreatedBy( dtos.getCreatedBy() );
        disposalWhDisposalUsageDetails.setCreatedDTG( dtos.getCreatedDTG() );
        disposalWhDisposalUsageDetails.setUpdatedBy( dtos.getUpdatedBy() );
        disposalWhDisposalUsageDetails.setUpdatedDTG( dtos.getUpdatedDTG() );
        disposalWhDisposalUsageDetails.setDeleted( dtos.getDeleted() );
        disposalWhDisposalUsageDetails.setContractNo( dtos.getContractNo() );
        disposalWhDisposalUsageDetails.setDisposalQuantity( dtos.getDisposalQuantity() );
        disposalWhDisposalUsageDetails.setTag( dtos.getTag() );
        disposalWhDisposalUsageDetails.setDisposalType( dtos.getDisposalType() );
        disposalWhDisposalUsageDetails.setTotalUsedQuantity( dtos.getTotalUsedQuantity() );
        disposalWhDisposalUsageDetails.setTotalPublications( dtos.getTotalPublications() );
        disposalWhDisposalUsageDetails.setCommodityCodeL0( dtos.getCommodityCodeL0() );
        disposalWhDisposalUsageDetails.setTotalUnitPricePublication( dtos.getTotalUnitPricePublication() );
        disposalWhDisposalUsageDetails.setWarehouseCode( dtos.getWarehouseCode() );
        disposalWhDisposalUsageDetails.setPersonalizedPrice( dtos.getPersonalizedPrice() );
        disposalWhDisposalUsageDetails.setRowNumber( dtos.getRowNumber() );

        return disposalWhDisposalUsageDetails;
    }
    // 22/04/2025 ENDDDDDDDD

    @Async
    protected void readingFileExportUsing(String importType, byte[] file, String currentCode,
                                                           String currentUser, String fileName,
                                                            String token , String resourceCode, String resourceId,
                                                            String clientMessageId)
            throws ApplicationException {
        DisposalWhDisposalUsageOrders order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
        log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode);
        try {
            ImportExcelExportUsingResponse resutl = new ImportExcelExportUsingResponse();
            List<InventoryDto> inventoryDtoList = readingExcel.readingExelExportUsingImportBySet(file, fileName);
            log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " Đọc thẻ xong lấy được " + inventoryDtoList.size() + " bản ghi từ file");
            ///  case lô lẻ (đọc sheet ấn phẩm)
            List<WhPublicationDetailDto> listWhPublicationDetail = new ArrayList<>();
            if (importType.equalsIgnoreCase(GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT)) {
                listWhPublicationDetail = ReadingExcel.readingExelExportUsingImportOdd(file, fileName);
            }
            log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " Đọc ấn phẩm xong lấy được " + inventoryDtoList.size() + " bản ghi từ file");
            /// Lấy list warehouse code của ấn phẩm và phôi thẻ để tìm data theo kho
            var listWarehouseInventory = new ArrayList<>(inventoryDtoList.stream()
                    .map(InventoryDto::getWarehouseCode)
                    .filter(Strings::isNotBlank)
                    .distinct().toList());
            var listWarehouseCodeAll = new ArrayList<>(listWarehouseInventory);
            var listWarehouseCodePublication = listWhPublicationDetail.stream()
                    .map(WhPublicationDetailDto::getWarehouseCode).toList();
            if (CollectionUtils.isNotEmpty(listWarehouseCodePublication)) {
                listWarehouseCodeAll.addAll(listWarehouseCodePublication);
            }
            var listWarehouseCode = ListUtils.partition(listWarehouseCodeAll.stream().distinct().toList(), 500);
            ///  lấy data inventory qua warehouse code để map với data excel
            /// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel - begin
            var dataFromDb = new ArrayList<>(listWarehouseCode.stream()
                    .flatMap(code ->
                            nativeQueryRepository.findAllByWarehouseCodeInAndActive(code,
                                    GlobalConstant.INVENTORY_ACTIVE).stream())
                    .toList());
            dataFromDb.replaceAll(e -> {
                e.setRemainQuantity((Objects.nonNull(e.getQuantity()) ?
                        e.getQuantity() : 0)
                        - (Objects.nonNull(e.getExportquantity()) ?
                        e.getExportquantity() : 0));
                return e;
            });
            /// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel - end
            ///  lấy data inventory qua warehouse code và tag để map với data excel trong trường hợp có tag
            var listWarehouseInventoryHaveTag = new ArrayList<>(inventoryDtoList.stream()
                    .filter(el->Strings.isNotBlank(el.getWarehouseCode()) && Strings.isNotBlank(el.getTag()))
                    .map(InventoryDto::getWarehouseCode)
                    .filter(Strings::isNotBlank)
                    .distinct().toList());
            var listWarehouseInventoryPatition = ListUtils.partition(listWarehouseInventoryHaveTag.stream().distinct().toList(), 500);
            var listTagInExcel = inventoryDtoList.stream()
                    .map(InventoryDto::getTag)
                    .filter(Strings::isNotBlank)
                    .distinct().toList();
            var listTagInExcelPatition = ListUtils.partition(listTagInExcel, 500);
            List<InventoryDto> dataFromDbWithTag = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(listWarehouseInventory)) {
                for (var listWarehouse : listWarehouseInventoryPatition) {
                    dataFromDbWithTag.addAll(listTagInExcelPatition.stream()
                            .flatMap(tag ->
                                    nativeQueryRepository.findAllByWarehouseCodeInAndActiveAndTag(listWarehouse,
                                            tag).stream())
                            .toList());
                }
            } else {
                dataFromDbWithTag.addAll(listTagInExcelPatition.stream()
                        .flatMap(tag ->
                                nativeQueryRepository.findAllByWarehouseCodeInAndActiveAndTag(null,
                                        tag).stream())
                        .toList());
            }
            /// HoanNNT 14/05 xóa code
            ///  lấy data common loại xuất để map với data excel
            var commonLoaiXuat = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_LOAI_XUAT);
            ///  mapping data common loại xuất để map với data excel
            var mappingCommonLoaiXuat = commonLoaiXuat.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommonName()) && Strings.isNotBlank(el.getCommonCode()))
                    .collect(Collectors.toMap(el -> el.getCommonName().toUpperCase(),
                            el -> el.getCommonCode().toUpperCase(), (e1, e2) -> e1));
            /// HoanNNT SSV - 18/4 - begin
            ///  lấy data common Nơi in để map với data excel
            var commonNoiIn = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_NOI_IN);
            ///  mapping data common Nơi in để map với data excel
            var mappingCommonNoiIn = commonNoiIn.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommonName()) && Strings.isNotBlank(el.getCommonCode()))
                    .collect(Collectors.toMap(el -> el.getCommonName().toUpperCase(),
                            el -> el.getCommonCode().toUpperCase(), (e1, e2) -> e1));
            /// HoanNNT SSV - 18/4 - end
            ///  lấy data common cơ sở xuất dùng để map với data excel
            var commonCSXD = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG);
            ///  mapping data common cơ sở xuất dùng để map với data excel
            var mappingCommonCSXD = commonCSXD.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommonName()) && Strings.isNotBlank(el.getCommonCode()))
                    .collect(Collectors.toMap(el -> el.getCommonName().toUpperCase(),
                            el -> el.getCommonCode().toUpperCase(), (e1, e2) -> e1));
            ///  lấy data warehouseLst để map với data excel lấy GL code và ReceivingUnit
            var warehouseLst = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
            /// mapping lại data inventory từ db với CommodityCodeL2 để mapping với data excel trong
            /// trường hợp không có tag và có CommodityCodeL2
            var mappingDataDb = dataFromDb.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.groupingBy(InventoryDto::getCommodityCodeL2));
            /// mapping lại data inventory từ db với CardPortal để mapping với data excel trong
            /// trường hợp không có tag, không có CommodityCodeL2 và có CardPortal
            var mappingDataDb2 = dataFromDb.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCardPortal()))
                    .collect(Collectors.groupingBy(InventoryDto::getCardPortal));
            /// mapping lại data inventory từ db với Tag để mapping với data excel trong
            /// trường hợp có tag (tag trong toàn bộ hệ thống là duy nhất)
            var mappingDataDbWithTag = dataFromDbWithTag.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getTag()))
                    .collect(Collectors.groupingBy(InventoryDto::getTag));
            /// lấy FeeCode từ CommondityTypeCategory
            var commodityTypeCategory = disposalCommodityTypeCategoryRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
            Map<Long, String> mappingFeeCode = new HashMap<>();
            if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
                mappingFeeCode = commodityTypeCategory.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> Strings.isNotBlank(el.getFeeCode()))
                        .collect(Collectors.toMap(DisposalCommodityTypeCategory::getId,
                                DisposalCommodityTypeCategory::getFeeCode, (e1, e2) -> e1));
            }
            /// lấy ContractNo từ Assignment
            var listGoodsReceiptNoteDetailID = dataFromDb.stream()
                    .filter(Objects::nonNull)
                    .map(InventoryDto::getGoodsReceiptNoteDetailID)
                    .filter(Objects::nonNull).distinct()
                    .toList();
            var listGoodsReceiptID = ListUtils.partition(listGoodsReceiptNoteDetailID, 500);
            var contractNo = listGoodsReceiptID.stream()
                    .flatMap(ids -> nativeQueryRepository.getListContractNo(ids).stream())
                    .toList();
            Map<String, String> mappingContractNo = new HashMap<>();
            if (CollectionUtils.isNotEmpty(contractNo)) {
                mappingContractNo = contractNo.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> Strings.isNotBlank(el.getValue()))
                        .collect(Collectors.toMap(KeyAndValue::getKey, KeyAndValue::getValue, (e1, e2) -> e1));
            }
            Map<Long, String> finalMappingFeeCode = mappingFeeCode;
            Map<String, String> finalMappingContractNo = mappingContractNo;
            ///  Mapping data
            List<InventoryDto> listInventorySave = new ArrayList<>();
            log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " Lấy data mapping xong, bắt đầu mapping");
            if (CollectionUtils.isNotEmpty(inventoryDtoList)) {
                Map<String, Integer> counter = new HashMap<>();
                for (var item : inventoryDtoList) {
                    if (Objects.nonNull(item) && Strings.isNotBlank(item.getTag())) {
                        // Lấy số lần đã thấy b, mặc định 0 nếu chưa có
                        int count = counter.getOrDefault(item.getTag().trim(), 0);

                        // Gán giá trị c
                        item.setIndexTagSuportExcel(count);

                        // Cập nhật lại vào map
                        counter.put(item.getTag().trim(), count + 1);
                    }
                }
                // Lấy list common content hỗ trợ ô select bõ trên FE
                inventoryDtoList.replaceAll(el -> {
                    if (Strings.isNotBlank(el.getTag())) {
                        List<InventoryDto> lstDataDb = mappingDataDbWithTag.get(el.getTag().trim());
                        el.setWithPublication(false);
                        if (Objects.nonNull(el.getCommodityTypeCategoryID()) &&
                                Strings.isNotBlank(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()))) {
                            el.setFeeCode(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()));
                        }
                        if (Objects.nonNull(el.getGoodsReceiptNoteDetailID())) {
                            el.setContractNo(finalMappingContractNo.get(el.getGoodsReceiptNoteDetailID().toString()));
                        }
                        if (Strings.isNotBlank(el.getDisposalTypeName())
                                && Strings.isNotBlank(mappingCommonLoaiXuat.get(el.getDisposalTypeName().trim().toUpperCase()))) {
                            el.setDisposalType(mappingCommonLoaiXuat.get(el.getDisposalTypeName().trim().toUpperCase()));
                        }
                        /// HoanNNT SSV - 18/4 - begin
                        if (Strings.isNotBlank(el.getPrintLocationText())
                                && Strings.isNotBlank(mappingCommonNoiIn.get(el.getPrintLocationText().trim().toUpperCase()))) {
                            el.setPrintLocation(mappingCommonNoiIn.get(el.getPrintLocationText().trim().toUpperCase()));
                        }
                        /// HoanNNT SSV - 18/4 - end
                        if (GlobalConstant.COMMON_CODE_XUAT_HUY.equalsIgnoreCase(el.getDisposalType())) {
                            el.setCostReceivingUnitCode(GlobalConstant.COST_RECEIVING_UNIT_CODE_DEFAULT_VN0010001);
                        } else if (GlobalConstant.COMMON_CODE_XUAT_DUNG.equalsIgnoreCase(el.getDisposalType())) {
                            el.setWithPublication(true);
                        }
                        if (Strings.isNotBlank(el.getContentText())
                                && Strings.isNotBlank(mappingCommonCSXD.get(el.getContentText().trim().toUpperCase()))) {
                            el.setContent(mappingCommonCSXD.get(el.getContentText().trim().toUpperCase()));
                        }
                        if (Strings.isNotBlank(el.getCostReceivingUnitCode())) {
                            var data = warehouseLst.stream()
                                    .filter(wh -> Strings.isNotBlank(wh.getGLCode()))
                                    .filter(wh ->
                                            wh.getGLCode().equalsIgnoreCase(el.getCostReceivingUnitCode()))
                                    .findFirst().orElse(null);
                            if (Objects.nonNull(data)) {
                                var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                                el.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                        parts.length >= 1 ? parts[0] : String.valueOf(data.getOrganizationId()));
                            } else {
                                el.setReceivingUnit(null);
                            }
                        }
                        /// Lấy datadb theo thứ tự
                        InventoryDto dataDb;
                        if (CollectionUtils.isNotEmpty(lstDataDb) && lstDataDb.size() > el.getIndexTagSuportExcel()) {
                            /// el.getIndexTagSuportExcel() đã đánh thứ tự số lần xuất hiện tag trong file => để lấy key trùng id từ excel
                            /// => lấy theo thứ tự tag đã group từ db => nếu vượt quá => số lượng trong db không đủ => null
                            dataDb = lstDataDb.get(el.getIndexTagSuportExcel());
                        } else {
                            dataDb = null;
                        }
                        if (Objects.nonNull(dataDb)) {
                            /// nếu có tồn tại trong db thì update lại hết theo tag
                            var remainQuantity = (Objects.nonNull(dataDb.getQuantity()) ? dataDb.getQuantity() : 0)
                                    - (Objects.nonNull(dataDb.getExportquantity()) ? dataDb.getExportquantity() : 0);
                            el.setInventoryParentId(dataDb.getInventoryParentId());
                            el.setInventoryId(dataDb.getInventoryId());
                            el.setCommodityCodeL0(dataDb.getCommodityCodeL0());
                            el.setCommodityTypeCategoryID(dataDb.getCommodityTypeCategoryID());
                            el.setWareHouseID(dataDb.getWareHouseID());
                            el.setWarehouseCode(dataDb.getWarehouseCode());
                            el.setWarehouseName(dataDb.getWarehouseName());
                            el.setTotalUsedQuantity(1);
                            el.setGoodsReceiptNoteDetailID(dataDb.getGoodsReceiptNoteDetailID());
                            el.setCommodityNameL1(dataDb.getCommodityNameL1());
                            el.setCommodityCodeL1(dataDb.getCommodityCodeL1());
                            el.setCommodityNameL2(dataDb.getCommodityNameL2());
                            el.setCommodityCodeL2(dataDb.getCommodityCodeL2());
                            el.setCommodityTypeCategoryIDL1(dataDb.getCommodityTypeCategoryIDL1());
                            el.setCommodityTypeCategoryIDL2(dataDb.getCommodityTypeCategoryIDL2());
                            el.setQuantity(dataDb.getQuantity());
                            el.setExportquantity(dataDb.getExportquantity());
                            el.setRemainQuantity(remainQuantity);
                            el.setUnitPrice(dataDb.getUnitPrice());
                            el.setActiveTag(dataDb.getActiveTag());
                            el.setContractNo(dataDb.getContractNo());
                            el.setTotalUnitPricePublication(dataDb.getTotalUnitPricePublication());
                            el.setPersonalizedPrice(dataDb.getPersonalizedPrice());
                            el.setDCTransferDetailsID(dataDb.getDCTransferDetailsID());
                            el.setCustomerName(dataDb.getCustomerName());
                            el.setCustomerCode(dataDb.getCustomerCode());
                            if (Objects.nonNull(el.getCommodityTypeCategoryID()) &&
                                    Strings.isNotBlank(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()))) {
                                el.setFeeCode(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()));
                            }
                            if (Strings.isNotBlank(dataDb.getPrintLocation())) {
                                InventoryDto finalDataDb = dataDb;
                                var common = commonNoiIn.stream()
                                        .filter(Objects::nonNull)
                                        .filter(e -> finalDataDb.getPrintLocation().trim().toUpperCase()
                                                .equals(e.getCommonName().trim().toUpperCase()))
                                        .findFirst().orElse(null);
                                if (Objects.nonNull(common)) {
                                    el.setPrintLocation(Strings.isNotBlank(common.getCommonCode()) ?
                                            common.getCommonCode().trim() : null);
                                }
                            }
                            /// HoanNNT 14/05 xóa code
                            listInventorySave.add(InvInventoryMapper.INSTANCE.clone(el));
                        } else {
                            /// nếu không tồn tại trong db thì update null để bắt lỗi
                            el.setInventoryParentId(null);
                            el.setInventoryId(null);
                            el.setCommodityCodeL0(null);
                            el.setCommodityTypeCategoryID(null);
                            el.setGoodsReceiptNoteDetailID(null);
                            el.setCommodityNameL1(null);
                            el.setCommodityCodeL1(null);
                            el.setCommodityNameL2(null);
                            el.setCommodityCodeL2(null);
                            el.setActiveTag(null); /// 26/04/2025 HoanNNT - fix bugs mantis
                        }
                    } else {
                        var lstDataDb = mappingDataDb.get(el.getCommodityCodeL2());
                        if (Objects.isNull(lstDataDb)) {
                            lstDataDb = mappingDataDb2.get(el.getCardPortal());
                        }
                        el.setWithPublication(false);
                        if (Strings.isNotBlank(el.getDisposalTypeName())
                                && Strings.isNotBlank(mappingCommonLoaiXuat.get(el.getDisposalTypeName().trim().toUpperCase()))) {
                            el.setDisposalType(mappingCommonLoaiXuat.get(el.getDisposalTypeName().trim().toUpperCase()));
                        }
                        /// HoanNNT SSV - 18/4 - begin
                        if (Strings.isNotBlank(el.getPrintLocationText())
                                && Strings.isNotBlank(mappingCommonNoiIn.get(el.getPrintLocationText().trim().toUpperCase()))) {
                            el.setPrintLocation(mappingCommonNoiIn.get(el.getPrintLocationText().trim().toUpperCase()));
                        }
                        /// HoanNNT SSV - 18/4 - end
                        if (GlobalConstant.COMMON_CODE_XUAT_HUY.equalsIgnoreCase(el.getDisposalType())) {
                            el.setCostReceivingUnitCode(GlobalConstant.COST_RECEIVING_UNIT_CODE_DEFAULT_VN0010001);
                        } else if (GlobalConstant.COMMON_CODE_XUAT_DUNG.equalsIgnoreCase(el.getDisposalType())) {
                            el.setWithPublication(true);
                        }
                        if (Strings.isNotBlank(el.getContentText())
                                && Strings.isNotBlank(mappingCommonCSXD.get(el.getContentText().trim().toUpperCase()))) {
                            el.setContent(mappingCommonCSXD.get(el.getContentText().trim().toUpperCase()));
                        }
                        if (Strings.isNotBlank(el.getCostReceivingUnitCode())) {
                            var data = warehouseLst.stream()
                                    .filter(wh -> Strings.isNotBlank(wh.getGLCode()))
                                    .filter(wh ->
                                            wh.getGLCode().equalsIgnoreCase(el.getCostReceivingUnitCode()))
                                    .findFirst().orElse(null);
                            if (Objects.nonNull(data)) {
                                var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                                el.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                        parts.length >= 1 ? parts[0] : String.valueOf(data.getOrganizationId()));
                            } else {
                                el.setReceivingUnit(null);
                            }
                        }
                        /// HoanNNT 14/05 xóa code
                        var dataCloneBeforeMap = InvInventoryMapper.INSTANCE.clone(el);
                        if (CollectionUtils.isNotEmpty(lstDataDb)) {
                            var warehouseCode = el.getWarehouseCode();
                            var listInventoryInWarehouse = new ArrayList<>(lstDataDb.stream()
                                    .filter(Objects::nonNull)
                                    .filter(ivn -> Strings.isNotBlank(ivn.getWarehouseCode())
                                            && ivn.getWarehouseCode().equalsIgnoreCase(warehouseCode))
                                    .filter(ivn -> Objects.nonNull(ivn.getCreatedDTG()))
                                    .toList());
                            listInventoryInWarehouse.sort(Comparator.comparing(InventoryDto::getCreatedDTG)); // Sắp xếp tăng dần theo ngày tạo
                            if (CollectionUtils.isNotEmpty(listInventoryInWarehouse)) {
                                var totalQuantity = listInventoryInWarehouse.stream()
                                        .filter(Objects::nonNull)
                                        .mapToLong(InventoryDto::getQuantity)
                                        .filter(Objects::nonNull)
                                        .sum();
                                var totalExportQuantity = listInventoryInWarehouse.stream()
                                        .filter(Objects::nonNull)
                                        .mapToLong(InventoryDto::getExportquantity)
                                        .filter(Objects::nonNull)
                                        .sum();
                                var totalRemainQuantity = (int) totalQuantity - (int) totalExportQuantity;
                                el.setInventoryParentId(listInventoryInWarehouse.getFirst().getInventoryParentId());
                                el.setInventoryId(listInventoryInWarehouse.getFirst().getInventoryId());
                                el.setCommodityCodeL0(listInventoryInWarehouse.getFirst().getCommodityCodeL0());
                                el.setCommodityTypeCategoryID(listInventoryInWarehouse.getFirst().getCommodityTypeCategoryID());
                                if (Strings.isBlank(el.getWarehouseCode())
                                        || (Strings.isNotBlank(listInventoryInWarehouse.getFirst().getWarehouseCode())
                                        && !listInventoryInWarehouse.getFirst().getWarehouseCode().equalsIgnoreCase(el.getWarehouseCode()))) {
                                    el.setWareHouseID(null);
                                } else {
                                    el.setWareHouseID(listInventoryInWarehouse.getFirst().getWareHouseID());
                                    el.setWarehouseCode(listInventoryInWarehouse.getFirst().getWarehouseCode());
                                    el.setWarehouseName(listInventoryInWarehouse.getFirst().getWarehouseName());
                                }
                                el.setGoodsReceiptNoteDetailID(listInventoryInWarehouse.getFirst().getGoodsReceiptNoteDetailID());
                                el.setCommodityNameL1(listInventoryInWarehouse.getFirst().getCommodityNameL1());
                                el.setCommodityCodeL1(listInventoryInWarehouse.getFirst().getCommodityCodeL1());
                                el.setCommodityNameL2(listInventoryInWarehouse.getFirst().getCommodityNameL2());
                                el.setCommodityCodeL2(listInventoryInWarehouse.getFirst().getCommodityCodeL2());
                                el.setCommodityTypeCategoryIDL1(listInventoryInWarehouse.getFirst().getCommodityTypeCategoryIDL1());
                                el.setCommodityTypeCategoryIDL2(listInventoryInWarehouse.getFirst().getCommodityTypeCategoryIDL2());
                                el.setQuantity(listInventoryInWarehouse.getFirst().getQuantity());
                                el.setExportquantity(listInventoryInWarehouse.getFirst().getExportquantity());
                                el.setRemainQuantity(totalRemainQuantity);
                                el.setUnitPrice(listInventoryInWarehouse.getFirst().getUnitPrice());
                                el.setInventoryParentId(listInventoryInWarehouse.getFirst().getInventoryParentId());

                                /// HoanNNT 14/05 xóa code
                                if (Objects.nonNull(el.getCommodityTypeCategoryID()) &&
                                        Strings.isNotBlank(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()))) {
                                    el.setFeeCode(finalMappingFeeCode.get((long) el.getCommodityTypeCategoryID()));
                                }
                                if (Objects.nonNull(el.getGoodsReceiptNoteDetailID())) {
                                    el.setContractNo(finalMappingContractNo.get(el.getGoodsReceiptNoteDetailID().toString()));
                                }

                                /// HoanNNT 14/05 xóa code
                                if (Objects.nonNull(dataCloneBeforeMap.getTotalUsedQuantity())
                                        && totalRemainQuantity >= dataCloneBeforeMap.getTotalUsedQuantity()) {
                                    ///  nếu tổng số lượng còn lại trong kho lớn hơn hoặc bằng số lượng xuất dùng thì mới cho xuất
                                    var totalUsedQuantity = dataCloneBeforeMap.getTotalUsedQuantity();
                                    for (InventoryDto dataDb : listInventoryInWarehouse) {
                                        var remainQuantity = (Objects.nonNull(dataDb.getQuantity()) ?
                                                dataDb.getQuantity() : 0)
                                                - (Objects.nonNull(dataDb.getExportquantity()) ?
                                                dataDb.getExportquantity() : 0);
                                        if (totalUsedQuantity > 0 && Objects.nonNull(dataDb.getRemainQuantity())/// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel
                                                && dataDb.getRemainQuantity() > 0) {
                                            var dataSave = InvInventoryMapper.INSTANCE.clone(dataCloneBeforeMap);
                                            dataSave.setInventoryParentId(dataDb.getInventoryParentId());
                                            dataSave.setInventoryId(dataDb.getInventoryId());
                                            dataSave.setCommodityCodeL0(dataDb.getCommodityCodeL0());
                                            dataSave.setCommodityTypeCategoryID(dataDb.getCommodityTypeCategoryID());
                                            if (Strings.isBlank(dataSave.getWarehouseCode())
                                                    || (Strings.isNotBlank(dataDb.getWarehouseCode())
                                                    && !dataDb.getWarehouseCode().equalsIgnoreCase(dataSave.getWarehouseCode()))) {
                                                dataSave.setWareHouseID(null);
                                            } else {
                                                dataSave.setWareHouseID(dataDb.getWareHouseID());
                                                dataSave.setWarehouseCode(dataDb.getWarehouseCode());
                                                dataSave.setWarehouseName(dataDb.getWarehouseName());
                                            }
                                            if (Strings.isNotBlank(dataSave.getTag())) {
                                                dataSave.setTotalUsedQuantity(1);
                                            } else if (totalUsedQuantity > dataDb.getRemainQuantity()) {
                                                dataSave.setTotalUsedQuantity(dataDb.getRemainQuantity());/// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel
                                            } else {
                                                dataSave.setTotalUsedQuantity(totalUsedQuantity);
                                            }
                                            dataSave.setGoodsReceiptNoteDetailID(dataDb.getGoodsReceiptNoteDetailID());
                                            dataSave.setCommodityNameL1(dataDb.getCommodityNameL1());
                                            dataSave.setCommodityCodeL1(dataDb.getCommodityCodeL1());
                                            dataSave.setCommodityNameL2(dataDb.getCommodityNameL2());
                                            dataSave.setCommodityCodeL2(dataDb.getCommodityCodeL2());
                                            dataSave.setCommodityTypeCategoryIDL1(dataDb.getCommodityTypeCategoryIDL1());
                                            dataSave.setCommodityTypeCategoryIDL2(dataDb.getCommodityTypeCategoryIDL2());
                                            dataSave.setQuantity(dataDb.getQuantity());
                                            dataSave.setExportquantity(dataDb.getExportquantity());
                                            dataSave.setRemainQuantity(remainQuantity);
                                            dataSave.setUnitPrice(dataDb.getUnitPrice());
                                            /// HoanNNT 14/05 xóa code
                                            if (Objects.nonNull(dataSave.getCommodityTypeCategoryID()) &&
                                                    Strings.isNotBlank(finalMappingFeeCode.get((long) dataSave.getCommodityTypeCategoryID()))) {
                                                dataSave.setFeeCode(finalMappingFeeCode.get((long) dataSave.getCommodityTypeCategoryID()));
                                            }
                                            if (Objects.nonNull(dataSave.getGoodsReceiptNoteDetailID())) {
                                                dataSave.setContractNo(finalMappingContractNo.get(dataSave.getGoodsReceiptNoteDetailID().toString()));
                                            }
                                            listInventorySave.add(dataSave);
                                            dataDb.setRemainQuantity(dataDb.getRemainQuantity() - totalUsedQuantity);/// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel
                                            totalUsedQuantity -= dataSave.getTotalUsedQuantity();
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return el;
                });
            }
            if (CollectionUtils.isNotEmpty(inventoryDtoList)) {
                /// Lấy đơn giá cá thể hóa - HoanNNT - SSV - 14/05 - begin
                List<Long> listWarehouseId = inventoryDtoList.stream()
                        .filter(Objects::nonNull)
                        .map(InventoryDto::getWareHouseID)
                        .filter(Objects::nonNull)
                        .map(Integer::longValue)
                        .distinct()
                        .toList();
                /// Lấy đơn giá cá thể hóa - HoanNNT - SSV - 14/05 - begin
                var listPersonalizationPrice = disposalCommonService.getPersonalizationPrice(listWarehouseId);

                inventoryDtoList.forEach(el -> {
                    /// Lấy đơn giá cá thể hóa - HoanNNT - SSV - 14/05 - begin
                    el.setPersonalizedPrice(BigInteger.ZERO);
                    if (GlobalConstant.COMMON_CODE_IN_OUTSOURCE.equalsIgnoreCase(el.getPrintLocation())) {
                        var personalizedPrice = listPersonalizationPrice.stream()
                                .filter(Objects::nonNull)
                                .filter(per -> Objects.nonNull(per.getWarehouseID())
                                        && per.getWarehouseID().equals(el.getWareHouseID()))
                                .findFirst().orElse(null);
                        if (Objects.nonNull(personalizedPrice)) {
                            if (Strings.isNotBlank(el.getCommodityNameL2())
                                    && el.getCommodityNameL2().toUpperCase().contains(GlobalConstant.TEXT_STELLA)) {
                                el.setPersonalizedPrice(personalizedPrice.getPersonalizationStella()
                                        .setScale(0, RoundingMode.HALF_UP).toBigInteger());
                            } else {
                                el.setPersonalizedPrice(personalizedPrice.getPersonalizationNoStella()
                                        .setScale(0, RoundingMode.HALF_UP).toBigInteger());
                            }
                        }
                    }
                    /// tính tổng tiền
                    if (GlobalConstant.COMMON_CODE_XUAT_DUNG.equalsIgnoreCase(el.getDisposalType())) {
                        el.setTotalAmount((Objects.nonNull(el.getTotalUsedQuantity()) ?
                                BigDecimal.valueOf(el.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                .multiply((Objects.nonNull(el.getUnitPrice()) ?
                                        el.getUnitPrice() : BigDecimal.valueOf(0))
                                        .add((Objects.nonNull(el.getTotalUnitPricePublication()) ?
                                                el.getTotalUnitPricePublication() : BigDecimal.valueOf(0)))
                                        .add((Objects.nonNull(el.getPersonalizedPrice()) ?
                                                new BigDecimal(el.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));

                    } else {
                        el.setTotalAmount((Objects.nonNull(el.getTotalUsedQuantity()) ?
                                BigDecimal.valueOf(el.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                .multiply((Objects.nonNull(el.getUnitPrice()) ?
                                        el.getUnitPrice() : BigDecimal.valueOf(0))
                                        .add((Objects.nonNull(el.getPersonalizedPrice()) ?
                                                new BigDecimal(el.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));

                    }
                });
                /// Lấy đơn giá cá thể hóa - HoanNNT - SSV - 14/05 - end
                /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - end
                inventoryDtoList = disposalUsageDetailsValidate.validateInventoryFromExcel(inventoryDtoList);
                if (inventoryDtoList.stream().anyMatch(el -> Strings.isNotBlank(el.getErrorExcel()))) {
                    resutl.setErrorFile(writeExcel.exportExcelErrorImportBySet(inventoryDtoList, file, 12)); /// HoanNNT SSV - 12/05
                }
            }
            resutl.setListInventory(inventoryDtoList);
            List<WhPublicationDetailDto> listPublicationSave = new ArrayList<>();
            if (importType.equalsIgnoreCase(GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT)) {
                if (CollectionUtils.isNotEmpty(listWhPublicationDetail)) {
                    // Lấy list common reason using hỗ trợ ô select bõ trên FE
                    List<CommonDto> listReasonUsing = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG_PUBLICATION);
                    var optionHHDVC2 = disposalWarehouseService.getOptionHHDVC2ByTypeNotLike(GlobalConstant.CODE_AN_PHAM);
                    var mappingReasonUsing = listReasonUsing.stream()
                            .filter(Objects::nonNull)
                            .filter(el -> Strings.isNotBlank(el.getCommonName()) && Strings.isNotBlank(el.getCommonCode()))
                            .collect(Collectors.toMap(el -> el.getCommonName().toUpperCase(),
                                    el -> el.getCommonCode().toUpperCase(), (e1, e2) -> e1));
                    listWhPublicationDetail.replaceAll(el -> {
                        var lstDataDb = mappingDataDb.get(el.getCommodityCodeL2());
                        var dataDbParent = commodityTypeCategory.stream()
                                .filter(Objects::nonNull)
                                .filter(e -> Strings.isNotBlank(e.getCode())
                                        && e.getCode().equalsIgnoreCase(el.getParentCommodityCodeL2()))
                                .findFirst().orElse(null);
                        if (CollectionUtils.isNotEmpty(lstDataDb)) {
                            var warehouseCode = el.getWarehouseCode();
                            var listInventoryInWarehouse = lstDataDb.stream()
                                    .filter(Objects::nonNull)
                                    .filter(ivn -> Strings.isNotBlank(ivn.getWarehouseCode())
                                            && ivn.getWarehouseCode().equalsIgnoreCase(warehouseCode))
                                    .toList();
                            if (Strings.isBlank(el.getWarehouseCode())
                                    || (Strings.isNotBlank(listInventoryInWarehouse.getFirst().getWarehouseCode())
                                    && !listInventoryInWarehouse.getFirst().getWarehouseCode().equalsIgnoreCase(el.getWarehouseCode()))) {
                                el.setWarehouseID(null);
                            } else {
                                el.setWarehouseID(Objects.nonNull(listInventoryInWarehouse.getFirst().getWareHouseID()) ?
                                        Long.valueOf(listInventoryInWarehouse.getFirst().getWareHouseID()) : null);
                                el.setWarehouseCode(listInventoryInWarehouse.getFirst().getWarehouseCode());
                                el.setWarehouseName(listInventoryInWarehouse.getFirst().getWarehouseName());
                            }
                            var dataCloneBeforeMap = WhPublicationDetailMapper.INSTANCE.clone(el);
                            if (CollectionUtils.isNotEmpty(listInventoryInWarehouse)) {
                                var totalQuantity = listInventoryInWarehouse.stream()
                                        .filter(Objects::nonNull)
                                        .mapToLong(InventoryDto::getQuantity)
                                        .filter(Objects::nonNull)
                                        .sum();
                                var totalExportQuantity = listInventoryInWarehouse.stream()
                                        .filter(Objects::nonNull)
                                        .mapToLong(InventoryDto::getExportquantity)
                                        .filter(Objects::nonNull)
                                        .sum();
                                var totalRemainQuantity = (int) totalQuantity - (int) totalExportQuantity;
                                mapDataPublicationDbToDataExcel(el, listInventoryInWarehouse.getFirst(),
                                        dataDbParent, totalRemainQuantity, el.getTotalPublications()
                                        , finalMappingContractNo, mappingCommonLoaiXuat,
                                        mappingReasonUsing, warehouseLst, false);
                                if (Objects.nonNull(el.getTotalPublications())
                                        && totalRemainQuantity >= el.getTotalPublications()) {
                                    ///  nếu tổng số lượng còn lại trong kho lớn hơn hoặc bằng số lượng xuất dùng thì mới cho xuất
                                    var totalPublications = dataCloneBeforeMap.getTotalPublications();
                                    for (InventoryDto dataDb : listInventoryInWarehouse) {
                                        var remainQuantity = (Objects.nonNull(el.getQuantity()) ? el.getQuantity() : 0)
                                                - (Objects.nonNull(el.getExportquantity()) ? el.getExportquantity() : 0);
                                        if (totalPublications > 0 && Objects.nonNull(dataDb.getRemainQuantity())/// HoanNNT - 21/05 - số lượng còn lại khi đã trừ lúc nhập excel
                                                && dataDb.getRemainQuantity() > 0) {
                                            var dataSave = WhPublicationDetailMapper.INSTANCE.clone(dataCloneBeforeMap);
                                            mapDataPublicationDbToDataExcel(dataSave, dataDb,
                                                    dataDbParent, remainQuantity, totalPublications,
                                                    finalMappingContractNo, mappingCommonLoaiXuat,
                                                    mappingReasonUsing, warehouseLst, true);
                                            listPublicationSave.add(dataSave);
                                            totalPublications -= dataSave.getTotalPublications();
                                        }
                                    }
                                }
                            }
                        }
                        return el;
                    });
                    listWhPublicationDetail = disposalUsageDetailsValidate
                            .validatePublicationDetailFromExcel(listWhPublicationDetail);
                    if (listWhPublicationDetail.stream().anyMatch(el -> Strings.isNotBlank(el.getErrorExcel()))) {
                        resutl.setErrorFile(writeExcel.exportExcelErrorImportByOddLot(listWhPublicationDetail, file, 9));
                    }
                }
                resutl.setListWhPublicationDetail(listWhPublicationDetail);
            }
            log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " Đã mapping xong");
            if (Objects.isNull(resutl.getErrorFile()) || resutl.getErrorFile().length < 1) {
                log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " Không có file lỗi, bắt đầu lưu vào db");
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
                order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
                order.setLogError(null);
                disposalUsageOrdersRepository.save(order);
                log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " đã lưu lệnh vào db");
                /// HoanNNT - SSVN - 24/04 - BUG-C0425-0278 - PENTEST - end
                if (CollectionUtils.isNotEmpty(listInventorySave)) {
                    /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - begin
                    /// Lấy đơn giá cá thể hóa - HoanNNT - SSV - 14/05 - begin
                    List<Long> listWarehouseId = inventoryDtoList.stream()
                            .filter(Objects::nonNull)
                            .map(InventoryDto::getWareHouseID)
                            .filter(Objects::nonNull)
                            .map(Integer::longValue)
                            .distinct()
                            .toList();
                    var listPersonalizationPrice = disposalCommonService.getPersonalizationPrice(listWarehouseId);
                    /// Lấy đơn giá cá thể hóa - HoanNNT - SSV - 14/05 - end
                    listInventorySave.forEach(el -> {
                        if (GlobalConstant.COMMON_CODE_IN_OUTSOURCE.equalsIgnoreCase(el.getPrintLocation())
                                && Strings.isBlank(el.getTag())) {
                            el.setPersonalizedPrice(BigInteger.ZERO);
                            var personalizedPrice = listPersonalizationPrice.stream()
                                    .filter(Objects::nonNull)
                                    .filter(per -> Objects.nonNull(per.getWarehouseID())
                                            && per.getWarehouseID().equals(el.getWareHouseID()))
                                    .findFirst().orElse(null);
                            if (Objects.nonNull(personalizedPrice)) {
                                if (Strings.isNotBlank(el.getCommodityNameL2())
                                        && el.getCommodityNameL2().toUpperCase().contains(GlobalConstant.TEXT_STELLA)) {
                                    el.setPersonalizedPrice(personalizedPrice.getPersonalizationStella()
                                            .setScale(0, RoundingMode.HALF_UP).toBigInteger());
                                } else {
                                    el.setPersonalizedPrice(personalizedPrice.getPersonalizationNoStella()
                                            .setScale(0, RoundingMode.HALF_UP).toBigInteger());
                                }
                            }
                        }
                        /// tính tổng tiền
                        if (GlobalConstant.COMMON_CODE_XUAT_DUNG.equalsIgnoreCase(el.getDisposalType())) {
                            el.setTotalAmount((Objects.nonNull(el.getTotalUsedQuantity()) ?
                                    BigDecimal.valueOf(el.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                    .multiply((Objects.nonNull(el.getUnitPrice()) ?
                                            el.getUnitPrice() : BigDecimal.valueOf(0))
                                            .add((Objects.nonNull(el.getTotalUnitPricePublication()) ?
                                                    el.getTotalUnitPricePublication() : BigDecimal.valueOf(0)))
                                            .add((Objects.nonNull(el.getPersonalizedPrice()) ?
                                                    new BigDecimal(el.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));
                        } else {
                            el.setTotalAmount((Objects.nonNull(el.getTotalUsedQuantity()) ?
                                    BigDecimal.valueOf(el.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                    .multiply((Objects.nonNull(el.getUnitPrice()) ?
                                            el.getUnitPrice() : BigDecimal.valueOf(0))
                                            .add((Objects.nonNull(el.getPersonalizedPrice()) ?
                                                    new BigDecimal(el.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));
                        }
                    });
                }
                /// Clear data lệnh trước khi lưu data mới
                log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " clear data cũ trước khi lưu hàng hóa vào db");
                var dataOld = disposalUsageDetailsRepository.findByCodeAndDeleted(order.getCode(), GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(dataOld)) {
                    var resultUpdate = nativeQueryRepository.deleteHangHoaChiTietTheoMaLenhXuatDung(order.getCode(),
                            GlobalConstant.IS_DELETE);
                    log.info("Đã xóa "+resultUpdate+" hàng hóa cũ trong lệnh " +order.getCode());
                }
                log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " bắt đầu lưu "+listInventorySave.size()+" hàng hóa vào db");
                saveDataInventoryFromExcel(listInventorySave, order.getCode(), currentUser);
                log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " bắt đầu lưu "+listPublicationSave.size()+" ấn phẩm vào db");
                saveDataPublicationFromExcel(listPublicationSave, order.getCode(), currentUser,
                        order.getOrderId());
                resutl.setCode(order.getCode());
                log.info("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " DONE");
            } else {
                log.error("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " Có file lỗi");
                MultipartFile fileSave = new MockMultipartFile(fileName,
                        GlobalConstant.FILE_ERROR_IMPORT_USING,
                        GlobalConstant.CONNTENT_TYPE_XLSX,
                        resutl.getErrorFile());
                AttachmentRequest request = AttachmentRequest.builder()
                        .refId(Long.valueOf(order.getOrderId()))
                        .type(AttachmentType.FILE_ATTACHMENT_SUPPORT)
                        .file(fileSave)
                        .build();
                fileSevices.saveAttachmentError(currentCode, null,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                        Status.CREATED, request, token, resourceCode, resourceId, clientMessageId, currentUser);
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
                order.setLogError(null);
                disposalUsageOrdersRepository.save(order);
                log.error("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " ERROR");
            }
        } catch (Exception e) {
            order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
            order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
            order.setLogError("Lỗi trong quá trình import file clientMessageId : " +clientMessageId + " . Liên hệ IT SUPPORT");
            disposalUsageOrdersRepository.save(order);
            log.error("Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    protected void exportDataExportUsingToExcelAsync(String currentCode,
                                          String currentUser,
                                          String token , String resourceCode, String resourceId,
                                          String clientMessageId)
            throws ApplicationException {
        var order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
        try {
            var fileData = writeExcel.exportDataExportUsingToExcel(currentCode);
            MultipartFile fileSave = new MockMultipartFile(GlobalConstant.FILE_NAME_DATA_EXPORT_USING_TO_EXCEL,
                    GlobalConstant.FILE_NAME_DATA_EXPORT_USING_TO_EXCEL,
                    GlobalConstant.CONNTENT_TYPE_XLSX,
                    fileData);
            AttachmentRequest request = AttachmentRequest.builder()
                    .refId(Long.valueOf(order.getOrderId()))
                    .type(AttachmentType.FILE_ATTACHMENT_SUPPORT)
                    .file(fileSave)
                    .build();
            fileSevices.saveAttachmentWhenAsync(currentCode, null,
                    (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                    Status.CREATED, request, token, resourceCode, resourceId, clientMessageId, currentUser);
            order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
            order.setLogError(null);
            disposalUsageOrdersRepository.save(order);
        } catch (Exception e) {
            order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
            order.setLogError("Lỗi trong quá trình xuất dữ liệu ra excel clientMessageId : " +clientMessageId + " . Liên hệ IT SUPPORT");
            disposalUsageOrdersRepository.save(order);
            log.error("Lỗi trong quá trình export file data : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static CellStyle getCellBoldNoBorder(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontName("Times New Roman");             // Tên font (tùy chọn)
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        CellStyle cellBoldNoBorderStyle = workbook.createCellStyle();
        // Căn giữa theo chiều ngang
        cellBoldNoBorderStyle.setAlignment(HorizontalAlignment.CENTER);
        // Căn giữa theo chiều dọc
        cellBoldNoBorderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellBoldNoBorderStyle.setFont(font);
        return cellBoldNoBorderStyle;
    }

}
