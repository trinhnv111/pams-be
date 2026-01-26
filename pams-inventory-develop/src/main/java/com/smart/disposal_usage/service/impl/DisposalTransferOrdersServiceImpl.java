package com.smart.disposal_usage.service.impl;

import com.smart.common.utils.RepositoryUtil;
import com.smart.transfer.model.dto.DcTransferDetailsPublicationDTO;
import com.smart.transfer.model.dto.TransferInfoDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Utils;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DtoCustom;
import com.smart.disposal_usage.model.entity.*;
import com.smart.disposal_usage.repository.*;
import com.smart.disposal_usage.service.DisposalCommonService;
import com.smart.disposal_usage.service.DisposalDisposalUsageDetailsService;
import com.smart.disposal_usage.service.DisposalTransferOrdersService;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.repository.DcTransferDetailRepository;
import com.smart.transfer.repository.DcTransferDetailsPublicationRepository;
import com.smart.transfer.repository.DcTransferOrderRepository;
import com.smart.transfer.repository.request.TransferInfoRepository;
import com.smart.warehouse.entity.WhWarehouseEntity;
import com.smart.warehouse.repository.WarehouseRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DisposalTransferOrdersServiceImpl implements DisposalTransferOrdersService {

    private final DisposalTransferOrdersRepository disposalTransferOrdersRepository;
    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final DcTransferDetailRepository dcTransferDetailRepository;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final DisposalCommonRepository disposalCommonRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final WarehouseRepository warehouseRepository;
    private final DisposalInventoryRepository disposalInventoryRepository;
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;
    private final DisposalInventoryTagRepository disposalInventoryTagRepository ;/// CR_023
    private final DisposalWhPublicationDetailRepository whPublicationDetailRepository ;/// CR_023
    //Opimizing bulk insert
    private final RepositoryUtil<DisposalWhPublicationDetail> repositoryUtil;

    //Opimizing bulk insert - Size to insert
    @Value("${app.jdbc.batch-size}")
    private int batchSize;

    @Override
    public Page<DisposalTransferOrdersEntity> getListTransfer(String codeTransfer, Pageable pageable) {
        Page<DisposalTransferOrdersEntity> page = disposalTransferOrdersRepository.findAllByCodeContainingAndStatus(codeTransfer, 12, pageable);
        for (DisposalTransferOrdersEntity disposalTransferOrdersEntity : page.getContent()) {
            if (disposalTransferOrdersEntity.getTransferType() != null) {
                Optional<DisposalCommon> disposalCommonOptional = disposalCommonRepository.findByCommonCode(disposalTransferOrdersEntity.getTransferCardType());
                disposalCommonOptional.ifPresent(disposalCommon -> disposalTransferOrdersEntity.setTransferCardType(disposalCommon.getCommonName()));
            }
        }
        return page;

    }

    @Override
    @Transactional
    public DisposalWhDisposalUsageOrders getTransferExportUsing(List<Integer> transferOrderId) {
        if (CollectionUtils.isEmpty(transferOrderId)) {
            throw new ApplicationException("Chưa chọn phiếu điều chuyển.");
        } else if (transferOrderId.size() > 30) {
            throw new ApplicationException("Xuất dùng tối đa 30 phiếu điều chuyển");
        } else if (transferOrderId.stream().anyMatch(Objects::isNull)) {
            throw new ApplicationException("Có phiếu điều chuyển có Id null. Vui lòng kiểm tra lại");
        }
        /// Lấy thông tin phiếu điều chuyển
        var transferOrder = dcTransferOrderRepository.findAllByDcTransferOrderIDIn(transferOrderId);
        if (CollectionUtils.isEmpty(transferOrder)) {
            throw new ApplicationException("Không tìm thấy phiếu điều chuyển trong hệ thống.");
        } else if (transferOrder.stream().anyMatch(el-> el.getStatus() != 12)) {
            throw new ApplicationException("Có phiếu điều chuyển chưa hoàn thành. Vui lòng kiểm tra lại");
        } else if (transferOrderId.stream()
                .anyMatch(el-> transferOrder.stream()
                        .noneMatch(transfer-> transfer.getDcTransferOrderID().equals(el)))) {
            throw new ApplicationException("Có phiếu điều chuyển không tồn tại trong hệ thống. Vui lòng kiểm tra lại");
        }
        /// Validate với lệnh điều chuyển đang được luông xuất dùng sử dụng
        var dataDcTransferOrderIDIsActive = nativeQueryRepository.getDcTransferOrderIDIsActive();
        String error = "";
        if (CollectionUtils.isNotEmpty(dataDcTransferOrderIDIsActive)) {
            for (var id : transferOrderId) {
                var dataOrigin = transferOrder.stream()
                        .filter(Objects::nonNull)
                        .filter(el-> Objects.nonNull(el.getDcTransferOrderID()))
                        .filter(el-> el.getDcTransferOrderID().equals(id))
                        .findFirst().orElse(null);
                var dataCheck = dataDcTransferOrderIDIsActive.stream()
                        .filter(Objects::nonNull)
                        .filter(el-> Strings.isNotBlank(el.getDcTransferOrderID())
                                && Strings.isNotBlank(el.getDcTransferOrderID()))
                        .filter(el-> el.getDcTransferOrderID().contains(id.toString()))
                        .toList();
                if (CollectionUtils.isNotEmpty(dataCheck)) {
                    var exportUsingCode = String.join(GlobalConstant.VIRGULE
                            ,dataCheck.stream()
                                    .map(DtoCustom::getDisposalUsageOrdersCode)
                                    .toList());
                    error += "Đề nghị điều chuyển " + (Objects.nonNull(dataOrigin) ? dataOrigin.getCode() : "")
                            + " đang sử dụng tại đề nghị xuất dùng "
                            + exportUsingCode;
                }
            }
        }
        if (Strings.isNotBlank(error)) {
            throw new ApplicationException(error);
        }
        var currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        /// Lấy thông tin chi tiết phiếu điều chuyển
        List<TransferDCTransferDetail> listDCTransferDetail = dcTransferDetailRepository.findAllByDcTransferOrderIDInAndDeletedOrderByCreatedDTGDesc(transferOrderId,
                GlobalConstant.NOT_DELETE);
        /// Group lại thông tin chi tiết theo DCTransferOrderID
        var groupTransferDetail = listDCTransferDetail.stream()
                .filter(Objects::nonNull)
                .filter(el->Objects.nonNull(el.getDcTransferOrderID()))
                .collect(Collectors.groupingBy(TransferDCTransferDetail::getDcTransferOrderID));
        /// CR_023 Lấy thông tin hàng hóa trong đề nghi từ listTransferDetail
        var listTransferInfo = nativeQueryRepository.getTransferInfoDTOByDCTransferOrderIdIn(transferOrderId);
        var listTransferInfoMapping = listTransferInfo.stream()
                .filter(Objects::nonNull)
                .filter(el -> Objects.nonNull(el.getTransferDetailsID()))
                .collect(Collectors.toMap(TransferInfoDTO::getTransferDetailsID,e->e,(e1,e2)-> {
                    if (Strings.isNotBlank(e1.getCustomerCode())) {
                        return e1;
                    } else if (Strings.isNotBlank(e2.getCustomerCode())) {
                        return e2;
                    }
                    return e1;
                }));
        /// lấy FeeCode từ CommondityTypeCategory
        var commodityTypeCategory = disposalCommodityTypeCategoryRepository.findAll(); /// HoanNNT - SSV - fix bug mantis - 25/04 - begin
        Map<String, DisposalCommodityTypeCategory> mappingCommondityCode = new HashMap<>();
        List<String> lstHDATMPOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
            mappingCommondityCode = commodityTypeCategory.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCode()))
                    .collect(Collectors.toMap(e->e.getCode().toUpperCase(),
                            e->e, (e1, e2) -> e1));
            lstHDATMPOS =commodityTypeCategory.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getKeyRule()))
                    .filter(el->el.getKeyRule().trim().toUpperCase().contains(GlobalConstant.HD_ATM)
                            || el.getKeyRule().trim().toUpperCase().contains(GlobalConstant.HD_POS))
                    .map(DisposalCommodityTypeCategory::getCode)
                    .toList();
        }
        /// HoanNNT - SSV - fix bug mantis - 25/04 - end
        /// HoanNNT SSV - 22/05 - begin
        var dcTransferDetailsPublication = nativeQueryRepository.getDcTransferDetailsPublicationDTOByDCTransferOrderIdIn(transferOrderId);
        var dcTransferDetailsPublicationGrouping = dcTransferDetailsPublication.stream()
                .filter(Objects::nonNull)
                .filter(el->Objects.nonNull(el.getDcTransferDetailsId()))
                .collect(Collectors.groupingBy(DcTransferDetailsPublicationDTO::getDcTransferDetailsId));

        /// HoanNNT SSV - 22/05 - end
        /// Lấy thông tin inventory để mapping đơn giá ấn phẩm đính kèm !
        var listInventoryId = listDCTransferDetail.stream()
                .filter(Objects::nonNull)
                .filter(el->Objects.nonNull(el.getToInventoryID()))
                .map(TransferDCTransferDetail::getToInventoryID) /// HoanNNT - MBB - 20/05
                .filter(Objects::nonNull).distinct()
                .mapToInt(value -> value).boxed()
                .collect(Collectors.toList());
        // Thêm case thẻ không cá thể hóa
        var lstInventoryIdNoPersonalizedCard = listDCTransferDetail.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getToInventoryIDStr()))
                .flatMap(obj -> Arrays.stream(obj.getToInventoryIDStr().split(";"))) // tách từng bộ id
                .filter(Strings::isNotBlank)
                .map(Integer::parseInt)                               // chuyển sang số nguyên
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(listInventoryId)) {
            if (CollectionUtils.isNotEmpty(lstInventoryIdNoPersonalizedCard)) {
                listInventoryId.addAll(lstInventoryIdNoPersonalizedCard);
            }
        } else if (CollectionUtils.isNotEmpty(lstInventoryIdNoPersonalizedCard)) {
            listInventoryId = lstInventoryIdNoPersonalizedCard;
        }
        var listInventoryPatition = ListUtils.partition(listInventoryId, 1000);
        /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - begin
        var listInventory = listInventoryPatition.stream()
                .flatMap(ids -> disposalInventoryRepository.findAllByInventoryIdIn(ids).stream())
                .toList();
        /// Lấy đơn giá ấn phẩm đính kèm - HoanNNT - SSV - 14/05 - end
        var mapInventory = listInventory.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(DisposalInventory::getInventoryId,e->e,
                        (e1,e2) -> e1));
        /// HOANNNT - SSVN - 26/4 fix bug mantis - begin
        var warehouse = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
        /// HOANNNT - SSVN - 17/05 fix bug mantis - begin
        Map<String,String> mappingGLCode = new HashMap<>();
        if (CollectionUtils.isNotEmpty(warehouse)) {
            mappingGLCode = warehouse.stream()
                    .filter(Objects::nonNull)
                    .filter(e->Strings.isNotBlank(e.getGLCode()) && Objects.nonNull(e.getName()))
                    .collect(Collectors.toMap(WhWarehouseEntity::getGLCode,WhWarehouseEntity::getName,(e1,e2)->e1));
        }
        /// HOANNNT - MBBB - 09/05 map in outsource - begin
        var lstCommon = disposalCommonRepository.findAllByCommonType(GlobalConstant.COMMON_TYPE_NOI_IN);
        var commonMappingByName = lstCommon.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getCommonName()))
                .collect(Collectors.toMap(el->el.getCommonName().trim().toUpperCase(),e->e,(e1,e2)->e1));
        /// HOANNNT - MBBB - 09/05 map in outsource - begin
        String code = generateCode(GlobalConstant.CODE_XUAT_DUNG);
        List<DisposalWhDisposalUsageDetails> lstSave = new ArrayList<>();
        List<DisposalWhPublicationDetail> lstPublicationSave = new ArrayList<>();
        var inventoryTag = new ArrayList<>(listInventoryPatition.stream()
                .flatMap(indIds ->
                        disposalInventoryTagRepository.findAllByInventoryIDInAndStatusAndDeleted(indIds,
                                GlobalConstant.INVENTORY_TAG_ACTIVE,
                                GlobalConstant.NOT_DELETE).stream())
                .toList());
        var inventoryTagMapping = inventoryTag.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getTag()))
                .collect(Collectors.toMap(el->el.getTag().trim().toUpperCase(),e->e,(e1,e2)->e1));
        var mapingWarehouse = warehouse.stream()
                .collect(Collectors.toMap(WhWarehouseEntity::getWarehouseId,e->e,(e1,e2)->e1));
        //HungND - Move declare object out of loop - 06/01/2026
        List<TransferDCTransferDetail> transferDCTransferDetailForOrder;
        List<Integer> listInventoryIdNew;
        DisposalWhPublicationDetail disposalWhPublicationDetail;
        DisposalWhDisposalUsageDetails disposalUsageDetails;
        for (TransferDCTransferOrder transferDCTransferOrder : transferOrder) {
            transferDCTransferDetailForOrder = groupTransferDetail.get(transferDCTransferOrder.getDcTransferOrderID());
            if (CollectionUtils.isNotEmpty(transferDCTransferDetailForOrder)) {
                for (TransferDCTransferDetail transferDCTransferDetail : transferDCTransferDetailForOrder) {
                    if (Objects.isNull(transferDCTransferOrder.getPersonalizedCard())
                            || !transferDCTransferOrder.getPersonalizedCard()) {
                        if (transferDCTransferDetail.getCommodityCodeL2().startsWith(GlobalConstant.CODE_AN_PHAM)
                                && !lstHDATMPOS.contains(transferDCTransferDetail.getCommodityCodeL2())) {
                            listInventoryIdNew = Arrays.stream(transferDCTransferDetail.getToInventoryIDStr().split(";")) // tách từng bộ id
                                    .filter(Strings::isNotBlank)
                                    .map(Integer::parseInt)                               // chuyển sang số nguyên
                                    .filter(Objects::nonNull)
                                    .distinct()
                                    .toList();
                            for (Integer invId : listInventoryIdNew) {
                                disposalWhPublicationDetail = new DisposalWhPublicationDetail();
                                disposalWhPublicationDetail.setCode(code);
                                disposalWhPublicationDetail.setInventoryId(invId); /// HOANNNT - MBBB - 09/05
                                disposalWhPublicationDetail.setWarehouseID(Long.valueOf(transferDCTransferDetail.getToWarehouseID()));
                                disposalWhPublicationDetail.setContractNo(transferDCTransferDetail.getContractNo());
                                if (Objects.nonNull(transferDCTransferOrder.getError()) && transferDCTransferOrder.getError()) {
                                    disposalWhPublicationDetail.setDisposalType(GlobalConstant.COMMON_CODE_XUAT_HUY);
                                    disposalWhPublicationDetail.setCostReceivingUnitCode(GlobalConstant.COST_RECEIVING_UNIT_CODE_DEFAULT_VN0010001);
                                    /// HoanNNT SSV - 17/05 - begin
                                    if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_4.equals(
                                            transferDCTransferDetail.getTransferBaseError())) {
                                        disposalWhPublicationDetail.setReasonUsing(GlobalConstant.COMMON_CODE_CM017_001);
                                    } else if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_5.equals(
                                            transferDCTransferDetail.getTransferBaseError())) {
                                        disposalWhPublicationDetail.setReasonUsing(GlobalConstant.COMMON_CODE_CM017_002);
                                    } else if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_6.equals(
                                            transferDCTransferDetail.getTransferBaseError())) {
                                        disposalWhPublicationDetail.setReasonUsing(GlobalConstant.COMMON_CODE_CM017_003);
                                    }
                                    /// HoanNNT SSV - 17/05 - end
                                } else {
                                    disposalWhPublicationDetail.setDisposalType(GlobalConstant.COMMON_CODE_XUAT_DUNG);
                                    disposalWhPublicationDetail.setReasonUsing(GlobalConstant.COMMON_CODE_CM017_004); /// HoanNNT SSV - 18/4
                                }
                                /// HoanNNT SSV - 22/05 - end
                                if (Objects.nonNull(invId)) {
                                    var inventory = mapInventory.get(invId);
                                    if (Objects.nonNull(inventory)) {
                                        disposalWhPublicationDetail.setUnitPrice(inventory.getUnitPrice());
                                        disposalWhPublicationDetail.setQuantity(
                                                (Objects.nonNull(inventory.getQuantity()) ? inventory.getQuantity() : 0)
                                                        - (Objects.nonNull(inventory.getExportquantity()) ? inventory.getExportquantity() : 0));
                                        disposalWhPublicationDetail.setTotalPublications(disposalWhPublicationDetail.getQuantity());
                                    }
                                }
                                disposalWhPublicationDetail.setTotalAmount((Objects.nonNull(disposalWhPublicationDetail.getTotalPublications()) ?
                                        BigDecimal.valueOf(disposalWhPublicationDetail.getTotalPublications()) : BigDecimal.valueOf(0))
                                        .multiply((Objects.nonNull(disposalWhPublicationDetail.getUnitPrice()) ?
                                                disposalWhPublicationDetail.getUnitPrice() : BigDecimal.valueOf(0))));

                                if (Objects.nonNull(transferDCTransferDetail.getToWarehouseID()) &&
                                        Objects.nonNull(mapingWarehouse.get(transferDCTransferDetail.getToWarehouseID()))) {
                                    disposalWhPublicationDetail.setWarehouseCode(mapingWarehouse
                                            .get(transferDCTransferDetail.getToWarehouseID()).getCode());
                                    disposalWhPublicationDetail.setWarehouseName(mapingWarehouse
                                            .get(transferDCTransferDetail.getToWarehouseID()).getName());
                                }
                                disposalWhPublicationDetail.setCommodityCodeL2(transferDCTransferDetail.getCommodityCodeL2());
                                disposalWhPublicationDetail.setCommodityNameL2(transferDCTransferDetail.getCommodityNameL2());
                                disposalWhPublicationDetail.setCreatedDTG(LocalDateTime.now());
                                disposalWhPublicationDetail.setDeleted(0);
                                /// HOANNNT - SSVN - 26/4 fix bug mantis - begin
                                if (Strings.isNotBlank(transferDCTransferDetail.getCodeIssuingUnits())) {
                                    disposalWhPublicationDetail.setCostReceivingUnitCode(transferDCTransferDetail.getCodeIssuingUnits());
                                }
                                if (Strings.isNotBlank(disposalWhPublicationDetail.getCostReceivingUnitCode())
                                        && Strings.isNotBlank(mappingGLCode.get(disposalWhPublicationDetail.getCostReceivingUnitCode()))) {
                                    /// HoanNNT SSV - 12/05
                                    var parts = mappingGLCode.get(disposalWhPublicationDetail.getCostReceivingUnitCode()).split(GlobalConstant.TEXT_GACH_CHAN);
                                    disposalWhPublicationDetail.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                            parts.length >= 1 ? parts[0] : "");
                                }
                                /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
                                disposalWhPublicationDetail.setUpdatedBy(currentUser);/// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
                                ///  CR_023 - Thêm thông tin customer khi nhận hàng hóa từ điều chuyển
                                var transferInfo = listTransferInfoMapping.get(transferDCTransferDetail.getTransferDetailsID());
                                if (Objects.nonNull(transferInfo)) {
                                    disposalWhPublicationDetail.setCustomerCode(transferInfo.getCustomerCode());
                                    disposalWhPublicationDetail.setCustomerName(transferInfo.getCustomerName());
                                }
                                /// CR_060
                                if (Strings.isBlank(disposalWhPublicationDetail.getCustomerName())
                                        || (!disposalWhPublicationDetail.getCustomerName().trim()
                                        .equalsIgnoreCase(GlobalConstant.CUSTOMER_MB_COLLECTOR.trim())
                                        && !disposalWhPublicationDetail.getCustomerName().trim()
                                        .equalsIgnoreCase(GlobalConstant.CUSTOMER_MB_COMPANY_COLLECTOR.trim()))) {
                                    lstPublicationSave.add(disposalWhPublicationDetail);
                                }
                            }
                        } else {
                            listInventoryIdNew = Arrays.stream(transferDCTransferDetail.getToInventoryIDStr().split(";")) // tách từng bộ id
                                    .filter(Strings::isNotBlank)
                                    .map(Integer::parseInt)                               // chuyển sang số nguyên
                                    .filter(Objects::nonNull)
                                    .distinct()
                                    .toList();
                            for (Integer invId : listInventoryIdNew) {
                                disposalUsageDetails = new DisposalWhDisposalUsageDetails();
                                disposalUsageDetails.setCode(code);
                                disposalUsageDetails.setInventoryId(invId); /// HOANNNT - MBBB - 09/05
                                disposalUsageDetails.setWarehouseID(transferDCTransferDetail.getToWarehouseID());
                                disposalUsageDetails.setContractNo(transferDCTransferDetail.getContractNo());
                                disposalUsageDetails.setDCTransferDetailsID(transferDCTransferDetail.getDcTransferDetailsID());/// HOANNNT - MBBB - 22/05
                                disposalUsageDetails.setPersonalizedPrice(transferDCTransferDetail.getCardPrintingCost());
                                if (Objects.nonNull(transferDCTransferOrder.getError()) && transferDCTransferOrder.getError()) {
                                    disposalUsageDetails.setDisposalType(GlobalConstant.COMMON_CODE_XUAT_HUY);
                                    disposalUsageDetails.setCostReceivingUnitCode(GlobalConstant.COST_RECEIVING_UNIT_CODE_DEFAULT_VN0010001);
                                    disposalUsageDetails.setWithPublication(false);
                                    /// HoanNNT SSV - 17/05 - begin
                                    if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_1.equals(
                                            transferDCTransferDetail.getTransferBaseError())) {
                                        disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_004);
                                    } else if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_2.equals(
                                            transferDCTransferDetail.getTransferBaseError())) {
                                        disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_005);
                                    } else if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_3.equals(
                                            transferDCTransferDetail.getTransferBaseError())) {
                                        disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_006);
                                    }
                                    /// HoanNNT SSV - 17/05 - end
                                } else {
                                    disposalUsageDetails.setDisposalType(GlobalConstant.COMMON_CODE_XUAT_DUNG);
                                    disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_001); /// HoanNNT SSV - 18/4
                                    disposalUsageDetails.setWithPublication(true);
                                }
                                /// mapping để lấy ấn phẩm đi kèm
                                /// HoanNNT SSV - 22/05 - begin
                                var parentInventoryMap = dcTransferDetailsPublicationGrouping.get(transferDCTransferDetail.getDcTransferDetailsID());
                                if (CollectionUtils.isNotEmpty(parentInventoryMap)) {
                                    disposalUsageDetails.setTotalUnitPricePublication(parentInventoryMap.stream()
                                            .filter(Objects::nonNull)
                                            .map(elP -> (Objects.nonNull(elP.getPrice()) ? elP.getPrice() : BigDecimal.ZERO))
                                            .reduce(BigDecimal.ZERO, BigDecimal::add));
                                    disposalUsageDetails.setWithPublication(true);
                                }
                                /// HoanNNT SSV - 22/05 - end
                                if (Objects.nonNull(invId)) {
                                    var inventory = mapInventory.get(invId);
                                    if (Objects.nonNull(inventory)) {
                                        disposalUsageDetails.setUnitPrice(inventory.getUnitPrice());
                                        disposalUsageDetails.setQuantity(
                                                (Objects.nonNull(inventory.getQuantity()) ? inventory.getQuantity() : 0)
                                                        - (Objects.nonNull(inventory.getExportquantity()) ? inventory.getExportquantity() : 0));
                                        disposalUsageDetails.setTotalUsedQuantity(disposalUsageDetails.getQuantity());
                                    }
                                }
                                if (Objects.nonNull(transferDCTransferDetail.getToWarehouseID()) &&
                                        Objects.nonNull(mapingWarehouse.get(transferDCTransferDetail.getToWarehouseID()))) {
                                    disposalUsageDetails.setWarehouseCode(mapingWarehouse
                                            .get(transferDCTransferDetail.getToWarehouseID()).getCode());
                                    disposalUsageDetails.setWarehouseName(mapingWarehouse
                                            .get(transferDCTransferDetail.getToWarehouseID()).getName());
                                }

                                if (transferDCTransferDetail.getCommodityTypeCategoryID() != null) {
                                    disposalUsageDetails.setCommodityTypeCategoryID((long) transferDCTransferDetail.getCommodityTypeCategoryID());
                                    /// HoanNNT - SSV - fix bug mantis - 25/04 - begin - xóa code
                                } else if (Objects.nonNull(disposalUsageDetails.getCommodityCodeL2()) &&
                                        Objects.nonNull(mappingCommondityCode.get(disposalUsageDetails.getCommodityCodeL2().toUpperCase()))) {
                                    var disposalCommodityTypeCategory = mappingCommondityCode.get(transferDCTransferDetail.getCommodityCodeL2());
                                    if (Objects.nonNull(disposalCommodityTypeCategory)) {
                                        disposalUsageDetails.setCommodityTypeCategoryID(disposalCommodityTypeCategory.getId());

                                    }
                                }
                                disposalUsageDetails.setCommodityCodeL2(transferDCTransferDetail.getCommodityCodeL2());
                                disposalUsageDetails.setCommodityNameL2(transferDCTransferDetail.getCommodityNameL2());
                                /// HoanNNT - SSV - fix bug mantis - 25/04 - begin
                                if (Objects.nonNull(disposalUsageDetails.getCommodityCodeL2()) &&
                                        Objects.nonNull(mappingCommondityCode.get(disposalUsageDetails.getCommodityCodeL2().toUpperCase()))) {
                                    disposalUsageDetails.setCodeFee(mappingCommondityCode
                                            .get(disposalUsageDetails.getCommodityCodeL2().toUpperCase()).getFeeCode());
                                }
                                /// HoanNNT - SSV - fix bug mantis - 25/04 - end
                                if (Strings.isNotBlank(transferDCTransferDetail.getTag())) {
                                    disposalUsageDetails.setTag(transferDCTransferDetail.getTag());
                                    disposalUsageDetails.setTotalUsedQuantity(1);
                                    var infoTag = inventoryTagMapping.get(transferDCTransferDetail.getTag().trim());
                                    if (Objects.nonNull(infoTag)) {
                                        disposalUsageDetails.setCustomerName(infoTag.getCustomerName());
                                        disposalUsageDetails.setCustomerCode(infoTag.getCustomerCode());
                                    }
                                }

                                if (disposalUsageDetails.getWithPublication()) {
                                    disposalUsageDetails.setTotalAmount((Objects.nonNull(disposalUsageDetails.getTotalUsedQuantity()) ?
                                            BigDecimal.valueOf(disposalUsageDetails.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                            .multiply((Objects.nonNull(disposalUsageDetails.getUnitPrice()) ?
                                                    disposalUsageDetails.getUnitPrice() : BigDecimal.valueOf(0))
                                                    .add((Objects.nonNull(disposalUsageDetails.getTotalUnitPricePublication()) ?
                                                            disposalUsageDetails.getTotalUnitPricePublication() : BigDecimal.valueOf(0)))
                                                    .add((Objects.nonNull(disposalUsageDetails.getPersonalizedPrice()) ?
                                                            new BigDecimal(disposalUsageDetails.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));
                                } else {
                                    disposalUsageDetails.setTotalAmount((Objects.nonNull(disposalUsageDetails.getTotalUsedQuantity()) ?
                                            BigDecimal.valueOf(disposalUsageDetails.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                            .multiply((Objects.nonNull(disposalUsageDetails.getUnitPrice()) ?
                                                    disposalUsageDetails.getUnitPrice() : BigDecimal.valueOf(0))
                                                    .add((Objects.nonNull(disposalUsageDetails.getPersonalizedPrice()) ?
                                                            new BigDecimal(disposalUsageDetails.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));
                                }
                                disposalUsageDetails.setCreatedDTG(LocalDateTime.now());
                                disposalUsageDetails.setDeleted(0);
                                /// HOANNNT - SSVN - 26/4 fix bug mantis - begin
                                if (Strings.isNotBlank(transferDCTransferDetail.getCodeIssuingUnits())) {
                                    disposalUsageDetails.setCostReceivingUnitCode(transferDCTransferDetail.getCodeIssuingUnits());
                                }
                                if (Strings.isNotBlank(disposalUsageDetails.getCostReceivingUnitCode())
                                        && Strings.isNotBlank(mappingGLCode.get(disposalUsageDetails.getCostReceivingUnitCode()))) {
                                    /// HoanNNT SSV - 12/05
                                    var parts = mappingGLCode.get(disposalUsageDetails.getCostReceivingUnitCode()).split(GlobalConstant.TEXT_GACH_CHAN);
                                    disposalUsageDetails.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                            parts.length >= 1 ? parts[0] : "");
                                }
                                if (Strings.isNotBlank(transferDCTransferDetail.getLocation()) &&
                                        CollectionUtils.isNotEmpty(lstCommon)) {
                                    var common = commonMappingByName.get(transferDCTransferDetail.getLocation().trim().toUpperCase());
                                    if (Objects.nonNull(common)) {
                                        disposalUsageDetails.setPrintLocation(Strings.isNotBlank(common.getCommonCode()) ?
                                                common.getCommonCode().trim() : null);
                                    }
                                }
                                /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
                                disposalUsageDetails.setUpdatedBy(currentUser);/// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
                                ///  CR_023 - Thêm thông tin customer khi nhận hàng hóa từ điều chuyển
                                var transferInfo = listTransferInfoMapping.get(transferDCTransferDetail.getTransferDetailsID());
                                if (Objects.nonNull(transferInfo)) {
                                    disposalUsageDetails.setCustomerCode(transferInfo.getCustomerCode());
                                    disposalUsageDetails.setCustomerName(transferInfo.getCustomerName());
                                }
                                /// CR_060
                                if (Strings.isBlank(disposalUsageDetails.getCustomerName())
                                        || (!disposalUsageDetails.getCustomerName().trim()
                                        .equalsIgnoreCase(GlobalConstant.CUSTOMER_MB_COLLECTOR.trim())
                                        && !disposalUsageDetails.getCustomerName().trim()
                                        .equalsIgnoreCase(GlobalConstant.CUSTOMER_MB_COMPANY_COLLECTOR.trim()))) {
                                    lstSave.add(disposalUsageDetails);
                                }
                            }
                        }
                    } else {
                        disposalUsageDetails = new DisposalWhDisposalUsageDetails();
                        disposalUsageDetails.setCode(code);
                        disposalUsageDetails.setInventoryId(transferDCTransferDetail.getToInventoryID()); /// HOANNNT - MBBB - 09/05
                        disposalUsageDetails.setWarehouseID(transferDCTransferDetail.getToWarehouseID());
                        disposalUsageDetails.setContractNo(transferDCTransferDetail.getContractNo());
                        disposalUsageDetails.setDCTransferDetailsID(transferDCTransferDetail.getDcTransferDetailsID());/// HOANNNT - MBBB - 22/05
                        disposalUsageDetails.setPersonalizedPrice(transferDCTransferDetail.getCardPrintingCost());
                        if (Objects.nonNull(transferDCTransferOrder.getError()) && transferDCTransferOrder.getError()) {
                            disposalUsageDetails.setDisposalType(GlobalConstant.COMMON_CODE_XUAT_HUY);
                            disposalUsageDetails.setCostReceivingUnitCode(GlobalConstant.COST_RECEIVING_UNIT_CODE_DEFAULT_VN0010001);
                            disposalUsageDetails.setWithPublication(false);
                            /// HoanNNT SSV - 17/05 - begin
                            if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_1.equals(
                                    transferDCTransferDetail.getTransferBaseError())) {
                                disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_004);
                            } else if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_2.equals(
                                    transferDCTransferOrder.getTransferBase())) {
                                disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_005);
                            } else if (GlobalConstant.COMMON_CODE_CO_SO_DIEU_CHUYEN_3.equals(
                                    transferDCTransferOrder.getTransferBase())) {
                                disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_006);
                            }
                            /// HoanNNT SSV - 17/05 - end
                        } else {
                            disposalUsageDetails.setDisposalType(GlobalConstant.COMMON_CODE_XUAT_DUNG);
                            disposalUsageDetails.setContent(GlobalConstant.COMMON_CODE_CM015_001); /// HoanNNT SSV - 18/4
                            disposalUsageDetails.setWithPublication(true);
                        }
                        /// mapping để lấy ấn phẩm đi kèm
                        /// HoanNNT SSV - 22/05 - begin
                        var parentInventoryMap = dcTransferDetailsPublicationGrouping.get(transferDCTransferDetail.getDcTransferDetailsID());
                        if (CollectionUtils.isNotEmpty(parentInventoryMap)) {
                            disposalUsageDetails.setTotalUnitPricePublication(parentInventoryMap.stream()
                                    .filter(Objects::nonNull)
                                    .map(elP -> (Objects.nonNull(elP.getPrice()) ? elP.getPrice() : BigDecimal.ZERO))
                                    .reduce(BigDecimal.ZERO, BigDecimal::add));
                            disposalUsageDetails.setWithPublication(true);
                        }
                        /// HoanNNT SSV - 22/05 - end
                        if (Objects.nonNull(transferDCTransferDetail.getToInventoryID())) {
                            var inventory = mapInventory.get(transferDCTransferDetail.getToInventoryID());
                            if (Objects.nonNull(inventory)) {
                                disposalUsageDetails.setUnitPrice(inventory.getUnitPrice());
                                disposalUsageDetails.setQuantity(
                                        (Objects.nonNull(inventory.getQuantity()) ? inventory.getQuantity() : 0)
                                                - (Objects.nonNull(inventory.getExportquantity()) ? inventory.getExportquantity() : 0));
                            }
                        }

                        if (Objects.nonNull(transferDCTransferDetail.getToWarehouseID()) &&
                                Objects.nonNull(mapingWarehouse.get(transferDCTransferDetail.getToWarehouseID()))) {
                            disposalUsageDetails.setWarehouseCode(mapingWarehouse
                                    .get(transferDCTransferDetail.getToWarehouseID()).getCode());
                            disposalUsageDetails.setWarehouseName(mapingWarehouse
                                    .get(transferDCTransferDetail.getToWarehouseID()).getName());
                        }

                        if (transferDCTransferDetail.getCommodityTypeCategoryID() != null) {
                            disposalUsageDetails.setCommodityTypeCategoryID((long) transferDCTransferDetail.getCommodityTypeCategoryID());
                            /// HoanNNT - SSV - fix bug mantis - 25/04 - begin - xóa code
                        } else if (Objects.nonNull(disposalUsageDetails.getCommodityCodeL2()) &&
                                Objects.nonNull(mappingCommondityCode.get(disposalUsageDetails.getCommodityCodeL2().toUpperCase()))) {
                            var disposalCommodityTypeCategory = mappingCommondityCode.get(transferDCTransferDetail.getCommodityCodeL2());
                            if (Objects.nonNull(disposalCommodityTypeCategory)) {
                                disposalUsageDetails.setCommodityTypeCategoryID(disposalCommodityTypeCategory.getId());

                            }
                        }
                        disposalUsageDetails.setCommodityCodeL2(transferDCTransferDetail.getCommodityCodeL2());
                        disposalUsageDetails.setCommodityNameL2(transferDCTransferDetail.getCommodityNameL2());
                        /// HoanNNT - SSV - fix bug mantis - 25/04 - begin
                        if (Objects.nonNull(disposalUsageDetails.getCommodityCodeL2()) &&
                                Objects.nonNull(mappingCommondityCode.get(disposalUsageDetails.getCommodityCodeL2().toUpperCase()))) {
                            disposalUsageDetails.setCodeFee(mappingCommondityCode
                                    .get(disposalUsageDetails.getCommodityCodeL2().toUpperCase()).getFeeCode());
                        }
                        /// HoanNNT - SSV - fix bug mantis - 25/04 - end
                        if (Strings.isNotBlank(transferDCTransferDetail.getTag())) {
                            disposalUsageDetails.setTag(transferDCTransferDetail.getTag());
                            disposalUsageDetails.setTotalUsedQuantity(1);
                            var infoTag = inventoryTagMapping.get(transferDCTransferDetail.getTag().trim());
                            if (Objects.nonNull(infoTag)) {
                                disposalUsageDetails.setCustomerName(infoTag.getCustomerName());
                                disposalUsageDetails.setCustomerCode(infoTag.getCustomerCode());
                            }
                        } else {
                            disposalUsageDetails.setTotalUsedQuantity(transferDCTransferDetail.getDcQuantityTransfer());
                        }

                        if (disposalUsageDetails.getWithPublication()) {
                            disposalUsageDetails.setTotalAmount((Objects.nonNull(disposalUsageDetails.getTotalUsedQuantity()) ?
                                    BigDecimal.valueOf(disposalUsageDetails.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                    .multiply((Objects.nonNull(disposalUsageDetails.getUnitPrice()) ?
                                            disposalUsageDetails.getUnitPrice() : BigDecimal.valueOf(0))
                                            .add((Objects.nonNull(disposalUsageDetails.getTotalUnitPricePublication()) ?
                                                    disposalUsageDetails.getTotalUnitPricePublication() : BigDecimal.valueOf(0)))
                                            .add((Objects.nonNull(disposalUsageDetails.getPersonalizedPrice()) ?
                                                    new BigDecimal(disposalUsageDetails.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));
                        } else {
                            disposalUsageDetails.setTotalAmount((Objects.nonNull(disposalUsageDetails.getTotalUsedQuantity()) ?
                                    BigDecimal.valueOf(disposalUsageDetails.getTotalUsedQuantity()) : BigDecimal.valueOf(0))
                                    .multiply((Objects.nonNull(disposalUsageDetails.getUnitPrice()) ?
                                            disposalUsageDetails.getUnitPrice() : BigDecimal.valueOf(0))
                                            .add((Objects.nonNull(disposalUsageDetails.getPersonalizedPrice()) ?
                                                    new BigDecimal(disposalUsageDetails.getPersonalizedPrice()) : BigDecimal.valueOf(0)))));
                        }
                        disposalUsageDetails.setCreatedDTG(LocalDateTime.now());
                        disposalUsageDetails.setDeleted(0);
                        /// HOANNNT - SSVN - 26/4 fix bug mantis - begin
                        if (Strings.isNotBlank(transferDCTransferDetail.getCodeIssuingUnits())) {
                            disposalUsageDetails.setCostReceivingUnitCode(transferDCTransferDetail.getCodeIssuingUnits());
                        }
                        if (Strings.isNotBlank(disposalUsageDetails.getCostReceivingUnitCode())
                                && Strings.isNotBlank(mappingGLCode.get(disposalUsageDetails.getCostReceivingUnitCode()))) {
                            /// HoanNNT SSV - 12/05
                            var parts = mappingGLCode.get(disposalUsageDetails.getCostReceivingUnitCode()).split(GlobalConstant.TEXT_GACH_CHAN);
                            disposalUsageDetails.setReceivingUnit(parts.length >= 3 ? parts[1] :
                                    parts.length >= 1 ? parts[0] : "");
                        }
                        if (Strings.isNotBlank(transferDCTransferDetail.getLocation()) &&
                                CollectionUtils.isNotEmpty(lstCommon)) {
                            var common = commonMappingByName.get(transferDCTransferDetail.getLocation().trim().toUpperCase());
                            if (Objects.nonNull(common)) {
                                disposalUsageDetails.setPrintLocation(Strings.isNotBlank(common.getCommonCode()) ?
                                        common.getCommonCode().trim() : null);
                            }
                        }
                        /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
                        disposalUsageDetails.setUpdatedBy(currentUser);/// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
                        ///  CR_023 - Thêm thông tin customer khi nhận hàng hóa từ điều chuyển
                        var transferInfo = listTransferInfoMapping.get(transferDCTransferDetail.getTransferDetailsID());
                        if (Objects.nonNull(transferInfo)) {
                            disposalUsageDetails.setCustomerCode(transferInfo.getCustomerCode());
                            disposalUsageDetails.setCustomerName(transferInfo.getCustomerName());
                        }
                        /// CR_060
                        if (Strings.isBlank(disposalUsageDetails.getCustomerName())
                                || (!disposalUsageDetails.getCustomerName().trim()
                                .equalsIgnoreCase(GlobalConstant.CUSTOMER_MB_COLLECTOR.trim())
                                && !disposalUsageDetails.getCustomerName().trim()
                                .equalsIgnoreCase(GlobalConstant.CUSTOMER_MB_COMPANY_COLLECTOR.trim()))) {
                            lstSave.add(disposalUsageDetails);
                        }
                    }
                }
                transferDCTransferDetailForOrder.clear();
                transferDCTransferDetailForOrder = null; // clear ram
            }
        }
        if (CollectionUtils.isNotEmpty(lstSave) || CollectionUtils.isNotEmpty(lstPublicationSave)) {
            if (CollectionUtils.isNotEmpty(lstSave)) {
//                disposalUsageDetailsRepository.saveAll(lstSave);
                var result = nativeQueryRepository.insertChiTietHangHoaLenhXuatDung(lstSave);
                log.info("Đã tạo "+result+" hàng hóa vào trong lệnh " +code + " từ luồng Điều Chuyển");
            }
            /// Tạo phiếu-lệnh xuất dùng
            DisposalWhDisposalUsageOrders disposalUsageOrders = new DisposalWhDisposalUsageOrders();
            disposalUsageOrders.setCode(code);
            disposalUsageOrders.setDeleted(0);
            disposalUsageOrders.setCreatedDTG(Instant.now());
            disposalUsageOrders.setStatus(1);
            disposalUsageOrders.setUpdatedDTG(Instant.now());
            disposalUsageOrders.setCreatedBy(currentUser);
            disposalUsageOrders.setCreatedFullName(currentUser);
            disposalUsageOrders.setUpdatedBy(currentUser);
            disposalUsageOrders.setDcTransferOrderID(String.join(GlobalConstant.VIRGULE,transferOrderId.stream()   ///CR_022
                    .filter(Objects::nonNull).distinct().map(String::valueOf).toList()));
            /// Để trạng thái là lưu nháp => Khi submit sẽ đẩy lên active
            disposalUsageOrders.setDeleted(GlobalConstant.NOT_DELETE);
            disposalUsageOrders.setSaveDraft(GlobalConstant.SAVE_DRAFT);
            disposalUsageOrdersRepository.save(disposalUsageOrders);
            whPublicationDetailRepository.saveAll(lstPublicationSave);
//            if (CollectionUtils.isNotEmpty(lstPublicationSave)) {
//                lstPublicationSave.forEach(el->el.setOrderID(disposalUsageOrders.getOrderId()));
//                repositoryUtil.bulkInsertWithJdbc(lstPublicationSave, DisposalWhPublicationDetail.class, batchSize);
//            }
            return disposalUsageOrders;
        } else {
            throw new ApplicationException("Tất cả hàng hóa trong lệnh điều chuyển đều có khách hàng là MB COLLECTOR hoặc MB COMPANY COLLECTOR, " +
                    "vui lòng kiểm tra lại.");
//            throw new ApplicationException("Tất cả hàng hóa trong lệnh điều chuyển đều không hợp lệ");
        }
    }

    @Override
    public Page<DcTransferOrderDTO> getAllDcTransferOrder(DcTransferOrderDTO.Request request) {
        List<Integer> excludedIdsToWarehouse = null;
        if (Objects.nonNull(request.getToWarehouseId())) {
            excludedIdsToWarehouse = dcTransferOrderRepository
                    .findTransferOrderIDsByToWarehouseId(request.getToWarehouseId());
        }
        var result = nativeQueryRepository.getPageDcTransferOrderIDIsActive(request,
                excludedIdsToWarehouse);
        if (CollectionUtils.isNotEmpty(result)) {
            result.replaceAll(el->{
                if (Objects.nonNull(el.getErrorInteger()) && el.getErrorInteger() ==1) {
                    el.setErrorText("Phôi lỗi hỏng");
                }
                return el;
            });
            return paginate(result, request.getPage(),request.getSize());
        }
        return new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 20), 0);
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

    public <T> Page<T> paginate(List<T> fullList, Integer page, Integer size) {
        if (Objects.isNull(page)) {
            page = GlobalConstant.PAGE_DEFAULT;
        }
        if (Objects.isNull(size)) {
            page = GlobalConstant.PAGE_SIZE_DEFAULT;
        }
        // Tính toán chỉ số bắt đầu và kết thúc
        int total = fullList.size();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);

        if (fromIndex >= total || fromIndex < 0) {
            return Page.empty(); // Trả về trang rỗng nếu vượt ngoài phạm vi
        }

        // Lấy dữ liệu của trang hiện tại
        List<T> pageData = fullList.subList(fromIndex, toIndex);

        // Trả về PageImpl, bao gồm: dữ liệu trang, page request (số trang và kích thước trang) và tổng số phần tử
        return new PageImpl<>(pageData, PageRequest.of(page , size), total);
    }

}

