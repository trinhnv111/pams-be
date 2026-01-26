package com.smart.disposal_usage.service.impl;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Const;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.utils.FileSevices;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;
import com.smart.disposal_usage.model.mapper.DisposalUsageDetailsMapper;
import com.smart.disposal_usage.model.mapper.InvInventoryMapper;
import com.smart.disposal_usage.model.mapper.WhPublicationDetailMapper;
import com.smart.disposal_usage.model.response.ImportExcelExportUsingResponse;
import com.smart.disposal_usage.model.response.KeyAndValue;
import com.smart.disposal_usage.repository.*;
import com.smart.disposal_usage.service.DisposalCommonService;
import com.smart.disposal_usage.service.DisposalUsageBackGroundService;
import com.smart.disposal_usage.service.DisposalWarehouseService;
import com.smart.disposal_usage.service.validate.DisposalUsageDetailsValidate;
import com.smart.disposal_usage.util.ReadingExcel;
import com.smart.disposal_usage.util.WriteExcel;
import com.smart.transfer.model.dto.DcTransferDetailsPublicationDTO;
import com.smart.warehouse.entity.WhWarehouseEntity;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.MDC;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalUsageBackGroundServiceImpl implements DisposalUsageBackGroundService {

    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;
    private final ReadingExcel readingExcel;
    private final NativeQueryRepository nativeQueryRepository;
    private final DisposalCommonService disposalCommonService;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final DisposalUsageDetailsValidate disposalUsageDetailsValidate;
    private final WriteExcel writeExcel;
    private final DisposalWarehouseService disposalWarehouseService;
    private final DisposalDisposalUsageDetailsRepository disposalUsageDetailsRepository;
    private final FileSevices fileSevices;
    private final DisposalWhPublicationDetailRepository disposalWhPublicationDetailRepository;


    @Override
    public void readingFileExportUsing(String importType, byte[] file, String currentCode,
                                          String currentUser, String fileName,
                                          String token , String resourceCode, String resourceId,
                                          String clientMessageId)
            throws ApplicationException {
        DisposalWhDisposalUsageOrders order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
        log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode);
        try {
            ImportExcelExportUsingResponse resutl = new ImportExcelExportUsingResponse();
            List<InventoryDto> inventoryDtoList = readingExcel.readingExelExportUsingImportBySet(file, fileName);
            log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " Đọc thẻ xong lấy được " + inventoryDtoList.size() + " bản ghi từ file");
            ///  case lô lẻ (đọc sheet ấn phẩm)
            List<WhPublicationDetailDto> listWhPublicationDetail = new ArrayList<>();
            if (importType.equalsIgnoreCase(GlobalConstant.IMPORT_TYPE_IMPORT_BY_ODD_LOT)) {
                listWhPublicationDetail = ReadingExcel.readingExelExportUsingImportOdd(file, fileName);
            }
            log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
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
            log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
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
            log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " Đã mapping xong");
            if (Objects.isNull(resutl.getErrorFile()) || resutl.getErrorFile().length < 1) {
                log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " Không có file lỗi, bắt đầu lưu vào db");
                order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
                order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
                order.setLogError(null);
                disposalUsageOrdersRepository.saveAndFlush(order);
                log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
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
                log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " clear data cũ trước khi lưu hàng hóa vào db");
                var dataOld = disposalUsageDetailsRepository.findByCodeAndDeleted(order.getCode(), GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(dataOld)) {
                    var resultUpdate = nativeQueryRepository.deleteHangHoaChiTietTheoMaLenhXuatDung(order.getCode(),
                            GlobalConstant.IS_DELETE);
                    log.info("Đã xóa "+resultUpdate+" hàng hóa cũ trong lệnh " +order.getCode());
                }
                log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " bắt đầu lưu "+listInventorySave.size()+" hàng hóa vào db");
                saveDataInventoryFromExcel(listInventorySave, order.getCode(), currentUser);
                log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " bắt đầu lưu "+listPublicationSave.size()+" ấn phẩm vào db");
                saveDataPublicationFromExcel(listPublicationSave, order.getCode(), currentUser,
                        order.getOrderId());
                resutl.setCode(order.getCode());
                log.info("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " DONE");
            } else {
                log.error("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                        + " Có file lỗi");
                var byteFileError = resutl.getErrorFile();
                if (byteFileError != null) {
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
                    order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
//                    order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
                    order.setLogError(null);
                    disposalUsageOrdersRepository.saveAndFlush(order);
                    log.error("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị: " + currentCode
                            + " Đã xử lý file theo lỗi sau khi xử lý và lưu thông tin file thành công");
                } else {
                    log.error("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị: " + currentCode
                            +" Lỗi khi generate file lỗi");
                    order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError("Xử lý file gặp lỗi không mong muốn, lên hệ addmin check Log theo key: "
                            + "mã đề nghị: " + currentCode);
                    disposalUsageOrdersRepository.saveAndFlush(order);
                }
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            order = disposalUsageOrdersRepository.findFirstByCode(currentCode);
            order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
//            order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
            order.setLogError("Lỗi trong quá trình import file clientMessageId : " +clientMessageId + " . Liên hệ IT SUPPORT");
            disposalUsageOrdersRepository.saveAndFlush(order);
            log.error("DisposalUsageBackGroundServiceImpl - Bắt đầu đọc file luồng xuất dùng mã đề nghị:" + currentCode
                    + " ERROR: " + e.getMessage());
        }
    }

    @Override
    public void updaterDisposalDisposalUsageStatus(Long refId, String code, String currentUser, String token, String resourceCode, String resourceId, String clientMessageId) {
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
        var entity = disposalUsageOrdersRepository.findAllByOrderId(refId);
        // nếu từ chối thì cộng lại số lượng đã trừ vào trong kho;
        returnQuantityToWarehouse(entity);
        /// Cập nhật Status ID thẻ
        // Đánh dấu ID thẻ
        log.info("Từ chối luồng xuất dùng mã đề nghị " + entity.getCode()
                + ": Cập nhật status tag theo lệnh");
        var soTagCapNhat = nativeQueryRepository.capNhatIdTheXuatDungTheoMaLenhXuatDung(entity.getCode(),
                GlobalConstant.INVENTORY_TAG_ACTIVE);
        log.info("Từ chối luồng xuất dùng mã đề nghị " + entity.getCode()
                + ": Đã cập nhật status " + soTagCapNhat + " tag theo lệnh");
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

    private void returnQuantityToWarehouse (DisposalWhDisposalUsageOrders orders) {
        // Hàm xử lý chức năng cộng lại số lượng đã bị trừ nếu MO từ chối luông xuất dùng
        // lấy phôi thẻ theo code
        var dataSave = nativeQueryRepository.findAllByCode(orders.getCode(), GlobalConstant.NOT_DELETE);
        // Lấy ấn phẩm theo id phiếu
        var dataPublication = disposalWhPublicationDetailRepository.findAllByCodeAndDeleted(orders.getCode(),
                GlobalConstant.NOT_DELETE);
        var listInventory = nativeQueryRepository.layFullHangHoaTrongKhoTuMaLenhXuatDung(orders.getCode());
        if ((CollectionUtils.isNotEmpty(dataSave) || CollectionUtils.isNotEmpty(dataPublication))
                && CollectionUtils.isNotEmpty(listInventory)) {
            /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - begin
            List <DcTransferDetailsPublicationDTO> listTransferPublication = nativeQueryRepository
                    .layAnPhamDiKemTuDieuChuyenBangCodeXuatDung(orders.getCode());
            /// Lấy đơn giá ấn phẩm đính kèm khi XD từ DC - HoanNNT - SSV - 22/05 - end
            Map<Integer, DisposalInventory> mapInventoryXD = new HashMap<>();
            if (CollectionUtils.isNotEmpty(dataSave)) {
                // Check hàng hóa bị trừ
                if (CollectionUtils.isNotEmpty(listInventory)) {
                    var disposalDetailMappingInventoryId = dataSave.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Objects.nonNull(e.getInventoryId()))
                            .collect(Collectors.groupingBy(DisposalUsageDetailsDto::getInventoryId));
                    for (DisposalInventory item : listInventory) {
                        if (disposalDetailMappingInventoryId.containsKey(item.getInventoryId())) {
                            var disposalDetail = disposalDetailMappingInventoryId.get(item.getInventoryId());
                            if (CollectionUtils.isNotEmpty(disposalDetail)) {
                                item.setExportquantity((Objects.nonNull(item.getExportquantity()) ?
                                        item.getExportquantity() : 0)
                                        - disposalDetail.stream()
                                        .filter(Objects::nonNull)
                                        .mapToInt(DisposalUsageDetailsDto::getTotalUsedQuantity)
                                        .sum());
                            }
                            mapInventoryXD.put(item.getInventoryId(), item);
                        }
                    }
                    // Check ấn phẩm bị trừ (ấn phẩm đi kèm lấy từ DC)
                    for (DisposalUsageDetailsDto dto : dataSave) {
                        /// HoanNNT SSV - 22/05 - begin
                        if (Strings.isNotBlank(orders.getDcTransferOrderID())
                                && CollectionUtils.isNotEmpty(listTransferPublication)
                                && Objects.nonNull(dto.getDCTransferDetailsID())) {
                            var transferPublicationParent = listTransferPublication.stream()
                                    .filter(Objects::nonNull)
                                    .filter(transfer->
                                            Objects.nonNull(transfer.getDcTransferDetailsId())
                                                    && transfer.getDcTransferDetailsId().equals(dto.getDCTransferDetailsID()))
                                    .toList();
                            if (CollectionUtils.isNotEmpty(transferPublicationParent)) {
                                for (DcTransferDetailsPublicationDTO item : transferPublicationParent) {
                                    if (Objects.isNull(item.getToIdPublication())) {
                                        continue;
                                    }
                                    mapInventoryXD.compute(item.getToIdPublication(), (id, el) -> {
                                        if (Objects.isNull(el)) {
                                            // Nếu không tồn tại trong listInventoryXD, thêm mới với số lượng bị trừ theo login
                                            var inventoryOrigin = listInventory.stream()
                                                    .filter(Objects::nonNull)
                                                    .filter(e -> Objects.nonNull(e.getActive()) && GlobalConstant.INVENTORY_ACTIVE.equals(e.getActive()))
                                                    .filter(e -> Objects.nonNull(e.getInventoryId()))
                                                    .filter(e -> e.getInventoryId().equals(item.getToIdPublication()))
                                                    .findFirst().orElse(null);
                                            if (Objects.nonNull(inventoryOrigin)) {
                                                inventoryOrigin.setExportQuantityDecimal(
                                                        (Objects.nonNull(inventoryOrigin.getExportQuantityDecimal()) ?
                                                                inventoryOrigin.getExportQuantityDecimal() : BigDecimal.ZERO)
                                                                .subtract(((Objects.nonNull(dto.getTotalUsedQuantity()) ?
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
                                                            .subtract(((Objects.nonNull(dto.getTotalUsedQuantity()) ?
                                                                    new BigDecimal(dto.getTotalUsedQuantity()) : BigDecimal.ZERO)
                                                                    .multiply(Objects.nonNull(item.getRatio()) ?
                                                                            item.getRatio() : BigDecimal.ZERO))));
                                            return el;
                                        }
                                    });
                                }
                            }
                        }
                    }
                }
            }

            if (CollectionUtils.isNotEmpty(dataPublication)) {
                // Check ấn phẩm bị trừ
                var dataPublicationMappingInventoryId = dataPublication.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Objects.nonNull(e.getInventoryId()))
                        .collect(Collectors.toMap(DisposalWhPublicationDetail::getInventoryId,
                                e -> e, (e1, e2) -> e1));
                for (DisposalInventory item : listInventory) {
                    if (dataPublicationMappingInventoryId.containsKey(item.getInventoryId())) {
                        var publication = dataPublicationMappingInventoryId.get(item.getInventoryId());
                        mapInventoryXD.compute(item.getInventoryId(), (id, el) -> {
                            if (Objects.isNull(el)) {
                                // Nếu không tồn tại trong listInventoryXD, thêm mới với số lượng bị trừ theo login
                                if (Objects.nonNull(item.getExportquantity())) {
                                    item.setExportquantity(item.getExportquantity()
                                            - (Objects.nonNull(publication.getTotalPublications()) ?
                                            publication.getTotalPublications() : 0));
                                }
                                return item;
                            } else {
                                // Nếu tồn tại, trừ thêm theo login
                                if (Objects.nonNull(el.getExportquantity())) {
                                    el.setExportquantity(el.getExportquantity()
                                            - (Objects.nonNull(publication.getTotalPublications()) ?
                                            publication.getTotalPublications() : 0));
                                }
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
                    if (Objects.nonNull(el.getExportquantity()) && el.getExportquantity() < 0) {
                        // phòng trường hợp tiếp quỹ sẽ có 2 tag khác nhau cùng inventoryId => Bị trừ 2 lần dẫn đến âm
                        el.setExportquantity(0);
                    }
                });
//                disposalInventoryRepository.saveAll(listInventoryXD);
                var soTheCapNhat = nativeQueryRepository.capNhatSoLuongTheXuatDungTheoList(listInventoryXD);
                log.info("Từ chối luồng xuất dùng mã đề nghị " + orders.getCode()
                        + ": Đã cập nhật " + soTheCapNhat + " thẻ theo lệnh");
            }
        } else {
            if (CollectionUtils.isEmpty(dataSave) && CollectionUtils.isEmpty(dataPublication)) {
                log.info("No DisposalUsageOrder and Publication data found for Code: {}", orders.getCode());
            }
            if (CollectionUtils.isEmpty(listInventory)) {
                log.info("No Inventory data found for Code: {}", orders.getCode());
            }
        }
    }

}
