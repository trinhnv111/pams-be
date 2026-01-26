package com.smart.receipt.service.inv;

import com.smart.client.security.KeycloakSecurity;
import com.smart.client.utils.Const;
import com.smart.common.rest_client.PamsContractClient;
import com.smart.common.rest_client.RestClientUtils;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryAPI;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.dto.ContractProductDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusInvGoodsReceiptNoteEnum;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.StringUtil;
import com.smart.receipt.data.entity.inv.*;
import com.smart.receipt.data.mapper.inv.InvGoodsReceiptNoteMapper;
import com.smart.receipt.data.model.contanst.GlobalConstant;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateOutput;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateRequest;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.data.repository.inv.*;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse_return.entity.RrHistory;
import com.smart.warehouse_return.repository.RrHistoryRepository;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class GoodsReceiptNoteService {
    private static final int FLG_DELETE = 1;

    private static final int FLG_NOT_DELETE = 0;

    private final InvGoodsReceiptNoteRepository invGoodsReceiptNoteRepository;

    private final InvAssignmentRepository invAssignmentRepository;

    private final InvInvoiceRepository invInvoiceRepository;
    final RrHistoryRepository rrHistoryRepository;

    private final InvGoodsReceiptNoteDetailRepository invGoodsReceiptNoteDetailRepository;
    private final InvWarehouseRepository invWarehouseRepository;
    private final PamsInventoryCommonClient pamsInventoryCommonClient;
    private final InvAssignmentProductRepository assignmentProductRepository;
    private final KeycloakSecurity keycloakSecurity;
    //Lấy CommodityTypeCategory để phục vụ cho việc Mock Data
    private final InvCommodityTypeCategoryRepository invCommodityTypeCategoryRepository;
    private final FileSevices fileSevices; /// CR-002
    private final PamsContractClient pamsContractClient;


    public ResponseEntity<ResponseData<Page<InvGoodsReceiptNote>>> search(
            GoodsReceiptNoteRequest req, Pageable pageable) {
        log.debug("search request {}, page {}", req, pageable);

        return ResponseUtils.success(doSearch(req, pageable));
    }

    public ResponseEntity<ResponseData<GoodsReceiptNoteCreateOutput>> detailById(Long id) {
        log.debug("detailById id {}", id);
        InvGoodsReceiptNote invGoodsReceiptNote =
                invGoodsReceiptNoteRepository.findById(id).orElseThrow();
        List<InvGoodsReceiptNoteDetail> invGoodsReceiptNoteDetails =
                invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteID(id).stream().toList();
        Long assignmentIds =
                invGoodsReceiptNoteDetails.stream()
                        .map(InvGoodsReceiptNoteDetail::getAssignmentID)
                        .filter(Objects::nonNull)
                        .findFirst().orElseThrow();
        var assignment = invAssignmentRepository
                .findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(assignmentIds, GlobalConstant.NOT_DELETE,invGoodsReceiptNote.getCode());
        if (Objects.nonNull(assignment) && Objects.nonNull(assignment.getFirst().getSignDTGInstant())) {
            assignment.getFirst().setSignDtg(assignment.getFirst().getSignDTGInstant().atZone(ZoneOffset.UTC).toLocalDate());
        }
        return ResponseUtils.success(
                GoodsReceiptNoteCreateOutput.builder()
                        .invGoodsReceiptNoteDetails(invGoodsReceiptNoteDetails)
                        .goodsReceiptNote(invGoodsReceiptNote)
                        .assignment(assignment)
                        .invoices(
                                invInvoiceRepository.findByGoodsReceiptNoteID(invGoodsReceiptNote).stream()
                                        .toList())
                        .build());
    }
    private void createHistory(String code, String description,Integer status) {
        createHistory(code, description,status, rrHistoryRepository);
    }

    static void createHistory(String code, String description,Integer status, RrHistoryRepository rrHistoryRepository) {
        RrHistory rrHistory = new RrHistory();
        rrHistory.setRecordId(code);
        rrHistory.setChangeBy(Utils.currentUserId());
        rrHistory.setChangeDate(LocalDateTime.now());
        rrHistory.setDescription(description);
        rrHistory.setStatus(status);
        rrHistoryRepository.save(rrHistory);
    }
    public ResponseEntity<ResponseData<InvGoodsReceiptNote>> create(
            GoodsReceiptNoteCreateRequest input, Optional<String> setDefault) {
        log.debug("create request {}, setDefault {}", input, setDefault);

        return ResponseUtils.success(doCreate(preSetInput(input), setDefault));
    }

    private GoodsReceiptNoteCreateRequest preSetInput(GoodsReceiptNoteCreateRequest input) {
        log.debug("preSetInput {}", input);

        if (!CollectionUtils.isEmpty(input.getInvoices())) {

            input
                    .getInvoices()
                    .forEach(
                            invoice -> {
                                invoice.setDeleted(FLG_NOT_DELETE);
                                invoice.setCreatedDTG(Instant.now());
                                invoice.setCreatedBy(Utils.currentUserId());
                            });
        }

        return input;
    }

    private InvGoodsReceiptNote parseGoodsReceiptInput(
            GoodsReceiptNoteCreateRequest input, InvAssignment ass) {
        log.debug("parseGoodsReceiptInput {}, id {}, ass {}", input, input.getId(), ass);
        final boolean isEdit = Objects.nonNull(input.getId());
        if (isEdit) {
            return invGoodsReceiptNoteRepository.findById(input.getId()).orElseThrow();
        }
        // Lưu thông tin hợp đồng
        LocalDateTime contractDTG = null;
        try {
            ContractProductDTO contractProductDTO = RestClientUtils.getData(
                    pamsContractClient.getContractProduct(
                            ass.getContractID()));
            log.info("contractProductDTOList: {}" , contractProductDTO);
            if (Objects.nonNull(contractProductDTO)
                    && org.apache.commons.collections4.CollectionUtils.isNotEmpty(contractProductDTO.getContractProducts())) {
                var contractProducts = contractProductDTO.getContractProducts().stream().filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getCreatedDTG())).findFirst().orElse(null);
                if (Objects.nonNull(contractProducts)) {
                    contractDTG = contractProducts.getCreatedDTG();
                }
            }
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "pamsContractClient Error");
            log.error("ERROR get ContractProductDTO By IdContracts getContractProduct: {}", ass.getContractID());
            log.error("pamsContractClient Error: {}", ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Contract: " +  ex.getMessage());
        }
        return InvGoodsReceiptNote.builder()
                .deleted(FLG_NOT_DELETE)
                .code(ass.getAssignmentCode())
                .status(input.getStatus())
                .createdBy(Utils.currentUserId())
                .createdDTG(Instant.now())
                .updatedBy(Utils.currentUserId())
                .updatedDTG(Instant.now())
                .syncDate(contractDTG)
                .createTableUser(input.getCreateTableUser())
                .digitalOperationCardServiceCenterUser(input.getDigitalOperationCardServiceCenterUser())
                .build();
    }

    private String generateCode(Long id, Long warehouseId) {
        log.debug("generateCode id {}, warehouseId {}", id, warehouseId);
        final Optional<InvWarehouse> warehouse = invWarehouseRepository.findById(warehouseId);
        final String gl =
                warehouse.orElse(InvWarehouse.builder().glCode("WARE_INVALID").build()).getGlCode();
        final int year = Year.now().getValue();
        final String padding = String.format("%05d", id);
        final String code = String.format("NK.%s.%s.%s", year, gl, padding);
        log.info("generateCode code {} for id {}", code, id);
        return code;
    }

    private InvGoodsReceiptNote doCreate(
            GoodsReceiptNoteCreateRequest input, Optional<String> setDefault) {
        log.debug("doCreate {}", input);
        /// Validate hóa đơn
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(input.getInvoices())) {
            validateInvoice(input.getInvoices());
        }

        //huydq - SSV - 22/04 - begin
        //BUG-C0425-0267, BUG-C0425-0268
        // Kiểm tra nếu là cập nhật (edit) thì chỉ cho phép khi status thuộc các trạng thái cho phép
        if (Objects.nonNull(input.getId())) {
            InvGoodsReceiptNote existingNote = invGoodsReceiptNoteRepository.findById(input.getId())
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu nhập kho"));

            Integer currentStatus = existingNote.getStatus();
            // Chỉ cho phép chỉnh sửa khi trạng thái là: Tạo mới(1), Đơn vị từ chối(3), YC bổ sung hồ sơ(5), Từ chối hồ sơ(7)
            if (currentStatus != Status.CREATED.getValue() &&
                    currentStatus != Status.UNIT_REJECTED.getValue() &&
                    currentStatus != Status.ADDITIONAL_DOCUMENTS.getValue() &&
                    currentStatus != Status.DOCUMENT_REJECTED.getValue()) {
                throw new ApplicationException("Không được phép chỉnh sửa phiếu ở trạng thái hiện tại");
            }
        }

        // Kiểm tra giá đơn vị không được âm
        if (!CollectionUtils.isEmpty(input.getInvGoodsReceiptNoteDetails())) {
            for (InvGoodsReceiptNoteDetail detail : input.getInvGoodsReceiptNoteDetails()) {
                if (detail.getUnitPriceReceived() != null && detail.getUnitPriceReceived().compareTo(BigDecimal.ZERO) < 0) {
                    throw new ApplicationException("Số lượng thực nhận không được phép âm");
                }
            }
        }
        //huydq - SSV - 22/04 - end

        InvAssignment ass = null ;
        try {
            ass =
                    RestClientUtils.getData(pamsInventoryCommonClient
                            .getInvAssignmentNonePermissionByAssignmentId(input.getAssignmentId()));
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("ERROR get InvAssignment By AssignmentId: {}", input.getAssignmentId());
            log.error("Pams_Inventory_Common Error: {}", ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Kho: " +  ex.getMessage());
        }
        if (Objects.isNull(ass)) {
            throw new ApplicationException("Lỗi lấy biên bản bàn giao từ hệ thống tích hợp");
        }
        ass.setAssignmentId(input.getAssignmentId());
        if (Objects.nonNull(ass.getSignDtg()) && Objects.isNull(ass.getSignDTGInstant())) {
            ass.setSignDTGInstant(ass.getSignDtg().atStartOfDay(ZoneOffset.UTC).toInstant());
        } else {
            ass.setSignDTGInstant(input.getSignDTGInstant());
        }
        final InvGoodsReceiptNote goodsData = parseGoodsReceiptInput(input, ass);
        InvGoodsReceiptNoteMapper.INSTANCE.copyFrom(ass, goodsData);
        final InvGoodsReceiptNote record = saveGoodsReceiptNote(goodsData, input);
        /// Lưu log lịch sử
        if (Objects.isNull(input.getId())) {
            createHistory(record.getCode(), "Tạo mới phiếu nhập kho", 1);
        }
        /// Lưu chi tết hàng hóa trong phiếu
        if (!CollectionUtils.isEmpty(input.getInvGoodsReceiptNoteDetails())) {
            saveDetails(input.getInvGoodsReceiptNoteDetails(), record, ass);
        }
        if (!CollectionUtils.isEmpty(input.getInvoices())) {
            final var invoices = saveInvoice(input.getInvoices(), record);
            // invoice.map(List::of).ifPresent(input::setInvoices);
            input.setInvoices(invoices);
        }
        saveWareHouse(record, input.getWarehouseId(), setDefault);
        invGoodsReceiptNoteRepository.save(record);
        log.debug("doCreate saved record {}, id {}", record, record.getId());
        var currentDate = Instant.now();
        var currentUser = Utils.getCurrentUserName();
        // Xóa bản ghi cũ khi chỉnh sửa
        var assignmentOldData = invAssignmentRepository.findAllByGoodsReceiptNoteCodeAndDeleted(record.getCode(),
                GlobalConstant.NOT_DELETE);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(assignmentOldData)) {
            assignmentOldData.replaceAll(el -> {
                el.setDeleted(GlobalConstant.IS_DELETE);
                el.setCreatedDTGInstant(Instant.now());
                el.setUpdatedDTG(Instant.now());
                return el;
            });
            invAssignmentRepository.saveAll(assignmentOldData);
        }
        var assignmentProductOldData = assignmentProductRepository.findAllByGoodsReceiptNoteCodeAndDeleted(record.getCode(),
                GlobalConstant.NOT_DELETE);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(assignmentProductOldData)) {
            assignmentProductOldData.replaceAll(el -> {
                el.setDeleted(GlobalConstant.IS_DELETE);
                el.setUpdatedBy(currentUser);
                el.setUpdatedDTG(currentDate);
                return el;
            });
            assignmentProductRepository.saveAll(assignmentProductOldData);
        }
        // Clone thông tin BBBG và hàng hóa theo BBBG từ PAMS_HH về PAMS_KT
        ass.setDeleted(GlobalConstant.NOT_DELETE);
        ass.setGoodsReceiptNoteCode(record.getCode());
        ass.setVersion(0);
        invAssignmentRepository.save(ass);
        // CAll API để lấy hết hàng hóa là ấn phẩm, phôi thẻ theo assignmentId và save vào assignmentProduct
        List<InvAssignmentProduct> dataAssignmentProductClone;
        Map<String, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
        try {
            dataAssignmentProductClone = RestClientUtils.getData(pamsInventoryCommonClient
                            .getListCommodity(
//                                    keycloakSecurity.getAccessToken(true), //token
//                                    "WAREHOUSE_RECEIPT_CREATE", // resourceCode
                                    null, null, null, null, //param null
                                    input.getAssignmentId().toString(),
                                    input.getContractId().intValue(),
                                    GlobalConstant.TYPE_APPT));
            CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
            requestApi.setType(1);
            var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi).getData();
            mapLstHhLevel1 = lstHhLevel1.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getCode()))
                    .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCode,
                            e->e,(e1,e2)->e1));
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("ERROR get InvAssignment By IdContracts getInvAssignment: {}", input.getContractId());
            log.error("Pams_Inventory_Common Error: {}", ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Kho: " +  ex.getMessage());
        }
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(dataAssignmentProductClone)) {
            log.error("Data empty when get InvAssignment By IdContracts getInvAssignment: {}", input.getContractId());
        } else {
            // HoanNNT -- fix issue - MBBB 07/05 - begin
            dataAssignmentProductClone.replaceAll(el -> {
                if (Objects.nonNull(el.getQuantityImported())) {
                    el.setTotalQuantity(BigDecimal.valueOf(el.getQuantityImported()));
                } else {
                    el.setTotalQuantity(BigDecimal.ZERO);
                }
                el.setCommodityNameL2(el.getAssetName());
                return el;
            });
            var dataFilter = new ArrayList<>(dataAssignmentProductClone
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(e -> Strings.isNotBlank(e.getCommodityTypeCategoryCode()))
                    .filter(e -> e.getCommodityTypeCategoryCode().trim().startsWith(GlobalConstant.CODE_PHOI_THE)
                            || e.getCommodityTypeCategoryCode().trim().startsWith(GlobalConstant.CODE_AN_PHAM)
                            || e.getCommodityTypeCategoryCode().trim().startsWith(GlobalConstant.CODE_AN_PHAM_53))
                    .toList());
            //Lấy CommodityTypeCategory để phục vụ cho việc MAPPING Data
            var commodityList = invCommodityTypeCategoryRepository.findAll();
            var commodityMap = commodityList.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCode()) && Objects.nonNull(el.getId()))
                    .collect(Collectors.toMap(InvCommodityTypeCategory::getCode, e->e, (e1, e2) -> e1));
            Map<String, List<InvAssignmentProduct>> dataGroup =
                    dataFilter.stream()
                            .filter(el -> Strings.isNotBlank(el.getCommodityTypeCategoryCode()))
                            .collect(
                                    Collectors.groupingBy(InvAssignmentProduct::getCommodityTypeCategoryCode));
            List<InvAssignmentProduct> dataSave = new ArrayList<>();
            Map<String, CatCommodityTypeCategoryAPI> finalMapLstHhLevel = mapLstHhLevel1;
            dataGroup.forEach((e, listHH) -> {
                InvAssignmentProduct el = listHH.getFirst();
                if (Strings.isNotBlank(el.getAssetName())) {
                    el.setCommodityNameL2(el.getAssetName());
                    el.setCommodityNameL1(el.getAssetName());
                }
                if (Strings.isNotBlank(el.getCommodityTypeCategoryCode())) {
                    var category = commodityMap.get(el.getCommodityTypeCategoryCode());
                    if (Objects.nonNull(category) && Strings.isNotBlank(category.getBreadcrumbCode())) {
                        List<String> commodityCodeLevel = Arrays.stream(category.getBreadcrumbCode()
                                .split(GlobalConstant.SEPARATOR_CATEGORY_CODE)).toList();
                        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(commodityCodeLevel)
                                && commodityCodeLevel.size() > 1) {
                            el.setCommodityCodeL2(commodityCodeLevel.get(commodityCodeLevel.size() - 1).trim());
                            el.setCommodityCodeL1(commodityCodeLevel.get(commodityCodeLevel.size() - 2).trim());
                            if (Strings.isNotBlank(el.getCommodityCodeL1())) {
                                var category1 = finalMapLstHhLevel.get(el.getCommodityCodeL1());
                                if (Objects.nonNull(category1)) {
                                    if (Objects.nonNull(category1.getCommodityTypeCategoryID())) {
                                        el.setCommodityTypeCategoryIDL1(Long.valueOf(category1.getCommodityTypeCategoryID()));
                                    }
                                    el.setCommodityNameL1(category1.getName());
                                }
                            }
                        }
                        if (Objects.nonNull(category.getId())) {
                            el.setCommodityTypeCategoryIDL2(category.getId());
                        }
                    }
                }
                var totalAmount = listHH.stream()
                        .map(item -> item.getTotalQuantity().multiply(
                                (Objects.nonNull(item.getUnitPrice())? item.getUnitPrice() : BigDecimal.ZERO)))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                var totalQuantity = listHH.stream()
                        .map(InvAssignmentProduct::getTotalQuantity)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                var unitPrice = totalAmount.divide(totalQuantity, 4, RoundingMode.HALF_UP);
                el.setTotalAmount(totalAmount.setScale(0, RoundingMode.HALF_UP).longValue());
                el.setTotalQuantity(totalQuantity);
                el.setQuantityImported(totalQuantity.setScale(0, RoundingMode.HALF_UP).longValue());
                el.setUnitPrice(unitPrice);
                // Mock data end
                el.setAssignmentId(input.getAssignmentId());
                el.setDeleted(GlobalConstant.NOT_DELETE);
                el.setVersion(0);
                el.setGoodsReceiptNoteCode(record.getCode());
                el.setCreatedDTG(currentDate);
                el.setUpdatedDTG(currentDate);
                el.setCreatedBy(currentUser);
                el.setUpdatedBy(currentUser);
                dataSave.add(el);
            });
            assignmentProductRepository.saveAll(dataSave);
        }
        // Clone thông tin tài liệu của BBBG
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(ass.getAttachments())) {
            List<WhAttachmentEntity> listAttachmentBBBG = new ArrayList<>();
            for (var attachment : ass.getAttachments()) {
                WhAttachmentEntity attachmentEntity = new WhAttachmentEntity();
                attachmentEntity.setCode(record.getCode());
                attachmentEntity.setRefId(record.getId().intValue());
                attachmentEntity.setType(AttachmentType.HANDOVER_RECORD);
                attachmentEntity.setFileNameECM(attachment.getFileNameECM());
                attachmentEntity.setFileName(attachment.getFileName());
                attachmentEntity.setMimeType(attachment.getMimeType());
                attachmentEntity.setCreatedBy(attachment.getCreatedBy());
                attachmentEntity.setFullName(attachment.getApproverFullName());
                if (Objects.nonNull(attachment.getAdmAttachmentID())) {
                    attachmentEntity.setAdmAttachmentId(attachment.getAdmAttachmentID().intValue());
                }
                attachmentEntity.setDeleted(GlobalConstant.NOT_DELETE);
                attachmentEntity.setCreatedDTGUTC(LocalDateTime.now());
                attachmentEntity.setStatus(GlobalConstant.NOT_DELETE);
                attachmentEntity.setFileApproval(1);
                attachmentEntity.setEcmItemId(attachment.getEcmItemId());
                listAttachmentBBBG.add(attachmentEntity);
            }
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(listAttachmentBBBG)) {
                fileSevices.saveAttachmentIntoDatabase(listAttachmentBBBG,record.getCode());
            }
        }

        return record;
    }

    private <T, ID> T findByIdOrReturnInput(
            ID id, Function<ID, Optional<T>> function, T defaultValue) {
        log.debug("findByIdOrReturnInput id {}, val {}", id, defaultValue);
        if (Objects.isNull(id)) {
            return defaultValue;
        }
        return function.apply(id).orElse(defaultValue);
    }

