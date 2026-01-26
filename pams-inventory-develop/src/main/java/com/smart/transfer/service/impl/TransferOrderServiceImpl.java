package com.smart.transfer.service.impl;

import com.smart.client.utils.Utils;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.constants.Constant;
import com.smart.common.enums.Status;
import com.smart.receipt.data.repository.inv.InvCommonRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.TransferOrderMapper;
import com.smart.transfer.model.dto.ImportHiCardDTO;
import com.smart.transfer.model.dto.InvTransferDetailDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.response.ITransferReportResponse;
import com.smart.transfer.model.response.InventoryImportResponse;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.InvTransferOrderService;
import com.smart.transfer.utils.ExcelUtils;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.repository.AttachmentRepository;
import com.smart.warehouse.repository.custom.AttachmentRepositoryCustom;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferOrderServiceImpl implements InvTransferOrderService {

    final TransferTransferOrderRepository transferOrderRepository;
    final TransferTransferDetailRepository transferDetailRepository;
    final TransferOrderMapper transferOrderMapper;
    final TransferCommodityTypeCategoryRepository invCommodityTypeCategoryRepository;
    final TransferWarehouseRepository warehouseRepository;
    final TransferInventoryContractRepository transferInventoryContractRepository;
    final TransferInventoryRepository inventoryRepository;
    final InvCommonRepository invCommonRepository;
    final TransferHistoryRepository transferHistoryRepository;
    final TransferInventoryTagRepository inventoryTagRepository;
    final TransferCommonRepository transferCommonRepository;
    final AttachmentRepositoryCustom attachmentRepositoryCustom;
    final AttachmentRepository attachmentRepository;
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final DCTransferFacadeService dcTransferFacadeService;

    @Override
    public Page<InvTransferOrderDTO> search(InvTransferOrderDTO.Request request, Pageable pageable) {
        Page<InvTransferOrderDTO> response = request.getIsTransfer()
                ? transferOrderRepository.search(request, pageable)
                : transferOrderRepository.searchReceive(request, pageable);
        Set<Integer> invTransferOrderId = response.stream()
                .flatMap(transferOrder -> Stream.of(transferOrder.getTransferOrderId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<InvTransferDetailDTO> invTransferDetails = transferDetailRepository.findAllByTransferOrderIDInAndDeleted(invTransferOrderId);
        Map<Integer, List<InvTransferDetailDTO>> listMap = invTransferDetails.stream()
                .filter(detail -> detail.getTransferOrderID() != null)  // Filter out null transferOrderID
                .collect(Collectors.groupingBy(InvTransferDetailDTO::getTransferOrderID));
        response.forEach(item -> {
            String results = (listMap.get(item.getTransferOrderId()) == null || listMap.get(item.getTransferOrderId()).isEmpty())
                    ? ""
                    : listMap.get(item.getTransferOrderId()).stream()
                    .map(detail -> detail.getCommodityTypeCategoryCode() + " - " + detail.getCommodityTypeCategoryName())
                    .collect(Collectors.joining("; "));
            item.setInvTransferDetailCode(results);
        });
        return response;
    }

    @Override
    public Page<InvTransferOrderDTO> searchForDcTransfer(InvTransferOrderDTO.Request request, Pageable pageable) {
        return transferOrderRepository.searchForDcTransfer(request, pageable);
    }

    @Override
    public Page<InvTransferOrderDTO> searchForDcTransferV2(InvTransferOrderDTO.Request request, Pageable pageable) {

        TransferWarehouse warehouse = warehouseRepository.findByIdAndDeletedIs(request.getFromWarehouseId(), 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy kho với id = " + request.getFromWarehouse()));
        String cungdonViCode = warehouse.getGlCode().split("\\.")[0];
        return transferOrderRepository.searchForDcTransferV2(request,cungdonViCode, pageable);
    }

    @Override
    public TransferTransferOrder delete(Long id) {
        var response = transferOrderRepository.findById(Math.toIntExact(id)).orElse(null);
        assert response != null;
        ///  24/04/2025 BUG-C0425-0249 BEGINNNNN
        if(!Objects.equals(response.getStatus(), Constant.TransferStatus.NEW.getId())) {
            throw new ApplicationException("Trạng thái bản ghi không được phép xóa");

        }
        ///  24/04/2025 BUG-C0425-0249 ENDDDDDDD

        var list = attachmentRepositoryCustom.findAttachments(2, Math.toIntExact(id), PageRequest.of(0, 999));
        var listIdFile = list.stream().map(AttachmentDTO::getAttachmentId).toList();
        var files = attachmentRepository.findAllByAttachmentIdInAndDeleted(listIdFile, 0);
        files.forEach(t -> {
            t.setDeleted(1);
            attachmentRepository.save(t);

        });
        response.setDeleted(1);
        return transferOrderRepository.save(response);
    }


    @Override
    @Transactional
    public InvTransferOrderDTO findById(Integer id) {
        TransferTransferOrder data = transferOrderRepository.findByOrderId(id);
        if (data == null) {
            throw new IllegalArgumentException("No data found for ID: " + id);
        }
        InvTransferOrderDTO responseInvTransferOrderDTO = transferOrderMapper.toDto(data);
        List<InvTransferDetailDTO> invTransferDetails = transferDetailRepository.findAllByTransferOrderIDInAndDeleted(Collections.singleton(id));
        var invCom = invCommodityTypeCategoryRepository.findAllByLevel(1);
        Map<Integer, String> parentNameMap = invCom.stream()
                .collect(Collectors.toMap(TransferCommodityTypeCategory::getCommodityTypeCategoryId, TransferCommodityTypeCategory::getName));
        var warehouseFrom = warehouseRepository.findByIdAndDeletedIs(responseInvTransferOrderDTO.getFromWarehouseId(), Constant.NO_DELETE)
                .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
        var warehouseTo = warehouseRepository.findByIdAndDeletedIs(responseInvTransferOrderDTO.getToWarehouseId(), Constant.NO_DELETE)
                .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
        var transferInventory = transferInventoryContractRepository.findAll();
        Map<Integer, Integer> transferInventoryMap = transferInventory.stream()
                .collect(Collectors.groupingBy(
                        TransferTransferInventoryContract::getTransferDetailsId,
                        Collectors.summingInt(TransferTransferInventoryContract::getTransferQuantity)
                ));

        invTransferDetails.forEach(i -> {
            if (i.getCommodityTypeCategoryParentId() != null && parentNameMap.containsKey(i.getCommodityTypeCategoryParentId())) {
                i.setCommodityTypeCategoryParentName(parentNameMap.get(i.getCommodityTypeCategoryParentId()));
            }
            i.setSumQuantity(transferInventoryMap.get(i.getId()));
        });

        // Lấy và gán trực tiếp transferBase từ TransferTransferOrder mà không join với TransferCommon
        String transferBase = data.getTransferBase();
        log.info("TransferBase from TransferTransferOrder for ID {}: {}", id, transferBase);
        responseInvTransferOrderDTO.setTransferBase(transferBase);

        // Lấy và gán trực tiếp transferCardType từ TransferTransferOrder mà không join với TransferCommon
        String transferCardType = data.getTransferCardType();
        log.info("TransferCardType from TransferTransferOrder for ID {}: {}", id, transferCardType);
        responseInvTransferOrderDTO.setTransferCardType(transferCardType);

        // Gán fromOrganization và toOrganization từ TransferTransferOrder
        responseInvTransferOrderDTO.setFromOrganization(data.getFromOrganization());
        responseInvTransferOrderDTO.setToOrganization(data.getToOrganization());

        responseInvTransferOrderDTO.setWarehouseFromLocation(warehouseFrom.getLocation());
        responseInvTransferOrderDTO.setInvTransferDetails(invTransferDetails);
        responseInvTransferOrderDTO.setWareHouseFromName(warehouseFrom.getName());
        responseInvTransferOrderDTO.setWareHouseToName(warehouseTo.getName());

        return responseInvTransferOrderDTO;
    }

    @Override
    public List<ITransferReportResponse> report(String fromDate, String toDate) {
        var lstJcb = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.JCB_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityJcb = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstJcb)) {
            codeQuantityJcb = lstJcb.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisa = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VISA_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisa = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisa)) {
            codeQuantityVisa = lstVisa.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstActive = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.ACTIVE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityActive = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstActive)) {
            codeQuantityActive = lstActive.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisaHi = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VI_SAHI_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisaHi = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisaHi)) {
            codeQuantityVisaHi = lstVisaHi.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstCleaningAlcohol = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.CLEANING_ALCOHOL_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityCleaningAlcohol = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstCleaningAlcohol)) {
            codeQuantityCleaningAlcohol = lstCleaningAlcohol.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstMerchandise = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.MERCHANDISE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityMerchandise = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstMerchandise)) {
            codeQuantityMerchandise = lstMerchandise.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        return transferOrderRepository.findTransferReports(fromDate, toDate,
                codeQuantityJcb, codeQuantityVisa, codeQuantityActive, codeQuantityVisaHi,
                codeQuantityCleaningAlcohol, codeQuantityMerchandise);
    }

    @Override
    public byte[] reportTransfer(String fromDate, String toDate) throws IOException {
        var lstJcb = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.JCB_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityJcb = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstJcb)) {
            codeQuantityJcb = lstJcb.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisa = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VISA_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisa = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisa)) {
            codeQuantityVisa = lstVisa.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstActive = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.ACTIVE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityActive = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstActive)) {
            codeQuantityActive = lstActive.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisaHi = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VI_SAHI_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisaHi = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisaHi)) {
            codeQuantityVisaHi = lstVisaHi.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstCleaningAlcohol = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.CLEANING_ALCOHOL_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityCleaningAlcohol = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstCleaningAlcohol)) {
            codeQuantityCleaningAlcohol = lstCleaningAlcohol.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstMerchandise = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.MERCHANDISE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityMerchandise = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstMerchandise)) {
            codeQuantityMerchandise = lstMerchandise.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        List<ITransferReportResponse> response = transferOrderRepository.findTransferReports(fromDate, toDate,
                codeQuantityJcb, codeQuantityVisa, codeQuantityActive, codeQuantityVisaHi,
                codeQuantityCleaningAlcohol, codeQuantityMerchandise);
        String filePath = "template/export/Bao_cao_xuat_the_in_phan_tan.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Sheet1");
        int rowIndex = 9;
        int index = 0;

        CellStyle cellItalicStyle = createSubTitleStyle(workbook);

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

        Row rowDate = sheet.createRow(5);
        Cell dateCell = rowDate.createCell(10);
        LocalDateTime timeExport = LocalDateTime.now();
        dateCell.setCellValue(String.format("Ngày xuất báo cáo : %02d/%02d/%d",
                timeExport.getDayOfMonth(), timeExport.getMonthValue(), timeExport.getYear()));
        dateCell.setCellStyle(cellItalicStyle);
        for (ITransferReportResponse rowData : response) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;
            Cell cellStt = row.createCell(0);
            Cell cellDateRange = row.createCell(1);
            Cell cellGlCode = row.createCell(2);
            Cell cellWarehouseName = row.createCell(3);
            Cell cellActive = row.createCell(4);
            Cell cellJcb = row.createCell(5);
            Cell cellVisa = row.createCell(6);
            Cell cellVisaHi = row.createCell(7);
            Cell cellQuantityCleaningAlcohol = row.createCell(8);
            Cell cellQuantityMerchandise = row.createCell(9);


            cellStt.setCellStyle(cellStyle);
            cellDateRange.setCellStyle(cellStyle);

            cellGlCode.setCellStyle(cellStyle);
            cellWarehouseName.setCellStyle(cellStyle);
            cellActive.setCellStyle(cellStyle);
            cellVisa.setCellStyle(cellStyle);
            cellVisaHi.setCellStyle(cellStyle);
            cellQuantityMerchandise.setCellStyle(cellStyle);
            cellQuantityCleaningAlcohol.setCellStyle(cellStyle);

            cellStt.setCellValue(index);
            cellDateRange.setCellValue(rowData.getFromDate() + " - " + rowData.getToDate());
            cellGlCode.setCellValue(rowData.getGlCode());
            cellWarehouseName.setCellValue(rowData.getWarehouseName());
            cellActive.setCellValue(rowData.getQuantityActive() != null ? rowData.getQuantityActive() : 0);

            cellVisa.setCellValue(rowData.getQuantityJcb() != null ? rowData.getQuantityJcb() : 0);
            cellJcb.setCellValue(rowData.getQuantityVisa() != null ? rowData.getQuantityVisa() : 0);
            cellVisaHi.setCellValue(rowData.getQuantityVisaHi() != null ? rowData.getQuantityVisaHi() : 0);
            cellQuantityMerchandise.setCellValue(rowData.getQuantityMerchandise() != null ? rowData.getQuantityMerchandise() : 0);
            cellQuantityCleaningAlcohol.setCellValue(rowData.getQuantityCleaningAlcohol() != null ? rowData.getQuantityCleaningAlcohol() : 0);
        }

        for (int col = 1; col <= 12; col++) {
            sheet.autoSizeColumn(col);
        }
        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

