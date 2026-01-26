package com.smart.transfer.service.impl;

import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.Status;
import com.smart.common.utils.FileSevices;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.manage_warehouse.service.CatCommonService;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.response.InventoryDto;
import com.smart.transfer.model.response.ResponseCustom;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.AttachmentRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.common.enums.AttachmentType;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.util.ReadingExcel;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.DcTransferMapper;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.DcTransferDetailService;
import com.smart.transfer.service.DcTransferOrderService;
import com.smart.transfer.utils.ExcelUtils;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.services.AttachmentService;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DcTransferOrderServiceImpl implements DcTransferOrderService {

    private final DcTransferDetailRepository dcTransferDetailRepository;
    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final TransferInventoryRepository inventoryRepository;
    private final TransferWarehouseRepository transferWarehouseRepository;
    private final DcTransferDetailService dcTransferDetailService;
    private final TransferOrderRepository transferOrderRepository;
    private final TransferDetailRepository transferDetailRepository;
    private final TransferInventoryTagRepository transferInventoryTagRepository;
    private final TransferInventoryRepository transferInventoryRepository;
    private final TransferHistoryRepository transferHistoryRepository;
    private final AttachmentService attachmentService;
    private final FileSevices fileSevices;
    private final NativeQueryRepository nativeQueryRepository;
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final CatCommonService catCommonService;
    private final AttachmentRepository attachmentRepository;

    ///  25/04/2025 Mkhai fix pentest ảnh hưởng BEGINNNNNNNN
    private final List<Integer> allowedStatuses = Arrays.asList(0, 1, 3, 5, 7, 11); ////huydq - SSV - 24/04
    ///  25/04/2025 Mkhai fix pentest ảnh hưởng ENDDDDD



    //BUG-C0425-0283
    //huydq - SSV - 24/04 - begin
    @Override
    @Transactional
    public DcTransferOrderDTO importTransferCard(MultipartFile file, int dcTransferOrderId) {
        ///  25/04/2025 Mkhai fix pentest ảnh hưởng BEGINNNNNNNN
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findByDcTransferOrderID(dcTransferOrderId);
        if(dcTransferOrder == null) {
            throw new ApplicationException("Không tìm thấy phiếu điều chuyển");
        }
        if(dcTransferOrder.getDeleted() == 1 && dcTransferOrder.getStatus() != 0) {
            throw new ApplicationException("Không tìm thấy phiếu điều chuyển");
        }
        ///  25/04/2025 Mkhai fix pentest ảnh hưởng ENDDDDDDD

        if (!allowedStatuses.contains(dcTransferOrder.getStatus())) {
            throw new ApplicationException("Phiếu điều chuyển có trạng thái không được phép chỉnh sửa: " + dcTransferOrder.getStatus());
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
        dcTransferDetailRepository.updateDeleted(GlobalConstant.IS_DELETE,dcTransferOrderId);
        List<DcTransferDetailDTO> dcTransferDetailDTOList = readFileImportTransferCard(file,
                dcTransferOrder.getFromWarehouseID(),
                dcTransferOrder, finalCodeTiepQuy);

        dcTransferDetailService.saveListDcTransferDetail(dcTransferDetailDTOList, dcTransferOrderId);
        return null;
    }
    //huydq - SSV - 24/04 - end



    private List<DcTransferDetailDTO> readFileImportTransferCard(MultipartFile file, int warehouseID,
                                                                 TransferDCTransferOrder dcTransferOrder,
                                                                 List<String> codeTiepQuy) {
        try {

            ///  06/05/2025 Mkhai BEGINNNNNNNN
            long maxFileSize = 3 * 1024 * 1024; // 3MB
            if (file.getSize() > maxFileSize) {
                throw new ApplicationException("Dung lượng file tối đa 3 MB.");
            }
            ///  06/05/2025 Mkhai ENDDDDDDDDDDD


            String filename = file.getOriginalFilename();
            if (filename == null || !(filename.endsWith(".xls") || filename.endsWith(".xlsx"))) {
                throw new ApplicationException("Chỉ chấp nhận file Excel (.xlsx, .xls)");
            }

            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            List<DcTransferDetailDTO> list = new ArrayList<>();

            int physicalRowCount = sheet.getPhysicalNumberOfRows();
            if (physicalRowCount <= 2) {
                throw new ApplicationException("File import không có dữ liệu");
            }

            Map<String, List<Integer>> duplicateCardIdMap = new HashMap<>();

            var lstWarehouse = transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
            var khoDi = transferWarehouseRepository.findByIdAndDeletedIs(warehouseID,GlobalConstant.NOT_DELETE)
                    .orElseThrow(()->
                            new ApplicationException("Không xác định được kho đi trong hệ thống, liên hệ Admin kiểm tra lại theo lệnh đề nghị Id "
                            + dcTransferOrder.getDcTransferOrderID()));
            if (Strings.isNotBlank(khoDi.getGlCode())) {
                khoDi.setKeyMap(khoDi.getGlCode().split("\\.")[0]);
            }
            // Lấy key map check cùng đơn vị
            lstWarehouse.forEach(el->{
                if (Strings.isNotBlank(el.getGlCode())) {
                    el.setKeyMap(el.getGlCode().split("\\.")[0]);
                }
            });
            // Mapping By  GL Code
            var mappingWarehouseByGLCode = lstWarehouse.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getGlCode()))
                    .collect(Collectors.toMap(TransferWarehouse::getGlCode,e->e,(e1,e2)->e1));

            for (int i = 2; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);


                Cell cellGlCode = row.getCell(1);
                Cell cellCardId = row.getCell(2);


                if (ReadingExcel.isCellEmpty(cellGlCode) && ReadingExcel.isCellEmpty(cellCardId)) {
                    break;
                }
                String glCode = ReadingExcel.getValueString(cellGlCode);
                String cardId = ReadingExcel.getValueString(cellCardId);

                if (ReadingExcel.isCellEmpty(cellGlCode)) {
                    throw new ApplicationException("Trường chi nhánh tại dòng " + (i + 1) + " không được để trống");
                }

                if(ReadingExcel.isCellEmpty(cellCardId)) {
                    throw new ApplicationException("Trường ID thẻ tại dòng " + (i + 1) + " không được để trống");
                }


                ///  06/05/2025 Mkhai BEGINNNNNNNN
                if (!cardId.matches("\\d+")) {
                    throw new ApplicationException("ID thẻ " + cardId + " tại dòng " + (i + 1) + " không đúng kiểu dữ liệu. ID thẻ chỉ chứa các ký tự số.");
                }
                ///  06/05/2025 Mkhai ENDDDDD

                if (Strings.isNotBlank(cardId) && cardId.length()>20) {
                    throw new ApplicationException("ID thẻ " + cardId + " tại dòng " + (i + 1) + " vượt quá giới hạn cho phép.");
                }
                duplicateCardIdMap.computeIfAbsent(cardId, k -> new ArrayList<>()).add(i + 1);

                if (Objects.isNull(mappingWarehouseByGLCode.get(glCode))) {
                    throw new ApplicationException("Mã kho không tồn tại: " + glCode);
                } else if (Objects.equals(glCode, khoDi.getGlCode())) {
                    throw new ApplicationException("Đơn vị nhận tại dòng " + (i + 1) + " đang trùng với kho đi đã chọn tại bước 1");
                } else {
                    if (GlobalConstant.COMMON_CODE_DC_TRONG_DON_VI.equalsIgnoreCase(dcTransferOrder.getTransferType())
                            && !khoDi.getKeyMap().trim().equalsIgnoreCase(mappingWarehouseByGLCode.get(glCode).getKeyMap().trim())) {
                        throw new ApplicationException("Kho đi và kho đến khác đơn vị.");
                    } else if (GlobalConstant.COMMON_CODE_DC_NGOAI_DON_VI.equalsIgnoreCase(dcTransferOrder.getTransferType())
                            && khoDi.getKeyMap().trim().equalsIgnoreCase(mappingWarehouseByGLCode.get(glCode).getKeyMap().trim())) {
                        throw new ApplicationException("Kho đi và kho đến cùng đơn vị.");
                    }
                }

//                TransferWarehouse transferWarehouse = transferWarehouseRepository.findByGlCode(glCode).orElseThrow(
//                        () -> new ApplicationException("Mã kho không tồn tại: " + glCode)
//                );
                DcTransferDetailsV2DTO.getByTag request = new DcTransferDetailsV2DTO.getByTag();
                request.setTag(cardId);
                request.setFromWareHouseId(warehouseID);
                TransferDCTransferDetail found = dcTransferDetailService.getByTag(request, codeTiepQuy);
                List<TransferInventory> inventories = transferInventoryRepository.findByCommodityCodeL2AndWareHouseIDAndActiveAndDeletedOrderByCreatedDTGAsc(
                        found.getCommodityCodeL2(), dcTransferOrder.getFromWarehouseID(), GlobalConstant.INVENTORY_ACTIVE, GlobalConstant.NOT_DELETE);
                int totalQuantity = inventories.stream()
                        .mapToInt(t -> t.getQuantity() != null ? t.getQuantity() : 0)
                        .sum();

                int totalExportQuantity = inventories.stream()
                        .mapToInt(t -> t.getExportQuantity() != null ? t.getExportQuantity() : 0)
                        .sum();

                DcTransferDetailDTO dto = new DcTransferDetailDTO();
                dto.setCommodityCodeL2(found.getCommodityCodeL2());
                dto.setQuantity(totalQuantity - totalExportQuantity);
                dto.setTag(found.getTag());
                dto.setDcQuantityTransfer(1);
                dto.setCommodityNameL2(found.getCommodityNameL2());
                dto.setInventoryID(found.getToInventoryID());
                dto.setLocation(found.getLocation());
                dto.setCreatedDTG(LocalDateTime.now());
                dto.setToWarehouseID(mappingWarehouseByGLCode.get(glCode).getWarehouseId());
                dto.setToWarehouseName(mappingWarehouseByGLCode.get(glCode).getName());
                dto.setIsExportTransfer(1);
                dto.setDcTransferOrderID(dcTransferOrder.getDcTransferOrderID());
                dto.setTotalFee(found.getTotalFee());
                dto.setCardPrintingCost(found.getCardPrintingCost());

                list.add(dto);

//                if (Objects.equals(glCode, transferWarehouseRepository.findById(warehouseID).orElseThrow().getGlCode())) {
//                    throw new ApplicationException("Đơn vị nhận tại dòng " + (i + 1) + " đang trùng với kho đi đã chọn tại bước 1");
//                }

            }
            duplicateCardIdMap.entrySet().stream()
                    .filter(entry -> entry.getValue().size() > 1)
                    .forEach(entry -> {
                        String message = "ID thẻ " + entry.getKey() + " tại các dòng " + entry.getValue() + " trùng nhau";
                        throw new ApplicationException(message);
                    });
            return list;
        } catch (Exception e) {
            throw new ApplicationException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }

    }


    public List<DcTransferDetailDTO> readFileImportTransferNoCard(MultipartFile file, int warehouseID, TransferDCTransferOrder dcTransferOrder) {
        try {

            ///  06/05/2025 Mkhai BEGINNNNNNNN
            long maxFileSize = 3 * 1024 * 1024; // 3MB
            if (file.getSize() > maxFileSize) {
                throw new ApplicationException("Dung lượng file tối đa 3 MB.");
            }
            ///  06/05/2025 Mkhai ENDDDDDDDDDDD

            String filename = file.getOriginalFilename();
            if (filename == null || !(filename.endsWith(".xls") || filename.endsWith(".xlsx"))) {
                throw new ApplicationException("Chỉ chấp nhận file Excel (.xlsx, .xls)");
            }

            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            List<DcTransferDetailDTO> list = new ArrayList<>();

            int physicalRowCount = sheet.getPhysicalNumberOfRows();

            if (physicalRowCount <= 2) {
                throw new ApplicationException("File import không có dữ liệu");
            }
            var commonCM021 = catCommonService.getCommonValues(GlobalConstant.COMMON_TYPE_CM021);
            var warehouseList = transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
            var fromWarehouse = transferWarehouseRepository.findByIdAndDeletedIs(dcTransferOrder.getFromWarehouseID()
                    ,GlobalConstant.NOT_DELETE).orElseThrow(()->
                    new ApplicationException("Không tìm thấy kho " + dcTransferOrder.getFromWarehouseName()
                    +" trong hệ thống"));
            var mappingByGLCode = warehouseList.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(TransferWarehouse::getGlCode,e->e,(e1,e2)->e1));
            Set<String> duplicateCheckSet = new HashSet<>();

            for (int i = 2; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;


                Cell cellWarehouseCode = row.getCell(1);
                Cell cellCodeL2 = row.getCell(3);
                Cell cellAmount = row.getCell(4);
                Cell cellTransferBaseError = row.getCell(5);


                if (ReadingExcel.isCellEmpty(cellWarehouseCode) && ReadingExcel.isCellEmpty(cellCodeL2) && ReadingExcel.isCellEmpty(cellAmount)
                        && ReadingExcel.isCellEmpty(cellTransferBaseError)) {
                    break;
                }
                String wareHouseCode = ReadingExcel.getValueString(cellWarehouseCode);
                String codeL2 = ReadingExcel.getValueString(cellCodeL2);
                String amountStr = ReadingExcel.getValueString(cellAmount);
                String transferBaseErrorStr = ReadingExcel.getValueString(cellTransferBaseError);

                ///  06/05/2025 Mkhai BEGINNNNNNNN
                if (ReadingExcel.isCellEmpty(cellWarehouseCode)) {
                    throw new ApplicationException("Trường đơn vị nhận tại dòng " + (i + 1) + " không được để trống");
                }

                if(ReadingExcel.isCellEmpty(cellCodeL2)) {
                    throw new ApplicationException("Trường mã hàng hóa tại dòng " + (i + 1) + " không được để trống");
                }


                if(ReadingExcel.isCellEmpty(cellAmount)) {
                    throw new ApplicationException("Trường số lượng tại dòng " + (i + 1) + " không được để trống");
                }

                if ((GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
                        || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase()))) {
                    if (ReadingExcel.isCellEmpty(cellTransferBaseError) || Strings.isBlank(transferBaseErrorStr)) {
                        throw new ApplicationException("Trường cơ sở điều chuyển phôi lỗi hỏng tại dòng " + (i + 1) + " không được để trống");
                    } else if (commonCM021.stream().noneMatch(el->el.getCommonCode().trim().equalsIgnoreCase(transferBaseErrorStr.trim()))
                        && commonCM021.stream().noneMatch(el->el.getCommonName().trim().equalsIgnoreCase(transferBaseErrorStr.trim()))) {
                        throw new ApplicationException("Trường cơ sở điều chuyển phôi lỗi hỏng tại dòng " + (i + 1) + " giá trị không tồn tại trong hệ thống");
                    }
                }

                TransferWarehouse transferWarehouse = mappingByGLCode.getOrDefault(wareHouseCode, null);
                if (Objects.isNull(transferWarehouse)) {
                    throw new ApplicationException("Mã kho không tồn tại: " + wareHouseCode);
                };
                var donViDi = fromWarehouse.getGlCode().split("\\.")[0];
                var donViDen = transferWarehouse.getGlCode().split("\\.")[0];

                if (GlobalConstant.COMMON_CODE_DC_TRONG_DON_VI.equalsIgnoreCase(dcTransferOrder.getTransferType())
                        && !donViDi.trim().equalsIgnoreCase(donViDen.trim())) {
                    throw new ApplicationException("Kho đi và kho đến khác đơn vị.");
                } else if (GlobalConstant.COMMON_CODE_DC_NGOAI_DON_VI.equalsIgnoreCase(dcTransferOrder.getTransferType())
                        && donViDi.trim().equalsIgnoreCase(donViDen.trim())) {
                    throw new ApplicationException("Kho đi và kho đến cùng đơn vị.");
                }
                ///  06/05/2025 Mkhai ENDDDD


                int amount;
                try {
                    amount = Integer.parseInt(amountStr);
                } catch (NumberFormatException ex) {
                    throw new ApplicationException("Trường số lượng tại dòng " + (i + 1) + " không đúng kiểu dữ liệu");
                }

                if (amount <= 0) {
                    throw new ApplicationException("Trường số lượng tại dòng " + (i + 1) + " phải là số nguyên dương");
                }

                if (transferWarehouse.getWarehouseId() == warehouseID) {
                    throw new ApplicationException("Đơn vị nhận tại dòng " + (i + 1) + " đang trùng với kho đi đã chọn tại bước 1");
                }

                String duplicateKey = wareHouseCode + "-" + codeL2;
                if (!duplicateCheckSet.add(duplicateKey)) {
                    throw new ApplicationException("Đơn vị nhận và hàng hóa tại dòng " + (i + 1) + " bị trùng");
                }

                List<TransferInventory> inventories = inventoryRepository.findByCommodityCodeL2AndWareHouseIDAndActiveAndDeletedOrderByCreatedDTGAsc(codeL2, warehouseID,GlobalConstant.INVENTORY_ACTIVE, GlobalConstant.NOT_DELETE);
                List<TransferInventoryDTO> inventoryList = DcTransferMapper.INSTANCE.listInventoryToListInventoryDTO(inventories);
                inventoryList = inventoryList.stream()
                        .filter(Objects::nonNull)
                        .filter(el->((Objects.nonNull(el.getQuantity())?el.getQuantity():BigDecimal.ZERO.intValue())
                                -(Objects.nonNull(el.getExportQuantity())?el.getExportQuantity():BigDecimal.ZERO.intValue()))>0)
                        .filter(el-> Strings.isNotBlank(el.getCommodityCodeL2()) && el.getCommodityCodeL2().trim().equalsIgnoreCase(codeL2.trim()))
                        .toList();
                if (inventoryList.isEmpty()) {
                    throw new ApplicationException("Mã hàng hóa không tồn tại trong kho tại dòng " + (i + 1));


                } else {
                    var quantityByCode = inventoryList.stream()
                            .filter(Objects::nonNull)
                            .map(TransferInventoryDTO::getQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    var exportQuantityByCode = inventoryList.stream()
                            .filter(Objects::nonNull)
                            .map(TransferInventoryDTO::getExportQuantity)
                            .filter(Objects::nonNull)
                            .mapToInt(Integer::intValue)
                            .sum();
                    TransferInventoryDTO inventory = inventoryList.get(0);
                    DcTransferDetailDTO dto = new DcTransferDetailDTO();
                    if (amount > quantityByCode - exportQuantityByCode) {
                        throw new ApplicationException("Số lượng điều chuyển không được lớn hơn số lượng tồn kho, mã hàng hóa: " + codeL2);
                    }
                    /// map lai với hàng hóa dã trong lệnh để tránh lấy số lượng sai
                    var transferDetailUse = dcTransferDetailRepository.findByDcTransferOrderID(dcTransferOrder.getDcTransferOrderID());
                    if (CollectionUtils.isNotEmpty(transferDetailUse)) {
                        var transferDetailUseByCode = transferDetailUse.stream()
                                .filter(Objects::nonNull)
                                .filter(el-> el.getDeleted().equals(GlobalConstant.NOT_DELETE))
                                .filter(el->Objects.nonNull(el.getCommodityCodeL2())
                                        && el.getCommodityCodeL2().trim().equals(codeL2))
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
                            for (TransferInventoryDTO inv : inventoryList) {
                                var slDaDieuChuyen = mapInvIdAndQuantity.getOrDefault(inv.getInventoryId(),BigDecimal.ZERO.intValue());
                                inv.setExportQuantity((Objects.nonNull(inv.getExportQuantity())?
                                        inv.getExportQuantity():BigDecimal.ZERO.intValue()) + slDaDieuChuyen);
                            }
                        }
                    }
                    String inventoryIDStr = "";
                    var quantityRemain = amount;
                    BigDecimal totalFee = BigDecimal.ZERO;
                    for (var inv : inventoryList) {
                        if (quantityRemain > 0) {
                            var quantityInventory = ((Objects.nonNull(inv.getQuantity()) ? inv.getQuantity() : 0)
                                    - (Objects.nonNull(inv.getExportQuantity()) ? inv.getExportQuantity() : 0));
                            if (quantityRemain <= quantityInventory) {
                                inventoryIDStr += inv.getInventoryId() + ":" + quantityRemain;
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                        .multiply(inventory.getUnitPrice()));
                                quantityRemain = 0;
                            } else {
                                inventoryIDStr += inv.getInventoryId() + ":" + quantityInventory + ";";
                                totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                        .multiply(inventory.getUnitPrice()));
                                quantityRemain = quantityRemain - quantityInventory;
                            }
                        } else {
                            break;
                        }
                    }
                    dto.setDcQuantityTransfer( amount);
                    dto.setCommodityCodeL2(codeL2);
                    dto.setCommodityNameL2(inventory.getCommodityNameL2());
                    dto.setTotalFee(totalFee);
                    dto.setInventoryID(null);
                    dto.setInventoryIDStr(inventoryIDStr);
                    dto.setQuantity(quantityByCode - exportQuantityByCode);
                    dto.setCreatedDTG(LocalDateTime.now());
                    dto.setToWarehouseID(transferWarehouse.getWarehouseId());
                    dto.setToWarehouseName(transferWarehouse.getName());
                    if ((GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrder.getTransferBase())
                            || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrder.getTransferBase()))) {
                        if (commonCM021.stream().anyMatch(el->el.getCommonName().trim().equalsIgnoreCase(transferBaseErrorStr.trim()))) {
                            var common = commonCM021.stream().filter(el->el.getCommonName().trim().equalsIgnoreCase(transferBaseErrorStr.trim()))
                                    .findFirst().orElse(null);
                            if (Objects.nonNull(common)) {
                                dto.setTransferBaseError(common.getCommonCode());
                            } else {
                                dto.setTransferBaseError(transferBaseErrorStr);
                            }
                        } else {
                            dto.setTransferBaseError(transferBaseErrorStr);
                        }
                    } else {
                        dto.setTransferBaseError(null);
                    }
                    list.add(dto);
                }
            }

            return list;
        } catch (Exception e) {
            throw new ApplicationException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }

    }


    @Transactional
    public DcTransferOrderDTO getListDcTransfer(
            DcTransferOrderDTO dcTransferOrderDTO,
            List<DcTransferDetailDTO> dcTransferDetailDTOList
    ) {
        TransferDCTransferOrder transferDCTransferOrder = DcTransferMapper.INSTANCE.toDCTransferOrder(dcTransferOrderDTO);

        if (dcTransferOrderDTO.getFromWarehouseID() == null) {
            throw new ApplicationException("Không được để trống fromWarehouseID");
        }

        TransferWarehouse warehouse = transferWarehouseRepository.findById(dcTransferOrderDTO.getFromWarehouseID()).orElseThrow();
        transferDCTransferOrder.setFromWarehouseName(warehouse.getName());
        String code = generateCode(warehouse.getGlCode());
        transferDCTransferOrder.setCode(code);
        transferDCTransferOrder.setTransferBase(dcTransferOrderDTO.getTransferBase());
        transferDCTransferOrder.setCreatorId(dcTransferOrderDTO.getCreatorId());

        if (dcTransferOrderDTO.getPersonalizedCard() && dcTransferOrderDTO.getType() == 2) {
            List<TransferDCTransferDetail> list = this.getRecordFromSuggtionStep2Extra(dcTransferDetailDTOList);

            List<DcTransferDetailDTO> list2 = new ArrayList<>();
            for (TransferDCTransferDetail dcTransferDetail : list) {
                if(dcTransferDetail.getListCommondityConfigDetail() == null) {
                    dcTransferDetail.setListCommondityConfigDetail("");
                }
                DcTransferDetailDTO transferDetailDTO = DcTransferMapper.INSTANCE.toDcTransferDetailDTO(dcTransferDetail);
                transferDetailDTO.setDcTransferOrderID(0);
                list2.add(transferDetailDTO);
            }

            DcTransferOrderDTO dto = DcTransferMapper.INSTANCE.toDcTransferOrderDTO(transferDCTransferOrder);
            dto.setTransferBase(dcTransferOrderDTO.getTransferBase());
            dto.setTransferDetailPage(new PageImpl<>(list2, PageRequest.of(0, 9999), list.size()));
            return dto;
        }

        DcTransferOrderDTO dto = DcTransferMapper.INSTANCE.toDcTransferOrderDTO(transferDCTransferOrder);
        dto.setTransferBase(dcTransferOrderDTO.getTransferBase());
        dto.setTransferDetailPage(Page.empty());
        return dto;
    }


    @Transactional
    public DcTransferOrderDTO saveDcTransfer(
            DcTransferOrderDTO dcTransferOrderDTO,
            List<DcTransferDetailDTO> dcTransferDetailDTOList,
            int deleted
    ) {
        TransferDCTransferOrder transferDCTransferOrder = DcTransferMapper.INSTANCE.toDCTransferOrder(dcTransferOrderDTO);

        if (dcTransferOrderDTO.getFromWarehouseID() == null) {
            throw new ApplicationException("Không được để trống fromWarehouseID");
        }
        TransferWarehouse warehouse = transferWarehouseRepository.findById(dcTransferOrderDTO.getFromWarehouseID()).orElseThrow();

//        if(dcTransferOrderDTO.getDcTransferOrderID() != null) {
//            return getDetailDcTransferOrder(dcTransferOrderDTO.getDcTransferOrderID()   ,"","","", PageRequest.of(0, 15));
//        }
        transferDCTransferOrder.setFromWarehouseName(warehouse.getName());

        String code = generateCode(warehouse.getGlCode());
        transferDCTransferOrder.setCode(code);
        transferDCTransferOrder.setTransferBase(dcTransferOrderDTO.getTransferBase());
        transferDCTransferOrder.setDeleted(deleted);
//        transferDCTransferOrder.setStatus(1);
        ///  25/04/2025 Mkhai fix pentest ảnh hưởng BEGINNNNNNNN
        transferDCTransferOrder.setStatus(0); /// bản ghi lưu nháp
        ///  25/04/2025 Mkhai fix pentest ảnh hưởng ENDDDDDDD
        transferDCTransferOrder.setCreatorId(dcTransferOrderDTO.getCreatorId());
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.save(transferDCTransferOrder);

        ///  26/04/2025 Mkhai BEGINNNNNNNN
        if(dcTransferOrderDTO.getPersonalizedCard() && dcTransferOrderDTO.getType() == 2) {
            List<TransferDCTransferDetail> list = this.getRecordFromSuggtionStep2Extra(dcTransferDetailDTOList);

            List<DcTransferDetailDTO> list2 = new ArrayList<>();
            for (TransferDCTransferDetail dcTransferDetail : list) {
                if(dcTransferDetail.getListCommondityConfigDetail() == null) {
                    dcTransferDetail.setListCommondityConfigDetail("");
                }
                DcTransferDetailDTO transferDetailDTO = DcTransferMapper.INSTANCE.toDcTransferDetailDTO(dcTransferDetail);
                transferDetailDTO.setDcTransferOrderID(transferDCTransferOrder.getDcTransferOrderID());
                transferDetailDTO.setQuantity(dcTransferDetail.getInventoryQuantity());
                list2.add(transferDetailDTO);
            }
            DcTransferOrderDTO dto = DcTransferMapper.INSTANCE.toDcTransferOrderDTO(transferDCTransferOrder);
            dto.setTransferBase(transferDCTransferOrder.getTransferBase());
            dto.setTransferDetailPage(new PageImpl<>(list2, PageRequest.of(0, 9999), list.size()));
            return dto;

        }
        ///  26/04/2025 Mkhai ENDDDDDDDDD

        if (!dcTransferDetailDTOList.isEmpty()) {
            dcTransferDetailService.saveListDcTransferDetail(dcTransferDetailDTOList, dcTransferOrder.getDcTransferOrderID());
        }
        if(dcTransferOrderDTO.getDcTransferOrderID() == null)
        {
            String action = "Tạo mới đơn điều chuyển";
            Integer status = 1;
            createTransferHistory(dcTransferOrder.getCode(), action, status);
        }
        if(dcTransferOrderDTO.getTransferOrderID()!=null){
            String action = "Đang điều chuyển";
            Integer status = 2;
            createTransferHistory(dcTransferOrder.getCode(), action, status);
        }
        return getDetailDcTransferOrder(dcTransferOrder.getDcTransferOrderID(),"","","", PageRequest.of(0, 15));
    }

    private List<TransferDCTransferDetail> getRecordFromSuggtionStep2Extra(List<DcTransferDetailDTO> dcTransferDetailDTOList) {
        List<TransferDCTransferDetail> list = new ArrayList<>();
        dcTransferDetailDTOList.forEach(t -> {
            TransferDCTransferDetail transferDCTransferDetail = DcTransferMapper.INSTANCE.toDCTransferDetail(t);
            list.add(transferDCTransferDetail);
        });
        return list;
    }


    @Override
    @Transactional
    public DcTransferOrderDTO importTransferNoCard(MultipartFile file, int dcTransferOrderId) {
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findById(dcTransferOrderId).orElseThrow();
        dcTransferDetailRepository.updateDeleted(GlobalConstant.IS_DELETE,dcTransferOrderId);
        List<DcTransferDetailDTO> dcTransferDetailDTOList = readFileImportTransferNoCard(file, dcTransferOrder.getFromWarehouseID(),dcTransferOrder);
        dcTransferDetailService.saveListDcTransferDetail(dcTransferDetailDTOList, dcTransferOrderId);
        return null;
    }

    //BUG-C0425-0285
    //huydq - SSV - 24/04 -BEGIN
    @Override
    public DcTransferOrderDTO getDetailDcTransferOrder(int dcTransferOrderID, String name, String code, String tag, Pageable pageable) {
        var res = new DcTransferOrderDTO();
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findByDcTransferOrderID(dcTransferOrderID);
        log.info("getDetailDcTransferOrder: dcTransferOrder: {}", dcTransferOrder );
        if(dcTransferOrder == null) {
            res.setTransferDetailPage(new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 10), 0));
            return res;
        }
        ///  25/04/2025 Mkhai fix pentest ảnh hưởng BEGINNNNNNNN
        if( dcTransferOrder.getDeleted() == 1 && dcTransferOrder.getStatus() != 0 ) {
            res.setDcTransferOrderID(dcTransferOrder.getDcTransferOrderID());
            ///  25/04/2025 Mkhai fix pentest ảnh hưởng ENDDDDDDDDDDDDD
            res.setTransferType(dcTransferOrder.getTransferType());
            res.setTransferBase(dcTransferOrder.getTransferBase());
            res.setFromWarehouseID(dcTransferOrder.getFromWarehouseID());
            res.setPersonalizedCard(dcTransferOrder.getPersonalizedCard());
            res.setType(dcTransferOrder.getType());
            res.setError(dcTransferOrder.getError());
            res.setTransferDetailPage(new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 10), 0));
            return res;
        }

        //huydq - SSV - 24/04 - END
        Page<TransferDCTransferDetail> page;

        if (dcTransferOrder.getType() == 2 && dcTransferOrder.getPersonalizedCard()) {

            page = dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeleted(dcTransferOrder.getDcTransferOrderID(),name,code,tag, pageable);
        } else {
            page = dcTransferDetailRepository.findAllByDcTransferOrderID(dcTransferOrder.getDcTransferOrderID(),name,code,tag, pageable);
        }
        List<DcTransferDetailDTO> dcTransferDetailDTOList = new ArrayList<>();
        log.info("getDetailDcTransferOrder: page.stream().toList(): {}", page.stream().toList() );
        DcTransferDetailsV2DTO.getListNccRequest request = new DcTransferDetailsV2DTO.getListNccRequest();
        request.setWareHouseID(dcTransferOrder.getFromWarehouseID());
        var lstNCC = nativeQueryRepository.getListNccTheoKho(dcTransferOrder.getFromWarehouseID(), dcTransferOrder.getTransferBase());
        var lstIdNcc = lstNCC.stream()
                .filter(Objects::nonNull)
                .map(DCSupplierResponse::getSupplierID)
                .filter(Objects::nonNull).distinct()
                .toList();
        var lstHangHoaTheoNCC = dcTransferDetailService.getListHangHoaTheoNccVaKho(dcTransferOrder.getFromWarehouseID()
                ,lstIdNcc, dcTransferOrder.getTransferBase());
        var mappingHHByIdNcc = lstHangHoaTheoNCC.stream()
                .collect(Collectors.groupingBy(DCInventoryBySupplierResponse::getSupplierID));
        var hangHoaFull = nativeQueryRepository.getInventoryByWarehouseIdForCode(dcTransferOrder.getFromWarehouseID(),
                                                                                dcTransferOrder.getTransferBase());
        var commodityTypeCategory = disposalCommodityTypeCategoryRepository.findByLevelAndStatusAndDeleted(GlobalConstant.LEVEL_3,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,GlobalConstant.NOT_DELETE);
        var mappingCommodityByCode = commodityTypeCategory.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getCode()))
                .collect(Collectors.toMap(DisposalCommodityTypeCategory::getCode,e->e,(e1,e2)->e1));
        for (TransferDCTransferDetail dcTransferDetail : page.stream().toList()) {
            if(dcTransferDetail.getListCommondityConfigDetail() == null) {
                dcTransferDetail.setListCommondityConfigDetail("");
            }
            DcTransferDetailDTO transferDetailDTO = DcTransferMapper.INSTANCE.toDcTransferDetailDTO(dcTransferDetail);
            transferDetailDTO.setTransferOrderId(dcTransferDetail.getTransferOrderId());
            transferDetailDTO.setIgnore(dcTransferDetail.getDeleted());
            transferDetailDTO.setIsExportTransfer(dcTransferDetail.getIsExportTransfer());
            transferDetailDTO.setQuantity(dcTransferDetail.getInventoryQuantity());
            if (Strings.isNotBlank(transferDetailDTO.getCommodityCodeL2())) {
                var commodity = mappingCommodityByCode.get(transferDetailDTO.getCommodityCodeL2());
                if (Objects.nonNull(commodity)) {
                    transferDetailDTO.setNameCardPortal(commodity.getNameCardPortal());
                }
            }
            List<String> ids = new ArrayList<>();
            if(dcTransferDetail.getListMergeTransferOrderId() != null) {
                ids = List.of(dcTransferDetail.getListMergeTransferOrderId().split(","));
            }
            transferDetailDTO.setListMergeTransferOrderId(ids);
            if (Objects.isNull(dcTransferOrder.getPersonalizedCard()) || !dcTransferOrder.getPersonalizedCard()) {
                transferDetailDTO.setListNcc(lstNCC);
                if (Objects.nonNull(transferDetailDTO.getSupplierID())) {
                    var supplier = lstNCC.stream()
                            .filter(Objects::nonNull)
                            .filter(el-> transferDetailDTO.getSupplierID().equals(el.getSupplierID()))
                            .toList();
                    if (CollectionUtils.isNotEmpty(supplier)) {
                        transferDetailDTO.setSupplierName(supplier.getFirst().getSupplierName());
                        transferDetailDTO.setListcommodityNameL2(mappingHHByIdNcc.get(transferDetailDTO.getSupplierID()));
                    }
                }
            }
            if (CollectionUtils.isEmpty(transferDetailDTO.getListcommodityNameL2())) {
                transferDetailDTO.setListcommodityNameL2(hangHoaFull);
            }
            dcTransferDetailDTOList.add(transferDetailDTO);
        }
        DcTransferOrderDTO dcTransferOrderDTO = DcTransferMapper.INSTANCE.toDcTransferOrderDTO(dcTransferOrder);
        Utils.normalizeNullString(dcTransferOrderDTO);
        dcTransferOrderDTO.setTransferBase(dcTransferOrder.getTransferBase());
        dcTransferOrderDTO.setTransferDetailPage(new PageImpl<>(dcTransferDetailDTOList, pageable, page.getTotalElements()));
        return dcTransferOrderDTO;
    }


    @Override
    public DcTransferOrderDTO searchDetailDcTransferOrder(int dcTransferOrderID, String text, Pageable pageable) {
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findById(dcTransferOrderID).orElseThrow();
        Page<TransferDCTransferDetail> page = dcTransferDetailRepository.findAllDetailsByIdTagAndNameAndCode(dcTransferOrder.getDcTransferOrderID(),text, pageable);
        List<DcTransferDetailDTO> res = new ArrayList<>();
        for (TransferDCTransferDetail dcTransferDetail : page.stream().toList()) {
            if(dcTransferDetail.getListCommondityConfigDetail() == null) {
                dcTransferDetail.setListCommondityConfigDetail("");
            }
            DcTransferDetailDTO transferDetailDTO = DcTransferMapper.INSTANCE.toDcTransferDetailDTO(dcTransferDetail);
            res.add(transferDetailDTO);
        }

        DcTransferOrderDTO dcTransferOrderDTO = DcTransferMapper.INSTANCE.toDcTransferOrderDTO(dcTransferOrder);
        dcTransferOrderDTO.setTransferDetailPage(new PageImpl<>(res, pageable, page.getTotalElements()));
        return dcTransferOrderDTO;
    }


    @Override
    @Transactional
    public DcTransferOrderDTO saveTransferOrderDraft(DcTransferOrderDTO dcTransferOrderDTO) {
        List<DcTransferDetailDTO> lstDieuChuyenXuatDung = new ArrayList<>();
        if (GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(dcTransferOrderDTO.getTransferBase())
            || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrderDTO.getTransferBase())) {
            if ((Objects.nonNull(dcTransferOrderDTO.getPersonalizedCard()) && dcTransferOrderDTO.getPersonalizedCard())
                || GlobalConstant.DIEU_CHUYEN_TAO_TU_DE_NGHI== dcTransferOrderDTO.getType()
                || GlobalConstant.COMMON_CODE_DC_NGOAI_DON_VI.equalsIgnoreCase(dcTransferOrderDTO.getTransferType())) {
                throw new ApplicationException("Điều chuyển phôi lỗi hỏng không hợp lệ");
            }
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(dcTransferOrderDTO.getTransferBase())) {
                List<DCInventoryTransferBaseErrorResponse> lstInventoryDCXuatDung = nativeQueryRepository
                        .getListHangHoaDieuChuyenXDPhoiLoiHongTheoKho(dcTransferOrderDTO.getFromWarehouseID());
                var warehouseLst = transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
                TransferWarehouse warehouseDefault = new TransferWarehouse();
                var donViDi = warehouseLst.stream()
                        .filter(el->el.getWarehouseId().equals(dcTransferOrderDTO.getFromWarehouseID()))
                        .findFirst().orElse(null);
                if (Objects.isNull(donViDi)) {
                    throw new ApplicationException("Không xác định được đơn vị đi trong hệ thống");
                } else {
                    var glCodeDonViDi = donViDi.getGlCode().split("\\.")[0];
                    warehouseDefault = warehouseLst.stream()
                            .filter(el-> !el.getWarehouseId().equals(donViDi.getWarehouseId()))
                            .filter(el-> Strings.isNotBlank(el.getGlCode()))
                            .filter(el-> el.getGlCode().toUpperCase().contains(glCodeDonViDi.toUpperCase()))
                            .findFirst().orElse(new TransferWarehouse());
                }
                for (var invetory : lstInventoryDCXuatDung) {
                    DcTransferDetailDTO detailDTO= new DcTransferDetailDTO();
                    if (Strings.isNotBlank(invetory.getInventoryIds())
                        && Strings.isNotBlank(invetory.getTotalRemainQuantityByInventoryIds())) {
                        var inventoryId = invetory.getInventoryIds().split(";");
                        var quantityRemain = invetory.getTotalRemainQuantityByInventoryIds().split(";");
                        StringBuilder inventoryIDStr = new StringBuilder();
                        for (int i=0;i<inventoryId.length; i++) {
                            if (Strings.isNotBlank(inventoryIDStr.toString())) {
                                inventoryIDStr.append(";");
                            }
                            inventoryIDStr.append(inventoryId[i].trim()).append(":").append(quantityRemain[i].trim());
                        }
                        detailDTO.setInventoryIDStr(inventoryIDStr.toString());
                    }
                    detailDTO.setCommodityCodeL2(invetory.getCommodityCodeL2());
                    detailDTO.setCommodityNameL2(invetory.getCommodityNameL2());
                    detailDTO.setSupplierID(invetory.getSupplierID());
                    detailDTO.setSupplierName(invetory.getSupplierName());
                    detailDTO.setDcQuantityTransfer(Math.toIntExact(invetory.getTotalRemainQuantity()));
                    detailDTO.setQuantity(Math.toIntExact(invetory.getTotalRemainQuantity()));
                    detailDTO.setTransferBaseError(invetory.getTransferBaseError());
                    detailDTO.setTotalFee(invetory.getTotalFee());
                    detailDTO.setToWarehouseID(warehouseDefault.getWarehouseId());
                    detailDTO.setIsExportTransfer(null);
                    lstDieuChuyenXuatDung.add(detailDTO);
                }
            }
        }
        return saveDcTransfer(dcTransferOrderDTO, lstDieuChuyenXuatDung, GlobalConstant.IS_DELETE);
    }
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
    public void submitTransferOrder(Integer id) {
        // đổi trạng thái delete trong order = 0
        dcTransferOrderRepository.findById(id).ifPresent(dcTransferOrder -> {
            if (dcTransferOrder.getDeleted() == GlobalConstant.IS_DELETE) {
                dcTransferOrder.setDeleted(GlobalConstant.NOT_DELETE);
                ///  25/04/2025 Mkhai fix pentest ảnh hưởng BEGINNNNNNNN
                dcTransferOrder.setStatus(GlobalConstant.STATUS_TAO_MOI);
                ///  25/04/2025 Mkhai fix pentest ảnh hưởng ENDDDDDDDDDDDDDD
                dcTransferOrderRepository.save(dcTransferOrder);
            }
        });
    }

    @Override
    public Page<DcTransferOrderDTO> getAllDcTransferOrder(DcTransferOrderDTO.Request request, Pageable pageable) {
        if (Objects.nonNull(request.getIsExportUsing()) && request.getIsExportUsing()) {
            var excludedTransferOrderIDs = dcTransferOrderRepository.findExcludedTransferOrderIDs();/// CR_060
            /// CR_061 - BEGIN
            /// CR_061 - cập nhật cả 2 repos dưới
            List<Integer> excludedIdsToWarehouse = null;
            if (Objects.nonNull(request.getToWarehouseId())) {
                excludedIdsToWarehouse = dcTransferOrderRepository
                        .findTransferOrderIDsByToWarehouseId(request.getToWarehouseId());
            }
            return dcTransferOrderRepository.searchDcTransferForExportUsing(request, excludedTransferOrderIDs,
                    excludedIdsToWarehouse,
                    pageable);
            /// CR_061 - END
        }
        return dcTransferOrderRepository.searchForDcTransfer(request, pageable);
    }

    @Override
    @Transactional
    public DcTransferOrderDTO saveSuggestion(int fromWarehouseId, String transferType, int type, boolean personalizedCard,
                                             List<Integer> transferOrderIds, String transferBase, Integer dcTransferOrderID,
                                             int isViewList, String transferorFullNameUser, String transferorPosition,
                                             String transfereeFullNameUser, String transfereePosition,
                                             String transferorFullNameUser2, String transferorPosition2,
                                             String transfereeFullNameUser2, String transfereePosition2,
                                             String requestForIssuanceUser, String createTableUser, String controlledByUser,
                                             String deptManagerOperationsSupportUser, String issuingPartyUser,
                                             String receivingPartyUser, String platformMerchantManagerUser,
                                             String executiveBoardDigitalOpsCardCenterUser) {
        List<TransferTransferOrder> transferOrders = transferOrderRepository.findByTransferOrderIdIn(transferOrderIds);
        if (GlobalConstant.COMMON_CODE_CM002_008.equalsIgnoreCase(transferBase)
                || GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
            throw new ApplicationException("Điều chuyển chọn từ đề nghị không thể điều chuyển phôi lỗi hỏng");
        }
        DcTransferOrderDTO dcTransferOrderDTO = new DcTransferOrderDTO();
//        if(dcTransferOrderID != null) {
//            return getDetailDcTransferOrder(dcTransferOrderID   ,"","","", PageRequest.of(0, 15));
//
//        }
        dcTransferOrderDTO.setFromWarehouseID(fromWarehouseId);
        dcTransferOrderDTO.setTransferType(transferType);
        dcTransferOrderDTO.setType(type);
        dcTransferOrderDTO.setTransferBase(transferBase);
        dcTransferOrderDTO.setPersonalizedCard(personalizedCard);
        dcTransferOrderDTO.setTransferorFullNameUser(transferorFullNameUser);
        dcTransferOrderDTO.setTransferorPosition(transferorPosition);
        dcTransferOrderDTO.setTransfereeFullNameUser(transfereeFullNameUser);
        dcTransferOrderDTO.setTransfereePosition(transfereePosition);
        dcTransferOrderDTO.setTransferorFullNameUser2(transferorFullNameUser2);
        dcTransferOrderDTO.setTransferorPosition2(transferorPosition2);
        dcTransferOrderDTO.setTransfereeFullNameUser2(transfereeFullNameUser2);
        dcTransferOrderDTO.setTransfereePosition2(transfereePosition2);
        dcTransferOrderDTO.setRequestForIssuanceUser(requestForIssuanceUser);
        dcTransferOrderDTO.setCreateTableUser(createTableUser);
        dcTransferOrderDTO.setControlledByUser(controlledByUser);
        dcTransferOrderDTO.setDeptManagerOperationsSupportUser(deptManagerOperationsSupportUser);
        dcTransferOrderDTO.setIssuingPartyUser(issuingPartyUser);
        dcTransferOrderDTO.setReceivingPartyUser(receivingPartyUser);
        dcTransferOrderDTO.setPlatformMerchantManagerUser(platformMerchantManagerUser);
        dcTransferOrderDTO.setDCTransferOrdersCode(transferOrderIds.stream().filter(Objects::nonNull)
                .map(String::valueOf).collect(Collectors.joining(";")));// Dùng đề lưu id điều chuyển đã chọn vào DB
        dcTransferOrderDTO.setTransferOrderIds(transferOrderIds);// Dùng đề lưu id điều chuyển đã chọn vào DB
        dcTransferOrderDTO.setExecutiveBoardDigitalOpsCardCenterUser(executiveBoardDigitalOpsCardCenterUser);
        HashMap<Integer, Integer> inventoryMap = new HashMap<>();
        List<DcTransferDetailDTO> list = new ArrayList<>();
        List<DcTransferDetailDTO> errorList = new ArrayList<>();
        List<TransferInventory> lstInventories = inventoryRepository
                .findByWareHouseIDAndActiveAndDeletedOrderByCreatedDTGAsc(
                        fromWarehouseId,GlobalConstant.INVENTORY_ACTIVE, GlobalConstant.NOT_DELETE);
        Map<Long,Long> mappingCountTagWithInventory = new HashMap<>();
        if (CollectionUtils.isNotEmpty(lstInventories)) {
            var listInventoryPatition = ListUtils.partition(lstInventories.stream()
                    .filter(Objects::nonNull)
                    .map(TransferInventory::getInventoryId)
                    .distinct().filter(Objects::nonNull).toList(),500);
            var listCountTagWithInventory = listInventoryPatition.stream()
                    .flatMap(ids ->
                            nativeQueryRepository.countQuantityCardByListInventory(ids).stream())
                    .toList();
            mappingCountTagWithInventory = listCountTagWithInventory.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getInventoryId()))
                    .collect(Collectors.toMap(ResponseCustom::getInventoryId,ResponseCustom::getCountInventory,(e1,e2)->e1));
        }
        for (TransferTransferOrder transferTransferOrder : transferOrders) {
            int toWarehouseId = transferTransferOrder.getToWarehouseId();
            List<TransferTransferDetail> transferDetails = transferDetailRepository.findByTransferOrderIdAndDeleted(transferTransferOrder.getTransferOrderId(),GlobalConstant.NOT_DELETE);
            for (TransferTransferDetail transferTransferDetail : transferDetails) {
                String codeL2 = transferTransferDetail.getCode();
                int amount = transferTransferDetail.getQuantityOrder();
                log.info("inventory.amountamount(): {}", amount);
                log.info("inventory.codeL2codeL2(): {}", codeL2);
                log.info("inventory.fromWarehouseIdfromWarehouseId(): {}", fromWarehouseId);

//                List<TransferInventory> inventories = inventoryRepository.findByCommodityCodeL2AndWareHouseIDAndActiveOrderByCreatedDTGAsc(codeL2, fromWarehouseId,GlobalConstant.INVENTORY_ACTIVE);
                List<TransferInventory> inventories = lstInventories.stream()
                        .filter(Objects::nonNull)
                        .filter(el->((Objects.nonNull(el.getQuantity())?el.getQuantity():BigDecimal.ZERO.intValue())
                            -(Objects.nonNull(el.getExportQuantity())?el.getExportQuantity():BigDecimal.ZERO.intValue()))>0)
                        .filter(el-> Strings.isNotBlank(el.getCommodityCodeL2()) && el.getCommodityCodeL2().trim().equalsIgnoreCase(codeL2.trim()))
                        .toList();

                List<TransferInventoryDTO> inventoryList = DcTransferMapper.INSTANCE.listInventoryToListInventoryDTO(inventories);
                log.info("inventory.inventoryList(): {}", inventories);
                log.info("inventory.inventoryListSIZE(): {}", inventories.size());
                var quantityByCode = inventoryList.stream()
                        .filter(Objects::nonNull)
                        .map(TransferInventoryDTO::getQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                var exportQuantityByCode = inventoryList.stream()
                        .filter(Objects::nonNull)
                        .map(TransferInventoryDTO::getExportQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                if (inventoryList.isEmpty()) {
//                    throw new ApplicationException("Mã hàng hóa không tồn tại trong kho: ", codeL2);
                    DcTransferDetailDTO dto = new DcTransferDetailDTO();
                    dto.setToWarehouseID(toWarehouseId);
                    dto.setToWarehouseName(transferTransferOrder.getToOrganization());
                    dto.setCommodityCodeL2(codeL2);
                    dto.setCommodityNameL2(transferTransferDetail.getName());
                    dto.setTransferDetailsID(transferTransferDetail.getTransferDetailsId());
                    dto.setTransferOrderId(transferTransferDetail.getTransferOrderId());
                    dto.setTag(transferTransferDetail.getTempTag());
                    dto.setLocation(transferTransferDetail.getLocation());
                    dto.setCodeIssuingUnits(transferTransferDetail.getCodeIssuingUnits());
                    dto.setDcQuantityTransfer(amount);
                    dto.setMsgErrorSuggestion("Không có hàng hóa trong kho");
                    errorList.add(dto);
                    log.error("Không có hàng hóa trong kho");
                    log.info("inventory.errorList(): {}", errorList);


                } else {
                    if (personalizedCard) {
                        for (TransferInventoryDTO inventory : inventoryList) {
                            if (inventoryMap.containsKey(inventory.getInventoryId())) {
                                // Cập nhật Quantity với giá trị từ inventoryMap
                                inventory.setQuantity(inventoryMap.get(inventory.getInventoryId()));
                            }
                        }
                        ;
                        log.info("Chay vào eleseeeeeee(): {}", inventories);


                        for (int k = 0; k < inventoryList.size(); k++) {
                            if (amount <= 0) break;
                            log.info("inventory.k indexxxx(): {}", k);

                            TransferInventoryDTO inventory = inventoryList.get(k);
                            int countTag = 0;
                            var countDto = mappingCountTagWithInventory.get(inventory.getInventoryId().longValue());
                            if (Objects.nonNull(countDto)) {
                                countTag = countDto.intValue();
                            }
                            DcTransferDetailDTO dto = new DcTransferDetailDTO();
                            log.info("DCTRANSFERORDERSERVICEIMPL countTag: {}", countTag);
                            log.info("inventory.getExportQuantity(): {}", inventory.getExportQuantity());
                            log.info("inventory.getQuantity(): {}", inventory.getQuantity());
                            log.info("amount: {}", amount);

                            if (k == inventoryList.size() - 1) {
                                if (amount > inventory.getQuantity() - inventory.getExportQuantity() - countTag) {
                                    dto.setDcQuantityTransfer(0);
                                    dto.setMsgErrorSuggestion("Số lượng điều chuyển vượt quá số lượng tồn kho");
                                    dto.setCommodityNameL2(inventory.getCommodityNameL2());
                                    dto.setCommodityCodeL2(inventory.getCommodityCodeL2());
                                    errorList.add(dto);
                                } else {
                                    dto.setDcQuantityTransfer((int) amount);
                                    inventoryMap.put(inventory.getInventoryId(), inventory.getQuantity() - amount);
                                }

                                amount = 0;
                            } else {
                                dto.setDcQuantityTransfer((int) Math.min(amount, inventory.getQuantity() - (inventory.getExportQuantity() == null ? 0 : inventory.getExportQuantity()) - countTag));
                                amount -= dto.getDcQuantityTransfer() < 0 ? 0 : dto.getDcQuantityTransfer();
                                inventoryMap.put(inventory.getInventoryId(), inventory.getQuantity() - dto.getDcQuantityTransfer() - countTag);
                            }
                            if (inventory.getQuantity() - inventory.getExportQuantity() - countTag <= 0) {
                                inventoryMap.put(inventory.getInventoryId(), inventory.getExportQuantity() + countTag);
                                continue;
                            }
                            log.info("DTOOOOOO.getMsgErrorSuggestion : {}", dto.getMsgErrorSuggestion());

                            dto.setToWarehouseID(toWarehouseId);
                            dto.setToWarehouseName(transferTransferOrder.getToOrganization());
                            dto.setCommodityCodeL2(codeL2);
                            dto.setCommodityNameL2(inventory.getCommodityNameL2());
                                dto.setInventoryID(inventory.getInventoryId());
                            dto.setTransferDetailsID(transferTransferDetail.getTransferDetailsId());
                            dto.setTransferOrderId(transferTransferDetail.getTransferOrderId());
                            dto.setLocation(transferTransferDetail.getLocation());
                            dto.setTag(transferTransferDetail.getTempTag());
                            dto.setTransferOrderId(transferTransferOrder.getTransferOrderId());
//                        dto.setTransferOrderId(transferTransferDetail.getTransferOrderId());
                            dto.setCodeIssuingUnits(transferTransferDetail.getCodeIssuingUnits());
                            dto.setQuantity(inventory.getQuantity() - inventory.getExportQuantity());

                            if (dto.getMsgErrorSuggestion() != null) {
                                errorList.add(dto);
                            } else {
                                list.add(dto);
                            }
                        }
                    } else {
                        TransferInventoryDTO inventory = inventoryList.get(0);
                        DcTransferDetailDTO dto = new DcTransferDetailDTO();
                        if (amount > quantityByCode - exportQuantityByCode) {
                            dto.setDcQuantityTransfer(0);
                            dto.setMsgErrorSuggestion("Số lượng điều chuyển vượt quá số lượng tồn kho");
                            dto.setCommodityNameL2(inventory.getCommodityNameL2());
                            dto.setCommodityCodeL2(inventory.getCommodityCodeL2());
                            errorList.add(dto);
                        }
                        String inventoryIDStr = "";
                        var quantityRemain = amount;
                        BigDecimal totalFee = BigDecimal.ZERO;
                        for (var inv : inventoryList) {
                            if (quantityRemain > 0) {
                                var quantityInventory = ((Objects.nonNull(inv.getQuantity()) ? inv.getQuantity() : 0)
                                        - (Objects.nonNull(inv.getExportQuantity()) ? inv.getExportQuantity() : 0));
                                if (quantityRemain <= quantityInventory) {
                                    inventoryIDStr += inv.getInventoryId() + ":" + quantityRemain;
                                    totalFee = totalFee.add(BigDecimal.valueOf(quantityRemain)
                                            .multiply(inventory.getUnitPrice()));
                                    quantityRemain = 0;
                                } else {
                                    inventoryIDStr += inv.getInventoryId() + ":" + quantityInventory + ";";
                                    totalFee = totalFee.add(BigDecimal.valueOf(quantityInventory)
                                            .multiply(inventory.getUnitPrice()));
                                    quantityRemain = quantityRemain - quantityInventory;
                                }
                            } else {
                                break;
                            }
                        }
                        dto.setDcQuantityTransfer( amount);
                        dto.setCommodityCodeL2(codeL2);
                        dto.setCommodityNameL2(inventory.getCommodityNameL2());
                        dto.setTotalFee(totalFee);
                        dto.setInventoryID(null);
                        dto.setInventoryIDStr(inventoryIDStr);
                        dto.setQuantity(quantityByCode - exportQuantityByCode);
                        dto.setTransferDetailsID(transferTransferDetail.getTransferDetailsId());
                        dto.setTransferOrderId(transferTransferDetail.getTransferOrderId());
                        dto.setCreatedDTG(LocalDateTime.now());
                        dto.setToWarehouseID(toWarehouseId);
                        dto.setToWarehouseName(transferTransferOrder.getToOrganization());
                        list.add(dto);
                    }
                }
            }
        }
        log.info("DCTRANSFERORDERSERVICEIMPL listt: {}", list);
        log.info("DCTRANSFERORDERSERVICEIMPL isViewList {}: ", isViewList);

        DcTransferOrderDTO dto;
        if(isViewList == 1) {
            dto = getListDcTransfer(dcTransferOrderDTO, list);

        } else {
            dto = saveDcTransfer(dcTransferOrderDTO, list, GlobalConstant.IS_DELETE);

        }
        dto.setTransferDetailsError(errorList);
        return dto;
    }

    //BUG-C0425-0280
    //huydq - SSV - 24/04 - begin
    @Override
    @Transactional
    public void deleteTransferOrder(Integer id) {
        TransferDCTransferOrder dcTransferOrder = dcTransferOrderRepository.findByDcTransferOrderIDAndDeleted(id, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu điều chuyển với ID: " + id));

        if (dcTransferOrder.getStatus() != 1) {
            throw new ApplicationException("Phiếu điều chuyển có trạng thái không được phép xóa: " + dcTransferOrder.getStatus());
        }

        dcTransferOrder.setDeleted(1);
        dcTransferOrderRepository.save(dcTransferOrder);
    }
    //huydq - SSV - 24/04 - end

    @Override
    public byte[] exportExcelDcTransfer(DcTransferOrderDTO.Request request) {
        log.info("Begin export excel DCTransferOrder list with searchText: {}", request.getTextSearch());
        System.setProperty("java.awt.headless", "true");
        try (Workbook workbook = new XSSFWorkbook()) {
            Pageable pageable = Pageable.unpaged();
            List<DcTransferOrderDTO> responses = getAllDcTransferOrder(request, pageable).getContent();
            Sheet sheet = workbook.createSheet("DANH SÁCH ĐIỀU CHUYỂN");

            CellStyle headerStyle = ExcelUtils.headerCellStyle(workbook);

            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "STT",
                    "Số điều chuyển",
                    "Kho đi",
                    "Loại điều chuyển",
                    "Ngày tạo",
                    "Người tạo",
                    "Trạng thái"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
                int maxWidth = 30 * 256;
                if (sheet.getColumnWidth(i) > maxWidth) {
                    sheet.setColumnWidth(i, maxWidth);
                }
            }
            CellStyle cellStyle = ExcelUtils.normalCellStyle(workbook);
            int rowIndex = 1;
            int rowNum = 0;
            for (DcTransferOrderDTO rowData : responses) {
                Row row = sheet.createRow(rowIndex++);
                rowNum++;
                Object[] cellValues = {
                        rowNum,
                        rowData.getCode() != null ? rowData.getCode() : "",
                        rowData.getFromWarehouseName() != null ? rowData.getFromWarehouseName() : "",
                        rowData.getTransferType() != null ? rowData.getTransferType() : "",
                        rowData.getCreatedDTG() != null ? dateToString(rowData.getCreatedDTG()) : "",
                        rowData.getCreatedBy() != null ? rowData.getCreatedBy() : "",
                        rowData.getStatus() != null ? rowData.getStatus() : "",
                };
                ExcelUtils.populateRow(row, cellValues, cellStyle);

            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error while exporting excel: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Transactional
    @Override
    public void approvalDcTransfer(int dcTransferOrderId, BaseMoRequest baseMoRequest) {
        dcTransferOrderRepository.findById(Integer.parseInt(String.valueOf(dcTransferOrderId))).orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu điều chuyển"));
        List<TransferDCTransferDetail> dcTransferDetailList= dcTransferDetailRepository.findAllByDcTransferOrderIDAndDeletedOrderByCreatedDTGDesc(dcTransferOrderId,GlobalConstant.NOT_DELETE);

        Map<Integer, Integer> mapInventory = dcTransferDetailList.stream()
                .collect(Collectors.toMap(
                        TransferDCTransferDetail::getInventoryID,
                        TransferDCTransferDetail::getDcQuantityTransfer,
                        Integer::sum
                ));
        mapInventory.forEach((inventoryId,quantityTransfer)->{
            TransferInventory inventory = transferInventoryRepository.findById(inventoryId).orElseThrow(
                    () -> new ApplicationException("Không tìm thấy hàng hóa trong kho")
            );
            if (quantityTransfer> inventory.getQuantity()-inventory.getExportQuantity()){
                throw new ApplicationException("Số lượng điều chuyển vượt quá số lượng tồn kho");
            }
        });






//        for (TransferDCTransferDetail dcTransferDetail : dcTransferDetailList) {
//          TransferInventory inventory = transferInventoryRepository.findById(dcTransferDetail.getInventoryID()).orElseThrow(
//                  () -> new ApplicationException("Không tìm thấy hàng hóa trong kho")
//          );
//          int quantity =   transferInventoryTagRepository.countQuantityCardBlank(dcTransferDetail.getInventoryID());
//          if (!dcTransferOrder.getPersonalizedCard() && quantity < mapInventory.get(dcTransferDetail.getInventoryID())){
//              throw new ApplicationException("Trong kho không đủ số lượng thẻ trống");
//          }
//
//          inventory.setExportQuantity(inventory.getExportQuantity()+dcTransferDetail.getDcQuantityTransfer());
//
//
//          if (dcTransferDetail.getTransferDetailsID() != null) {
//             TransferTransferDetail transferDetail= transferDetailRepository.findById(dcTransferDetail.getTransferDetailsID()).orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
//             transferDetail.setQuantityTransfer(transferDetail.getQuantityTransfer()+dcTransferDetail.getDcQuantityTransfer());
//
//          }
//
//          int newInventoryId;
//
//                if (!savedInventoryIds.containsKey(dcTransferDetail.getInventoryID())) {
//
//                    TransferInventory newInventory = new TransferInventory();
//                    newInventory.setWareHouseID(dcTransferDetail.getToWarehouseID());
//                    newInventory.setCommodityTypeCategoryID(inventory.getCommodityTypeCategoryID());
//                    newInventory.setQuantity(mapInventory.get(dcTransferDetail.getInventoryID()));
//                    newInventory.setCommodityCodeL2(inventory.getCommodityCodeL2());
//                    newInventory.setUnitPrice(inventory.getUnitPrice());
//                    newInventory.setInventoryParentId(inventory.getInventoryParentId());
//                    newInventory.setActive(0);
//                    newInventory.setDeleted(0);
//                    newInventory.setExportQuantity(0);
//                    transferInventoryRepository.save(newInventory);
//                    newInventoryId=newInventory.getInventoryId();
//                    savedInventoryIds.put(dcTransferDetail.getInventoryID(),newInventoryId);
//                }else {
//
//                    newInventoryId = savedInventoryIds.get(dcTransferDetail.getInventoryID());
//                }
//
//            dcTransferDetail.setToInventoryID(newInventoryId);
//
//          if (dcTransferDetail.getTag() != null) {
//              // lưu tag: nếu không tồn tại và còn tồn kho thì thêm mới, nếu tồn tại trong kho thì sửa kho
//              Optional<TransferInventoryTag> tagOptional = transferInventoryTagRepository.findByTagAndDeleted(dcTransferDetail.getTag(),GlobalConstant.NOT_DELETE);
//              if (tagOptional.isPresent() ) {
//                  // nếu tồn tại, kiểm tra tag có trong kho không
//                  TransferInventoryTag tag = tagOptional.get();
//                  boolean isExistWarehouse =  transferInventoryTagRepository.checkExistTagWarehouse(tag.getTag(),dcTransferOrder.getFromWarehouseID());
//                  if(!isExistWarehouse){
//                      throw new ApplicationException("ID thẻ đang ở kho khác");
//                  }
//                  if (!Objects.equals(tag.getStatus(), GlobalConstant.STATUS_TAG_ACTIVE)){
//                      throw new ApplicationException("ID thẻ này không được điều chuyển: "+tag.getTag());
//                  }
//                  tag.setInventoryId(newInventoryId);
//                  tag.setStatus(GlobalConstant.STATUS_TAG_INACTIVE);
//                  transferInventoryTagRepository.save(tag);
//              }else {
//                  // kiểm tra kho còn thẻ trống hay không
//                    if (quantity < 1){
//                        throw new ApplicationException("Trong kho không còn thẻ trống");
//                    }
//
//                  // tạo mới thẻ
//                  TransferInventoryTag tag = new TransferInventoryTag();
//                      tag.setTag(dcTransferDetail.getTag());
//                      tag.setDeleted(GlobalConstant.NOT_DELETE);
//                      tag.setInventoryId(newInventoryId);
//                      tag.setStatus(GlobalConstant.STATUS_TAG_INACTIVE);
//                  transferInventoryTagRepository.save(tag);
//
//              }
//              }
//          }

//        if (Objects.nonNull(baseMoRequest)) {
//            if (Objects.nonNull(baseMoRequest.getExRequest())) {
//                baseMoRequest.getExRequest().setRefId(NumberUtils.integerToLong(dcTransferOrderId));
//            }
//            if (Objects.nonNull(baseMoRequest.getMoRequest())) {
//                baseMoRequest.getMoRequest().setRefId(NumberUtils.integerToLong(dcTransferOrderId));
//            }
//            try {
//                approvalService.approveStart(baseMoRequest, ApprovalType.TRANSFER_RECEIPT.getRefType());
//            } catch (Exception e) {
//                log.error(e.getMessage(), e);
//            }
//        }

    }

    public String generateCode(String glCode) {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();
        String prefix = String.format("DC.%d.%02d.%s.", month, year, glCode);
        String maxCode = dcTransferOrderRepository.findMaxCodeByPrefix(prefix);
        int nextNumber;
        if (maxCode == null) {
            nextNumber = 1;
        } else {
            String last5Digits = maxCode.substring(maxCode.length() - 5);
            nextNumber = Integer.parseInt(last5Digits) + 1;
        }
        return prefix + String.format("%05d", nextNumber);
    }
    private String dateToString(LocalDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern( "dd-MM-yyyy HH:mm:ss ");
        return date.format(formatter);
    }









    @Override
    public Page<AttachmentDTO> getListFileTransferOrder(DcTransferOrderDTO.FileRequest request) {

        Page<AttachmentDTO> listFile = attachmentService.getAttachmentByRefId(3, request.getDcTransferOrderId(), request.getPage(), request.getSize());


        PageRequest pageRequest = PageRequest.of(request.getPage(), request.getSize());

        List<Object[]> listFileTransferOrderObject = dcTransferOrderRepository.findAttachmentNativeByRefIdIn(
                request.getTransferOrderIds(), pageRequest
        );
        List<WhAttachmentEntity> fileTuDeNghi = new ArrayList<>();
        if (Strings.isNotBlank(request.getCode())) {
            fileTuDeNghi = attachmentRepository.findAllByCodeAndDeleted(request.getCode(), GlobalConstant.NOT_DELETE);
        }


        List<AttachmentDTO> listFileTransferOrder = listFileTransferOrderObject.stream()
                .map(row -> AttachmentDTO.builder()
                        .attachmentId((Integer) row[0])
                        .admAttachmentId((Integer) row[1])
                        .refId((Integer) row[2])
//                        .type(row[3] != null ? AttachmentType.fromValueV2((Integer) row[3]) : null)
                        .type(AttachmentType.fromValueV2(AttachmentType.FROM_DE_NGHI.getValue()))
                        .fileName((String) row[4])
                        .fileNameECM((String) row[5])
                        .mimeType((String) row[6])
                        .status((Integer) row[7])
                        .createdBy((String) row[8])
                        .createdDTGUTC(toLocalDateTime(row[9]))
                        .build())
                .collect(Collectors.toList());

        List<AttachmentDTO> res = new ArrayList<>();

        if (listFile != null && listFile.getContent() != null) {
            res.addAll(listFile.getContent());
        }
        if (CollectionUtils.isNotEmpty(fileTuDeNghi)) {
            for (WhAttachmentEntity fileEntity : fileTuDeNghi) {
                if (res.stream().noneMatch(el->el.getAttachmentId().equals(fileEntity.getAttachmentId()))) {
                    AttachmentDTO dto = new AttachmentDTO();
                    dto.setAttachmentId(fileEntity.getAttachmentId());
                    dto.setAdmAttachmentId(fileEntity.getAdmAttachmentId());
                    dto.setRefId(fileEntity.getRefId());
                    dto.setType(AttachmentType.fromValueV2(AttachmentType.FROM_DE_NGHI.getValue()));
                    dto.setFileName(fileEntity.getFileName());
                    dto.setFileNameECM(fileEntity.getFileNameECM());
                    dto.setMimeType(fileEntity.getMimeType());
                    dto.setStatus(fileEntity.getStatus());
                    dto.setCreatedBy(fileEntity.getCreatedBy());
                    dto.setCreatedDTGUTC(fileEntity.getCreatedDTGUTC());
                    res.add(dto);
                }
            }

        }


        /// comment su golive thi mo comment ra
        res.addAll(listFileTransferOrder.stream()
                .filter(dto -> dto.getAttachmentId() != null &&
                        res.stream().noneMatch(existing ->
                                existing.getAttachmentId() != null &&
                                        existing.getAttachmentId().equals(dto.getAttachmentId())))
                .toList());


        return new PageImpl<>(res, pageRequest, res.size());
    }

    @Override
    public DcTransferOrderDTO updateFileInfoOrder(DcTransferOrderDTO dcTransferOrderDTO) {
        if (Objects.nonNull(dcTransferOrderDTO.getDcTransferOrderID())) {
            var dcTransferOrder = dcTransferOrderRepository
                    .findByDcTransferOrderID(dcTransferOrderDTO.getDcTransferOrderID());
            dcTransferOrder.setTransferorFullNameUser(dcTransferOrderDTO.getTransferorFullNameUser());
            dcTransferOrder.setTransferorPosition(dcTransferOrderDTO.getTransferorPosition());
            dcTransferOrder.setTransfereeFullNameUser(dcTransferOrderDTO.getTransfereeFullNameUser());
            dcTransferOrder.setTransfereePosition(dcTransferOrderDTO.getTransfereePosition());
            dcTransferOrder.setTransferorFullNameUser2(dcTransferOrderDTO.getTransferorFullNameUser2());
            dcTransferOrder.setTransferorPosition2(dcTransferOrderDTO.getTransferorPosition2());
            dcTransferOrder.setTransfereeFullNameUser2(dcTransferOrderDTO.getTransfereeFullNameUser2());
            dcTransferOrder.setTransfereePosition2(dcTransferOrderDTO.getTransfereePosition2());
            dcTransferOrder.setRequestForIssuanceUser(dcTransferOrderDTO.getRequestForIssuanceUser());
            dcTransferOrder.setCreateTableUser(dcTransferOrderDTO.getCreateTableUser());
            dcTransferOrder.setControlledByUser(dcTransferOrderDTO.getControlledByUser());
            dcTransferOrder.setDeptManagerOperationsSupportUser(dcTransferOrderDTO.getDeptManagerOperationsSupportUser());
            dcTransferOrder.setIssuingPartyUser(dcTransferOrderDTO.getIssuingPartyUser());
            dcTransferOrder.setReceivingPartyUser(dcTransferOrderDTO.getReceivingPartyUser());
            dcTransferOrder.setPlatformMerchantManagerUser(dcTransferOrderDTO.getPlatformMerchantManagerUser());
            dcTransferOrder.setExecutiveBoardDigitalOpsCardCenterUser(dcTransferOrderDTO.getExecutiveBoardDigitalOpsCardCenterUser());
            dcTransferOrderRepository.save(dcTransferOrder);
        }
        return dcTransferOrderDTO;
    }

    private LocalDateTime toLocalDateTime(Object obj) {
        if (obj instanceof Timestamp ts) {
            return ts.toLocalDateTime();
        } else if (obj instanceof LocalDateTime ldt) {
            return ldt;
        }
        return null;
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
}