//  private InvAssignment saveAssignment(InvAssignment input) {
//    log.debug("saveAssignment {}, id {}", input, input.getId());
//    final InvAssignment record =
//        this.findByIdOrReturnInput(input.getId(), invAssignmentRepository::findById, input);
//    InvAssignmentMapper.INSTANCE.merge(input, record);
//    invAssignmentRepository.save(record);
//    log.debug("saveAssignment saved {}, id {}", record, record.getId());
//    return record;
//  }

    private InvGoodsReceiptNote saveGoodsReceiptNote(
            InvGoodsReceiptNote input, GoodsReceiptNoteCreateRequest req) {
        log.debug("saveGoodsReceiptNote {}, id {}, req {}", input, input.getId(), req);
        final InvGoodsReceiptNote record =
                this.findByIdOrReturnInput(input.getId(), invGoodsReceiptNoteRepository::findById, input);
        InvGoodsReceiptNoteMapper.INSTANCE.merge(input, record);
        record.setUpdatedDTG(Instant.now());
        record.setUpdatedBy(Utils.currentUserId());
        record.setCreatorId(req.getCreatorId());
        record.setCreateTableUser(req.getCreateTableUser());
        record.setDigitalOperationCardServiceCenterUser(req.getDigitalOperationCardServiceCenterUser());
        invGoodsReceiptNoteRepository.save(record);
        log.debug("saveGoodsReceiptNote saved {}, id {}", record, record.getId());
        if (Objects.isNull(req.getId())) {
            log.debug("generating code for id {}", record.getId());
            record.setCode(generateCode(record.getId(), req.getWarehouseId()));
            invGoodsReceiptNoteRepository.save(record);
        }
        return record;
    }

    private void saveDetails(
            Collection<InvGoodsReceiptNoteDetail> details,
            InvGoodsReceiptNote goodsData,
            InvAssignment ass) {
        log.debug("saveDetails {}, id {}", details, goodsData);
        final var oldIds =
                invGoodsReceiptNoteDetailRepository
                        .findByGoodsReceiptNoteID(goodsData.getId())
                        .map(InvGoodsReceiptNoteDetail::getId)
                        .toSet();
        log.debug("oldIds {}", oldIds);
        if (!CollectionUtils.isEmpty(oldIds)) {
            invGoodsReceiptNoteDetailRepository.deleteAllByIdInBatch(oldIds);
            log.debug("saveDetails deleted {}", oldIds);
        }
        details.forEach(
                d -> {
                    InvGoodsReceiptNoteMapper.INSTANCE.copyFromAssToDetail(ass, d);
                    d.setGoodsReceiptNoteID(goodsData.getId());
                    d.setAssignmentID(ass.getAssignmentId());
                    d.setCreatedDTG(Instant.now());
                    d.setCreatedBy(Utils.currentUserId());
                    d.setDeleted(FLG_NOT_DELETE);
                });
        invGoodsReceiptNoteDetailRepository.saveAll(details);
        log.debug("saveDetails {}", details);
    }

    private Collection<InvInvoice> saveInvoice(
            Collection<InvInvoice> invoices, InvGoodsReceiptNote goodsReceiptNote) {
        log.debug("saveInvoice {}", invoices);
        if (CollectionUtils.isEmpty(invoices)) {
            return Collections.emptyList();
        }
        final var oldIds =
                invInvoiceRepository
                        .findByGoodsReceiptNoteID(goodsReceiptNote)
                        .map(InvInvoice::getId)
                        .toSet();
        if (!CollectionUtils.isEmpty(oldIds)) {
            invInvoiceRepository.deleteAllByIdInBatch(oldIds);
            log.debug("saveInvoice deleted {}", oldIds);
        }
    /*final InvInvoice input = invoices.iterator().next();
    log.debug("processing first invoice only: {}", input);
    final InvInvoice record =
        this.findByIdOrReturnInput(input.getId(), invInvoiceRepository::findById, input);
    InvInvoiceMapper.INSTANCE.merge(input, record);
    record.setGoodsReceiptNoteID(goodsReceiptNote);
    invInvoiceRepository.save(record);*/
        /// VALIDATE MAX LENGTH
        AtomicInteger index = new AtomicInteger(0);
        invoices.forEach(
                i -> {
                    /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
                    int currentIndex = index.getAndIncrement();
                    if(i.getSupplierName() != null && i.getSupplierName().length() > 495) {
                        throw new ApplicationException("Tên người bán không được quá 495 ký tự tại dòng " + currentIndex + 1);
                    }
                    i.setGoodsReceiptNoteID(goodsReceiptNote);
                    i.setCreatedDTG(Instant.now());
                    i.setCreatedBy(Utils.currentUserId());
                    i.setUpdatedDTG(Instant.now());
                    i.setUpdatedBy(Utils.currentUserId());
                });
        log.debug("saveInvoice saved {}, id {}", invoices, invoices);
        invInvoiceRepository.saveAll(invoices);
        return invoices;
    }

    private void saveWareHouse(
            InvGoodsReceiptNote goodsReceiptNote, Long warehouseId, Optional<String> setDefault) {
        log.debug("saveWareHouse {}, id {}", goodsReceiptNote, warehouseId);
        if (Objects.nonNull(warehouseId)) {
            goodsReceiptNote.setWarehouseID(warehouseId);
        } else if (setDefault.isEmpty() || setDefault.get().equals("true")) {
            log.debug("saveWareHouse default");
            invWarehouseRepository
                    .findTopByOrderById()
                    .ifPresent(
                            w -> {
                                goodsReceiptNote.setWarehouseID(w.getId());
                            });
        }
    }

    private Page<InvGoodsReceiptNote> doSearch(GoodsReceiptNoteRequest req, Pageable pageable) {
        log.debug("doSearch request {}, page {}", req, pageable);
        return invGoodsReceiptNoteRepository.findAll(createSpec(req), pageable);
    }

    private Instant convertDateFrom(LocalDate date) {
        LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.MIN);
        return dateTime.toInstant(ZoneOffset.UTC);
    }

    private Instant convertDateTo(LocalDate date) {
        LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.MAX);
        return dateTime.toInstant(ZoneOffset.UTC);
    }

    private Specification<InvGoodsReceiptNote> createSpec(GoodsReceiptNoteRequest req) {

        final Specification<InvGoodsReceiptNote> byCode =
                (root, query, builder) ->
                        !StringUtils.hasLength(req.getCode())
                                ? null
                                : builder.like(
                                builder.lower(root.get("code")),
                                StringUtil.concatPercent(req.getCode().toLowerCase()));
        final Specification<InvGoodsReceiptNote> byDelete =
                (root, query, builder) -> builder.notEqual(root.get("deleted"), FLG_DELETE);
        final Specification<InvGoodsReceiptNote> byContract =
                (root, query, builder) ->
                        !StringUtils.hasLength(req.getContractNo())
                                ? null
                                : builder.like(
                                builder.lower(root.get("contractNo")),
                                StringUtil.concatPercent(req.getContractNo().toLowerCase()));
        final Specification<InvGoodsReceiptNote> bySupplierId =
                (root, query, builder) ->
                        Objects.isNull(req.getSupplierId())
                                ? null
                                : builder.equal(root.get("supplierID"), req.getSupplierId());

        final Specification<InvGoodsReceiptNote> bySupplierName =
                (root, query, builder) ->
                        StringUtil.isEmpty(req.getSupplier())
                                ? null
                                : builder.like(
                                builder.lower(root.get("supplierName")),
                                StringUtil.concatPercent(req.getSupplier().toLowerCase()));
        final Specification<InvGoodsReceiptNote> byUser =
                (root, query, builder) ->
                        !StringUtils.hasLength(req.getCreatedBy())
                                ? null
                                : builder.equal(root.get("createdBy"), req.getCreatedBy());
        final Specification<InvGoodsReceiptNote> byStatus =
                (root, query, builder) ->
                        Objects.isNull(req.getStatus())
                                ? null
                                : builder.equal(root.get("status"), req.getStatus());
        final Specification<InvGoodsReceiptNote> byWareHouse =
                (root, query, builder) ->
                        Objects.isNull(req.getWarehouseId())
                                ? null
                                : builder.equal(root.get("warehouseID"), req.getWarehouseId());
        final Specification<InvGoodsReceiptNote> byListWarehouse = (root, query, builder) -> {
            if (CollectionUtils.isEmpty(req.getWarehouse())) {
                return null; // Không lọc theo warehouse nếu req.getWarehouse() null hoặc rỗng
            }
            return root.get("warehouseID").in(req.getWarehouse());
        };
        final var wh = byWareHouse.or(byListWarehouse);
        final Specification<InvGoodsReceiptNote> byFrom =
                (root, query, builder) ->
                        Objects.isNull(req.getFromDate())
                                ? null
                                : builder.greaterThanOrEqualTo(
                                root.get("createdDTG"), convertDateFrom(req.getFromDate()));
        final Specification<InvGoodsReceiptNote> byTo =
                (root, query, builder) ->
                        Objects.isNull(req.getToDate())
                                ? null
                                : builder.lessThanOrEqualTo(root.get("createdDTG"), convertDateTo(req.getToDate()));

        final Supplier<Specification<InvGoodsReceiptNote>> byKeyword =
                () -> {
                    if (!StringUtils.hasLength(req.getKeyword())) {
                        return (root, query, builder) -> null;
                    }
                    final Specification<InvGoodsReceiptNote> byCode1 =
                            (root, query, builder) ->
                                    !StringUtils.hasLength(req.getKeyword())
                                            ? null
                                            : builder.like(
                                            builder.lower(root.get("code")),
                                            StringUtil.concatPercent(req.getKeyword().toLowerCase()));
                    final Specification<InvGoodsReceiptNote> byContract1 =
                            (root, query, builder) ->
                                    !StringUtils.hasLength(req.getKeyword())
                                            ? null
                                            : builder.like(
                                            builder.lower(root.get("contractNo")),
                                            StringUtil.concatPercent(req.getKeyword().toLowerCase()));
                    final Specification<InvGoodsReceiptNote> bySupplierName1 =
                            (root, query, builder) ->
                                    StringUtil.isEmpty(req.getKeyword())
                                            ? null
                                            : builder.like(
                                            builder.lower(root.get("supplierName")),
                                            StringUtil.concatPercent(req.getKeyword().toLowerCase()));
                    return byCode1.or(byContract1).or(bySupplierName1);
                };

        log.debug("createSpec request {}", req);
        return byCode
                .and(byContract)
                .and(bySupplierId)
                .and(bySupplierName)
                .and(byUser)
                .and(byStatus)
                .and(wh)
                .and(byFrom)
                .and(byTo)
                .and(byDelete)
                .and(byKeyword.get());
    }

    public byte[] exportExcel(GoodsReceiptNoteRequest req) {

        log.info("exportExcel searchText: {}", req);
        try (Workbook workbook = new XSSFWorkbook()) {

            List<InvGoodsReceiptNote> details = invGoodsReceiptNoteRepository.findAll(createSpec(req));

            Sheet sheet = workbook.createSheet("Danh sách Nhập kho");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "STT",
                    "Mã phiếu nhập kho",
                    "Số hợp đồng",
                    "Nhà cung cấp",
                    "Ngày nhập kho",
                    "Người nhập kho",
                    "Kho",
                    "Trạng thái",
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            int rowNum = 1;
            for (InvGoodsReceiptNote detail : details) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue((double) rowNum - 1);
                row.createCell(1).setCellValue(Objects.isNull(detail.getCode()) ? "" : detail.getCode());
                row.createCell(2)
                        .setCellValue(Objects.isNull(detail.getContractNo()) ? "" : detail.getContractNo());
                row.createCell(3)
                        .setCellValue(Objects.isNull(detail.getSupplierName()) ? "" : detail.getSupplierName());
                row.createCell(4)
                        .setCellValue(
                                Objects.isNull(detail.getCreatedDTG()) ? "" : detail.getCreatedDTG().toString());
                row.createCell(5)
                        .setCellValue(Objects.isNull(detail.getCreatedBy()) ? "" : detail.getCreatedBy());
                row.createCell(6)
                        .setCellValue(
                                (Objects.isNull(detail.getWarehouse())
                                        || Objects.isNull(detail.getWarehouse().getName()))
                                        ? ""
                                        : detail.getWarehouse().getName());
                row.createCell(7)
                        .setCellValue(
                                StatusInvGoodsReceiptNoteEnum.getOrDefault(detail.getStatus()).getStatusName());
                // Apply style
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }
            // Auto size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error while exporting excel: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    private void validateInvoice (Collection<InvInvoice> invoices) {
        StringBuilder error = new StringBuilder();
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getBranchCode()))) {
            error.append("Có hóa đơn thiếu CN/PGD");
        }
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getInvoiceType()))) {
            error.append("Có hóa đơn thiếu Loại chúng từ");
        }
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getInvoiceNo()))) {
            error.append("Có hóa đơn thiếu Số HĐ");
        }
        if (invoices.stream().anyMatch(e-> Objects.isNull(e.getInvoiceDTG()))) {
            error.append("Có hóa đơn thiếu Ngày HĐ");
        }
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getInvoiceForm()))) {
            error.append("Có hóa đơn thiếu Mẫu hóa đơn");
        }
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getInvoiceSerial()))) {
            error.append("Có hóa đơn thiếu Ký hiệu hóa đơn");
        }
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getSupplierTaxCode()))) {
            error.append("Có hóa đơn thiếu MST Người bán");
        }
        if (invoices.stream().anyMatch(e-> Strings.isBlank(e.getSupplierName()))) {
            error.append("Có hóa đơn thiếu Tên người bán");
        }
        if (invoices.stream().anyMatch(e-> Objects.isNull(e.getVatAmount()))) {
            error.append("Có hóa đơn thiếu DS chưa VAT");
        }
        if (invoices.stream().anyMatch(e-> Objects.isNull(e.getVatRate()))) {
            error.append("Có hóa đơn thiếu Tiền thuế");
        }
        if (Strings.isNotBlank(error.toString())) {
            throw new ApplicationException(error.toString());
        }
    }
}