//    public static Instant convertStringToInstant(String dateString, String zoneId) {
//        try {
//            // Định nghĩa định dạng ngày
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//            // Parse chuỗi thành LocalDate
//            LocalDate localDate = LocalDate.parse(dateString, formatter);
//
//            // Chuyển đổi LocalDate sang Instant với múi giờ được cung cấp
//            return localDate.atStartOfDay(ZoneId.of(zoneId)).toInstant();
//        } catch (DateTimeParseException e) {
//            throw new IllegalArgumentException("Invalid date format. Please use dd/MM/yyyy.", e);
//        } catch (Exception e) {
//            throw new RuntimeException("Error converting date string to Instant.", e);
//        }
//    }

    @Override
    public byte[] downloadHiCardTemplate(Integer warehouseId) throws IOException {
        List<InventoryImportResponse> response = inventoryRepository.getInventoryByWarehouseId(warehouseId);
        List<TransferWarehouse> response1 = warehouseRepository.findAllByDeleted(0);
        String filePath = "template/template_import_hi_card.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Tên phôi thẻ");
        Sheet sheet2 = workbook.getSheet("Chi nhánh");
        int rowIndexSheet1 = 1;
        int rowIndexSheet2 = 1;
        int index = 1;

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

        for (InventoryImportResponse rowData : response) {
            sheet.shiftRows(rowIndexSheet1, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndexSheet1++);
            index++;
            Cell cellCode = row.createCell(1);
            Cell cellName = row.createCell(2);
            cellCode.setCellStyle(cellStyle);
            cellName.setCellStyle(cellStyle);
            cellCode.setCellValue(rowData.getCommodityCodeL2());
            cellName.setCellValue(rowData.getCommodityNameL2());
        }

        for (TransferWarehouse rowData : response1) {
            sheet2.shiftRows(rowIndexSheet2, sheet2.getLastRowNum(), 1);
            Row row = sheet2.createRow(rowIndexSheet2++);
            index++;
            Cell cellCode = row.createCell(0);
            Cell cellName = row.createCell(1);
            cellCode.setCellStyle(cellStyle);
            cellName.setCellStyle(cellStyle);
            cellCode.setCellValue(rowData.getCode());
            cellName.setCellValue(rowData.getName());
        }

        for (int col = 1; col <= 2; col++) {
            sheet.autoSizeColumn(col);
            sheet2.autoSizeColumn(col);
        }
        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

    private byte[] convertWorkbookToByteArray(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } finally {
            outputStream.close();
        }
    }

    private CellStyle createSubTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(false);
        font.setFontHeightInPoints((short) 12);
        font.setItalic(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcelTransferSuggestion(InvTransferOrderDTO.Request request) {
        log.info("Begin export excel TransferOrder list with searchText: {}", request.getTextSearch());
        System.setProperty("java.awt.headless", "true");
        try (Workbook workbook = new XSSFWorkbook()) {
            Pageable pageable = Pageable.unpaged();
            List<InvTransferOrderDTO> responses = searchForDcTransfer(request, pageable).getContent();
            Sheet sheet = workbook.createSheet("DANH SÁCH ĐIỀU CHUYỂN");

            CellStyle headerStyle = ExcelUtils.headerCellStyle(workbook);

            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "STT",
                    "Số đề nghị điều chuyển",
                    "Kho đi",
                    "Cơ sở",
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
            for (InvTransferOrderDTO rowData : responses) {
                Row row = sheet.createRow(rowIndex++);
                rowNum++;
                Object[] cellValues = {
                        rowNum,
                        rowData.getCode() != null ? rowData.getCode() : "",
                        rowData.getFromWarehouseName() != null ? rowData.getFromWarehouseName() : "",
                        rowData.getTransferBase() != null ? rowData.getTransferBase() : "",
                        rowData.getCreateDTG() != null ? dateToString(rowData.getCreateDTG()) : "",
                        rowData.getCreatedFullName() != null ? rowData.getCreatedFullName() : "",
                        rowData.getStatus() != null  ? Status.getDescriptionByValue(rowData.getStatus())  : "",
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

    @Override
    public ImportHiCardDTO.ImportHiCardDTOResult importFileExcelHiCard(MultipartFile file) {
        if (!isFileSizeValid(file)) {
            throw new ApplicationException("Dung lượng file không quá 3MB");
        }
        if (!isFileFormatValid(file)) {
            throw new ApplicationException("File import không đúng format");
        }
        List<ImportHiCardDTO> readFile = readFileHiCard(file);
        validateFileDataHiCard(readFile);
        // Lấy danh sách tên hàng hóa từ file
        List<String> cardNames = readFile.stream()
                .map(ImportHiCardDTO::getNameCard)
                .filter(Objects::nonNull)
                .toList();
        // Lấy dữ liệu tồn kho liên quan
        List<TransferInventory> inventories = inventoryRepository.findAllByCommodityNameL2In(cardNames);
        List<TransferCommodityTypeCategory> commodityTypeCategories = invCommodityTypeCategoryRepository.findAllByNameIn(cardNames);

        // Ánh xạ tên hàng hóa -> danh sách tồn kho (FIFO)
        Map<String, List<TransferInventory>> inventoryMap = inventories.stream()
                .filter(el->Objects.nonNull(el.getCreatedDTG()))
                .sorted(Comparator.comparing(TransferInventory::getCreatedDTG))
                .collect(Collectors.groupingBy(TransferInventory::getCommodityNameL2));

        Map<String, String> nameCardToIdMap = commodityTypeCategories.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        TransferCommodityTypeCategory::getName,
                        item -> Optional.ofNullable(item.getCardRank()).orElse(""),  // Nếu cardRank là null, thay bằng ""
                        (existing, replacement) -> existing // Chọn giá trị hiện tại khi có trùng lặp
                ));
        // Kết quả trả về
        List<ImportHiCardDTO.ImportHiCardDTOResponse> validItems = new ArrayList<>();
        List<String> errorItems = new ArrayList<>(); // Danh sách lỗi
        // Xử lý từng bản ghi trong file
        for (ImportHiCardDTO item : readFile) {
            String nameCard = item.getNameCard();
            List<TransferInventory> commodityInventories = inventoryMap.getOrDefault(nameCard, new ArrayList<>());
            // Tính toán số lượng tồn kho thực tế
            int totalAvailableQuantity = commodityInventories.stream()
                    .mapToInt(inventory -> inventory.getQuantity() - inventory.getExportQuantity())
                    .sum();
            // Kiểm tra nếu số bản ghi đã xử lý vượt quá số lượng tồn kho khả dụng
            if (validItems.size() >= totalAvailableQuantity) {
                errorItems.add(String.format(
                        "Tên hàng hóa: %s, số bản ghi khả dụng tối đa: %d",
                        nameCard, totalAvailableQuantity
                ));
                continue; // Bỏ qua bản ghi này
            }
            // Gán đơn giá từ FIFO
            String cardLevel = nameCardToIdMap.get(item.getNameCard()); // Tra cứu cardLevel theo nameCard
            String unitPrice = null;
            for (TransferInventory inventory : commodityInventories) {
                int availableQuantity = inventory.getQuantity() - inventory.getExportQuantity();

                if (availableQuantity > 0) {
                    unitPrice = String.valueOf(inventory.getUnitPrice());
                    inventory.setExportQuantity(inventory.getExportQuantity() + 1); // Cập nhật tồn kho
                    break; // Thoát vòng lặp vì chỉ cần xử lý một bản ghi
                }
            }
            // Tạo response cho bản ghi nhập thành công
            ImportHiCardDTO.ImportHiCardDTOResponse response = new ImportHiCardDTO.ImportHiCardDTOResponse(
                    item.getCardId(),
                    item.getNameCard(),
                    item.getAgencyRequest(),
                    item.getDateRelease(),
                    cardLevel, // Gán giá trị cardLevel
                    unitPrice  // Gán giá trị unitPrice
            );
            validItems.add(response);
        }
        // Tạo đối tượng kết quả chứa thông tin hợp lệ và lỗi
        ImportHiCardDTO.ImportHiCardDTOResult result = new ImportHiCardDTO.ImportHiCardDTOResult();
        result.setValidItems(validItems);
        result.setErrorItems(errorItems);
        return result; // Trả về cả bản ghi hợp lệ và lỗi
    }

    private List<ImportHiCardDTO> readFileHiCard(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheet("Import");
            List<ImportHiCardDTO> dtoList = new ArrayList<>();

            int physicalRowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 4; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String cardId = getStringCellValue(row.getCell(2));
                String nameCard = getStringCellValue(row.getCell(3));
                String agencyRequest = getStringCellValue(row.getCell(4));
                String dateRelease = getStringCellValue(row.getCell(5));

                if (cardId == null && nameCard == null && agencyRequest == null && dateRelease == null) {
                    break;
                }

                ImportHiCardDTO dto = new ImportHiCardDTO(cardId, nameCard, agencyRequest, dateRelease);
                dtoList.add(dto);
            }

            return dtoList;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }
    }

    private void validateFileDataHiCard(List<ImportHiCardDTO> data) {
        Set<Integer> allParsedIds = new HashSet<>();
        Map<Integer, Set<Integer>> idLineMap = new HashMap<>();
        for (int i = 0; i < data.size(); i++) {
            ImportHiCardDTO item = data.get(i);
            if (item.getCardId() == null) {
                throw new ApplicationException("Dòng " + (i + 1) + " ID thẻ không được để trống");
            }
            if (item.getNameCard() == null) {
                throw new ApplicationException("Dòng " + (i + 1) + " Tên phôi không được để trống");
            }

            if (!item.getCardId().isEmpty()) {
                try {
                    //could be wrong
                    List<Integer> parsedIds = parseIds(item.getCardId());
                    for (Integer id : parsedIds) {
                        if (allParsedIds.contains(id)) {
                            Set<Integer> duplicateLines = idLineMap.get(id);
                            String duplicateLineStr = String.join(", ", duplicateLines.stream().map(String::valueOf).toArray(String[]::new));
                            throw new ApplicationException("ID thẻ " + id + " bị trùng tại các dòng: " + duplicateLineStr + " và dòng " + (i + 1));
                        } else {
                            allParsedIds.add(id);
                            idLineMap.putIfAbsent(id, new HashSet<>());
                            idLineMap.get(id).add(i + 1);
                        }
                    }
                } catch (ApplicationException e) {
                    throw new ApplicationException("Dòng " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
    }

    private boolean isFileSizeValid(MultipartFile file) {
        return file.getSize() <= 3 * 1024 * 1024;  // 3MB
    }

    private boolean isFileFormatValid(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));
    }

    private String getStringCellValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((int) cell.getNumericCellValue());
        }
        return null;
    }

    private List<Integer> parseIds(String idTransferDetailSaveInTag) {
        try {
            return Arrays.stream(idTransferDetailSaveInTag.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .toList();
        } catch (NumberFormatException e) {
            throw new ApplicationException("Trường 'ID thẻ' không đúng định dạng, tất cả các giá trị phải là số nguyên phân cách bằng dấu ','");
        }
    }



//    private void saveTransferDetail(TransferTransferOrder transferOrder, List<TransferDetailDTOV2> request) {
//        List<TransferTransferDetail> existingDetails = transferDetailRepository.findAllByTransferOrderAndDeleted(transferOrder.getTransferOrderId(), Constant.NO_DELETE);
//        Map<Integer, TransferTransferDetail> existingDetailsMap = existingDetails.stream()
//                .collect(Collectors.toMap(TransferTransferDetail::getTransferDetailsId, detail -> detail));
//
//        for (TransferDetailDTOV2 item : request) {
//            var inventory = inventoryRepository.findByWareHouseIDAndCommodityTypeCategoryID(transferOrder.getFromWarehouseId(), item.getCommodityTypeCategoryId());
//            TransferTransferDetail transferDetail;
//            if (item.getTransferDetailId() != null) {
//                // Trường hợp có ID: Cập nhật
//                transferDetail = existingDetailsMap.remove(item.getTransferDetailId());
//                if (transferDetail == null) {
//                    throw new IllegalArgumentException("Transfer detail with ID " + item.getTransferDetailId() + " not found");
//                }
//                transferDetail.setInventoryId(inventory.getInventoryId());
//                transferDetail.setCommodityTypeCategoryId(item.getCommodityTypeCategoryId());
//                transferDetail.setReceivingUnits(item.getReceivingUnits());
//                transferDetail.setCodeReceivingUnits(item.getCostReceivingUnits());
//                transferDetail.setIssueDate(convertStringToInstant(item.getIssueDate(), Constant.zoneId));
//                transferDetail.setUpdatedDTG(LocalDateTime.now());
//                transferDetail.setUpdatedBy(Utils.currentUserId());
//
//                // Xử lý Inventory Tag
//                createOrUpdateInventoryTag(item, transferDetail);
//            } else {
//                // Trường hợp không có ID: Tạo mới
//                var commodityTypeCategory = invCommodityTypeCategoryRepository.findById(item.getCommodityTypeCategoryId())
//                        .orElseThrow(() -> new IllegalArgumentException("Commodity type category not found"));
//                transferDetail = TransferTransferDetail
//                        .builder()
//                        .transferOrderId(transferOrder.getTransferOrderId())
//                        .commodityTypeCategoryId(commodityTypeCategory.getCommodityTypeCategoryId())
//                        .inventoryId(inventory.getInventoryId())
//                        .receivingUnits(item.getReceivingUnits())
//                        .codeReceivingUnits(item.getCostReceivingUnits())
//                        .issueDate(convertStringToInstant(item.getIssueDate(), Constant.zoneId))
//                        .createdDTG(LocalDateTime.now())
//                        .createdBy(Utils.currentUserId())
//                        .deleted(transferOrder.getDeleted())
//                        .status(transferOrder.getStatus())
//                        .build();
//
//                transferDetailRepository.save(transferDetail);
//                // Tạo Inventory Tag
//                createInventoryTags(item, transferDetail);
//            }
//        }
//
//        // Xóa các bản ghi không nằm trong request
//        for (TransferTransferDetail detailToDelete : existingDetailsMap.values()) {
//            detailToDelete.setDeleted(1);
//            transferDetailRepository.save(detailToDelete);
//
//            // Xóa Inventory Tag liên quan
//            deleteInventoryTags(detailToDelete);
//        }
//    }

//    private void createOrUpdateInventoryTag(TransferDetailDTOV2 request, TransferTransferDetail transferDetail) {
////        TransferInventoryTag existingTag = inventoryTagRepository.findByTransferDetailsIdAndTagAndDeleted(transferDetail, request.getInventoryTag(), Constant.NO_DELETE);
////        if (existingTag != null) {
////            // Cập nhật tag nếu đã tồn tại
////            existingTag.setUpdatedBy(Utils.currentUserId());
////            existingTag.setUpdatedDTG(LocalDateTime.now());
////            inventoryTagRepository.save(existingTag);
////        } else {
////            // Tạo mới tag nếu chưa tồn tại
////            TransferInventoryTag inventoryTag = TransferInventoryTag.builder()
//////                    .transferDetailsId(transferDetail)
////                    .inventoryId(transferDetail.getInventoryId())
////                    .tag(request.getInventoryTag())
////                    .createdBy(Utils.currentUserId())
////                    .createdDTG(LocalDateTime.now())
////                    .deleted(0)
////                    .build();
////            inventoryTagRepository.save(inventoryTag);
////        }
//    }

//    private void deleteInventoryTags(TransferTransferDetail transferDetail) {
////        TransferInventoryTag tagsToDelete = inventoryTagRepository.findByTransferDetailsId(transferDetail);
////        tagsToDelete.setDeleted(1);
////        tagsToDelete.setUpdatedBy(Utils.currentUserId());
////        tagsToDelete.setUpdatedDTG(LocalDateTime.now());
////        inventoryTagRepository.save(tagsToDelete);
//    }

//    private void createInventoryTags(TransferDetailDTOV2 request, TransferTransferDetail transferDetail) {
//        TransferInventoryTag inventoryTag = TransferInventoryTag.builder()
////                .transferDetailsId(transferDetail)
//                .inventoryId(transferDetail.getInventoryId())
//                .tag(request.getInventoryTag())
//                .createdBy(Utils.currentUserId())
//                .createdDTG(LocalDateTime.now())
//                .deleted(0)
//                .build();
//        inventoryTagRepository.save(inventoryTag);
//    }

//    private void validTransferOrder(TransferOrderDTOV2 transferOrderDTO) {
//        if (transferOrderDTO == null) {
//            throw new ApplicationException("TransferOrderDTO is null");
//        } else if (transferOrderDTO.getTransferTypeId() == null) {
//            throw new ApplicationException("TransferType is null");
//        } else if (transferOrderDTO.getTransferBaseId() == null) {
//            throw new ApplicationException("TransferBase is null");
//        } else if (transferOrderDTO.getFromWarehouseId() == null) {
//            throw new ApplicationException("FromWarehouseId is null");
//        }
//    }

//    private TransferTransferOrder updateExistingTransferOrder(TransferOrderDTOV2 input) {
//        TransferTransferOrder transferOrder = transferOrderRepository.findById(input.getId())
//                .orElseThrow(() -> new ApplicationException("transfer order không tồn tại"));
//
//        transferOrder.setUpdatedDTG(LocalDateTime.now());
//        transferOrder.setUpdatedBy(Utils.currentUserId());
//        transferOrder.setTransferReason(input.getTransferReason());
//        updateTransferOrderFields(transferOrder, input);
//
//        return transferOrder;
//    }

//    private TransferTransferOrder createNewTransferOrder(TransferOrderDTOV2 input) {
//        TransferTransferOrder transferOrder = new TransferTransferOrder();
//
//        warehouseRepository.findById(input.getFromWarehouseId()).ifPresent(warehouseEntity -> transferOrder
//                .setCode(generateTransferOrderCode(warehouseEntity.getCode())));
//
//        transferOrder.setCreatedDTG(LocalDateTime.now());
//        transferOrder.setCreatedBy(Utils.currentUserId());
//        transferOrder.setTransferReason(input.getTransferReason());
//        transferOrder.setFromWarehouseId(input.getFromWarehouseId());
//        transferOrder.setToWarehouseId(input.getToWarehouseID());
//        transferOrder.setDeleted(Constant.NO_DELETE);
//        transferOrder.setStatus(Constant.TransferStatus.NEW.getId());
//        transferOrder.setOrganizationName(input.getOrganizationName());
////        transferOrder.setTransferOrderDTG(input.getTransferOrderDTG());
//        updateTransferOrderFields(transferOrder, input);
//
//        return transferOrder;
//    }


//    private void updateTransferOrderFields(TransferTransferOrder transferOrder, TransferOrderDTOV2 input) {
//        if (input.getTransferTypeId() != null) {
//            invCommonRepository.findById(Long.valueOf(input.getTransferTypeId())).ifPresent(invCommon -> {
//                transferOrder.setTransferType(invCommon.getCommonCode());
//            });
//        }
//        if (input.getTransferBaseId() != null) {
//            invCommonRepository.findById(Long.valueOf(input.getTransferBaseId())).ifPresent(invCommon -> {
//                transferOrder.setTransferBase(invCommon.getCommonCode());
//            });
//        }
//        if (input.getTransferCardTypeId() != null) {
//            invCommonRepository.findById(Long.valueOf(input.getTransferCardTypeId())).ifPresent(invCommon -> {
//                transferOrder.setTransferCardType(invCommon.getCommonCode());
//            });
//        }
//        if (input.getFromWarehouseId() != null) {
//            transferOrder.setFromWarehouseId(input.getFromWarehouseId());
//        }
//    }

//    private String generateTransferOrderCode(String GLCode) {
//        int currentYear = LocalDate.now().getYear();
//
//        Random rand = new Random();
//        int randomNumber = 10000 + rand.nextInt(90000);
//        String formattedNumber = String.format("%05d", randomNumber);
//
//        return String.format("DCK.%d.%s.%s", currentYear, GLCode, formattedNumber);
//    }

    private String dateToString(LocalDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern( "dd-MM-yyyy HH:mm:ss ");
        return date.format(formatter);
    }
}
