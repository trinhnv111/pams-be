package com.smart.disposal_usage.service.validate;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Utils;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.model.entity.*;
import com.smart.disposal_usage.model.mapper.WhPublicationDetailMapper;
import com.smart.disposal_usage.repository.DisposalDisposalUsageDetailsRepository;
import com.smart.disposal_usage.repository.DisposalInventoryRepository;
import com.smart.disposal_usage.repository.DisposalWarehouseRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class DisposalLiquidationValidate {

    private final NativeQueryRepository nativeQueryRepository;
    private final DisposalDisposalUsageDetailsRepository disposalUsageDetailsRepository;
    private final DisposalInventoryRepository inventoryRepository;/// CR_024
    private final DisposalWarehouseRepository warehouseRepository;/// CR_024

    public void validateLiquidationBeforeApproval(DisposalWhDisposalUsageOrders order) throws ApplicationException {
//        List<String> error = new ArrayList<>();
//        List<DisposalWhDisposalUsageDetails> dtos = disposalUsageDetailsRepository
//                .findAllByCodeAndDeleted(order.getCode(), GlobalConstant.NOT_DELETE);
//        /// Lấy list warehouse code của ấn phẩm và phôi thẻ để tìm data theo kho
//        var listWarehouseInventory = new ArrayList<>(dtos.stream()
//                .map(DisposalWhDisposalUsageDetails::getWarehouseCode)
//                .distinct().toList());
//        ///  lấy data inventory qua warehouse code và tag để map với data excel trong trường hợp có tag
//        var listWarehouseInventoryPatition = Lists.partition(listWarehouseInventory.stream().distinct().toList(), 500);
//        var listTag = dtos.stream()
//                .map(DisposalWhDisposalUsageDetails::getTag)
//                .filter(Strings::isNotBlank)
//                .distinct().toList();
//        var listTagPatition = Lists.partition(listTag, 500);
//        List<InventoryDto> dataFromDbWithTag = new ArrayList<>();
//        for (var listWarehouse : listWarehouseInventoryPatition) {
//            dataFromDbWithTag.addAll(listTagPatition.stream()
//                    .flatMap(tag ->
//                            nativeQueryRepository.findAllByWarehouseCodeInAndActiveAndTag(listWarehouse,
//                                    tag).stream())
//                    .toList());
//        }
//        /// mapping lại data inventory từ db với Tag để validate trong
//        /// trường hợp có tag (tag trong toàn bộ hệ thống là duy nhất)
//        var mappingDataDbWithTag = dataFromDbWithTag.stream()
//                .filter(Objects::nonNull)
//                .filter(el -> Strings.isNotBlank(el.getTag()))
//                .collect(Collectors.toMap(InventoryDto::getTag, e -> e, (e1, e2) -> e1));
//        /// validate all list
//        if (dtos.stream().anyMatch(el ->
//                Strings.isBlank(el.getDisposalType()))) {
//            error.add("Có phôi thẻ để trống loại xuất");
//        }
//        if (dtos.stream().anyMatch(el ->
//                Strings.isBlank(el.getContent()))) {
//            error.add("Có phôi thẻ để trống cơ sở xuất dùng/Xuất dùng phôi lỗi hỏng");
//        }
//        if (dtos.stream().anyMatch(el ->
//                Objects.isNull(el.getTotalUsedQuantity()))) {
//            error.add("Có phôi thẻ để trống tổng số lượng");
//        }
//        if (dtos.stream().anyMatch(el ->
//                Objects.isNull(el.getRemainQuantity()))) {
//            error.add("Có phôi thẻ để trống số lượng tồn kho");
//        }
//        if (dtos.stream().anyMatch(el ->
//                Objects.isNull(el.getCostReceivingUnitCode()))) {
//            error.add("Có phôi thẻ để trống mã đơn vị nhận chi phí");
//        }
//        if (dtos.stream().anyMatch(el ->
//                Objects.isNull(el.getTotalUsedQuantity()))) {
//            error.add("Có phôi thẻ thiếu Tổng số lượng");
//        }
//        if (dtos.stream()
//                .filter(el->Objects.nonNull(el.getTotalUsedQuantity()))
//                .anyMatch(el -> el.getTotalUsedQuantity()<=0)) {
//            error.add("Có phôi thẻ có Tổng số lượng nhỏ hơn hoặc bằng 0");
//        }
//        for (DisposalWhDisposalUsageDetails dto : dtos) {
//            if (Strings.isNotBlank(dto.getCommodityNameL2())) {
//                if (Strings.isNotBlank(dto.getTag())) {
//                    if (mappingDataDbWithTag.isEmpty()) {
//                        error.add("Hàng hóa "
//                                + dto.getCommodityNameL2() + ": ID thẻ không tồn tại trong kho");
//                    } else {
//                        InventoryDto dataDb = mappingDataDbWithTag.get(dto.getTag());
//                        if (Objects.isNull(dataDb) ||
//                                (Strings.isNotBlank(dataDb.getWarehouseCode())
//                                        && !dataDb.getWarehouseName().equals(dto.getWarehouseName()))) {
//                            error.add("Hàng hóa " + dto.getCommodityNameL2() + ": ID thẻ không tồn tại trong kho");
//                        }
//                    }
//                }
//            }
//        }
        ///  map lại 1 lần nữa để check số lượng tồn kho khi có từ 2 dòng hàng hóa giống nhau trở lên;
//        Map<Integer, DisposalWhDisposalUsageDetails> mapInventoryXD = new HashMap<>();
//        var disposalDetailMappingInventoryId = dtos.stream()
//                .filter(Objects::nonNull)
//                .filter(e -> Objects.nonNull(e.getInventoryId()))
//                .collect(Collectors.toMap(DisposalWhDisposalUsageDetails::getInventoryId,
//                        e -> e, (e1, e2) -> {
//                            if (Objects.isNull(e1.getRemainQuantity()) && Objects.nonNull(e2.getRemainQuantity())) {
//                                e1.setRemainQuantity(e2.getRemainQuantity());
//                            }
//                            e1.setTotalUsedQuantity((Objects.nonNull(e1.getTotalUsedQuantity())?e1.getTotalUsedQuantity():0)
//                                    + (Objects.nonNull(e2.getTotalUsedQuantity())?e2.getTotalUsedQuantity():0));
//                            return e1;
//                        }));
//        disposalDetailMappingInventoryId.forEach((id,el)->{
//            if (Objects.nonNull(el.getTotalUsedQuantity()) &&
//                    Objects.nonNull(el.getRemainQuantity()) &&
//                    el.getRemainQuantity() < el.getTotalUsedQuantity()) {
//                error.add("Hàng hóa " + el.getCommodityNameL2()
//                        + ": Số lượng tồn kho nhỏ hơn số lượng cần xuất kho");
//            }
//        });
//
//        List<DisposalWhPublicationDetail> publicationDetailList = disposalWhPublicationDetailRepository.findAllByCodeAndDeleted(disposalWhDisposalUsageOrders.getCode(),GlobalConstant.NOT_DELETE);
//        for (DisposalWhPublicationDetail detail : publicationDetailList) {
//
//            DisposalInventory inventory = disposalInventoryRepository.findById(detail.getInventoryId())
//                    .orElseThrow(()-> new ApplicationException("Không tìm thấy kho hàng hóa"));
//
//            inventory.setExportquantity(inventory.getExportquantity() + detail.getQuantityUsed());
//            if (inventory.getExportquantity() > inventory.getQuantity()){
//                throw new ApplicationException("Số lượng thanh lý vượt quá số lượng tồn kho");
//            }
//            disposalInventoryRepository.save(inventory);
//
//        }
//        if (CollectionUtils.isNotEmpty(error)) {
//            log.info("FALSE VALIDATE");
//            throw new ApplicationException(String.join(",\n",error));
//        }
    }

    /// CR_024 - BEGIN
    public List<DisposalWhDisposalUsageDetails> validateLiquidationAndMappingData (List<DisposalUsageDetailsDto> disposalUsageDetailsDtoList) throws ApplicationException {
        if (CollectionUtils.isNotEmpty(disposalUsageDetailsDtoList)) {
            LocalDateTime now = LocalDateTime.now();
            String user = Utils.getCurrentUserName();
            List<DisposalWhDisposalUsageDetails> lstResult = new ArrayList<>();
            List<String> dataMissing = new ArrayList<String>();
            List<String> dataError = new ArrayList<String>();
            List<Integer> lstInventoryId = disposalUsageDetailsDtoList
                    .stream().filter(Objects::nonNull)
                    .map(DisposalUsageDetailsDto::getInventoryId)
                    .filter(Objects::nonNull).toList();
            List<List<Integer>> lstInventoryIdPatition = ListUtils.partition(lstInventoryId, 500);
            var dataDb = lstInventoryIdPatition.stream()
                    .flatMap(ids -> inventoryRepository.findAllByInventoryIdIn(ids).stream())
                    .toList();
            Map<Integer, DisposalInventory> mapDataDb = dataDb.stream()
                    .filter(Objects::nonNull)
                    .filter(e->Objects.nonNull(e.getInventoryId()))
                    .collect(Collectors.toMap(DisposalInventory::getInventoryId,e->e,(e1,e2)->e1));
            var warehouseDb = warehouseRepository.findAll();
            Map<Integer, DisposalWarehouse> mapDataWarehouseDb = warehouseDb.stream()
                    .filter(Objects::nonNull)
                    .filter(e->Objects.nonNull(e.getId()))
                    .collect(Collectors.toMap(e->e.getId().intValue(),
                            e->e,(e1,e2)->e1));
            if (disposalUsageDetailsDtoList.stream()
                    .anyMatch(el -> Objects.isNull(el.getDisposalQuantity()))) {
                dataMissing.add("Có phôi thẻ có số lượng thanh lý để trống");
            }
            if (disposalUsageDetailsDtoList.stream()
                    .filter(el -> Objects.nonNull(el.getDisposalQuantity()))
                    .anyMatch(el -> el.getDisposalQuantity() <= 0)) {
                dataMissing.add("Có phôi thẻ có Số lượng thanh lý nhỏ hơn hoặc bằng 0");
            }
            if (disposalUsageDetailsDtoList.stream()
                    .anyMatch(el -> Strings.isBlank(el.getCostReceivingUnitCode()))) {
                dataMissing.add("Có phôi thẻ có mã đơn vị nhận chi phí để trống");
            } else if (disposalUsageDetailsDtoList.stream().anyMatch(el ->
                    el.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE))) {/// CR_027
                dataError.add("Có phôi thẻ có Mã Đơn vị nhận chi phí là HO");
            }
            for (DisposalUsageDetailsDto dto : disposalUsageDetailsDtoList) {
                if (Objects.isNull(dto.getInventoryId())) {
                    dataError.add("Bản ghi không có Id hàng hóa");
                } else if (CollectionUtils.isNotEmpty(dataDb)) {
                    var dataCheck = mapDataDb.get(dto.getInventoryId());
                    if (Objects.isNull(dataCheck)) {
                        dataError.add("Không tìm thấy hàng hóa " + dto.getCommodityNameL2() + " trong kho");
                    } else {
                        var remainQuantity = (Objects.isNull(dataCheck.getQuantity()) ? 0 : dataCheck.getQuantity())
                                - (Objects.isNull(dataCheck.getExportquantity()) ? 0 : dataCheck.getExportquantity());
                        dto.setRemainQuantity(remainQuantity);
                        if (Objects.nonNull(dto.getDisposalQuantity())
                                && dto.getDisposalQuantity() > remainQuantity) {
                            dataError.add("Số lượng thanh lý phải nhỏ hơn hoặc bằng số lượng tồn kho");
                        }
                        if (Strings.isNotBlank(dto.getTag())) {
                            var dataTag = nativeQueryRepository.findAllByWarehouseCodeAndActiveAndTag(
                                    dto.getWarehouseCode(), dto.getTag());
                            if (Objects.isNull(dataTag)) {
                                dataError.add("ID thẻ không tồn tại trong kho");
                            } else if (!GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActiveTag())
                                    || !GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActive())) {
                                dataError.add("ID thẻ đang được trình phê duyệt");
                            }
                            if (Objects.nonNull(dto.getDisposalQuantity()) && dto.getDisposalQuantity() >1) {
                                dataError.add("Chỉ được thanh lý số lượng 1 ID thẻ duy nhất");
                            }
                        }
                    }
                    /// Mapping data
                    DisposalWhDisposalUsageDetails disposalWhDisposalUsageDetails = new DisposalWhDisposalUsageDetails();
                    disposalWhDisposalUsageDetails.setId(Objects.nonNull(dto.getIdDisposalUsageDetails())?
                            dto.getIdDisposalUsageDetails():dto.getId());
                    disposalWhDisposalUsageDetails.setCodeFee( dto.getFeeCode() );
                    disposalWhDisposalUsageDetails.setWithPublication( dto.getIsCheck() );
                    disposalWhDisposalUsageDetails.setQuantity( dto.getRemainQuantity() );
                    disposalWhDisposalUsageDetails.setCode( dto.getCode() );
                    if ( dto.getCommodityTypeCategoryID() != null ) {
                        disposalWhDisposalUsageDetails.setCommodityTypeCategoryID( dto.getCommodityTypeCategoryID().longValue() );
                    }
                    disposalWhDisposalUsageDetails.setInventoryId( dto.getInventoryId() );
                    disposalWhDisposalUsageDetails.setCommodityTypeCategoryIDL1( dto.getCommodityTypeCategoryIDL1() );
                    disposalWhDisposalUsageDetails.setCommodityNameL1( dto.getCommodityNameL1() );
                    disposalWhDisposalUsageDetails.setCommodityCodeL1( dto.getCommodityCodeL1() );
                    disposalWhDisposalUsageDetails.setCommodityTypeCategoryIDL2( dto.getCommodityTypeCategoryIDL2() );
                    disposalWhDisposalUsageDetails.setQuantityUsed( dto.getQuantityUsed() );
                    disposalWhDisposalUsageDetails.setUnitPrice( dto.getUnitPrice() );
                    disposalWhDisposalUsageDetails.setTotalAmount( dto.getTotalAmount() );
                    disposalWhDisposalUsageDetails.setCostReceivingUnitCode( dto.getCostReceivingUnitCode() );
                    disposalWhDisposalUsageDetails.setReceivingUnit( dto.getReceivingUnit() );
                    disposalWhDisposalUsageDetails.setContent( dto.getContent() );
                    if (Objects.isNull(disposalWhDisposalUsageDetails.getId())) {
                        disposalWhDisposalUsageDetails.setCreatedBy(user);
                        disposalWhDisposalUsageDetails.setCreatedDTG(now);
                    } else {
                        disposalWhDisposalUsageDetails.setUpdatedBy(user);
                        disposalWhDisposalUsageDetails.setUpdatedDTG(now);
                    }
                    disposalWhDisposalUsageDetails.setContractNo( dto.getContractNo() );
                    disposalWhDisposalUsageDetails.setDisposalQuantity( dto.getDisposalQuantity() );
                    disposalWhDisposalUsageDetails.setTag( dto.getTag() );
                    disposalWhDisposalUsageDetails.setDisposalType( dto.getDisposalType() );
                    disposalWhDisposalUsageDetails.setTotalUsedQuantity( dto.getTotalUsedQuantity() );
                    disposalWhDisposalUsageDetails.setTotalPublications( dto.getTotalPublications() );
                    disposalWhDisposalUsageDetails.setCommodityCodeL0( dto.getCommodityCodeL0() );
                    disposalWhDisposalUsageDetails.setTotalUnitPricePublication( dto.getTotalUnitPricePublication() );
                    disposalWhDisposalUsageDetails.setWarehouseCode( dto.getWarehouseCode() );
                    disposalWhDisposalUsageDetails.setPersonalizedPrice( dto.getPersonalizedPrice() );
                    disposalWhDisposalUsageDetails.setRowNumber( dto.getRowNumber() );
                    disposalWhDisposalUsageDetails.setCode(dto.getCode());
                    disposalWhDisposalUsageDetails.setDeleted(GlobalConstant.NOT_DELETE);
                    disposalWhDisposalUsageDetails.setInventoryId(dto.getInventoryId());
                    disposalWhDisposalUsageDetails.setCommodityCodeL0(dataCheck.getCommodityCodeL0());
                    disposalWhDisposalUsageDetails.setCommodityCodeL1(dataCheck.getCommodityCodeL1());
                    disposalWhDisposalUsageDetails.setCommodityCodeL2(dataCheck.getCommodityCodeL2());
                    disposalWhDisposalUsageDetails.setCommodityNameL1(dataCheck.getCommodityNameL1());
                    disposalWhDisposalUsageDetails.setCommodityNameL2(dataCheck.getCommodityNameL2());
                    disposalWhDisposalUsageDetails.setCommodityTypeCategoryID(dataCheck.getCommodityTypeCategoryID());
                    disposalWhDisposalUsageDetails.setCommodityTypeCategoryIDL1(Objects.nonNull(dataCheck.getCommodityTypeCategoryIDL1()) ?
                            Math.toIntExact(dataCheck.getCommodityTypeCategoryIDL1()):null);
                    disposalWhDisposalUsageDetails.setCommodityTypeCategoryIDL2(Objects.nonNull(dataCheck.getCommodityTypeCategoryIDL2()) ?
                            Math.toIntExact(dataCheck.getCommodityTypeCategoryIDL2()):null);
                    if (Objects.nonNull(dataCheck.getWarehouseID())) {
                        disposalWhDisposalUsageDetails.setWarehouseID(dataCheck.getWarehouseID());
                        var wareHouse = mapDataWarehouseDb.getOrDefault(dataCheck.getWarehouseID(), null);
                        if (Objects.nonNull(wareHouse)) {
                            disposalWhDisposalUsageDetails.setWarehouseCode(wareHouse.getCode());
                            disposalWhDisposalUsageDetails.setWarehouseName(wareHouse.getName());
                        }
                    }
                    if (Objects.nonNull(disposalWhDisposalUsageDetails.getWithPublication()) && disposalWhDisposalUsageDetails.getWithPublication()) {
                        disposalWhDisposalUsageDetails.setTotalAmount((Objects.nonNull(disposalWhDisposalUsageDetails.getDisposalQuantity()) ?  /// HoanNNT - SSV - 04/06
                                BigDecimal.valueOf(disposalWhDisposalUsageDetails.getDisposalQuantity()) : BigDecimal.ZERO)
                                .multiply(
                                        (Objects.nonNull(disposalWhDisposalUsageDetails.getUnitPrice()) ? disposalWhDisposalUsageDetails.getUnitPrice() : BigDecimal.ZERO).add(
                                                Objects.nonNull(disposalWhDisposalUsageDetails.getTotalUnitPricePublication()) ?
                                                        disposalWhDisposalUsageDetails.getTotalUnitPricePublication() : BigDecimal.ZERO)
                                )
                        );
                    } else {
                        disposalWhDisposalUsageDetails.setTotalAmount((Objects.nonNull(disposalWhDisposalUsageDetails.getDisposalQuantity()) ?  /// HoanNNT - SSV - 04/06
                                BigDecimal.valueOf(disposalWhDisposalUsageDetails.getDisposalQuantity()) : BigDecimal.ZERO)
                                .multiply((Objects.nonNull(disposalWhDisposalUsageDetails.getUnitPrice()) ? disposalWhDisposalUsageDetails.getUnitPrice() : BigDecimal.ZERO)));
                    }
                    if (Strings.isNotBlank(dataCheck.getInventoryParentId())) {
                        disposalWhDisposalUsageDetails.setWithPublication(dto.getWithPublication());
                    } else {
                        disposalWhDisposalUsageDetails.setWithPublication(null);
                    }
                    lstResult.add(disposalWhDisposalUsageDetails);
                }
            }
            ///  map lại 1 lần nữa để check số lượng tồn kho khi có từ 2 dòng hàng hóa giống nhau trở lên;
            var disposalDetailMappingInventoryId = disposalUsageDetailsDtoList.stream()
                    .filter(Objects::nonNull)
                    .filter(e -> Objects.nonNull(e.getInventoryId()))
                    .collect(Collectors.toMap(DisposalUsageDetailsDto::getInventoryId,
                            e -> e, (e1, e2) -> {
                                if (Objects.isNull(e1.getRemainQuantity()) && Objects.nonNull(e2.getRemainQuantity())) {
                                    e1.setRemainQuantity(e2.getRemainQuantity());
                                }
                                e1.setTotalUsedQuantity((Objects.nonNull(e1.getDisposalQuantity()) ? e1.getDisposalQuantity() : 0)
                                        + (Objects.nonNull(e2.getDisposalQuantity()) ? e2.getDisposalQuantity() : 0));
                                return e1;
                            }));
            disposalDetailMappingInventoryId.forEach((id, el) -> {
                if (Objects.nonNull(el.getDisposalQuantity()) &&
                        Objects.nonNull(el.getRemainQuantity()) &&
                        el.getRemainQuantity() < el.getDisposalQuantity()) {
                    dataError.add("Hàng hóa " + el.getCommodityNameL2()
                            + ": Số lượng tồn kho nhỏ hơn số lượng cần xuất kho");
                }
            });
            if (CollectionUtils.isNotEmpty(dataMissing)
                    || CollectionUtils.isNotEmpty(dataError)) {
                var detailsError = new StringBuilder();
                if (CollectionUtils.isNotEmpty(dataMissing)) {
                    detailsError.append("Thiếu: ").append(Strings.join(dataMissing, ','));
                }
                if (CollectionUtils.isNotEmpty(dataError)) {
                    detailsError.append(Strings.join(dataError, ','));
                }
                throw new ApplicationException(String.join(",\n", detailsError));
            }
            return lstResult;
        }
        return new ArrayList<>();
    }

    public List<DisposalWhPublicationDetail> validatePublicationLiquidationAndMappingData (List<WhPublicationDetailDto> whPublicationDetailDtos) throws ApplicationException {
        if (CollectionUtils.isNotEmpty(whPublicationDetailDtos)) {
            LocalDateTime now = LocalDateTime.now();
            String user = Utils.getCurrentUserName();
            List<String> dataMissing = new ArrayList<String>();
            List<String> dataError = new ArrayList<String>();
            List<DisposalWhPublicationDetail> result = new ArrayList<>();
            List<Integer> lstInventoryId = whPublicationDetailDtos
                    .stream().filter(Objects::nonNull)
                    .map(WhPublicationDetailDto::getInventoryId)
                    .filter(Objects::nonNull).toList();
            List<List<Integer>> lstInventoryIdPatition = ListUtils.partition(lstInventoryId, 500);
            var dataDb = lstInventoryIdPatition.stream()
                    .flatMap(ids -> inventoryRepository.findAllByInventoryIdIn(ids).stream())
                    .toList();
            Map<Integer, DisposalInventory> mapDataDb = dataDb.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(DisposalInventory::getInventoryId,e->e,(e1,e2)->e1));
            if (whPublicationDetailDtos.stream()
                    .anyMatch(el -> Objects.isNull(el.getQuantityUsed()))) {
                dataMissing.add("Có ấn phẩm có số lượng thanh lý để trống");
            }
            if (whPublicationDetailDtos.stream()
                    .filter(el -> Objects.nonNull(el.getQuantityUsed()))
                    .anyMatch(el -> el.getQuantityUsed() <= 0)) {
                dataMissing.add("Có ấn phẩm có Số lượng thanh lý nhỏ hơn hoặc bằng 0");
            }
            if (whPublicationDetailDtos.stream()
                    .anyMatch(el -> Strings.isBlank(el.getCostReceivingUnitCode()))) {
                dataMissing.add("Có ấn phẩm có mã đơn vị nhận chi phí để trống");
            } else if (whPublicationDetailDtos.stream().anyMatch(el ->
                    el.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE))) {/// CR_027
                dataError.add("Có phôi thẻ có Mã Đơn vị nhận chi phí là HO");
            }
            if (whPublicationDetailDtos.stream()
                    .anyMatch(el -> Strings.isBlank(el.getParentCommodityCodeL2()))) {
                dataMissing.add("Có ấn phẩm có HHDV cấp 2 để trống");
            }
            for (WhPublicationDetailDto dto : whPublicationDetailDtos) {
                if (Objects.isNull(dto.getInventoryId())) {
                    dataError.add("Bản ghi không có Id hàng hóa");
                } else if (CollectionUtils.isNotEmpty(dataDb)) {
                    var dataCheck = mapDataDb.get(dto.getInventoryId());
                    if (Objects.isNull(dataCheck)) {
                        dataError.add("Không tìm thấy hàng hóa " + dto.getCommodityNameL2() + " trong kho");
                    } else {
                        var remainQuantity = (Objects.isNull(dataCheck.getQuantity()) ? 0 : dataCheck.getQuantity())
                                - (Objects.isNull(dataCheck.getExportquantity()) ? 0 : dataCheck.getExportquantity());
                        dto.setRemainQuantity(remainQuantity);
                        if (Objects.nonNull(dto.getQuantityUsed()) && dto.getQuantityUsed() > remainQuantity) {
                            dataError.add("Số lượng thanh lý phải nhỏ hơn hoặc bằng số lượng tồn kho");
                        }

                        DisposalWhPublicationDetail detail = WhPublicationDetailMapper.INSTANCE.toEntity(dto);
                        detail.setCode(dto.getCode());
                        detail.setDeleted(GlobalConstant.NOT_DELETE);
                        detail.setInventoryId(dataCheck.getInventoryId());
                        if (Objects.nonNull(dataCheck.getWarehouseID())) {
                            detail.setWarehouseID(Long.valueOf(dataCheck.getWarehouseID()));
                        }
                        detail.setParentCommodityCodeL2(dto.getParentCommodityCodeL2());
                        detail.setCostReceivingUnitCode(dto.getCostReceivingUnitCode());
                        if (Objects.isNull(dto.getId())) {
                            detail.setCreatedBy(user);
                            detail.setCreatedDTG(now);
                        } else {
                            detail.setUpdatedBy(user);
                            detail.setUpdatedDTG(now);
                        }
                        result.add(detail);
                    }
                }
            }
            ///  map lại 1 lần nữa để check số lượng tồn kho khi có từ 2 dòng hàng hóa giống nhau trở lên;
            var disposalDetailMappingInventoryId = whPublicationDetailDtos.stream()
                    .filter(Objects::nonNull)
                    .filter(e -> Objects.nonNull(e.getInventoryId()))
                    .collect(Collectors.toMap(WhPublicationDetailDto::getInventoryId,
                            e -> e, (e1, e2) -> {
                                if (Objects.isNull(e1.getRemainQuantity()) && Objects.nonNull(e2.getRemainQuantity())) {
                                    e1.setRemainQuantity(e2.getRemainQuantity());
                                }
                                e1.setQuantityUsed((Objects.nonNull(e1.getQuantityUsed()) ? e1.getQuantityUsed() : 0)
                                        + (Objects.nonNull(e2.getQuantityUsed()) ? e2.getQuantityUsed() : 0));
                                return e1;
                            }));
            disposalDetailMappingInventoryId.forEach((id, el) -> {
                if (Objects.nonNull(el.getQuantityUsed()) &&
                        Objects.nonNull(el.getRemainQuantity()) &&
                        el.getRemainQuantity() < el.getQuantityUsed()) {
                    dataError.add("Ấn phẩm " + el.getCommodityNameL2()
                            + ": Số lượng tồn kho nhỏ hơn số lượng cần xuất kho");
                }
            });
            if (CollectionUtils.isNotEmpty(dataMissing)
                    || CollectionUtils.isNotEmpty(dataError)) {
                var detailsError = new StringBuilder();
                if (CollectionUtils.isNotEmpty(dataMissing)) {
                    detailsError.append("Thiếu: ").append(Strings.join(dataMissing, ','));
                }
                if (CollectionUtils.isNotEmpty(dataError)) {
                    detailsError.append(Strings.join(dataError, ','));
                }
                throw new ApplicationException(String.join(",\n", detailsError));
            }
            return result;
        }
        return new ArrayList<>();
    }
    /// CR_024 - END

}
