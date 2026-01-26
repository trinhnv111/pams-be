package com.smart.inventory.services.impl;

import com.smart.client.utils.*;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.rest_client.PamsCommonClient;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.rest_client.model.response.OrganizationResponse;
import com.smart.common.utils.UserUtils;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.inventory.dto.response.ExportWarehouseInventoryResponseV2;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryAPI;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.MDC;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.constants.Constant;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.utils.FileSevices;
import com.smart.inventory.dto.ReportInfoDto;
import com.smart.inventory.dto.excel.ExcelSheetDataDto;
import com.smart.inventory.dto.request.ConditionExportInventory;
import com.smart.inventory.dto.request.SearchWhInventoryFileRequest;
import com.smart.inventory.dto.request.UploadInventoryFileRequest;
import com.smart.inventory.dto.response.ExportWarehouseInventoryResponse;
import com.smart.inventory.entity.WhInventoryFiles;
import com.smart.inventory.mapper.WhInventoryFileMapper;
import com.smart.inventory.repositories.WhInventoryFilesRepository;
import com.smart.inventory.services.FileStorageService;
import com.smart.inventory.services.WhInventoryFileService;
import com.smart.inventory.utils.ApachePoiExcelUtils;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.entity.WhCommodityTypeCategoryEntity;
import com.smart.warehouse.entity.WhWarehouseEntity;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.AttachmentRepository;
import com.smart.warehouse.repository.CommodityTypeCategoryRepository;
import com.smart.warehouse.repository.WarehouseRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhInventoryFileServiceImpl implements WhInventoryFileService {

    private final WhInventoryFilesRepository whInventoryFilesRepository;
    private final WhInventoryFileMapper whInventoryFileMapper;
    private final FileStorageService fileStorageService;
    private final WarehouseRepository warehouseRepository;
    private final CommodityTypeCategoryRepository commodityTypeCategoryRepository;
    private final FileSevices fileSevices;
    private final AttachmentRepository attachmentRepository;
    private final PamsCommonClient pamsCommonClient;
    private final UserUtils userUtils;     //huydq - SSV - 21/05
    private final PamsInventoryCommonClient pamsInventoryCommonClient;
    private static final String DETAILS = "details";
    private static final String DETAILS2 = "details2";

    private static final String TEMPLATE = "Template";
    private static final String TEMPLATE2 = "Template2";
    private static final String RESULT = "Result";
    private static final String RESULT2 = "Result2";
    private static final String PREPARE_LEVEL_OF_SIGNATURES = "prepare-level-of-signatures";
    private static final String PREPARE_CONTENT = "prepare-content";
    private static final String LEVEL_OF_SIGNATURES = "level-of-signatures";
    private static final String CONTENT = "content";

    @Override
    public Object save(UploadInventoryFileRequest request, MultipartFile file) {
        log.info("Save inventory file");
        if (file == null || file.isEmpty()) {
            throw new ApplicationException("Bạn cần tải file kiểm kê lên");
        }
        Integer code = Constant.InventoryFileType.findByType(request.getType()).getRefType();

        WhWarehouseEntity warehouse = warehouseRepository.findById(request.getWarehouseId()).orElseThrow(() -> new ApplicationException(String.format("Warehouse with id %s not found", request.getWarehouseId())));
        request.setWarehouseCode(warehouse.getCode());
        request.setWarehouseName(warehouse.getName());

        WhInventoryFiles entity = whInventoryFileMapper.toEntity(request);
        entity.setCode(code.toString());
        entity.setStatus(Constant.InventoryFileStatus.NEW.getId());

        WhInventoryFiles inventoryFiles = whInventoryFilesRepository.save(entity);

        AttachmentRequest attachmentRequest = AttachmentRequest.builder()
                .refId((long) inventoryFiles.getId())
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(file)
                .build();

        fileSevices.saveAttachment(code.toString(), null, (long) code, Status.CREATED, attachmentRequest);

        return inventoryFiles;
    }

    @Override
    public Object search(SearchWhInventoryFileRequest request) {
        log.info("Search inventory file");
        return whInventoryFilesRepository.search(request);
    }

    @Override
    public ResponseEntity<byte[]> export(ConditionExportInventory conditionExportInventory) throws IOException {
        log.info("Export inventory file");

        List<Integer> orgId = conditionExportInventory.getOrgId();
        Integer firstOrgId = (orgId != null && !orgId.isEmpty()) ? orgId.get(0) : null;
        List<Integer> warehouseId = conditionExportInventory.getWarehouseId();
        if (warehouseId == null && orgId == null)
            throw new ApplicationException("Dữ liệu không hợp lệ, vui lòng kiểm tra lại");

        try {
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
            } catch (Exception e) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
                log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON: {}", e.getMessage(), e);
            }
            List<ExportWarehouseInventoryResponse> content = whInventoryFilesRepository.exportWarehouseInventory(conditionExportInventory);
            List<ExportWarehouseInventoryResponse> content1 = whInventoryFilesRepository.exportWarehouseInventory1(conditionExportInventory);
            LocalDateTime dateNow = LocalDateTime.now() ;
            Map<Integer, CatCommodityTypeCategoryAPI> finalMapLstHhLevel = mapLstHhLevel1;
            if (CollectionUtils.isNotEmpty(content)) {
                content.forEach(el->{
                    if (Objects.nonNull(el.getParentId())
                        && Objects.nonNull(finalMapLstHhLevel.get(el.getParentId()))) {
                        el.setCommodityCategoryLevel1Code(finalMapLstHhLevel.get(el.getParentId()).getCode());
                        el.setCommodityCategoryLevel1Name(finalMapLstHhLevel.get(el.getParentId()).getName());
                    }
                });
            }
            if (CollectionUtils.isNotEmpty(content1)) {
                content1.forEach(el->{
                    if (Objects.nonNull(el.getParentId())
                            && Objects.nonNull(finalMapLstHhLevel.get(el.getParentId()))) {
                        el.setCommodityCategoryLevel1Code(finalMapLstHhLevel.get(el.getParentId()).getCode());
                        el.setCommodityCategoryLevel1Name(finalMapLstHhLevel.get(el.getParentId()).getName());
                    }
                });
            }

            if (Constant.InventoryFileType.KIEM_KE_KHO.getType().equals(conditionExportInventory.getType())) {
                if (warehouseId != null) {
                    return exportWarehouseInventory(content, dateNow, warehouseId, firstOrgId);
                } else {
                    return exportWarehouseInventory(content, dateNow, null, firstOrgId);
                }

            } else if (Constant.InventoryFileType.KIEM_KE_HO.getType().equals(conditionExportInventory.getType())) {
                return exportInventoryInHo(content1, dateNow);

            } else if (Constant.InventoryFileType.KIEM_KE_TUNG_LOAI.getType().equals(conditionExportInventory.getType())) {
                if (conditionExportInventory.getCommodityCode() == null || conditionExportInventory.getCommodityCode().isEmpty()
                        || conditionExportInventory.getCommodityCode().getFirst() == null
                        || conditionExportInventory.getCommodityCode().getFirst().trim().isEmpty()) {

                    throw new ApplicationException("Bạn cần chọn loại phôi");
                }
                String commodityCode = conditionExportInventory.getCommodityCode().getFirst();
                return exportInventoryTungLoai(content, dateNow, commodityCode, conditionExportInventory.getWarehouseId());
            }


        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        String excelPath = Constant.ExcelPath.EXPORT_WAREHOUSE_INVENTORY;
        String fileName = "export-inventory-warehouse.xlsx";
        if (Constant.InventoryFileType.KIEM_KE_HO.getType().equals(conditionExportInventory.getType())) {
            excelPath = Constant.ExcelPath.EXPORT_INVENTORY_IN_HO;
            fileName = "export-inventory-in-ho.xlsx";
        } else if (Constant.InventoryFileType.KIEM_KE_TUNG_LOAI.getType().equals(conditionExportInventory.getType())) {
            excelPath = Constant.ExcelPath.EXPORT_INVENTORY_TUNG_LOAI;
        }
        byte[] excelFile = ApachePoiExcelUtils.fillDataToTemplate(new ArrayList<>(), new Object(), excelPath, Boolean.FALSE, null, null);
        String exportFileName = new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_" + fileName;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + exportFileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelFile);
    }
    private String getNameOrganization(Integer id) {
        OrganizationResponse data = new OrganizationResponse();
        try {
            ResponseData<OrganizationResponse> res = pamsCommonClient.getOrgById("BAO-CAO-KIEM-KE-KHO-THE", id);

            if (res != null && res.getStatus() == 200 && res.getData() != null) {
                data = res.getData();
            } else {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Common Error");
                log.error("Lỗi khi lấy thông tin Organization");
            }
            return data.getName();
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Common Error");
            log.error("Pams_Common Error : " + e.getMessage());
            return "";
        }
    }

    @Override
    public ResponseEntity<byte[]> exportInventoryInCNOrPGD(ConditionExportInventory conditionExportInventory) {

        List<ExportWarehouseInventoryResponse> content = whInventoryFilesRepository.exportWarehouseInventory1(conditionExportInventory);

        List<ExportWarehouseInventoryResponse> result = conventContent(content);


        try {
            LocalDateTime dateNow = LocalDateTime.now();

            LocalDateTime dateNowPlus1 = dateNow.plusDays(1);

            String dateNowStr = String.format("ngày %s tháng %s năm %s", dateNow.getDayOfMonth(), dateNow.getMonthValue(), dateNow.getYear());
            String dateNowPlus1Str = String.format("ngày %s tháng %s năm %s", dateNowPlus1.getDayOfMonth(), dateNowPlus1.getMonthValue(), dateNowPlus1.getYear());

            InputStream inputStream = new ClassPathResource(Constant.ExcelPath.EXPORT_INVENTORY_IN_CN_PGD).getInputStream();

            XWPFDocument document = new XWPFDocument(inputStream);

            // Danh sách biến cần thay thế
            Map<String, String> replacements = new HashMap<>();
            String organizationName = "";

            if(conditionExportInventory.getOrgId() != null){
                organizationName = getNameOrganization(conditionExportInventory.getOrgId().get(0));
            }
            replacements.put("organizationName", organizationName);
            replacements.put("dateNowPlus1", dateNowPlus1Str);
            replacements.put("dateNow", dateNowStr);

            // Thay thế biến trong đoạn văn
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                replaceText(paragraph, replacements);
            }

            replaceTextInHeaders(document, replacements);
            replaceTextInTables(document, replacements);
            replaceAndAddRows(document, result);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);
            document.close();

            String exportFileName = new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_" + "export-inventory-in-cn-pgd.docx";

            // Trả về file trong response
            byte[] byteArray = outputStream.toByteArray();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + exportFileName)
                    .body(byteArray);


        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Lỗi xuất file: " + e.getMessage()).getBytes());
        }
    }

    @Override
    public BaseResponseFile downloadAttachment(Long attachmentId) {
        WhAttachmentEntity attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
        byte[] fileBytes = fileSevices.downloadFileEcm(attachment.getAdmAttachmentId());
        return new BaseResponseFile(
                fileBytes,
                attachment.getFileName(),
                attachment.getMimeType());
    }

    public void replaceAndAddRows(XWPFDocument document, List<ExportWarehouseInventoryResponse> dataList) {
        for (XWPFTable table : document.getTables()) {
            List<XWPFTableRow> rows = table.getRows();
            if (rows.size() < 2) continue; // Đảm bảo có ít nhất 2 dòng (dòng tiêu đề + dòng mẫu)

            XWPFTableRow templateRow = rows.getLast(); // Lấy dòng cuối làm mẫu

            for (ExportWarehouseInventoryResponse exportWarehouseInventoryResponse : dataList) {
                XWPFTableRow newRow = table.createRow(); // Luôn tạo dòng mới
                copyRow(templateRow, newRow);
                replaceRowData(newRow, exportWarehouseInventoryResponse);
            }

            // Xóa dòng mẫu ban đầu (chỉ khi đã thêm xong)
            table.removeRow(rows.size() - (dataList.size() + 1));
        }
    }
    private String formatBigDecimal(BigDecimal number) {
        if (number == null) return "0";
        DecimalFormat df = number.stripTrailingZeros().scale() <= 0
                ? new DecimalFormat("#,###")
                : new DecimalFormat("#,##0.00");
        return df.format(number);
    }
    private void replaceRowData(XWPFTableRow row, ExportWarehouseInventoryResponse data) {
        replaceCellText(row.getCell(0), data.getCommodityCategoryLevel2Code()); // Cột 1
        replaceCellText(row.getCell(1), data.getCommodityCategoryLevel2Name()); // Cột 2
        replaceCellText(row.getCell(2), formatBigDecimal(BigDecimal.valueOf(data.getQuantity()))); // Cột 3
        }

    private void replaceCellText(XWPFTableCell cell, String newText) {
        if (cell != null) {
            // Xóa toàn bộ nội dung cũ
            cell.removeParagraph(0);

            // Tạo paragraph mới
            XWPFParagraph paragraph = cell.addParagraph();
            XWPFRun run = paragraph.createRun();

            run.setFontFamily("Times New Roman");
            run.setFontSize(11);
            run.setBold(false); // Không in đậm
            run.setColor("000000"); // Màu đen
            run.setText(newText);
        }
    }

    private void copyRow(XWPFTableRow sourceRow, XWPFTableRow targetRow) {
        for (int i = 0; i < sourceRow.getTableCells().size(); i++) {
            XWPFTableCell sourceCell = sourceRow.getCell(i);
            XWPFTableCell targetCell = targetRow.getCell(i);

            if (targetCell == null) {
                targetCell = targetRow.addNewTableCell();
            }

            targetCell.getCTTc().set(sourceCell.getCTTc().copy()); // Sao chép định dạng XML
        }
    }

    private void replaceText(XWPFParagraph paragraph, Map<String, String> replacements) {
        List<XWPFRun> runs = paragraph.getRuns();
        if (runs != null) {
            for (XWPFRun run : runs) {
                String text = run.getText(0);
                if (text != null) {
                    for (Map.Entry<String, String> entry : replacements.entrySet()) {
                        text = text.replace(entry.getKey(), entry.getValue());
                    }
                    run.setText(text, 0);
                }
            }
        }
    }

    private void replaceTextInHeaders(XWPFDocument document, Map<String, String> replacements) {
        for (XWPFHeader header : document.getHeaderList()) {
            // Duyệt qua tất cả paragraph trong header
            for (XWPFParagraph paragraph : header.getParagraphs()) {
                if (paragraph.getRuns().isEmpty()) {
                    // Nếu không có runs, lấy trực tiếp nội dung từ paragraph và thay thế
                    String text = paragraph.getText();
                    if (text != null) {
                        for (Map.Entry<String, String> entry : replacements.entrySet()) {
                            text = text.replace(entry.getKey(), entry.getValue());
                        }
                        setParagraphText(paragraph, text);
                    }
                } else {
                    replaceText(paragraph, replacements);
                }
            }

            // Xử lý bảng nếu header có chứa bảng
            for (XWPFTable table : header.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            replaceText(paragraph, replacements);
                        }
                    }
                }
            }
        }
    }

    private void setParagraphText(XWPFParagraph paragraph, String newText) {
        // Xóa tất cả các run cũ
        while (!paragraph.getRuns().isEmpty()) {
            paragraph.removeRun(0);
        }
        // Tạo run mới và đặt nội dung
        XWPFRun newRun = paragraph.createRun();
        newRun.setText(newText);
    }

    private void replaceTextInTables(XWPFDocument document, Map<String, String> replacements) {
        document.getTables().stream()
                .flatMap(table -> table.getRows().stream())
                .flatMap(row -> row.getTableCells().stream())
                .flatMap(cell -> cell.getParagraphs().stream())
                .forEach(paragraph -> replaceText(paragraph, replacements));
    }

    @Override
    public Object details(Integer id, Integer type) {
        log.info("Details inventory file");
        return whInventoryFilesRepository.findAttachmentById(id, type);
    }

    @Override
    public void uploadFile(MultipartFile file, Integer id) {
        log.info("Upload inventory file");
        WhInventoryFiles inventoryFiles = whInventoryFilesRepository.findById(id).orElseThrow(() -> new ApplicationException("inventory file not found"));

        AttachmentRequest attachmentRequest = AttachmentRequest.builder()
                .refId((long) id)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(file)
                .build();

        fileSevices.saveAttachment(inventoryFiles.getCode(), null, (long) ApprovalType.INVENTORY.getRefType(), Status.CREATED, attachmentRequest);
    }

    private ResponseEntity<byte[]> exportInventoryTungLoai(List<ExportWarehouseInventoryResponse> content, LocalDateTime dateNow, String commodityCode,
                                                           List<Integer> warehouseId) throws IOException {
//        List<ExcelSheetDataDto<ExportWarehouseInventoryResponse>> sheetDataList = new ArrayList<>();
        List<ExcelSheetDataDto<ExportWarehouseInventoryResponseV2.Response>> sheetDataList = new ArrayList<>();

        List<ExportWarehouseInventoryResponse> result = conventContentWithOrganization(content);

        /// format thành tiền dạng #,##
        DecimalFormat formatter = new DecimalFormat("#,###");
        List<ExportWarehouseInventoryResponseV2.Response> resultData = result
                .stream()
                .map(item -> new ExportWarehouseInventoryResponseV2.Response(
                        item.getStt(),
                        item.getCommodityCategoryLevel1Code(),
                        item.getCommodityCategoryLevel2Code(),
                        item.getCommodityCategoryLevel1Name(),
                        item.getCommodityCategoryLevel2Name(),
                        item.getUnit(),
                        item.getBqUnitPrice() != null ? formatter.format(item.getBqUnitPrice()) : null,
                        item.getQuantity(),
                        item.getAmount() != null ? formatter.format(item.getAmount()) : null,
                        item.getCommodityCategoryLevel0Code(),
                        item.getOrganizationId(),
                        item.getWarehouseCode(),
                        item.getWarehouseName(),
                        item.getCheckLead()
                ))
                .toList();

        String warehouseName = "";
        var listWarehouseId = ListUtils.partition(warehouseId, 500);
        var listWarehouse = listWarehouseId.stream()
                .flatMap(ids -> warehouseRepository.findByIdInAndDeletedIs(ids, GlobalConstant.NOT_DELETE).stream())
                .toList();
        warehouseName = String.join("; " , listWarehouse.stream()
                        .filter(Objects::nonNull)
                        .map(WhWarehouseEntity::getName)
                        .filter(Strings::isNotBlank).toList());


        WhCommodityTypeCategoryEntity commodityTypeCategory = commodityTypeCategoryRepository
                .findByCode(commodityCode).orElseThrow(() -> new ApplicationException("CommodityTypeCategory not found"));

        String dateNowStr = String.format("Ngày %s Tháng %s Năm %s", dateNow.getDayOfMonth(), dateNow.getMonth().getValue(), dateNow.getYear());

        Map<String, String> cellMapping = new HashMap<>();
        cellMapping.put("dateNow", "J5");
        cellMapping.put("commodityCode", "C7");
        cellMapping.put("commodityName", "C8");
        cellMapping.put("warehouseName", "C9");

        Map<String, Integer> columnMapping = new HashMap<>();
        columnMapping.put("stt", 1);
        columnMapping.put("warehouseCode", 2);
        columnMapping.put("warehouseName", 3);
        columnMapping.put("checkLead", 4);
        columnMapping.put("bqUnitPrice", 5);
        columnMapping.put("quantity", 6);
        columnMapping.put("amount", 7);
        columnMapping.put("note", 8);
        columnMapping.put("quantityActual", 9);
        columnMapping.put("quantityGap", 10);

        ReportInfoDto reportInfo = ReportInfoDto.builder().build();
        reportInfo.setWarehouseName(warehouseName);
        reportInfo.setDateNow(dateNowStr);
        reportInfo.setCommodityName(commodityTypeCategory.getName());
        reportInfo.setCommodityCode(commodityCode);

//        ExcelSheetDataDto<ExportWarehouseInventoryResponse> sheet1 = new ExcelSheetDataDto<>();
        ExcelSheetDataDto<ExportWarehouseInventoryResponseV2.Response> sheet1 = new ExcelSheetDataDto<>();
        sheet1.setSheetIndex(0);
        sheet1.setCellMapping(cellMapping);
        sheet1.setColumnMapping(columnMapping);
        sheet1.setDataList(resultData);
        sheet1.setStartRow(11);
        sheet1.setLastCol(10);
        sheetDataList.add(sheet1);

        String exportFileName = new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_" + "export-inventory-warehouse.xlsx";
        byte[] excelFile = ApachePoiExcelUtils.fillDataToTemplate(sheetDataList, reportInfo, Constant.ExcelPath.EXPORT_INVENTORY_TUNG_LOAI, Boolean.FALSE, null, null);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + exportFileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelFile);
    }

    private ResponseEntity<byte[]> exportInventoryInHo(List<ExportWarehouseInventoryResponse> content, LocalDateTime dateNow) throws IOException {
        List<ExcelSheetDataDto<ExportWarehouseInventoryResponse>> sheetDataList = new ArrayList<>();
        /// Tên người trình B-14
        String username = Utils.getUserName();
        AdmEmpDTO admEmployeeDetailsDTO = userUtils.getUser(username);
        String fullName = Optional.ofNullable(admEmployeeDetailsDTO)
                .map(AdmEmpDTO::getFullName)
                .filter(StringUtils::isNotEmpty)
                .orElse("Lỗi khi lấy từ api admin");
        LocalDateTime dateFeature = dateNow.plusDays(1);
        List<ExportWarehouseInventoryResponse> preConvert = content
                .stream()
                .filter(c -> c.getCommodityCategoryLevel2Code() != null)
                .filter(c -> {
                    String code = c.getCommodityCategoryLevel2Code();
                    return code.startsWith(Constant.CategoryInventoryInHo.SHEET1_1.getId())
                            || code.startsWith(Constant.CategoryInventoryInHo.SHEET1_2.getId());
                })
                .toList();

        List<ExportWarehouseInventoryResponse> preConvert2 = content
                .stream()
                .filter(c -> c.getCommodityCategoryLevel2Code() != null)
                .filter(c -> {
                    String code = c.getCommodityCategoryLevel2Code();
                    return code.startsWith(Constant.CategoryInventoryInHo.SHEET2.getId());
                })
                .toList();
        List<ExportWarehouseInventoryResponse> resultSheet1 = conventContent(preConvert);
        List<ExportWarehouseInventoryResponse> resultSheet2 = conventContent(preConvert2);

        String s = "Hôm nay, %s tại Hội sở Ngân hàng Quân Đội chúng tôi gồm có:"; //A10 - A8
        String s2 = "Chúng tôi thực hiện kiểm kê phôi thẻ còn tồn tại kho TTVHST tính đến %s, kết quả như sau:"; //A16 - A14
        String dateFeatureStr = String.format("ngày %s tháng %s năm %s", dateFeature.getDayOfMonth(), dateFeature.getMonth().getValue(), dateFeature.getYear());
        String dateNowStr = String.format("%s/%s/%s", dateNow.getDayOfMonth(), dateFeature.getMonth().getValue(), dateFeature.getYear());
        String date = DateUtils.convertDateToStringFormat(new Date(),DateUtils.FORMAT_DATE_DD_MM_YYYY);
        Map<String, String> cellMappingSheet1 = new HashMap<>();
        cellMappingSheet1.put("dateNow", "A8");
        cellMappingSheet1.put("dateFeature", "A12");
        cellMappingSheet1.put("userName", "C9");
        cellMappingSheet1.put("currentTime", "C10");

        Map<String, String> cellMappingSheet2 = new HashMap<>();
        cellMappingSheet2.put("dateNow", "A7");
        cellMappingSheet2.put("dateFeature", "A11");
        cellMappingSheet2.put("userName", "C8");
        cellMappingSheet2.put("currentTime", "C9");

        ReportInfoDto reportInfo = ReportInfoDto.builder().build();
        reportInfo.setDateNow(String.format(s, dateNowStr));
        reportInfo.setDateFeature(String.format(s2, dateFeatureStr));
        reportInfo.setUserName(fullName);
        reportInfo.setCurrentTime(date);

        Map<String, Integer> columnMapping = new HashMap<>();
        columnMapping.put("stt", 0);
        columnMapping.put("commodityCategoryLevel2Code", 1);
        columnMapping.put("commodityCategoryLevel2Name", 2);
        columnMapping.put("quantity", 3);
        columnMapping.put("quantityGap", 4);
        columnMapping.put("quantityActual", 5);

        ExcelSheetDataDto<ExportWarehouseInventoryResponse> sheet1 = new ExcelSheetDataDto<>();
        sheet1.setSheetIndex(0);
        sheet1.setCellMapping(cellMappingSheet1);
        sheet1.setColumnMapping(columnMapping);
        sheet1.setDataList(resultSheet1);
        sheet1.setStartRow(15);
        sheet1.setLastCol(5);
        sheetDataList.add(sheet1);

        ExcelSheetDataDto<ExportWarehouseInventoryResponse> sheet2 = new ExcelSheetDataDto<>();
        sheet2.setSheetIndex(1);
        sheet2.setCellMapping(cellMappingSheet2);
        sheet2.setColumnMapping(columnMapping);
        sheet2.setDataList(resultSheet2);
        sheet2.setStartRow(14);
        sheet2.setLastCol(5);
        sheetDataList.add(sheet2);

        ///Bỏ
//        List<String> notes = new ArrayList<>();
//        notes.add("Kết luận:");
//        notes.add("Tình trạng phôi theo số liệu sổ sách và tồn thực tế:");
//        notes.add("        Cân khớp");
//        notes.add("        Chưa cân khớp:");
//        notes.add("+ Số liệu chênh lệch giữa sổ sách và tồn thực tế");
//        notes.add("+ Giải trình nguyên nhân phát sinh chênh lệch");
//
//        List<SignatureDto> signatureDtos = new ArrayList<>();
//        signatureDtos.add(new SignatureDto("Triệu Kim Chung", "Lập bảng", 1));
//        signatureDtos.add(new SignatureDto("Nguyễn Thành Hưng", "Trưởng phòng Nền tảng thẻ & MC", 2));
//        signatureDtos.add(new SignatureDto("Trần Công Hoà", "Ban giám đốc", 3));

        String exportFileName = new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_" + "export-inventory-in-ho.xlsx";
        byte[] excelFile = ApachePoiExcelUtils.fillDataToTemplate(sheetDataList, reportInfo, Constant.ExcelPath.EXPORT_INVENTORY_IN_HO, Boolean.FALSE, null, null);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + exportFileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelFile);
    }

    private ResponseEntity<byte[]> exportWarehouseInventory(List<ExportWarehouseInventoryResponse> content, LocalDateTime dateNow, List<Integer> warehouseId, Integer orgId) throws IOException {

//        List<ExcelSheetDataDto<ExportWarehouseInventoryResponse>> sheetDataList = new ArrayList<>();
        List<ExcelSheetDataDto<ExportWarehouseInventoryResponseV2.Response>> sheetDataList = new ArrayList<>();
        List<ExportWarehouseInventoryResponse> result = conventContent(content);

        /// format thành tiền dạng #,##
        DecimalFormat formatter = new DecimalFormat("#,###");

        List<ExportWarehouseInventoryResponseV2.Response> resultData = result
                .stream()
                .map(item -> new ExportWarehouseInventoryResponseV2.Response(
                        item.getStt(),
                        item.getCommodityCategoryLevel1Code(),
                        item.getCommodityCategoryLevel2Code(),
                        item.getCommodityCategoryLevel1Name(),
                        item.getCommodityCategoryLevel2Name(),
                        item.getUnit(),
                        item.getBqUnitPrice() != null ? formatter.format(item.getBqUnitPrice()) : null,
                        item.getQuantity(),
                        item.getAmount() != null ? formatter.format(item.getAmount()) : null,
                        item.getCommodityCategoryLevel0Code(),
                        item.getOrganizationId(),
                        item.getWarehouseCode(),
                        item.getWarehouseName(),
                        item.getCheckLead()
                ))
                .collect(Collectors.toList());

        String dateNowStr = String.format("Ngày %s Tháng %s Năm %s", dateNow.getDayOfMonth(), dateNow.getMonth().getValue(), dateNow.getYear());
        String organizationName = "";

        if(orgId != null){
            organizationName = getNameOrganization(orgId);
        }
        Map<String, String> cellMapping = new HashMap<>();
        cellMapping.put("dateNow", "L5");
        cellMapping.put("orgName", "C7");
        cellMapping.put("warehouseCode", "C8");
        cellMapping.put("warehouseName", "C9");

        Map<String, Integer> columnMapping = new HashMap<>();
        columnMapping.put("stt", 1);
        columnMapping.put("commodityCategoryLevel1Code", 2);
        columnMapping.put("commodityCategoryLevel1Name", 3);
        columnMapping.put("commodityCategoryLevel2Code", 4);
        columnMapping.put("commodityCategoryLevel2Name", 5);
        columnMapping.put("unit", 6);
        columnMapping.put("bqUnitPrice", 7);
        columnMapping.put("quantity", 8);
        columnMapping.put("amount", 9);
        columnMapping.put("quantityActual", 10);
        columnMapping.put("quantityGap", 11);
        columnMapping.put("note", 12);

        ReportInfoDto reportInfo = ReportInfoDto.builder().build();
        if (warehouseId != null) {
            List<WhWarehouseEntity> warehouse = warehouseRepository.findByIdInAndDeletedIs(warehouseId, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(warehouse)) {
                reportInfo.setWarehouseName(String.join(";", warehouse.stream()
                                .filter(Objects::nonNull)
                                .map(WhWarehouseEntity::getName)
                                .filter(Strings::isNotBlank).distinct().toList()));
                reportInfo.setWarehouseCode(String.join(";", warehouse.stream()
                        .filter(Objects::nonNull)
                        .map(WhWarehouseEntity::getCode)
                        .filter(Strings::isNotBlank).distinct().toList()));
            } else {
                reportInfo.setWarehouseName("");
                reportInfo.setWarehouseCode("");
            }
            reportInfo.setDateNow(dateNowStr);
            reportInfo.setOrgName(organizationName);

        } else if (orgId != null) {
            reportInfo.setOrgName(organizationName);
            reportInfo.setWarehouseCode(" ");
            reportInfo.setDateNow(dateNowStr);
            reportInfo.setWarehouseName(" ");
        }

//        ExcelSheetDataDto<ExportWarehouseInventoryResponse> sheet1 = new ExcelSheetDataDto<>();
        ExcelSheetDataDto<ExportWarehouseInventoryResponseV2.Response> sheet1 = new ExcelSheetDataDto<>();
        sheet1.setSheetIndex(0);
        sheet1.setCellMapping(cellMapping);
        sheet1.setColumnMapping(columnMapping);
//        sheet1.setDataList(result);
        sheet1.setDataList(resultData);
        sheet1.setStartRow(11);
        sheet1.setLastCol(12);
        sheetDataList.add(sheet1);

        String exportFileName = new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_" + "export-inventory-warehouse.xlsx";
        byte[] excelFile = ApachePoiExcelUtils.fillDataToTemplate(sheetDataList, reportInfo, Constant.ExcelPath.EXPORT_WAREHOUSE_INVENTORY, Boolean.FALSE, null, null);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + exportFileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelFile);
    }

    private List<ExportWarehouseInventoryResponse> conventContent(List<ExportWarehouseInventoryResponse> content) {
        AtomicInteger index = new AtomicInteger(1);
        return content.stream()
                .collect(Collectors.toMap(
                        ExportWarehouseInventoryResponse::getCommodityCategoryLevel2Code,
                        item -> item,
                        (item1, item2) -> {
                            // Cộng dồn quantity và amount
                            item1.setQuantity((Objects.nonNull(item1.getQuantity()) ? item1.getQuantity() : 0)
                                    + (Objects.nonNull(item2.getQuantity()) ? item2.getQuantity() : 0));
                            item1.setAmount((Objects.nonNull(item1.getAmount()) ? item1.getAmount() : BigDecimal.ZERO)
                                    .add((Objects.nonNull(item2.getAmount()) ? item2.getAmount() : BigDecimal.ZERO)));

                            // Tính lại bqUnitPrice = amount / quantity
                            if (item1.getQuantity() > 0) {
                                BigDecimal avgPrice = (Objects.nonNull(item1.getAmount()) ? item1.getAmount() : BigDecimal.ZERO)
                                        .divide(BigDecimal.valueOf(
                                                (Objects.nonNull(item1.getQuantity()) ? item1.getQuantity() : 0)
                                        ), RoundingMode.HALF_UP);
                                ;
                                item1.setBqUnitPrice(avgPrice);
                            } else {
                                item1.setBqUnitPrice(BigDecimal.ZERO);
                            }
                            if (Strings.isBlank(item1.getCommodityCategoryLevel2Name())) {
                                item1.setCommodityCategoryLevel2Name(item2.getCommodityCategoryLevel2Name());
                            }
                            return item1;
                        }
                ))
                .values()
                .stream()
                .peek(item -> item.setStt(index.getAndIncrement()))
                .toList();
    }

    private List<ExportWarehouseInventoryResponse> conventContentWithOrganization(List<ExportWarehouseInventoryResponse> content) {
        AtomicInteger index = new AtomicInteger(1);

        return content.stream()
                .collect(Collectors.toMap(
                        ExportWarehouseInventoryResponse::getOrganizationId,
                        item -> item,
                        (item1, item2) -> {
                            // Cộng dồn quantity và amount
                            item1.setQuantity(item1.getQuantity() + item2.getQuantity());
                            item1.setAmount(item1.getAmount().add(item2.getAmount()));

                            // Tính lại bqUnitPrice = amount / quantity
                            if (item1.getQuantity() > 0) {
                                BigDecimal avgPrice = item1.getAmount().divide(BigDecimal.valueOf(item1.getQuantity()), RoundingMode.HALF_UP);
                                ;
                                item1.setBqUnitPrice(avgPrice);
                            } else {
                                item1.setBqUnitPrice(BigDecimal.ZERO);
                            }
                            return item1;
                        }
                ))
                .values()
                .stream()
                .peek(item -> item.setStt(index.getAndIncrement()))
                .toList();
    }

    private byte[] getHeader() throws IOException {
        InputStream imageInputStream = new ClassPathResource("logo-header.png").getInputStream();
        return IOUtils.toByteArray(imageInputStream);
    }
}

