package com.smart.warehouse.services.impl;

import com.smart.common.enums.ApprovalStatus;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.repository.DisposalInventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.common.enums.Status;
import com.smart.warehouse.entity.*;
import com.smart.warehouse.mapper.GoodsReceiptNoteMapper;
import com.smart.warehouse.mapper.InvoiceMapper;
import com.smart.warehouse.model.contanst.GlobalConstant;
import com.smart.warehouse.model.dto.GoodsReceiptNoteDTO;
import com.smart.warehouse.repository.*;
import com.smart.warehouse.services.GoodsReceiptNoteService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsReceiptNoteServiceImpl implements GoodsReceiptNoteService {

    private final GoodsReceiptNoteRepository goodsReceiptNoteRepository;
    private final GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;
    private final InvoiceRepository invoiceRepository;
    private final WarehouseRepository warehouseRepository;
    private final GoodsReceiptNoteMapper goodsReceiptNoteMapper;
    private final InvoiceMapper invoiceMapper;
    private final AssignmentProductRepository assignmentProductRepository;
    private final AssignmentRepository invAssignmentRepository;
    private final HistoryRepository historyRepository;
    private final CommodityTypeCategoryRepository commodityTypeCategoryRepository;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    private final DisposalInventoryRepository disposalInventoryRepository;


    @Override
    @Transactional(readOnly = true)
    public GoodsReceiptNoteDTO getDetail(Integer id) {
        log.info("Begin get GoodsReceiptNote detail with id: {}", id);
        try {
            var entity = goodsReceiptNoteRepository.findByIdAndDetailsFetched(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            GoodsReceiptNoteDTO baseDto = goodsReceiptNoteMapper.toDto(entity);

            if (entity.getWarehouseId() != null) {
                WhWarehouseEntity warehouse = warehouseRepository
                        .findById(entity.getWarehouseId())
                        .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
                baseDto.setWarehouseCode(warehouse.getCode());
                baseDto.setWarehouseName(warehouse.getName());
            }

            if (entity.getContractId() != null) {
                Integer totalContractQty = goodsReceiptNoteRepository
                        .calculateTotalContractQuantity(entity.getContractId());

                Integer totalImportedQty = goodsReceiptNoteRepository
                        .calculateTotalImportedQuantity(
                                entity.getContractId(),
                                Status.CLOSED
                        );

                baseDto.setTotalContractQuantity(totalContractQty);
                baseDto.setTotalImportedQuantity(totalImportedQty);
                baseDto.setRemainingQuantity(totalContractQty - totalImportedQty);
            }

            if (entity.getCreatedBy() != null) {
                baseDto.setCreatedFullName(entity.getCreatedFullName());
                baseDto.setCreatedByCode(entity.getCreatedBy());

            }

            if (entity.getApproverBy() != null) {
                baseDto.setApproverBy(entity.getApproverBy());
                baseDto.setApproverFullName(entity.getApproverFullName());
                baseDto.setApproverDTG(entity.getApproverDTG());
            }

            goodsReceiptNoteRepository.findByIdAndInvoicesFetched(id)
                    .ifPresent(invoiceEntity -> {
                        if (invoiceEntity.getInvoices() != null && !invoiceEntity.getInvoices().isEmpty()) {
                            baseDto.setInvoices(invoiceEntity.getInvoices().stream()
                                    .map(invoiceMapper::toDto)
                                    .toList());
                        }
                    });


            return baseDto;

        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error while getting GoodsReceiptNote detail: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
    @Override
    public void delete(Integer id) {
        try {
            WhGoodsReceiptNoteEntity goodsReceiptNote = goodsReceiptNoteRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
            if(goodsReceiptNote.getStatus()== Status.CREATED) {
                goodsReceiptNoteRepository.markAsDeleted(id);
                // Lấy goodsReceiptNoteDetail từ goodsReceiptNoteId
                var goodsReceiptNoteDetail = goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(id);
                if (CollectionUtils.isNotEmpty(goodsReceiptNoteDetail)) {
                    goodsReceiptNoteDetailRepository.markDetailsAsDeleted(id);
                    // xóa data BBBG clone từ PAMS_HH về PAMS_KT
                    Integer assignmentIdDelete = goodsReceiptNoteDetail.stream()
                            .map(WhGoodsReceiptNoteDetailEntity::getAssignmentId) // Lấy giá trị assignmentId
                            .filter(Objects::nonNull) // Lọc ra các phần tử có giá trị khác null
                            .findFirst().orElse(null);
                    if (Objects.nonNull(assignmentIdDelete)) {
                        var dataCloneDelete = invAssignmentRepository.findAllByAssignmentIdAndDeleted(
                                Long.valueOf(assignmentIdDelete),
                                GlobalConstant.NOT_DELETE);
                        if (CollectionUtils.isNotEmpty(dataCloneDelete)) {
                            dataCloneDelete.replaceAll(invAssignment -> {
                                invAssignment.setDeleted(GlobalConstant.IS_DELETE);
                                return invAssignment;
                            });
                            invAssignmentRepository.saveAll(dataCloneDelete);
                        }
                        var dataProductCloneDelete = assignmentProductRepository.findByAssignmentIdAndDeletedIs(
                                assignmentIdDelete,
                                GlobalConstant.NOT_DELETE);
                        if (CollectionUtils.isNotEmpty(dataProductCloneDelete)) {
                            dataProductCloneDelete.replaceAll(invAssignment -> {
                                invAssignment.setDeleted(GlobalConstant.IS_DELETE);
                                return invAssignment;
                            });
                            assignmentProductRepository.saveAll(dataProductCloneDelete);
                        }
                    }
                    List<WhInvoiceEntity> invoice = null;
                    try {
                        invoice = invoiceRepository.findAllByGoodsReceiptNoteId(id);
                    } catch (Exception ignored) { }
                    if (CollectionUtils.isNotEmpty(invoice)) {
                        invoiceRepository.markInvoicesAsDeleted(id);
                    }

                    log.info("Deleted goods receipt note with ID: {}", id);
                }

            }

        } catch (Exception e) {
            log.error("Error when deleting goods receipt note: {}", e.getMessage(), e);
            throw new ApplicationException("Error when deleting goods receipt note");
        }
    }
    //huydq - SSV - 22/04 - begin
    //BUG-C0425-0269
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
                            (assignmentProduct.getCommodityCodeL2(), com.smart.disposal_usage.model.constant.GlobalConstant.NOT_DELETE,Status.IS_ACTIVE, ApprovalStatus.APPROVED );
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
                    .deleted(com.smart.disposal_usage.model.constant.GlobalConstant.NOT_DELETE)
                    .active(com.smart.disposal_usage.model.constant.GlobalConstant.INVENTORY_INACTIVE)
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
    @Override
    @Transactional
    public void handleUpdateStatus(Long goodReceiptNoteId, int status) {
        log.info("Starting to update status for GoodsReceiptNote ID: {} to status: {}", goodReceiptNoteId, status);

        try {
            Optional<WhGoodsReceiptNoteEntity> whGoodsReceiptNoteEntity = goodsReceiptNoteRepository.
                    findByGoodsReceiptNoteIdAndDeleted(Math.toIntExact(goodReceiptNoteId), 0);
            if(whGoodsReceiptNoteEntity.isPresent() && status == 13){
                String action = "Hủy phiếu nhập kho";
                createTransferHistory(whGoodsReceiptNoteEntity.get().getCode(), action,status);
            }
            if(whGoodsReceiptNoteEntity.isPresent() && status == 4){
                String action = "Chờ KTV HO xử lí";
                Integer statusHistory =  4;
                createTransferHistory(whGoodsReceiptNoteEntity.get().getCode(), action,statusHistory);
                saveInventoryWithInactive(goodReceiptNoteId);
            }
            if(whGoodsReceiptNoteEntity.get().getStatus().getValue() == 1 ||
                    whGoodsReceiptNoteEntity.get().getStatus().getValue() == 3
                    ||whGoodsReceiptNoteEntity.get().getStatus().getValue() == 5) {
                int goodsReceiptNoteUpdated = goodsReceiptNoteRepository
                        .updateStatusForGoodsReceiptNote(goodReceiptNoteId, status);
                int goodsReceiptNoteDetailUpdated = goodsReceiptNoteDetailRepository
                        .updateStatusForGoodsReceiptNoteDetail(goodReceiptNoteId, status);
                int invoiceUpdated = invoiceRepository
                        .updateStatusForInvoice(goodReceiptNoteId, status);
                int assignmentProductUpdated = assignmentProductRepository
                        .updateStatusForAssignmentProduct(goodReceiptNoteId, status);

                log.info("Updated GoodsReceiptNote: {} rows affected", goodsReceiptNoteUpdated);
                log.info("Updated GoodsReceiptNoteDetail: {} rows affected", goodsReceiptNoteDetailUpdated);
                log.info("Updated Invoice: {} rows affected", invoiceUpdated);
                log.info("Updated AssignmentProduct: {} rows affected", assignmentProductUpdated);
            }else{
                throw new ApplicationException("Trạng thái phiếu không hợp lệ để thực hiện hành động này");
            }


        } catch (Exception e) {
            throw new ApplicationException("Trạng thái phiếu không hợp lệ để thực hiện hành động này");
        }
    }
    //huydq - SSV - 22/04 - end

    private void createTransferHistory(String code, String description,Integer status) {
        createTransferHistory(code, description,status, historyRepository);
    }

    static void createTransferHistory(String code, String description,Integer status, HistoryRepository historyRepository) {
        WhHistory rrHistory = new WhHistory();
        rrHistory.setRecordId(code);
        rrHistory.setChangeBy(Utils.currentUserId());
        rrHistory.setChangeDate(LocalDateTime.now());
        rrHistory.setDescription(description);
        rrHistory.setStatus(status);
        historyRepository.save(rrHistory);
    }

}