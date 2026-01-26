package com.smart.disposal_usage.util;

import com.smart.client.utils.Utils;
import com.smart.common.approval_process.model.dto.ExternalApprovalBase64FileUploadDTO;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.UserUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.xlsx2pdf.Xlsx2PdfService;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.constant.MessageConstant;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.model.entity.DisposalCommon;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;
import com.smart.disposal_usage.model.mapper.DisposalUsageDetailsMapper;
import com.smart.disposal_usage.model.mapper.WhPublicationDetailMapper;
import com.smart.disposal_usage.model.response.QuantityAllocation;
import com.smart.disposal_usage.repository.*;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.WarehouseRepository;
import com.smart.warehouse.services.TemplateService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class WriteExcel {

    private final DisposalDisposalUsageDetailsRepository disposalDisposalUsageDetailsRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final FileSevices fileSevices;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final DisposalWhPublicationDetailRepository whPublicationDetailRepository;
    private final TemplateService templateService;
    private final Xlsx2PdfService xlsx2PdfService;
    private final WarehouseRepository warehouseRepository;
    private final DisposalCommonRepository disposalCommonRepository; /// CR_049
    private final UserUtils userUtils; // huydq - SSV - 21/05
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;

    // File tổng hợp gửi kinh doanh
    public ExternalApprovalBase64FileUploadDTO exportDataSummaryFileSendBusiness(String code, Long refId) {
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH)
                .toString();

        var listData = disposalDisposalUsageDetailsRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        var listDataPublication = whPublicationDetailRepository.findAllByCodeAndDeleted(code,
                GlobalConstant.NOT_DELETE);
        var listCommondity = disposalCommodityTypeCategoryRepository.findByLevelAndStatusAndDeleted(
                GlobalConstant.LEVEL_3,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE, GlobalConstant.NOT_DELETE);
        /// map commondity theo ID để map vào details
        var mapCommondity = listCommondity.stream()
                .filter(Objects::nonNull)
                .filter(comm -> Strings.isNotBlank(comm.getCode())) /// HoanNNT -- SSV -- 14/05
                .collect(Collectors.toMap(DisposalCommodityTypeCategory::getCode, comm -> comm, /// HoanNNT -- SSV --
                                                                                                /// 14/05
                        (e1, e2) -> e1));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(listData) || CollectionUtils.isNotEmpty(listDataPublication)) {
            try {
                Resource resource = new ClassPathResource(fileLocation);
                var byteData = resource.getContentAsByteArray();
                InputStream inputStream = new ByteArrayInputStream(byteData);
                Workbook workbook = new XSSFWorkbook(inputStream);
                Sheet sheet = workbook.getSheet("Gui KDS");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Gui KDS");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Cell cellC;
                Cell cellD;
                Integer currentRow = 1;
                CellStyle cellFormatNumber = getCellFormatNumber(workbook);
                Font fontNormal = workbook.createFont();
                fontNormal.setFontName("Times New Roman");
                fontNormal.setFontHeightInPoints((short) 12);
                cellFormatNumber.setFont(fontNormal);
                CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
                Font fontWrapText = workbook.createFont();
                fontWrapText.setFontName("Times New Roman");
                fontWrapText.setFontHeightInPoints((short) 12);
                cellStyleWrapText.setFont(fontWrapText);
                // Set font size 15 cho header row (row 0)
                Row headerRow = sheet.getRow(0);
                if (Objects.nonNull(headerRow)) {
                    Font fontHeader = workbook.createFont();
                    fontHeader.setFontName("Times New Roman");
                    fontHeader.setFontHeightInPoints((short) 15);
                    fontHeader.setBold(true);
                    for (int col = 0; col < 4; col++) {
                        Cell headerCell = headerRow.getCell(col);
                        if (Objects.nonNull(headerCell)) {
                            CellStyle headerStyle = workbook.createCellStyle();
                            headerStyle.cloneStyleFrom(headerCell.getCellStyle());
                            headerStyle.setFont(fontHeader);
                            headerCell.setCellStyle(headerStyle);
                        }
                    }
                }
                if (CollectionUtils.isNotEmpty(listData)) {
                    /// CR_050 - BEGIN
                    var listDataDto = DisposalUsageDetailsMapper.INSTANCE.toListDto(listData);
                    var groupAndSum = listDataDto.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Strings.isNotBlank(e.getCommodityCodeL2()))
                            .collect(Collectors.groupingBy(DisposalUsageDetailsDto::getCommodityCodeL2));

                    for (Map.Entry<String, List<DisposalUsageDetailsDto>> entry : groupAndSum.entrySet()) {
                        if (Objects.nonNull(entry.getKey())
                                && CollectionUtils.isNotEmpty(entry.getValue())) {
                            row = sheet.getRow(currentRow);
                            if (Objects.isNull(row)) {
                                row = sheet.createRow(currentRow);
                            }
                            /// Sum data
                            var sumTotalAmount = entry.getValue().stream()
                                    .filter(Objects::nonNull)
                                    .map(DisposalUsageDetailsDto::getTotalAmount)
                                    .filter(Objects::nonNull)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                            var sumQuantity = entry.getValue().stream()
                                    .filter(Objects::nonNull)
                                    .map(DisposalUsageDetailsDto::getTotalUsedQuantity)
                                    .filter(Objects::nonNull)
                                    .reduce(0, Integer::sum);
                            /// Cột A - Tên thẻ (NameCardPortal || NameL2)
                            cellA = row.createCell(0);
                            if (Strings.isNotBlank(entry.getKey())
                                    && Objects.nonNull(mapCommondity.get(entry.getKey()))
                                    && Strings.isNotBlank(mapCommondity.get(entry.getKey()).getNameCardPortal())) {
                                cellA.setCellValue(mapCommondity.get(entry.getKey()).getNameCardPortal());
                            } else {
                                cellA.setCellValue(mapCommondity.get(entry.getKey()).getName());
                            }
                            cellA.setCellStyle(cellStyleWrapText);
                            /// Cột B - Tổng số lượng (Sum(Quantity))
                            cellB = row.createCell(1);
                            cellB.setCellValue(sumQuantity);
                            cellB.setCellStyle(cellStyleWrapText);
                            /// Cột C - Đơn giá trung bình (Sum(TotalAmount)/Sum(Quantity))
                            cellC = row.createCell(2);
                            if (sumQuantity > 0) {
                                cellC.setCellValue(
                                        sumTotalAmount.divide(BigDecimal.valueOf(sumQuantity), 2, RoundingMode.HALF_UP)
                                                .doubleValue());
                            } else {
                                cellC.setCellValue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP).doubleValue());
                            }
                            cellC.setCellStyle(cellFormatNumber);
                            /// Cột D - Tổng tèn (Sum(TotalAmount))
                            cellD = row.createCell(3);
                            cellD.setCellValue(sumTotalAmount
                                    .setScale(2, RoundingMode.HALF_UP)
                                    .doubleValue()); /// HoanNNT -- SSV -- 13/05
                            cellD.setCellStyle(cellFormatNumber);
                            currentRow++;
                        }
                    }
                }
                /// 09/04 Yêu cầu thêm data ấn phẩm
                if (CollectionUtils.isNotEmpty(listDataPublication)) {
                    var listDataPublicationDto = WhPublicationDetailMapper.INSTANCE.toListDto(listDataPublication);
                    /// HoanNNT -- SSV -- 13/05 -- begin
                    var groupAndSum = listDataPublication.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Strings.isNotBlank(e.getCommodityCodeL2()))
                            .collect(Collectors.groupingBy(DisposalWhPublicationDetail::getCommodityCodeL2));
                    /// HoanNNT -- SSV -- 13/05 -- end
                    for (Map.Entry<String, List<DisposalWhPublicationDetail>> entry : groupAndSum.entrySet()) {
                        if (Objects.nonNull(entry.getKey())/// HoanNNT -- SSV -- 13/05
                                && CollectionUtils.isNotEmpty(entry.getValue())) {
                            row = sheet.getRow(currentRow);
                            if (Objects.isNull(row)) {
                                row = sheet.createRow(currentRow);
                            }
                            /// Sum data
                            var sumTotalAmount = entry.getValue().stream()
                                    .filter(Objects::nonNull)
                                    .map(DisposalWhPublicationDetail::getTotalAmount)
                                    .filter(Objects::nonNull)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                                    .doubleValue();
                            var sumTotalPublications = entry.getValue().stream()
                                    .filter(Objects::nonNull)
                                    .map(DisposalWhPublicationDetail::getTotalPublications)
                                    .filter(Objects::nonNull)
                                    .reduce(0, Integer::sum);
                            /// Cột A - Tên thẻ (NameCardPortal || NameL2)
                            cellA = row.createCell(0);
                            if (Strings.isNotBlank(entry.getKey())
                                    && Objects.nonNull(mapCommondity.get(entry.getKey()))
                                    && Strings.isNotBlank(mapCommondity.get(entry.getKey()).getNameCardPortal())) {
                                cellA.setCellValue(mapCommondity.get(entry.getKey()).getNameCardPortal());
                            } else {
                                cellA.setCellValue(mapCommondity.get(entry.getKey()).getName());
                            }
                            cellA.setCellStyle(cellStyleWrapText);
                            /// Cột B - Tổng sl xuất dùng (sumTotalPublications)
                            cellB = row.createCell(1);
                            cellB.setCellValue(sumTotalPublications);
                            cellB.setCellStyle(cellStyleWrapText);
                            /// Cột C - Đơn giá trung bình (sumTotalAmount/sumTotalPublications)
                            cellC = row.createCell(2);
                            cellC.setCellValue(new BigDecimal(sumTotalAmount / sumTotalPublications)
                                    .setScale(2, RoundingMode.HALF_UP)
                                    .doubleValue());
                            cellC.setCellStyle(cellFormatNumber);
                            /// Cột D - Tổng tèn (sumTotalAmount)
                            cellD = row.createCell(3);
                            cellD.setCellValue(new BigDecimal(sumTotalAmount)
                                    .setScale(2, RoundingMode.HALF_UP)
                                    .doubleValue());
                            cellD.setCellStyle(cellFormatNumber);

                            currentRow++;
                        }
                    }
                }
                // 4. Tự động điều chỉnh độ rộng cột
                for (int i = 0; i < 4; i++) {
                    sheet.setColumnWidth(i, 20 * 256);
                }
                // Set font Times New Roman cho tất cả các cell trong sheet
                Font fontAll = workbook.createFont();
                fontAll.setFontName("Times New Roman");
                fontAll.setFontHeightInPoints((short) 12);
                Font fontAllHeader = workbook.createFont();
                fontAllHeader.setFontName("Times New Roman");
                fontAllHeader.setFontHeightInPoints((short) 15);
                fontAllHeader.setBold(true);
                int lastRowNum = sheet.getLastRowNum();
                for (int rowIdx = 0; rowIdx <= lastRowNum; rowIdx++) {
                    Row rowItem = sheet.getRow(rowIdx);
                    if (rowItem != null) {
                        int lastCellNum = rowItem.getLastCellNum();
                        if (lastCellNum < 0) lastCellNum = 4;
                        for (int colIdx = 0; colIdx < lastCellNum; colIdx++) {
                            Cell cell = rowItem.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                            if (cell != null) {
                                CellStyle style = workbook.createCellStyle();
                                style.cloneStyleFrom(cell.getCellStyle());
                                if (rowIdx == 0) {
                                    style.setFont(fontAllHeader);
                                } else {
                                    style.setFont(fontAll);
                                }
                                cell.setCellStyle(style);
                            }
                        }
                    }
                }
                // 5. Ghi workbook ra file
                workbook.write(outputStream);
            } catch (IOException e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        /// CR_050 - END
        MultipartFile fileSave = new MockMultipartFile(GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH,
                GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                outputStream.toByteArray());
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(fileSave)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                Status.SYSTEM_FILE, request);
        try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(outputStream.toByteArray())) {
            var pdfBytes = xlsx2PdfService.convert(excelInputStream);
            if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                fileSevices.saveFilePdf(GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH_PDF,
                        GlobalConstant.CONNTENT_TYPE_PDF,
                        pdfBytes,
                        refId, code,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType());
            } else {
                log.info("Lỗi khi chuyển file sang dạng pdf");
            }
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
        }
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        dto.setFileName(GlobalConstant.FILE_NAME_TONG_HOP_GUI_KINH_DOANH);
        dto.setFileName(GlobalConstant.CONNTENT_TYPE_XLSX);
        // Chuyển đổi mảng byte sang chuỗi Base64
        String base64Encoded = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        dto.setContentType(base64Encoded);
        return dto;
    }

    // File Đề nghị hạch toán
    public ExternalApprovalBase64FileUploadDTO exportRecommendAccounting(String code, Long refId, String type) {
        StringBuilder fileLocation = new StringBuilder();
        if (GlobalConstant.TRINH_PHE_DUYET_VAT_TU.equals(type)) {
            fileLocation.append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                    .append(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_HOA_DON)
                    .toString();
        } else {
            fileLocation.append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                    .append(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN)
                    .toString();
        }

        var data = nativeQueryRepository.getDataRecommendAccountingByCode(code);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(data)) {
            try {
                Resource resource = new ClassPathResource(fileLocation.toString());
                var byteData = resource.getContentAsByteArray();
                InputStream inputStream = new ByteArrayInputStream(byteData);
                Workbook workbook = new XSSFWorkbook(inputStream);
                Sheet sheet = workbook.getSheet("DN T.TOAN");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("DN T.TOAN");
                }
                // Set font Times New Roman size 12 cho text bình thường và size 15 cho header/tổng
                Font fontNormal = workbook.createFont();
                fontNormal.setFontName("Times New Roman");
                fontNormal.setFontHeightInPoints((short) 12);
                Font fontHeader = workbook.createFont();
                fontHeader.setFontName("Times New Roman");
                fontHeader.setFontHeightInPoints((short) 15);
                fontHeader.setBold(false);
                // Set font cho header rows (rows 0-2 thường là header)
                for (int rowIdx = 0; rowIdx <= 2; rowIdx++) {
                    Row headerRow = sheet.getRow(rowIdx);
                    if (Objects.nonNull(headerRow)) {
                        for (int colIdx = 0; colIdx < 10; colIdx++) {
                            Cell cell = headerRow.getCell(colIdx);
                            if (Objects.nonNull(cell)) {
                                CellStyle style = workbook.createCellStyle();
                                style.cloneStyleFrom(cell.getCellStyle());
                                style.setFont(fontHeader);
                                cell.setCellStyle(style);
                            }
                        }
                    }
                }
                // Ngày trình duyệt (C4)
                Row rowTrinhDuyet = sheet.getRow(3);
                if (Objects.isNull(rowTrinhDuyet)) {
                    rowTrinhDuyet = sheet.createRow(3);
                }
                Cell cellTrinhDuyet = rowTrinhDuyet.getCell(2);
                if (Objects.isNull(cellTrinhDuyet)) {
                    cellTrinhDuyet = rowTrinhDuyet.createCell(2);
                }
                StringBuilder ngayTrinhduyet = new StringBuilder();
                ngayTrinhduyet.append("Hà Nội,");
                if (Objects.nonNull(data.getFirst().getCreatedDTG())) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(data.getFirst().getCreatedDTG());
                    ngayTrinhduyet.append(" Ngày ").append(calendar.get(Calendar.DAY_OF_MONTH));
                    ngayTrinhduyet.append(" tháng ").append(calendar.get(Calendar.MONTH) + 1);
                    ngayTrinhduyet.append(" năm ").append(calendar.get(Calendar.YEAR));
                }
                cellTrinhDuyet.setCellValue(ngayTrinhduyet.toString());
                /// Tên người trình B-14
                CellStyle cellFormatWrapTextNoBorder = getCellStyleWrapTextNoBorder(workbook);
                Font fontWrapTextNoBorder = workbook.createFont();
                fontWrapTextNoBorder.setFontName("Times New Roman");
                fontWrapTextNoBorder.setFontHeightInPoints((short) 12);
                cellFormatWrapTextNoBorder.setFont(fontWrapTextNoBorder);
                CellStyle cellFormatNonWrapTextNoBorder = getCellStyleNonWrapTextNoBorder(workbook);
                Font fontNonWrapTextNoBorder = workbook.createFont();
                fontNonWrapTextNoBorder.setFontName("Times New Roman");
                fontNonWrapTextNoBorder.setFontHeightInPoints((short) 12);
                cellFormatNonWrapTextNoBorder.setFont(fontNonWrapTextNoBorder);
                String username = Utils.getUserName();
                AdmEmpDTO admEmployeeDetailsDTO = userUtils.getUser(username);
                String fullName = Optional.ofNullable(admEmployeeDetailsDTO)
                        .map(AdmEmpDTO::getFullName)
                        .filter(StringUtils::isNotEmpty)
                        .orElse("Lỗi khi lấy thông tin người dùng từ api admin");
                Row rowUserFullName = sheet.getRow(13);
                if (Objects.isNull(rowUserFullName)) {
                    rowUserFullName = sheet.createRow(13);
                }
                Cell cellUserFullName = rowUserFullName.getCell(0);
                if (Objects.isNull(cellUserFullName)) {
                    cellUserFullName = rowUserFullName.createCell(0);
                }
                cellUserFullName.setCellValue(GlobalConstant.TEXT_MY_NAME
                        + GlobalConstant.TEXT_COLON
                        + " " + fullName);
                cellUserFullName.setCellStyle(cellFormatNonWrapTextNoBorder);

                CellStyle cellFormatNumber = getCellFormatNumberNoBorder(workbook);
                Font fontNumber = workbook.createFont();
                fontNumber.setFontName("Times New Roman");
                fontNumber.setFontHeightInPoints((short) 12);
                cellFormatNumber.setFont(fontNumber);
                // Số tiền xuất dùng => number(C16)(D16 nếu là Vật tư + text(E16)
                if (Objects.nonNull(data.getFirst().getXuatDung())) {
                    Row rowSoTienXuatDung = sheet.getRow(15);
                    if (Objects.isNull(rowSoTienXuatDung)) {
                        rowSoTienXuatDung = sheet.createRow(15);
                    }
                    // number
                    Cell cellSoTienXuatDungNumber = null;
                    cellSoTienXuatDungNumber = rowSoTienXuatDung.getCell(0);
                    if (Objects.isNull(cellSoTienXuatDungNumber)) {
                        cellSoTienXuatDungNumber = rowSoTienXuatDung.createCell(0);
                    }
                    var soTien = Objects.nonNull(data.getFirst().getXuatDung()) ? data.getFirst().getXuatDung()
                            : BigDecimal.ZERO;
                    var soTienStr = CurrencyUtils.convertNumberToCurrency(soTien, new DecimalFormat("#,###"));
                    if (GlobalConstant.TRINH_PHE_DUYET_VAT_TU.equals(type)) {
                        cellSoTienXuatDungNumber.setCellValue(GlobalConstant.TEXT_CONTENT_FILE_DE_NGHI_VAT_TU
                                + " "
                                + soTienStr + " "
                                + GlobalConstant.TEXT_VND_UNIT);
                    } else {
                        cellSoTienXuatDungNumber.setCellValue(GlobalConstant.TEXT_CONTENT_FILE_DE_NGHI_PHOI_THE
                                + " "
                                + soTienStr + " "
                                + GlobalConstant.TEXT_VND_UNIT);
                    }
                    CellStyle styleSoTien = workbook.createCellStyle();
                    styleSoTien.cloneStyleFrom(cellFormatNonWrapTextNoBorder);
                    Font fontSoTien = workbook.createFont();
                    fontSoTien.setFontName("Times New Roman");
                    fontSoTien.setFontHeightInPoints((short) 15);
                    fontSoTien.setBold(true);
                    styleSoTien.setFont(fontSoTien);
                    cellSoTienXuatDungNumber.setCellStyle(styleSoTien);
                    // text
                    Row rowSoTienXuatDungText = sheet.getRow(16);
                    if (Objects.isNull(rowSoTienXuatDungText)) {
                        rowSoTienXuatDungText = sheet.createRow(16);
                    }
                    // text
                    Cell cellSoTienXuatDungText = rowSoTienXuatDungText.getCell(0);
                    if (Objects.isNull(cellSoTienXuatDungText)) {
                        cellSoTienXuatDungText = rowSoTienXuatDungText.createCell(0);
                    }
                    cellSoTienXuatDungText.setCellValue("Bằng chữ: "
                            + (CurrencyUtils
                                    .convertNumberToCurrencyText(data.getFirst().getXuatDung()))
                            + GlobalConstant.TEXT_WHITE_SPACE /// HoanNNT SSV - 14/05
                            + GlobalConstant.TEXT_VND); /// HoanNNT SSV - 14/05
                    CellStyle italicStyle = workbook.createCellStyle();
                    Font italicFont = workbook.createFont();
                    italicFont.setFontName("Times New Roman");
                    italicFont.setFontHeightInPoints((short) 12);
                    italicFont.setItalic(true);
                    italicStyle.setFont(italicFont);
                    italicStyle.setWrapText(false);
                    cellSoTienXuatDungText.setCellStyle(italicStyle);

                }
                // Nội dung (A19)
                Row rowNoiDung = sheet.getRow(17);
                if (Objects.isNull(rowNoiDung)) {
                    rowNoiDung = sheet.createRow(17);
                }
                Cell cellNoiDung = rowNoiDung.getCell(0);
                if (Objects.isNull(cellNoiDung)) {
                    cellNoiDung = rowNoiDung.createCell(0);
                }
                Calendar current = Calendar.getInstance();
                if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equalsIgnoreCase(type)) {
                    StringBuilder noiDung = new StringBuilder();
                    noiDung.append("Nội dung: Đề nghị hạch toán chi phí phôi ấn phẩm thẻ in tại HO ");
                    current.setTime(new Date());
                    noiDung.append("tháng ").append(current.get(Calendar.MONTH) + 1);
                    noiDung.append(".").append(current.get(Calendar.YEAR));
                    cellNoiDung.setCellValue(noiDung.toString());
                    cellNoiDung.setCellStyle(getCellStyleNonWrapTextNoBorder(workbook));

                }
                if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equalsIgnoreCase(type)) {
                    // Nếu là vật tư thì bỏ
                    // Ngày trình duyệt - Footer (A31)+(C31)+(E31)
                    Row rowNgayTrinhDuyetFooter = sheet.getRow(30);
                    if (Objects.isNull(rowNgayTrinhDuyetFooter)) {
                        rowNgayTrinhDuyetFooter = sheet.createRow(30);
                    }
                    Cell cellNgayTrinhDuyetFooterA31 = rowNgayTrinhDuyetFooter.getCell(0);
                    if (Objects.isNull(cellNgayTrinhDuyetFooterA31)) {
                        cellNgayTrinhDuyetFooterA31 = rowNgayTrinhDuyetFooter.createCell(0);
                    }
                    Cell cellNgayTrinhDuyetFooterC31 = rowNgayTrinhDuyetFooter.getCell(2);
                    if (Objects.isNull(cellNgayTrinhDuyetFooterC31)) {
                        cellNgayTrinhDuyetFooterC31 = rowNgayTrinhDuyetFooter.createCell(2);
                    }
                    Cell cellNgayTrinhDuyetFooterE31 = rowNgayTrinhDuyetFooter.getCell(4);
                    if (Objects.isNull(cellNgayTrinhDuyetFooterE31)) {
                        cellNgayTrinhDuyetFooterE31 = rowNgayTrinhDuyetFooter.createCell(4);
                    }

                    StringBuilder ngayTrinhduyetFooter = new StringBuilder();
                    if (Objects.nonNull(data.getFirst().getCreatedDTG())) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(data.getFirst().getCreatedDTG());
                        ngayTrinhduyetFooter.append("Ngày ").append(calendar.get(Calendar.DAY_OF_MONTH));
                        ngayTrinhduyetFooter.append(" tháng ").append(calendar.get(Calendar.MONTH) + 1);
                        ngayTrinhduyetFooter.append(" năm ").append(calendar.get(Calendar.YEAR));
                    } else {
                        ngayTrinhduyetFooter.append("Ngày ").append(current.get(Calendar.DAY_OF_MONTH));
                        ngayTrinhduyetFooter.append(" tháng ").append(current.get(Calendar.MONTH) + 1);
                        ngayTrinhduyetFooter.append(" năm ").append(current.get(Calendar.YEAR));
                    }
                    cellNgayTrinhDuyetFooterA31.setCellValue(ngayTrinhduyetFooter.toString());
                    cellNgayTrinhDuyetFooterC31.setCellValue(ngayTrinhduyetFooter.toString());
                    cellNgayTrinhDuyetFooterE31.setCellValue(ngayTrinhduyetFooter.toString());
                }

                /// Bổ sung chữ ký
                var order = disposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);

                if (GlobalConstant.TRINH_PHE_DUYET_VAT_TU.equals(type)) {
                    // ROW THEO TEMPLATE
                    int ROW_NGUOI_DE_NGHI = 30; // Excel row
                    int ROW_LANH_DAO = 37; // Excel row

                    // 1. Người đề nghị + Phụ trách đơn vị (row 26)
                    Row rowSign1 = sheet.getRow(ROW_NGUOI_DE_NGHI);
                    if (rowSign1 == null) {
                        rowSign1 = sheet.createRow(ROW_NGUOI_DE_NGHI);
                    }
                    rowSign1.setHeightInPoints(22);

                    // Người đề nghị (merge B-C → ghi tại B)
                    Cell cellNguoiDeNghi = rowSign1.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellNguoiDeNghi.setCellValue(
                            Strings.isNotBlank(order.getRequesterUser())
                                    ? order.getRequesterUser()
                                    : "");
                    CellStyle styleBold1 = getCellBoldNoBorder(workbook);
                    Font fontBold1 = workbook.createFont();
                    fontBold1.setFontName("Times New Roman");
                    fontBold1.setFontHeightInPoints((short) 12);
                    fontBold1.setBold(true);
                    styleBold1.setFont(fontBold1);
                    cellNguoiDeNghi.setCellStyle(styleBold1);

                    // Phụ trách đơn vị (merge D-E → ghi tại D)
                    Cell cellPhuTrach = rowSign1.getCell(3, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellPhuTrach.setCellValue(
                            Strings.isNotBlank(order.getUnitInChargeUser())
                                    ? order.getUnitInChargeUser()
                                    : "");
                    CellStyle styleBold2 = getCellBoldNoBorder(workbook);
                    Font fontBold2 = workbook.createFont();
                    fontBold2.setFontName("Times New Roman");
                    fontBold2.setFontHeightInPoints((short) 12);
                    fontBold2.setBold(true);
                    styleBold2.setFont(fontBold2);
                    cellPhuTrach.setCellStyle(styleBold2);

                    // 2. Lãnh đạo (row 32, merge A-E)
                    Row rowLeader = sheet.getRow(ROW_LANH_DAO);
                    if (rowLeader == null) {
                        rowLeader = sheet.createRow(ROW_LANH_DAO);
                    }
                    rowLeader.setHeightInPoints(22);

                    // Merge A-E → ghi tại A
                    Cell cellLanhDao = rowLeader.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellLanhDao.setCellValue(
                            Strings.isNotBlank(order.getLeaderUser())
                                    ? order.getLeaderUser()
                                    : "");
                    CellStyle styleBold3 = getCellBoldNoBorder(workbook);
                    Font fontBold3 = workbook.createFont();
                    fontBold3.setFontName("Times New Roman");
                    fontBold3.setFontHeightInPoints((short) 12);
                    fontBold3.setBold(true);
                    styleBold3.setFont(fontBold3);
                    cellLanhDao.setCellStyle(styleBold3);
                } else {

                    // 1. Row gốc chữ ký trong template
                    int BASE_SIGN_ROW = 35;
                    int OFFSET = 3;

                    int rowChuKy = BASE_SIGN_ROW + OFFSET;

                    Row rowTenNguoiKy1 = sheet.getRow(rowChuKy);
                    if (rowTenNguoiKy1 == null) {
                        rowTenNguoiKy1 = sheet.createRow(rowChuKy);
                    }
                    rowTenNguoiKy1.setHeightInPoints(22);

                    // Người đề nghị (A)
                    Cell cellNguoiDeNghi = rowTenNguoiKy1.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellNguoiDeNghi.setCellValue(
                            Strings.isNotBlank(order.getRequesterUser()) ? order.getRequesterUser() : "");
                    CellStyle styleBold4 = getCellBoldNoBorder(workbook);
                    Font fontBold4 = workbook.createFont();
                    fontBold4.setFontName("Times New Roman");
                    fontBold4.setFontHeightInPoints((short) 12);
                    fontBold4.setBold(true);
                    styleBold4.setFont(fontBold4);
                    cellNguoiDeNghi.setCellStyle(styleBold4);

                    // Phụ trách đơn vị (C)
                    Cell cellPhuTrachDonVi = rowTenNguoiKy1.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellPhuTrachDonVi.setCellValue(
                            Strings.isNotBlank(order.getUnitInChargeUser()) ? order.getUnitInChargeUser() : "");
                    CellStyle styleBold5 = getCellBoldNoBorder(workbook);
                    Font fontBold5 = workbook.createFont();
                    fontBold5.setFontName("Times New Roman");
                    fontBold5.setFontHeightInPoints((short) 12);
                    fontBold5.setBold(true);
                    styleBold5.setFont(fontBold5);
                    cellPhuTrachDonVi.setCellStyle(styleBold5);

                    // Lãnh đạo (E)
                    Cell cellLanhDao = rowTenNguoiKy1.getCell(4, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellLanhDao.setCellValue(
                            Strings.isNotBlank(order.getLeaderUser()) ? order.getLeaderUser() : "");
                    CellStyle styleBold6 = getCellBoldNoBorder(workbook);
                    Font fontBold6 = workbook.createFont();
                    fontBold6.setFontName("Times New Roman");
                    fontBold6.setFontHeightInPoints((short) 12);
                    fontBold6.setBold(true);
                    styleBold6.setFont(fontBold6);
                    cellLanhDao.setCellStyle(styleBold6);
                }

                // Set font Times New Roman cho tất cả các cell trong sheet
                Font fontAllSheet = workbook.createFont();
                fontAllSheet.setFontName("Times New Roman");
                fontAllSheet.setFontHeightInPoints((short) 12);
                Font fontAllSheetHeader = workbook.createFont();
                fontAllSheetHeader.setFontName("Times New Roman");
                fontAllSheetHeader.setFontHeightInPoints((short) 15);
                fontAllSheetHeader.setBold(true);
                int lastRowNumSheet = sheet.getLastRowNum();
                for (int rowIdx = 0; rowIdx <= lastRowNumSheet; rowIdx++) {
                    Row row = sheet.getRow(rowIdx);
                    if (row != null) {
                        int lastCellNum = row.getLastCellNum();
                        if (lastCellNum < 0) lastCellNum = 10;
                        for (int colIdx = 0; colIdx < lastCellNum; colIdx++) {
                            Cell cell = row.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                            if (cell != null) {
                                CellStyle style = workbook.createCellStyle();
                                style.cloneStyleFrom(cell.getCellStyle());
                                if (rowIdx <= 2) {
                                    style.setFont(fontAllSheetHeader);
                                } else {
                                    style.setFont(fontAllSheet);
                                }
                                cell.setCellStyle(style);
                            }
                        }
                    }
                }

                // 5. Ghi workbook ra file
                workbook.write(outputStream);

            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        String fileNamExcel = GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN;
        if (GlobalConstant.TRINH_PHE_DUYET_VAT_TU.equalsIgnoreCase(type)) {
            fileNamExcel = GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_HOA_DON;
        }
        MultipartFile fileSave = new MockMultipartFile(fileNamExcel,
                fileNamExcel,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                outputStream.toByteArray());
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(fileSave)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                Status.SYSTEM_FILE, request);
        try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(outputStream.toByteArray())) {
            var pdfBytes = xlsx2PdfService.convert(excelInputStream);
            if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                String fileName = GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_PDF;
                if (GlobalConstant.TRINH_PHE_DUYET_VAT_TU.equalsIgnoreCase(type)) {
                    fileName = GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN_HOA_DON_PDF;
                }
                fileSevices.saveFilePdf(fileName,
                        GlobalConstant.CONNTENT_TYPE_PDF,
                        pdfBytes,
                        refId, code,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType());
            } else {
                log.info("Lỗi khi chuyển file sang dạng pdf");
            }
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
        }
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        dto.setFileName(GlobalConstant.FILE_NAME_DE_NGHI_HACH_TOAN);
        dto.setFileName(GlobalConstant.CONNTENT_TYPE_XLSX);
        // Chuyển đổi mảng byte sang chuỗi Base64
        String base64Encoded = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        dto.setContentType(base64Encoded);
        return dto;
    }

    // Số lượng phát hành thẻ theo loại thẻ và chi nhánh phát hành
    public ExternalApprovalBase64FileUploadDTO exportQuantityAllocation(String code, Long refId, String type) {
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG)
                .toString();

        var data = nativeQueryRepository.getDataQuantityAllocationByCode(code);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(data)) {
            try {
                /// HoanNNT SSV - 14/05 - begin
                LocalDate currentDate = LocalDate.now();
                LocalDate lastMonthDate = currentDate.minusMonths(1);

                String monthFormatted = String.format("%02d", lastMonthDate.getMonthValue());
                int year = lastMonthDate.getYear();
                /// HoanNNT SSV - 14/05 - end
                Resource resource = new ClassPathResource(fileLocation);
                var byteData = resource.getContentAsByteArray();
                InputStream inputStream = new ByteArrayInputStream(byteData);
                Workbook workbook = new XSSFWorkbook(inputStream);
                Sheet sheet = workbook.getSheet("bang ke phan bo so luong");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("bang ke phan bo so luong");
                }
                // Set font Times New Roman size 12 cho text bình thường và size 15 cho header/tổng
                Font fontNormal = workbook.createFont();
                fontNormal.setFontName("Times New Roman");
                fontNormal.setFontHeightInPoints((short) 12);
                Font fontHeader = workbook.createFont();
                fontHeader.setFontName("Times New Roman");
                fontHeader.setFontHeightInPoints((short) 15);
                fontHeader.setBold(true);

                // Xử lý data
                List<QuantityAllocation> listThe = data.stream()
                        .collect(Collectors.toMap(
                                el -> el.getMaPhoiThe() + el.getPhoiThe(),
                                el -> el,
                                (e1, e2) -> e1))
                        .values()
                        .stream().toList();
                Map<String, List<QuantityAllocation>> listTheGroupByNhomThe = listThe.stream()
                        .collect(
                                Collectors.groupingBy(el -> (Strings.isNotBlank(el.getNhomThe()) ? el.getNhomThe() : "")
                                        + el.getTenNhomThe()));
                Map<String, List<QuantityAllocation>> listDataGroupByMaPgdC2 = data.stream()
                        .collect(Collectors
                                .groupingBy(el -> (Strings.isNotBlank(el.getMaPgdC2()) ? el.getMaPgdC2() : "") +
                                        (Strings.isNotBlank(el.getPgdC2()) ? el.getPgdC2() : "")));
                /// HoanNNT SSV - 14/05 - begin Generate title
                Row rowTitle = sheet.createRow(0);
                Cell cellTitle = rowTitle.createCell(1);
                if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equals(type)) {
                    cellTitle.setCellValue(GlobalConstant.TEXT_EXCEL_SUM_PHI_PHOI_THE_SU_DUNG
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_THANG.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + monthFormatted
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_NAM.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + year);
                } else {
                    cellTitle.setCellValue(GlobalConstant.TEXT_EXCEL_SUM_PHI_VAT_TU_SU_DUNG
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_THANG.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + monthFormatted
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_NAM.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + year);
                }
                CellStyle titleStyle = getCellBoldNoBorder(workbook);
                titleStyle.setFont(fontHeader);
                cellTitle.setCellStyle(titleStyle);

                /// HoanNNT SSV - 14/05 - end Generate title
                // Generate header
                Row rowHeader1;
                Row rowHeader2;
                Cell cellHeader1;
                Cell cellHeader2;
                int cellNumberHeader1 = 3; // Bắt đầu từ D-3
                int cellNumberHeader2 = 3; // Bắt đầu từ D-4
                Map<String, Integer> mapCellNumber = new HashMap<>();
                CellStyle cellFormatNumber = getCellFormatNumber(workbook);
                cellFormatNumber.setFont(fontNormal);
                CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
                cellStyleWrapText.setFont(fontNormal);
                CellStyle cellFormatNumberAndBold = getCellFormatNumberAndBold(workbook);
                cellFormatNumberAndBold.setFont(fontHeader);
                // SET ALIGN LEFT

                CellStyle headerLeftStyle = workbook.createCellStyle();
                headerLeftStyle.cloneStyleFrom(getCellStyleHeader1(workbook));
                headerLeftStyle.setAlignment(HorizontalAlignment.LEFT);
                headerLeftStyle.setFont(fontNormal);

                for (Map.Entry<String, List<QuantityAllocation>> entry : listTheGroupByNhomThe.entrySet()) {
                    // Generate header1 (D-3 => ?)
                    rowHeader1 = sheet.getRow(2);
                    if (Objects.isNull(rowHeader1)) {
                        rowHeader1 = sheet.createRow(2);
                    }

                    cellHeader1 = rowHeader1.getCell(cellNumberHeader1);
                    if (Objects.isNull(cellHeader1)) {
                        cellHeader1 = rowHeader1.createCell(cellNumberHeader1);
                    }
                    // setHeader1
                    cellHeader1.setCellValue(entry.getValue().getFirst().getTenNhomThe());
                    CellStyle header1Style = getCellStyleHeader1(workbook);
                    header1Style.setFont(fontHeader);
                    cellHeader1.setCellStyle(header1Style);
                    for (QuantityAllocation quantityAllocation : entry.getValue()) {
                        // Generate header1 (D-4 => ?)
                        rowHeader2 = sheet.getRow(3);
                        if (Objects.isNull(rowHeader2)) {
                            rowHeader2 = sheet.createRow(3);
                        }
                        cellHeader2 = rowHeader2.getCell(cellNumberHeader2);
                        if (Objects.isNull(cellHeader2)) {
                            cellHeader2 = rowHeader2.createCell(cellNumberHeader2);
                        }
                        // setHeader1
                        cellHeader2.setCellValue(
                                Strings.isNotBlank(quantityAllocation.getPhoiThe()) ? quantityAllocation.getPhoiThe()
                                        : "");
                        cellHeader2.setCellStyle(cellStyleWrapText);
                        if (cellNumberHeader1 != cellNumberHeader2) {
                            cellHeader1 = rowHeader1.createCell(cellNumberHeader2);
                            cellHeader1.setCellStyle(cellStyleWrapText);
                        }
                        // Lưu lại để biết mã phôi thẻ hiện tại nằm ở col nào để gen data vào
                        mapCellNumber.put(
                                (Strings.isNotBlank(quantityAllocation.getMaPhoiThe())
                                        ? quantityAllocation.getMaPhoiThe()
                                        : "")
                                        + (Strings.isNotBlank(quantityAllocation.getPhoiThe())
                                                ? quantityAllocation.getPhoiThe()
                                                : ""),
                                cellNumberHeader2);
                        cellNumberHeader2++;
                    }
                    // merge cellHeader1
                    if (cellNumberHeader1 != cellNumberHeader2 - 1) {
                        sheet.addMergedRegion(new CellRangeAddress(2, 2,
                                cellNumberHeader1, cellNumberHeader2 - 1));
                    }

                    cellNumberHeader1 = cellNumberHeader2;// Nhảy lên 1 cell
                }
                // cell SUM
                rowHeader1 = sheet.getRow(2);
                rowHeader2 = sheet.getRow(3);
                if (Objects.isNull(rowHeader1)) {
                    rowHeader1 = sheet.createRow(2);
                }
                if (Objects.isNull(rowHeader2)) {
                    rowHeader2 = sheet.createRow(3); /// HoanNNT -- SSV -- 15/05
                }
                Cell cellSumHeader = rowHeader1.getCell(cellNumberHeader1);
                if (Objects.isNull(cellSumHeader)) {
                    cellSumHeader = rowHeader1.createCell(cellNumberHeader1);
                }
                CellStyle sumHeaderStyle = getCellStyleHeader1(workbook);
                sumHeaderStyle.setFont(fontHeader);
                cellSumHeader.setCellStyle(sumHeaderStyle);
                cellSumHeader.setCellValue(GlobalConstant.TEXT_TONG);
                Cell cellSumHeader2 = rowHeader2.getCell(cellNumberHeader1);/// HoanNNT -- SSV -- 15/05
                if (Objects.isNull(cellSumHeader2)) {
                    cellSumHeader2 = rowHeader2.createCell(cellNumberHeader1);/// HoanNNT -- SSV -- 15/05
                    cellSumHeader2.setCellStyle(cellStyleWrapText);
                }
                sheet.setColumnWidth(cellNumberHeader1, 20 * 256); /// HoanNNT SSV - 16/07 hỗ trợ PDF
                sheet.addMergedRegion(new CellRangeAddress(2, 3,
                        cellNumberHeader1, cellNumberHeader1));

                // generateData
                int rowNumberData = 4; // Bắt đầu từ A5
                int stt = 1;
                Row rowData;
                Cell cellData;
                for (Map.Entry<String, List<QuantityAllocation>> entry : listDataGroupByMaPgdC2.entrySet()) {
                    rowData = sheet.getRow(rowNumberData);
                    if (Objects.isNull(rowData)) {
                        rowData = sheet.createRow(rowNumberData);
                    }
                    // STT - A
                    cellData = rowData.getCell(0);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(0);
                    }
                    cellData.setCellValue(stt);
                    CellStyle dataHeaderStyle = getCellStyleHeader1(workbook);
                    dataHeaderStyle.setFont(fontNormal);
                    cellData.setCellStyle(dataHeaderStyle);
                    // MÃ PGD CẤP 2 - B
                    cellData = rowData.getCell(1);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(1);
                    }
                    cellData.setCellValue(entry.getValue().getFirst().getMaPgdC2());
                    cellData.setCellStyle(dataHeaderStyle);
                    // PGD CẤP 2 - C
                    cellData = rowData.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellData.setCellValue(entry.getValue().getFirst().getPgdC2());
                    cellData.setCellStyle(headerLeftStyle);

                    // map lại số lượng theo phôi thẻ
                    var dataWithPhoiThe = entry.getValue().stream()
                            .collect(Collectors.toMap(
                                    el -> el.getPhoiThe() + "|" + el.getMaPhoiThe(),
                                    el -> el,
                                    (e1, e2) -> {
                                        e1.setPhiPhoiThe((Objects.nonNull(e1.getPhiPhoiThe()) ? e1.getPhiPhoiThe()
                                                : BigDecimal.ZERO)
                                                .add((Objects.nonNull(e2.getPhiPhoiThe()) ? e2.getPhiPhoiThe()
                                                        : BigDecimal.ZERO)));
                                        return e1;
                                    }))
                            .values() // Lấy giá trị từ Map
                            .stream() // Chuyển về Stream
                            .collect(Collectors.toList()); // Chuyển thành List
                    for (QuantityAllocation quantityAllocation : dataWithPhoiThe) {
                        var key = (Strings.isNotBlank(quantityAllocation.getMaPhoiThe())
                                ? quantityAllocation.getMaPhoiThe()
                                : "")
                                + (Strings.isNotBlank(quantityAllocation.getPhoiThe()) ? quantityAllocation.getPhoiThe()
                                        : "");
                        if (Objects.nonNull(mapCellNumber.get(key))) {
                            int cellNumber = mapCellNumber.get(key);
                            for (int i = 0; i <= listThe.size() + 3; i++) {
                                if (i == cellNumber - 3) {
                                    cellData = rowData.getCell(cellNumber);
                                    if (Objects.isNull(cellData)) {
                                        cellData = rowData.createCell(cellNumber);
                                    }
                                    cellData.setCellValue(Objects.nonNull(quantityAllocation.getPhiPhoiThe())
                                            ? quantityAllocation.getPhiPhoiThe().setScale(2, RoundingMode.HALF_UP)
                                                    .doubleValue()
                                            : 0D);
                                    cellData.setCellStyle(cellFormatNumber);
                                } else if (i + 3 < listThe.size() + 3) {
                                    /// HoanNNT SSV - 14/05 - begin
                                    cellData = rowData.getCell(i + 3);
                                    if (Objects.isNull(cellData)) {
                                        cellData = rowData.createCell(i + 3);
                                        cellData.setCellStyle(cellFormatNumber);
                                    }
                                    /// HoanNNT SSV - 14/05 - end
                                } else if (i == listThe.size() + 3) {
                                    cellData = rowData.createCell(i);
                                    cellData.setCellStyle(cellFormatNumber);
                                    cellData.setCellFormula("SUM(D" + (rowNumberData + 1)
                                            + ":" + getAlphabetFromIndex(cellNumberHeader1 - 1) + (rowNumberData + 1)
                                            + ")");
                                }
                            }
                        }
                    }
                    rowNumberData++;
                    stt++;
                }
                // generate Footer
                // Hàng tính tổng (rowNumberData-D =>)
                Row rowSum = sheet.createRow(rowNumberData);
                Cell cellSum;
                for (int i = 0; i < listThe.size() + 3; i++) {
                    cellSum = rowSum.createCell(i);
                    if (i == 0) {
                        cellSum.setCellValue(GlobalConstant.TEXT_TONG);
                        CellStyle sumStyle = getCellStyleHeader1(workbook);
                        sumStyle.setFont(fontHeader);
                        cellSum.setCellStyle(sumStyle);
                    } else if (i > 2) {
                        String columnAlphabet = getAlphabetFromIndex(i);
                        cellSum.setCellFormula("SUM(" + columnAlphabet + "5:"
                                + columnAlphabet + (rowNumberData) + ")");
                        cellSum.setCellStyle(cellFormatNumberAndBold);
                    } else {
                        cellSum.setCellStyle(cellStyleWrapText);
                    }
                }
                sheet.addMergedRegion(new CellRangeAddress(rowNumberData, rowNumberData,
                        0, 2));
                /// Tổng ngang của tổng dọc =))
                cellSum = rowSum.createCell(cellNumberHeader1);
                cellSum.setCellStyle(cellFormatNumberAndBold);
                cellSum.setCellFormula("SUM(D" + (rowNumberData + 1)
                        + ":" + getAlphabetFromIndex(cellNumberHeader1 - 1) + (rowNumberData + 1) + ")");
                /// Chữ ký -- HoanNNT SSV - 14/05 -- begin
                int cellNumberNguoiLap = 2;
                int cellNumberPhoPhong = 4;
                if (listThe.size() > 7) {
                    cellNumberNguoiLap = Math.round((float) (listThe.size() + 3) / 4) - 1;
                    cellNumberPhoPhong = (listThe.size() + 3)
                            - Math.round((float) (listThe.size() + 3) / 4) - 1;
                }
                /// HoanNNT SSV - 14/05 -- end

                // rowNumberData
                int SIGNATURE_TITLE_OFFSET = 5; // Cách dòng tính tổng 5 row
                int SIGNATURE_NAME_OFFSET = 5; // 5 dòng giữa chức danh và tên

                // DÒNG CHỨC DANH
                int rowSignatureIndex = rowNumberData + SIGNATURE_TITLE_OFFSET;
                Row rowSignature = sheet.getRow(rowSignatureIndex);
                if (Objects.isNull(rowSignature)) {
                    rowSignature = sheet.createRow(rowSignatureIndex);
                }
                rowSignature.setHeightInPoints(22);

                // LẬP BẢNG
                Cell cellSignature = rowSignature.getCell(
                        cellNumberNguoiLap, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cellSignature.setCellValue(GlobalConstant.TEXT_LAP_BANG);
                CellStyle signatureStyle1 = getCellBoldNoBorder(workbook);
                signatureStyle1.setFont(fontNormal);
                cellSignature.setCellStyle(signatureStyle1); /// HoanNNT -- SSV - 15/05
                                                                           /// getCellBoldNoBorder

                // PHÓ PHÒNG
                cellSignature = rowSignature.getCell(
                        cellNumberPhoPhong, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equals(type)) {
                    cellSignature.setCellValue(GlobalConstant.TEXT_PHO_PHONG);
                } else {
                    cellSignature.setCellValue(GlobalConstant.TEXT_TRUONG_PHONG);
                }
                CellStyle signatureStyle2 = getCellBoldNoBorder(workbook);
                signatureStyle2.setFont(fontNormal);
                cellSignature.setCellStyle(signatureStyle2); /// HoanNNT -- SSV - 15/05
                                                                           /// getCellBoldNoBorder

                var order = disposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);

                // Bổ sung tên người kys
                if (Objects.nonNull(order)) {

                    int rowSignatureUserIndex = rowSignatureIndex + SIGNATURE_NAME_OFFSET;
                    Row rowSignatureUser = sheet.getRow(rowSignatureUserIndex);
                    if (Objects.isNull(rowSignatureUser)) {
                        rowSignatureUser = sheet.createRow(rowSignatureUserIndex);
                    }
                    rowSignatureUser.setHeightInPoints(22);

                    // Người lập bảng
                    Cell cellSignatureUser = rowSignatureUser.getCell(
                            cellNumberNguoiLap, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellSignatureUser.setCellValue(
                            Strings.isNotBlank(order.getCreateTableUser())
                                    ? order.getCreateTableUser()
                                    : "");
                    CellStyle signatureUserStyle1 = getCellBoldNoBorder(workbook);
                    signatureUserStyle1.setFont(fontNormal);
                    cellSignatureUser.setCellStyle(signatureUserStyle1); /// HoanNNT -- SSV - 15/05
                                                                                   /// getCellBoldNoBorder

                    // Phó phòng
                    cellSignatureUser = rowSignatureUser.getCell(
                            cellNumberPhoPhong, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellSignatureUser.setCellValue(
                            Strings.isNotBlank(order.getDeptManagerUser())
                                    ? order.getDeptManagerUser()
                                    : "");
                    CellStyle signatureUserStyle2 = getCellBoldNoBorder(workbook);
                    signatureUserStyle2.setFont(fontNormal);
                    cellSignatureUser.setCellStyle(signatureUserStyle2); /// HoanNNT -- SSV - 15/05
                                                                                   /// getCellBoldNoBorder
                }

                // Auto-fit các cột /// HoanNNT SSV - 16/07 hỗ trợ PDF
                for (int i = 1; i < cellNumberHeader1; i++) {
                    sheet.setColumnWidth(i, 20 * 256);
                }

                // Set font Times New Roman cho tất cả các cell trong sheet
                Font fontAllSheet2 = workbook.createFont();
                fontAllSheet2.setFontName("Times New Roman");
                fontAllSheet2.setFontHeightInPoints((short) 12);
                Font fontAllSheetHeader2 = workbook.createFont();
                fontAllSheetHeader2.setFontName("Times New Roman");
                fontAllSheetHeader2.setFontHeightInPoints((short) 15);
                fontAllSheetHeader2.setBold(true);
                int lastRowNumSheet2 = sheet.getLastRowNum();
                for (int rowIdx = 0; rowIdx <= lastRowNumSheet2; rowIdx++) {
                    Row row = sheet.getRow(rowIdx);
                    if (row != null) {
                        int lastCellNum = row.getLastCellNum();
                        if (lastCellNum < 0) lastCellNum = cellNumberHeader1 + 1;
                        for (int colIdx = 0; colIdx < lastCellNum; colIdx++) {
                            Cell cell = row.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                            if (cell != null) {
                                CellStyle style = workbook.createCellStyle();
                                style.cloneStyleFrom(cell.getCellStyle());
                                if (rowIdx <= 3 || (rowIdx == rowNumberData && colIdx == 0)) {
                                    style.setFont(fontAllSheetHeader2);
                                } else {
                                    style.setFont(fontAllSheet2);
                                }
                                cell.setCellStyle(style);
                            }
                        }
                    }
                }

                // 5. Ghi workbook ra file
                workbook.write(outputStream);
            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        MultipartFile fileSave = new MockMultipartFile(GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG,
                GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                outputStream.toByteArray());
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(fileSave)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                Status.SYSTEM_FILE, request);
        try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(outputStream.toByteArray())) {
            var pdfBytes = xlsx2PdfService.convert(excelInputStream);
            if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                fileSevices.saveFilePdf(GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG_PDF,
                        GlobalConstant.CONNTENT_TYPE_PDF,
                        pdfBytes,
                        refId, code,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType());
            } else {
                log.info("Lỗi khi chuyển file sang dạng pdf");
            }
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
        }
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        dto.setFileName(GlobalConstant.FILE_NAME_BANG_KE_PHAN_BO_SO_LUONG);
        dto.setFileName(GlobalConstant.CONNTENT_TYPE_XLSX);
        // Chuyển đổi mảng byte sang chuỗi Base64
        String base64Encoded = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        dto.setContentType(base64Encoded);
        return dto;
    }

    // Bảng phân bổ chi phí theo loại thẻ và chi nhánh phát hành
    public ExternalApprovalBase64FileUploadDTO exportAllocationTableByIssuingBranch(String code, Long refId,
            String type) {
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH)
                .toString();

        var data = nativeQueryRepository.getDataAllocationTableByIssuingBranchByCode(code);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(data)) {
            try {
                /// HoanNNT SSV - 14/05 - begin
                LocalDate currentDate = LocalDate.now();
                LocalDate lastMonthDate = currentDate.minusMonths(1);

                String monthFormatted = String.format("%02d", lastMonthDate.getMonthValue());
                int year = lastMonthDate.getYear();
                /// HoanNNT SSV - 14/05 - end

                Resource resource = new ClassPathResource(fileLocation);
                var byteData = resource.getContentAsByteArray();
                InputStream inputStream = new ByteArrayInputStream(byteData);
                Workbook workbook = new XSSFWorkbook(inputStream);
                Sheet sheet = workbook.getSheet("Sheet1");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Sheet1");
                }
                // Set font Times New Roman size 12 cho text bình thường và size 15 cho header/tổng
                Font fontNormal2 = workbook.createFont();
                fontNormal2.setFontName("Times New Roman");
                fontNormal2.setFontHeightInPoints((short) 12);
                Font fontHeader2 = workbook.createFont();
                fontHeader2.setFontName("Times New Roman");
                fontHeader2.setFontHeightInPoints((short) 15);
                fontHeader2.setBold(true);

                // Xử lý data
                List<QuantityAllocation> listThe = data.stream()
                        .collect(Collectors.toMap(
                                el -> el.getMaPhoiThe() + el.getPhoiThe(),
                                el -> el,
                                (e1, e2) -> e1))
                        .values()
                        .stream().toList();
                Map<String, List<QuantityAllocation>> listTheGroupByNhomThe = listThe.stream()
                        .collect(
                                Collectors.groupingBy(el -> (Strings.isNotBlank(el.getNhomThe()) ? el.getNhomThe() : "")
                                        + el.getTenNhomThe()));
                Map<String, List<QuantityAllocation>> listDataGroupByMaPgdC2 = data.stream()
                        .collect(Collectors
                                .groupingBy(el -> (Strings.isNotBlank(el.getMaPgdC2()) ? el.getMaPgdC2() : "") +
                                        (Strings.isNotBlank(el.getPgdC2()) ? el.getPgdC2() : "")));
                /// Tính đơn giá cho từng loại phôi thẻ CR_050
                Map<String, BigDecimal> unitPriceByCodeL2 = data.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> e.getMaPhoiThe() != null && e.getThanhTien() != null && e.getSoLuong() != null
                                && e.getSoLuong().compareTo(BigDecimal.ZERO) > 0)
                        .collect(Collectors.groupingBy(
                                QuantityAllocation::getMaPhoiThe,
                                Collectors.collectingAndThen(
                                        Collectors.toList(),
                                        list -> {
                                            var totalThanhTien = list.stream()
                                                    .map(QuantityAllocation::getThanhTien)
                                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                                            var totalSoLuong = list.stream()
                                                    .map(QuantityAllocation::getSoLuong)
                                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                                            return totalSoLuong.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                                                    : totalThanhTien.divide(totalSoLuong, 2, RoundingMode.HALF_UP);
                                        })));
                /// HoanNNT SSV - 14/05 - begin Generate title
                Row rowTitle = sheet.createRow(0);
                Cell cellTitle = rowTitle.createCell(0);
                if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equals(type)) {
                    cellTitle.setCellValue(GlobalConstant.TEXT_EXCEL_SUM_PHI_PHOI_THE_SU_DUNG
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_THANG.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + monthFormatted
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_NAM.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + year);
                } else {
                    cellTitle.setCellValue(GlobalConstant.TEXT_EXCEL_SUM_PHI_VAT_TU_SU_DUNG
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_THANG.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + monthFormatted
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + GlobalConstant.TEXT_NAM.toUpperCase()
                            + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                            + year);
                }
                CellStyle titleStyle2 = getCellBoldNoBorder(workbook);
                titleStyle2.setFont(fontHeader2);
                cellTitle.setCellStyle(titleStyle2);

                /// HoanNNT SSV - 14/05 - end Generate title
                // Generate header
                Row rowHeader1;
                Row rowHeader2;
                Row rowUnitPrice;
                Cell cellHeader1;
                Cell cellHeader2;
                Cell cellUnitPrice;
                int cellNumberHeader1 = 3; // Bắt đầu từ D-3
                int cellNumberHeader2 = 3; // Bắt đầu từ D-4
                Map<String, Integer> mapCellNumber = new HashMap<>();
                CellStyle cellFormatNumber = getCellFormatNumber(workbook);
                cellFormatNumber.setFont(fontNormal2);
                CellStyle cellFormatNumberAndBold = getCellFormatNumberAndBold(workbook);
                cellFormatNumberAndBold.setFont(fontHeader2);
                CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
                cellStyleWrapText.setFont(fontNormal2);
                for (Map.Entry<String, List<QuantityAllocation>> entry : listTheGroupByNhomThe.entrySet()) {
                    // Generate header1 (D-3 => ?)
                    rowHeader1 = sheet.getRow(2);
                    if (Objects.isNull(rowHeader1)) {
                        rowHeader1 = sheet.createRow(2);
                    }

                    cellHeader1 = rowHeader1.getCell(cellNumberHeader1);
                    if (Objects.isNull(cellHeader1)) {
                        cellHeader1 = rowHeader1.createCell(cellNumberHeader1);
                    }
                    // setHeader1
                    cellHeader1.setCellValue(entry.getValue().getFirst().getTenNhomThe());
                    CellStyle header1Style2 = getCellStyleHeader1(workbook);
                    header1Style2.setFont(fontHeader2);
                    cellHeader1.setCellStyle(header1Style2);

                    for (QuantityAllocation quantityAllocation : entry.getValue()) {
                        // Generate header1 (D-4 => ?)
                        rowHeader2 = sheet.getRow(3);
                        if (Objects.isNull(rowHeader2)) {
                            rowHeader2 = sheet.createRow(3);
                        }
                        cellHeader2 = rowHeader2.getCell(cellNumberHeader2);
                        if (Objects.isNull(cellHeader2)) {
                            cellHeader2 = rowHeader2.createCell(cellNumberHeader2);
                        }
                        // setHeader1
                        cellHeader2.setCellValue(
                                Strings.isNotBlank(quantityAllocation.getPhoiThe()) ? quantityAllocation.getPhoiThe()
                                        : "");
                        cellHeader2.setCellStyle(cellStyleWrapText);
                        if (cellNumberHeader1 != cellNumberHeader2) {
                            cellHeader1 = rowHeader1.createCell(cellNumberHeader2);
                            cellHeader1.setCellStyle(cellStyleWrapText);
                        }

                        // GEN UNIT PRICE
                        // Generate ĐƠN GIÁ (D-5 => ?)
                        rowUnitPrice = sheet.getRow(4);
                        if (Objects.isNull(rowUnitPrice)) {
                            rowUnitPrice = sheet.createRow(4);
                        }
                        cellUnitPrice = rowUnitPrice.getCell(cellNumberHeader2);
                        if (Objects.isNull(cellUnitPrice)) {
                            cellUnitPrice = rowUnitPrice.createCell(cellNumberHeader2);
                        }
                        // setHeader1 CR_050
                        cellUnitPrice
                                .setCellValue((Objects.nonNull(unitPriceByCodeL2.get(quantityAllocation.getMaPhoiThe()))
                                        ? unitPriceByCodeL2.get(quantityAllocation.getMaPhoiThe())
                                                .setScale(2, RoundingMode.HALF_UP)
                                                .doubleValue()
                                        : 0D));
                        cellUnitPrice.setCellStyle(cellFormatNumber);

                        // Lưu lại để biết mã phôi thẻ hiện tại nằm ở col nào để gen data vào
                        mapCellNumber.put(
                                (Strings.isNotBlank(quantityAllocation.getMaPhoiThe())
                                        ? quantityAllocation.getMaPhoiThe()
                                        : "")
                                        + (Strings.isNotBlank(quantityAllocation.getPhoiThe())
                                                ? quantityAllocation.getPhoiThe()
                                                : ""),
                                cellNumberHeader2);
                        cellNumberHeader2++;
                    }
                    // merge cellHeader1
                    if (cellNumberHeader1 != cellNumberHeader2 - 1) {
                        sheet.addMergedRegion(new CellRangeAddress(2, 2,
                                cellNumberHeader1, cellNumberHeader2 - 1));
                    }

                    cellNumberHeader1 = cellNumberHeader2;// Nhảy lên 1 cell
                }
                // Bổ sung cell đơn giá
                rowUnitPrice = sheet.getRow(4);
                if (Objects.isNull(rowUnitPrice)) {
                    rowUnitPrice = sheet.createRow(4);
                }
                Cell cellUnitPriceSp = rowUnitPrice.createCell(2);
                cellUnitPriceSp.setCellStyle(cellStyleWrapText);
                cellUnitPriceSp = rowUnitPrice.createCell(1);
                cellUnitPriceSp.setCellStyle(cellStyleWrapText);
                cellUnitPrice = rowUnitPrice.getCell(0);
                if (Objects.isNull(cellUnitPrice)) {
                    cellUnitPrice = rowUnitPrice.createCell(0);
                }
                // setHeader1
                cellUnitPrice.setCellValue(GlobalConstant.TEXT_DON_GIA);
                CellStyle unitPriceStyle = getCellStyleHeader1(workbook);
                unitPriceStyle.setFont(fontHeader2);
                cellUnitPrice.setCellStyle(unitPriceStyle);
                sheet.addMergedRegion(new CellRangeAddress(4, 4,
                        0, 2));
                //
                cellUnitPrice = rowUnitPrice.getCell(cellNumberHeader1);
                if (Objects.isNull(cellUnitPrice)) {
                    cellUnitPrice = rowUnitPrice.createCell(cellNumberHeader1);
                }
                cellUnitPrice.setCellStyle(unitPriceStyle);

                // cell SUM
                rowHeader1 = sheet.getRow(2);
                rowHeader2 = sheet.getRow(3);
                if (Objects.isNull(rowHeader1)) {
                    rowHeader1 = sheet.createRow(2);
                }
                if (Objects.isNull(rowHeader2)) {
                    rowHeader2 = sheet.createRow(3); /// HoanNNT SSV - 14/05
                }
                Cell cellSumHeader = rowHeader1.getCell(cellNumberHeader1);
                if (Objects.isNull(cellSumHeader)) {
                    cellSumHeader = rowHeader1.createCell(cellNumberHeader1);
                }
                cellSumHeader.setCellStyle(unitPriceStyle);
                cellSumHeader.setCellValue(GlobalConstant.TEXT_TONG);
                Cell cellSumHeader2 = rowHeader2.getCell(cellNumberHeader1); /// HoanNNT SSV - 14/05
                if (Objects.isNull(cellSumHeader2)) {
                    cellSumHeader2 = rowHeader2.createCell(cellNumberHeader1); /// HoanNNT SSV - 14/05
                    cellSumHeader2.setCellStyle(cellStyleWrapText);
                }
                sheet.setColumnWidth(cellNumberHeader1, 20 * 256); /// HoanNNT SSV - 16/07 hỗ trợ PDF
                sheet.addMergedRegion(new CellRangeAddress(2, 3,
                        cellNumberHeader1, cellNumberHeader1));

                // generateData
                int rowNumberData = 5; // Bắt đầu từ A6
                int stt = 1;
                Row rowData;
                Cell cellData;
                // SET ALIGNN LEFT
                CellStyle headerLeftStyle = workbook.createCellStyle();
                headerLeftStyle.cloneStyleFrom(getCellStyleHeader1(workbook));
                headerLeftStyle.setAlignment(HorizontalAlignment.LEFT);
                headerLeftStyle.setFont(fontNormal2);

                for (Map.Entry<String, List<QuantityAllocation>> entry : listDataGroupByMaPgdC2.entrySet()) {
                    rowData = sheet.getRow(rowNumberData);
                    if (Objects.isNull(rowData)) {
                        rowData = sheet.createRow(rowNumberData);
                    }
                    // STT - A
                    cellData = rowData.getCell(0);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(0);
                    }
                    cellData.setCellValue(stt);
                    CellStyle dataHeaderStyle2 = getCellStyleHeader1(workbook);
                    dataHeaderStyle2.setFont(fontNormal2);
                    cellData.setCellStyle(dataHeaderStyle2);
                    // MÃ PGD CẤP 2 - B
                    cellData = rowData.getCell(1);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(1);
                    }
                    cellData.setCellValue(entry.getValue().getFirst().getMaPgdC2());
                    cellData.setCellStyle(dataHeaderStyle2);
                    // PGD CẤP 2 - C
                    cellData = rowData.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellData.setCellValue(entry.getValue().getFirst().getPgdC2());
                    cellData.setCellStyle(headerLeftStyle);

                    // map lại số lượng theo phôi thẻ
                    var dataWithPhoiThe = entry.getValue().stream()
                            .collect(Collectors.toMap(
                                    el -> el.getPhoiThe() + "|" + el.getMaPhoiThe(),
                                    el -> el,
                                    (e1, e2) -> {
                                        e1.setThanhTien((Objects.nonNull(e1.getThanhTien()) ? e1.getThanhTien()
                                                : BigDecimal.ZERO)
                                                .add(Objects.nonNull(e2.getThanhTien()) ? e2.getThanhTien()
                                                        : BigDecimal.ZERO));
                                        return e1;
                                    }))
                            .values() // Lấy giá trị từ Map
                            .stream() // Chuyển về Stream
                            .collect(Collectors.toList()); // Chuyển thành List
                    for (QuantityAllocation quantityAllocation : dataWithPhoiThe) {
                        var key = (Strings.isNotBlank(quantityAllocation.getMaPhoiThe())
                                ? quantityAllocation.getMaPhoiThe()
                                : "")
                                + (Strings.isNotBlank(quantityAllocation.getPhoiThe()) ? quantityAllocation.getPhoiThe()
                                        : "");
                        if (Objects.nonNull(mapCellNumber.get(key))) {
                            int cellNumber = mapCellNumber.get(key);
                            for (int i = 0; i <= listThe.size() + 3; i++) {
                                if (i == cellNumber - 3) {
                                    cellData = rowData.getCell(cellNumber);
                                    if (Objects.isNull(cellData)) {
                                        cellData = rowData.createCell(cellNumber);
                                    }
                                    cellData.setCellValue(Objects.nonNull(quantityAllocation.getThanhTien())
                                            ? quantityAllocation.getThanhTien().setScale(2, RoundingMode.HALF_UP)
                                                    .doubleValue()
                                            : 0D);
                                    cellData.setCellStyle(cellFormatNumber);
                                } else if (i + 3 < listThe.size() + 3) {
                                    /// HoanNNT SSV - 14/05 - begin
                                    cellData = rowData.getCell(i + 3);
                                    if (Objects.isNull(cellData)) {
                                        cellData = rowData.createCell(i + 3);
                                        cellData.setCellStyle(cellFormatNumber);
                                    }
                                    /// HoanNNT SSV - 14/05 - end
                                } else if (i == listThe.size() + 3) {
                                    cellData = rowData.createCell(i);
                                    cellData.setCellStyle(cellFormatNumber);
                                    cellData.setCellFormula("SUM(D" + (rowNumberData + 1)
                                            + ":" + getAlphabetFromIndex(cellNumberHeader1 - 1) + (rowNumberData + 1)
                                            + ")");
                                }
                            }
                        }
                    }
                    rowNumberData++;
                    stt++;
                }
                // generate Footer
                // Hàng tính tổng (rowNumberData-D =>)
                // Row rowSum = sheet.createRow(rowNumberData);
                // Cell cellSum;
                // for (int i = 0; i < listThe.size() + 3; i++) {
                // cellSum = rowSum.createCell(i);
                // if (i == 0) {
                // cellSum.setCellValue(GlobalConstant.TEXT_TONG);
                // cellSum.setCellStyle(getCellStyleHeader1(workbook));
                // } else if (i > 2) {
                // String columnAlphabet = getAlphabetFromIndex(i);
                // cellSum.setCellFormula("SUM(" + columnAlphabet + "6:"
                // + columnAlphabet + (rowNumberData) + ")");
                // cellSum.setCellStyle(cellFormatNumber);
                // } else {
                // cellSum.setCellStyle(cellStyleWrapText);
                // }
                // }
                /// Tổng ngang của tổng dọc =))
                // cellSum = rowSum.createCell(cellNumberHeader1);
                // cellSum.setCellStyle(cellFormatNumber);
                // cellSum.setCellFormula("SUM(D"+(rowNumberData+1)
                // +":"+getAlphabetFromIndex(cellNumberHeader1-1)+(rowNumberData+1)+")");

                // rowNumberData++;
                Row rowSumGroup = sheet.createRow(rowNumberData);
                /// CELL TEXT TỔNG MERGE
                Cell cellSumText = rowSumGroup.createCell(0);
                cellSumText.setCellValue(GlobalConstant.TEXT_TONG);
                CellStyle sumTextStyle = getCellStyleHeader1(workbook);
                sumTextStyle.setFont(fontHeader2);
                cellSumText.setCellStyle(sumTextStyle);
                cellSumText = rowSumGroup.createCell(1);
                cellSumText.setCellStyle(sumTextStyle);
                cellSumText = rowSumGroup.createCell(2);
                cellSumText.setCellStyle(sumTextStyle);
                sheet.addMergedRegion(new CellRangeAddress(rowNumberData, rowNumberData,
                        0, 2));
                Cell cellSumGroup;
                Cell cellSumGroupSp;
                int cellNumberSumGroup = 3; // Bắt đầu từ D-3
                int cellNumberSumGroupSp = 3; // Bắt đầu từ D-3
                for (Map.Entry<String, List<QuantityAllocation>> entry : listTheGroupByNhomThe.entrySet()) {
                    cellSumGroup = rowSumGroup.getCell(cellNumberSumGroup);
                    if (Objects.isNull(cellSumGroup)) {
                        cellSumGroup = rowSumGroup.createCell(cellNumberSumGroup);
                    }
                    for (QuantityAllocation quantityAllocation : entry.getValue()) {
                        cellSumGroupSp = rowSumGroup.createCell(cellNumberSumGroupSp);
                        cellSumGroupSp.setCellStyle(cellFormatNumberAndBold); /// HoanNNT SSV - 14/05
                        cellNumberSumGroupSp++;
                    }
                    // merge cellHeader1
                    String columnAlphabetStart = getAlphabetFromIndex(cellNumberSumGroup);
                    if (cellNumberSumGroup != cellNumberSumGroupSp - 1) {
                        // set Formula Cell
                        String columnAlphabetEnd = getAlphabetFromIndex(cellNumberSumGroupSp - 1);
                        cellSumGroup.setCellFormula("SUM(" + columnAlphabetStart + "6:"
                                + columnAlphabetEnd + (rowNumberData) + ")");
                        sheet.addMergedRegion(new CellRangeAddress(rowNumberData, rowNumberData,
                                cellNumberSumGroup, cellNumberSumGroupSp - 1));
                    } else {
                        cellSumGroup.setCellFormula("SUM(" + columnAlphabetStart + "6:"
                                + columnAlphabetStart + (rowNumberData) + ")");
                        // cellSumGroup.setCellFormula(columnAlphabetStart+(rowNumberData));
                    }
                    cellSumGroup.setCellStyle(cellFormatNumberAndBold);

                    cellNumberSumGroup = cellNumberSumGroupSp;// Nhảy lên 1 cell
                }
                String columnAlphabetSum = getAlphabetFromIndex(cellNumberSumGroup);
                cellSumGroup = rowSumGroup.createCell(cellNumberSumGroup);
                cellSumGroup.setCellStyle(cellFormatNumberAndBold);
                cellSumGroup.setCellFormula("SUM(" + columnAlphabetSum + "6:"
                        + columnAlphabetSum + (rowNumberData) + ")");
                // cellSumGroup.setCellFormula("SUM(D"+(rowNumberData+1)
                // +":"+getAlphabetFromIndex(cellNumberHeader1-1)+(rowNumberData+1)+")");
                // cellSumGroup = rowSumGroup.createCell(listThe.size() + 3);
                // cellSumGroup.setCellStyle(cellStyleWrapText);
                // sheet.addMergedRegion(new CellRangeAddress(rowNumberData-1, rowNumberData,
                // listThe.size() + 3, listThe.size() + 3));
                // merge

                // Chữ ký -- HoanNNT SSV - 14/05 -- begin
                int cellNumberNguoiLap = 2;
                int cellNumberPhoPhong = 4;
                if (listThe.size() > 7) {
                    cellNumberNguoiLap = Math.round((float) (listThe.size() + 3) / 4) - 1;
                    cellNumberPhoPhong = (listThe.size() + 3)
                            - Math.round((float) (listThe.size() + 3) / 4) - 1;
                }
                /// HoanNNT SSV - 14/05 -- end

                // ================= FIX PDF: KHÔNG TẠO ROW TRỐNG, KHÔNG shiftRows
                // =================

                // rowNumberData lúc này là dòng TỔNG CUỐI
                int SIGNATURE_TITLE_OFFSET = 5; // Cách dòng tính tổng 5 row
                int SIGNATURE_NAME_OFFSET = 5; // 5 dòng giữa chức danh và tên

                // DÒNG CHỨC DANH
                int rowSignatureIndex = rowNumberData + SIGNATURE_TITLE_OFFSET;
                Row rowSignature = sheet.getRow(rowSignatureIndex);
                if (Objects.isNull(rowSignature)) {
                    rowSignature = sheet.createRow(rowSignatureIndex);
                }
                rowSignature.setHeightInPoints(22);

                // LẬP BẢNG
                Cell cellSignature = rowSignature.getCell(
                        cellNumberNguoiLap, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cellSignature.setCellValue(GlobalConstant.TEXT_LAP_BANG);
                CellStyle signatureStyle3 = getCellBoldNoBorder(workbook);
                signatureStyle3.setFont(fontNormal2);
                cellSignature.setCellStyle(signatureStyle3); /// HoanNNT -- SSV - 15/05
                                                                           /// getCellBoldNoBorder

                // PHÓ PHÒNG
                cellSignature = rowSignature.getCell(
                        cellNumberPhoPhong, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                if (GlobalConstant.TRINH_PHE_DUYET_PHOI_THE.equals(type)) {
                    cellSignature.setCellValue(GlobalConstant.TEXT_PHO_PHONG);
                } else {
                    cellSignature.setCellValue(GlobalConstant.TEXT_TRUONG_PHONG);
                }
                CellStyle signatureStyle4 = getCellBoldNoBorder(workbook);
                signatureStyle4.setFont(fontNormal2);
                cellSignature.setCellStyle(signatureStyle4); /// HoanNNT -- SSV - 15/05
                                                                           /// getCellBoldNoBorder

                var order = disposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);

                // Bổ sung tên người kys
                if (Objects.nonNull(order)) {

                    int rowSignatureUserIndex = rowSignatureIndex + SIGNATURE_NAME_OFFSET;
                    Row rowSignatureUser = sheet.getRow(rowSignatureUserIndex);
                    if (Objects.isNull(rowSignatureUser)) {
                        rowSignatureUser = sheet.createRow(rowSignatureUserIndex);
                    }
                    rowSignatureUser.setHeightInPoints(22);

                    // Người lập bảng
                    Cell cellSignatureUser = rowSignatureUser.getCell(
                            cellNumberNguoiLap, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellSignatureUser.setCellValue(
                            Strings.isNotBlank(order.getCreateTableUser())
                                    ? order.getCreateTableUser()
                                    : "");
                    CellStyle signatureUserStyle3 = getCellBoldNoBorder(workbook);
                    signatureUserStyle3.setFont(fontNormal2);
                    cellSignatureUser.setCellStyle(signatureUserStyle3); /// HoanNNT -- SSV - 15/05
                                                                                   /// getCellBoldNoBorder

                    // Phó phòng
                    cellSignatureUser = rowSignatureUser.getCell(
                            cellNumberPhoPhong, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellSignatureUser.setCellValue(
                            Strings.isNotBlank(order.getDeptManagerUser())
                                    ? order.getDeptManagerUser()
                                    : "");
                    CellStyle signatureUserStyle4 = getCellBoldNoBorder(workbook);
                    signatureUserStyle4.setFont(fontNormal2);
                    cellSignatureUser.setCellStyle(signatureUserStyle4); /// HoanNNT -- SSV - 15/05
                                                                                   /// getCellBoldNoBorder
                }

                /// HoanNNT -- SSV 14/05 -- bỏ tên

                // Auto-fit các cột /// HoanNNT SSV - 16/07 hỗ trợ PDF
                for (int i = 1; i < cellNumberHeader1; i++) {
                    sheet.setColumnWidth(i, 20 * 256);
                }

                // Set font Times New Roman cho tất cả các cell trong sheet
                Font fontAllSheet3 = workbook.createFont();
                fontAllSheet3.setFontName("Times New Roman");
                fontAllSheet3.setFontHeightInPoints((short) 12);
                Font fontAllSheetHeader3 = workbook.createFont();
                fontAllSheetHeader3.setFontName("Times New Roman");
                fontAllSheetHeader3.setFontHeightInPoints((short) 15);
                fontAllSheetHeader3.setBold(true);
                int lastRowNumSheet3 = sheet.getLastRowNum();
                for (int rowIdx = 0; rowIdx <= lastRowNumSheet3; rowIdx++) {
                    Row row = sheet.getRow(rowIdx);
                    if (row != null) {
                        int lastCellNum = row.getLastCellNum();
                        if (lastCellNum < 0) lastCellNum = cellNumberHeader1 + 1;
                        for (int colIdx = 0; colIdx < lastCellNum; colIdx++) {
                            Cell cell = row.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                            if (cell != null) {
                                CellStyle style = workbook.createCellStyle();
                                style.cloneStyleFrom(cell.getCellStyle());
                                if (rowIdx <= 4 || (rowIdx == rowNumberData && colIdx <= 2)) {
                                    style.setFont(fontAllSheetHeader3);
                                } else {
                                    style.setFont(fontAllSheet3);
                                }
                                cell.setCellStyle(style);
                            }
                        }
                    }
                }

                // 5. Ghi workbook ra file
                workbook.write(outputStream);
            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        MultipartFile fileSave = new MockMultipartFile(GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH,
                GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                outputStream.toByteArray());
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(fileSave)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                Status.SYSTEM_FILE, request);
        try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(outputStream.toByteArray())) {
            var pdfBytes = xlsx2PdfService.convert(excelInputStream);
            if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                fileSevices.saveFilePdf(GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH_PDF,
                        GlobalConstant.CONNTENT_TYPE_PDF,
                        pdfBytes,
                        refId, code,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType());
            } else {
                log.info("Lỗi khi chuyển file sang dạng pdf");
            }
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
        }
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        dto.setFileName(GlobalConstant.FILE_NAME_PHAN_BO_THEO_CHI_NHANH);
        dto.setFileName(GlobalConstant.CONNTENT_TYPE_XLSX);
        // Chuyển đổi mảng byte sang chuỗi Base64
        String base64Encoded = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        dto.setContentType(base64Encoded);
        return dto;
    }

    // Bảng phân bổ chi phí phôi ấn phẩm theo khối
    public ExternalApprovalBase64FileUploadDTO exportAllocationTableByUnit(String code, Long refId) {
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI)
                .toString();

        var data = nativeQueryRepository.getDataAllocationTableByUnitByCode(code);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(data)) {
            try {
                /// HoanNNT SSV - 14/05 - begin
                LocalDate currentDate = LocalDate.now();
                LocalDate lastMonthDate = currentDate.minusMonths(1);

                String monthFormatted = String.format("%02d", lastMonthDate.getMonthValue());
                int year = lastMonthDate.getYear();
                /// HoanNNT SSV - 14/05 - end
                Resource resource = new ClassPathResource(fileLocation);
                var byteData = resource.getContentAsByteArray();
                InputStream inputStream = new ByteArrayInputStream(byteData);
                Workbook workbook = new XSSFWorkbook(inputStream);
                Sheet sheet = workbook.getSheet("B3_Phan bo theo Khoi");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("B3_Phan bo theo Khoi");
                }
                // Xử lý data
                /// Grouping data theo nhóm thẻ
                Map<String, List<QuantityAllocation>> mappingNhomThe = data.stream()
                        .collect(Collectors
                                .groupingBy(el -> (Strings.isNotBlank(el.getNhomThe()) ? el.getNhomThe() : "")));
                Map<String, List<QuantityAllocation>> listDataGroupByMaPgdC2 = data.stream()
                        .collect(Collectors
                                .groupingBy(el -> (Strings.isNotBlank(el.getMaPgdC2()) ? el.getMaPgdC2() : "") +
                                        (Strings.isNotBlank(el.getPgdC2()) ? el.getPgdC2() : "")));
                /// HoanNNT SSV - 14/05 - begin Generate title
                Row rowTitle = sheet.createRow(0);
                Cell cellTitle = rowTitle.createCell(0);
                cellTitle.setCellValue(GlobalConstant.TEXT_EXCEL_SUM_PHI_PHOI_THE_SU_DUNG
                        + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                        + GlobalConstant.TEXT_THANG.toUpperCase()
                        + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                        + monthFormatted
                        + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                        + GlobalConstant.TEXT_NAM.toUpperCase()
                        + GlobalConstant.TEXT_WHITE_SPACE.toUpperCase()
                        + year);
                cellTitle.setCellStyle(getCellBoldNoBorder(workbook));
                /// HoanNNT SSV - 14/05 - end Generate title
                // Generate header
                Row rowHeader1;
                Row rowHeader2 = sheet.getRow(5); /// HoanNNT SSV - 14/05
                Row rowHeader3 = sheet.getRow(6); /// HoanNNT SSV - 14/05
                Cell cellHeader1;
                Cell cellHeader2;
                Cell cellHeader3;
                int cellNumberHeader1 = 3; // Bắt đầu từ D-5
                int cellNumberHeader2 = 3; // Bắt đầu từ D-6
                /// Lấy size column sau khi gene header
                int sizeColGroup = 0;
                Map<String, Integer> mapCellNumber = new HashMap<>();
                CellStyle cellFormatNumber = getCellFormatNumber(workbook);
                CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
                CellStyle cellFormatNumberAndBold = getCellFormatNumberAndBold(workbook);
                for (Map.Entry<String, List<QuantityAllocation>> entry : mappingNhomThe.entrySet()) {
                    // Generate header1 (D-5 => ?)
                    rowHeader1 = sheet.getRow(4);
                    if (Objects.isNull(rowHeader1)) {
                        rowHeader1 = sheet.createRow(4);
                    }

                    cellHeader1 = rowHeader1.getCell(cellNumberHeader1);
                    if (Objects.isNull(cellHeader1)) {
                        cellHeader1 = rowHeader1.createCell(cellNumberHeader1);
                    }
                    // setHeader1
                    cellHeader1.setCellValue(Strings.isNotBlank(entry.getValue().getFirst().getTenNhomThe())
                            ? entry.getValue().getFirst().getTenNhomThe().trim().toUpperCase()
                            : "");
                    cellHeader1.setCellStyle(getCellStyleHeader1(workbook));
                    /// Grouping data trong nhóm thẻ 1 lần nữa bằng mã phí và khối
                    Map<String, List<QuantityAllocation>> mappingMaPhiAndKhoi = entry.getValue().stream()
                            .collect(
                                    Collectors.groupingBy(el -> (Strings.isNotBlank(el.getMaPhi()) ? el.getMaPhi() : "")
                                            + (Strings.isNotBlank(el.getKhoi()) ? el.getKhoi() : "")));
                    sizeColGroup += mappingMaPhiAndKhoi.size();
                    for (Map.Entry<String, List<QuantityAllocation>> entry2 : mappingMaPhiAndKhoi.entrySet()) {
                        // Generate header2 (D-6 => ?)
                        rowHeader2 = sheet.getRow(5);
                        if (Objects.isNull(rowHeader2)) {
                            rowHeader2 = sheet.createRow(5);
                        }
                        cellHeader2 = rowHeader2.getCell(cellNumberHeader2);
                        if (Objects.isNull(cellHeader2)) {
                            cellHeader2 = rowHeader2.createCell(cellNumberHeader2);
                        }
                        // setHeader1
                        cellHeader2.setCellValue(Strings.isNotBlank(entry2.getValue().getFirst().getMaPhi())
                                ? entry2.getValue().getFirst().getMaPhi().trim().toUpperCase()
                                : "");
                        cellHeader2.setCellStyle(cellStyleWrapText);
                        if (cellNumberHeader1 != cellNumberHeader2) {
                            cellHeader1 = rowHeader1.createCell(cellNumberHeader2);
                            cellHeader1.setCellStyle(cellStyleWrapText);
                        }

                        // GEN KHỐI
                        // Generate header3 (D-7 => ?)
                        rowHeader3 = sheet.getRow(6);
                        if (Objects.isNull(rowHeader3)) {
                            rowHeader3 = sheet.createRow(6);
                        }
                        cellHeader3 = rowHeader3.getCell(cellNumberHeader2);
                        if (Objects.isNull(cellHeader3)) {
                            cellHeader3 = rowHeader3.createCell(cellNumberHeader2);
                        }
                        // setHeader1
                        cellHeader3.setCellValue(Strings.isNotBlank(entry2.getValue().getFirst().getTenKhoi())
                                ? entry2.getValue().getFirst().getTenKhoi().trim().toUpperCase()
                                : "");
                        cellHeader3.setCellStyle(cellFormatNumber);

                        // Lưu lại để biết mã phôi thẻ hiện tại nằm ở col nào để gen data vào
                        mapCellNumber.put(
                                (Strings.isNotBlank(entry2.getValue().getFirst().getNhomThe())
                                        ? entry2.getValue().getFirst().getNhomThe()
                                        : "")
                                        + (Strings.isNotBlank(entry2.getValue().getFirst().getMaPhi())
                                                ? entry2.getValue().getFirst().getMaPhi()
                                                : "")
                                        + (Strings.isNotBlank(entry2.getValue().getFirst().getKhoi())
                                                ? entry2.getValue().getFirst().getKhoi()
                                                : ""),
                                cellNumberHeader2);
                        cellNumberHeader2++;
                    }
                    // merge cellHeader1
                    if (cellNumberHeader1 != cellNumberHeader2 - 1) {
                        sheet.addMergedRegion(new CellRangeAddress(4, 4,
                                cellNumberHeader1, cellNumberHeader2 - 1));
                    }
                    cellNumberHeader1 = cellNumberHeader2;// Nhảy lên 1 cell
                }
                // cell SUM
                rowHeader1 = sheet.getRow(4);
                if (Objects.isNull(rowHeader1)) {
                    rowHeader1 = sheet.createRow(4);
                }
                Cell cellSumHeader = rowHeader1.getCell(cellNumberHeader1);
                if (Objects.isNull(cellSumHeader)) {
                    cellSumHeader = rowHeader1.createCell(cellNumberHeader1);
                }
                cellSumHeader.setCellStyle(getCellStyleHeader1(workbook));
                cellSumHeader.setCellValue(GlobalConstant.TEXT_TONG);
                sheet.setColumnWidth(cellNumberHeader1, 20 * 256); /// HoanNNT SSV - 16/07 hỗ trợ PDF
                /// HoanNNT SSV - 14/05 - begin
                Cell cellSumHeader2 = rowHeader2.getCell(cellNumberHeader1);
                if (Objects.isNull(cellSumHeader2)) {
                    cellSumHeader2 = rowHeader2.createCell(cellNumberHeader1);
                    cellSumHeader2.setCellStyle(cellStyleWrapText);
                }
                Cell cellSumHeader3 = rowHeader3.getCell(cellNumberHeader1);
                if (Objects.isNull(cellSumHeader3)) {
                    cellSumHeader3 = rowHeader3.createCell(cellNumberHeader1);
                    cellSumHeader3.setCellStyle(cellStyleWrapText);
                }
                /// HoanNNT SSV - 14/05 - end
                sheet.addMergedRegion(new CellRangeAddress(4, 6,
                        cellNumberHeader1, cellNumberHeader1));

                int lastColIndex = cellNumberHeader1;

                sheet.addMergedRegion(
                        new CellRangeAddress(
                                0, 0,
                                0,
                                lastColIndex));

                // generateData
                int rowNumberData = 7; // Bắt đầu từ A6
                int stt = 1;
                Row rowData;
                Cell cellData;

                CellStyle headerLeftStyle = workbook.createCellStyle();
                headerLeftStyle.cloneStyleFrom(getCellStyleHeader1(workbook));
                headerLeftStyle.setAlignment(HorizontalAlignment.LEFT);

                for (Map.Entry<String, List<QuantityAllocation>> entry : listDataGroupByMaPgdC2.entrySet()) {
                    rowData = sheet.getRow(rowNumberData);
                    if (Objects.isNull(rowData)) {
                        rowData = sheet.createRow(rowNumberData);
                    }
                    // STT - A
                    cellData = rowData.getCell(0);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(0);
                    }
                    cellData.setCellValue(stt);
                    cellData.setCellStyle(getCellStyleHeader1(workbook));
                    // MÃ PGD CẤP 2 - B
                    cellData = rowData.getCell(1);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(1);
                    }
                    cellData.setCellValue(entry.getValue().getFirst().getMaPgdC2());
                    cellData.setCellStyle(getCellStyleHeader1(workbook));
                    // PGD CẤP 2 - C
                    cellData = rowData.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellData.setCellValue(entry.getValue().getFirst().getPgdC2());
                    cellData.setCellStyle(headerLeftStyle);

                    // map lại số lượng theo phôi thẻ
                    var dataWithPhoiThe = entry.getValue().stream()
                            .collect(Collectors.toMap(
                                    el -> (Strings.isNotBlank(el.getNhomThe()) ? el.getNhomThe() : "")
                                            + (Strings.isNotBlank(el.getMaPhi()) ? el.getMaPhi() : "")
                                            + (Strings.isNotBlank(el.getKhoi()) ? el.getKhoi() : ""),
                                    el -> el,
                                    (e1, e2) -> {
                                        e1.setSoLuong(
                                                (Objects.nonNull(e1.getSoLuong()) ? e1.getSoLuong() : BigDecimal.ZERO)
                                                        .add(Objects.nonNull(e2.getSoLuong()) ? e2.getSoLuong()
                                                                : BigDecimal.ZERO));
                                        return e1;
                                    }))
                            .values() // Lấy giá trị từ Map
                            .stream() // Chuyển về Stream
                            .toList(); // Chuyển thành List
                    for (QuantityAllocation quantityAllocation : dataWithPhoiThe) {
                        var key = (Strings.isNotBlank(quantityAllocation.getNhomThe()) ? quantityAllocation.getNhomThe()
                                : "")
                                + (Strings.isNotBlank(quantityAllocation.getMaPhi()) ? quantityAllocation.getMaPhi()
                                        : "")
                                + (Strings.isNotBlank(quantityAllocation.getKhoi()) ? quantityAllocation.getKhoi()
                                        : "");
                        if (Objects.nonNull(mapCellNumber.get(key))) {
                            int cellNumber = mapCellNumber.get(key);
                            cellData = rowData.getCell(cellNumber);
                            if (Objects.isNull(cellData)) {
                                cellData = rowData.createCell(cellNumber);
                            }
                            cellData.setCellValue(Objects.nonNull(quantityAllocation.getSoLuong())
                                    ? quantityAllocation.getSoLuong().setScale(2, RoundingMode.HALF_UP).doubleValue()
                                    : 0D);
                            cellData.setCellStyle(cellFormatNumber);
                        }
                    }
                    for (int i = 0; i <= sizeColGroup + 3; i++) {
                        if (i + 3 < sizeColGroup + 3) {
                            cellData = rowData.getCell(i + 3);
                            if (Objects.isNull(cellData)) {
                                /// check lại nếu row nào chưa có data thì set cell style Number
                                /// tránh lỗi ghi gọi Formula
                                cellData = rowData.createCell(i + 3);
                            }
                            cellData.setCellStyle(cellFormatNumber);/// HoanNNT - 15/04 - border ô không có giá trị
                        } else if (i == sizeColGroup + 3) {
                            cellData = rowData.createCell(i);
                            cellData.setCellStyle(cellFormatNumber);
                            cellData.setCellFormula("SUM(D" + (rowNumberData + 1)
                                    + ":" + getAlphabetFromIndex(cellNumberHeader1 - 1) + (rowNumberData + 1) + ")");
                        }
                    }
                    rowNumberData++;
                    stt++;
                }
                // generate Footer
                // Hàng tính tổng (rowNumberData-D =>)
                // Row rowSum = sheet.createRow(rowNumberData);
                // Cell cellSum;
                // int rowSumBegin = rowNumberData;
                // for (int i = 0; i < sizeColGroup + 3; i++) {
                // cellSum = rowSum.createCell(i);
                // if (i == 0) {
                // cellSum.setCellValue(GlobalConstant.TEXT_TONG);
                // cellSum.setCellStyle(getCellStyleHeader1(workbook));
                // } else if (i > 2) {
                // String columnAlphabet = getAlphabetFromIndex(i);
                // cellSum.setCellFormula("SUM(" + columnAlphabet + "8:"
                // + columnAlphabet + (rowNumberData) + ")");
                // cellSum.setCellStyle(cellFormatNumber);
                // } else {
                // cellSum.setCellStyle(cellStyleWrapText);
                // }
                // }
                /// Tổng ngang của tổng dọc =))
                // cellSum = rowSum.createCell(cellNumberHeader1);
                // cellSum.setCellStyle(cellFormatNumber);
                // cellSum.setCellFormula("SUM(D"+(rowNumberData+1)
                // +":"+getAlphabetFromIndex(cellNumberHeader1-1)+(rowNumberData+1)+")");

                // rowNumberData++;
                Row rowSumGroup = sheet.createRow(rowNumberData);
                Cell cellSumGroup;
                Cell cellSumGroupSp;
                int cellNumberSumGroup = 3; // Bắt đầu từ D-3
                int cellNumberSumGroupSp = 3; // Bắt đầu từ D-4
                /// HoanNNT - 15/04 - border ô tổng - begin
                cellSumGroup = rowSumGroup.createCell(0);
                cellSumGroup.setCellValue(GlobalConstant.TEXT_TONG);
                cellSumGroup.setCellStyle(getCellStyleHeader1(workbook));
                cellSumGroup = rowSumGroup.createCell(1);
                cellSumGroup.setCellStyle(getCellStyleHeader1(workbook));
                cellSumGroup = rowSumGroup.createCell(2);
                cellSumGroup.setCellStyle(getCellStyleHeader1(workbook));
                // cellSum = rowSumGroup.createCell(cellNumberHeader1);
                // cellSum.setCellStyle(cellFormatNumber);
                /// HoanNNT - 15/04 - border ô tổng - end
                for (Map.Entry<String, List<QuantityAllocation>> entry : mappingNhomThe.entrySet()) {
                    cellSumGroup = rowSumGroup.getCell(cellNumberSumGroup);
                    if (Objects.isNull(cellSumGroup)) {
                        cellSumGroup = rowSumGroup.createCell(cellNumberSumGroup);
                    }
                    /// Grouping data trong nhóm thẻ 1 lần nữa bằng mã phí và khối
                    Map<String, List<QuantityAllocation>> mappingMaPhiAndKhoi = entry.getValue().stream()
                            .collect(
                                    Collectors.groupingBy(el -> (Strings.isNotBlank(el.getMaPhi()) ? el.getMaPhi() : "")
                                            + (Strings.isNotBlank(el.getKhoi()) ? el.getKhoi() : "")));
                    for (Map.Entry<String, List<QuantityAllocation>> entry2 : mappingMaPhiAndKhoi.entrySet()) {
                        cellSumGroupSp = rowSumGroup.createCell(cellNumberSumGroupSp);
                        cellSumGroupSp.setCellStyle(getCellStyleHeader1(workbook)); /// HoanNNT SSV - 14/05
                        cellNumberSumGroupSp++;
                    }
                    // merge cellHeader1
                    String columnAlphabetStart = getAlphabetFromIndex(cellNumberSumGroup);
                    if (cellNumberSumGroup != cellNumberSumGroupSp - 1) {
                        // set Formula Cell
                        String columnAlphabetEnd = getAlphabetFromIndex(cellNumberSumGroupSp - 1);
                        cellSumGroup.setCellFormula("SUM(" + columnAlphabetStart + "8:"
                                + columnAlphabetEnd + (rowNumberData) + ")");
                        sheet.addMergedRegion(new CellRangeAddress(rowNumberData, rowNumberData,
                                cellNumberSumGroup, cellNumberSumGroupSp - 1));
                    } else {
                        // cellSumGroup.setCellFormula(columnAlphabetStart+(rowNumberData));
                        cellSumGroup.setCellFormula("SUM(" + columnAlphabetStart + "8:"
                                + columnAlphabetStart + (rowNumberData) + ")");
                    }
                    cellSumGroup.setCellStyle(cellFormatNumberAndBold);
                    cellNumberSumGroup = cellNumberSumGroupSp;// Nhảy lên 1 cell
                }
                String columnAlphabetSum = getAlphabetFromIndex(cellNumberSumGroup);
                cellSumGroup = rowSumGroup.createCell(cellNumberSumGroup);
                cellSumGroup.setCellStyle(cellFormatNumberAndBold);
                cellSumGroup.setCellFormula("SUM(" + columnAlphabetSum + "8:"
                        + columnAlphabetSum + (rowNumberData) + ")");
                // merge sum
                sheet.addMergedRegion(new CellRangeAddress(rowNumberData, rowNumberData,
                        0, 2));
                // sheet.addMergedRegion(new CellRangeAddress(rowSumBegin, rowSumBegin+1,
                // cellNumberSumGroupSp, cellNumberSumGroupSp));

                // Chữ ký -- HoanNNT SSV - 14/05 -- begin
                int cellNumberNguoiLap = 2;
                int cellNumberPhoPhong = 4;
                if (cellNumberSumGroupSp > 7) {
                    cellNumberNguoiLap = Math.round((float) (cellNumberSumGroupSp + 3) / 4) - 1;
                    cellNumberPhoPhong = (cellNumberSumGroupSp + 3)
                            - Math.round((float) (cellNumberSumGroupSp + 3) / 4) - 1;
                }
                /// HoanNNT SSV - 14/05 -- end

                int spaceRowCount = 5;
                int signatureStartRow = 5;

                // XÁC ĐỊNH DÒNG CHỮ KÝ
                int SIGNATURE_TITLE_OFFSET = spaceRowCount; // cách dòng dữ liệu 5 row
                int SIGNATURE_NAME_OFFSET = spaceRowCount; // 5 dòng giữa chức danh và tên

                int rowSignatureIndex = signatureStartRow + SIGNATURE_TITLE_OFFSET;
                int rowSignatureUserIndex = rowSignatureIndex + SIGNATURE_NAME_OFFSET;

                // FIX VỠ CHỮ KÝ KHI NHIỀU SẢN PHẨM (KHÔNG REFACTOR)
                signatureStartRow = rowNumberData; // rowNumberData đã là dòng sau cùng của bảng
                rowSignatureIndex = signatureStartRow + SIGNATURE_TITLE_OFFSET;
                rowSignatureUserIndex = rowSignatureIndex + SIGNATURE_NAME_OFFSET;
                // END FIX

                // DÒNG CHỨC DANH
                Row rowSignature = sheet.getRow(rowSignatureIndex);
                if (rowSignature == null) {
                    rowSignature = sheet.createRow(rowSignatureIndex);
                }
                rowSignature.setHeightInPoints(25); // HoanNNT -- SSV - 15/05

                Cell cellSignature = rowSignature.getCell(
                        cellNumberNguoiLap,
                        Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cellSignature.setCellValue(GlobalConstant.TEXT_LAP_BANG);
                cellSignature.setCellStyle(getCellBoldNoBorder(workbook)); /// HoanNNT -- SSV - 15/05
                                                                           /// getCellBoldNoBorder

                cellSignature = rowSignature.getCell(
                        cellNumberPhoPhong,
                        Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cellSignature.setCellValue(GlobalConstant.TEXT_PHO_PHONG);
                cellSignature.setCellStyle(getCellBoldNoBorder(workbook)); /// HoanNNT -- SSV - 15/05
                                                                           /// getCellBoldNoBorder

                // DÒNG TÊN NGƯỜI KÝ
                var order = disposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);

                // Bổ sung tên người kys
                if (Objects.nonNull(order)) {

                    Row rowSignatureUser = sheet.getRow(rowSignatureUserIndex);
                    if (rowSignatureUser == null) {
                        rowSignatureUser = sheet.createRow(rowSignatureUserIndex);
                    }
                    rowSignatureUser.setHeightInPoints(25); // PDF ăn khoảng cách

                    Cell cellSignatureUser = rowSignatureUser.getCell(
                            cellNumberNguoiLap,
                            Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellSignatureUser.setCellValue(
                            Strings.isNotBlank(order.getCreateTableUser())
                                    ? order.getCreateTableUser()
                                    : "");
                    cellSignatureUser.setCellStyle(getCellBoldNoBorder(workbook)); /// HoanNNT -- SSV - 15/05
                                                                                   /// getCellBoldNoBorder

                    cellSignatureUser = rowSignatureUser.getCell(
                            cellNumberPhoPhong,
                            Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    cellSignatureUser.setCellValue(
                            Strings.isNotBlank(order.getDeptManagerUser())
                                    ? order.getDeptManagerUser()
                                    : "");
                    cellSignatureUser.setCellStyle(getCellBoldNoBorder(workbook)); /// HoanNNT -- SSV - 15/05
                                                                                   /// getCellBoldNoBorder
                }

                // Auto-fit các cột /// HoanNNT SSV - 16/07 hỗ trợ PDF
                for (int i = 1; i < cellNumberHeader1; i++) {
                    sheet.setColumnWidth(i, 20 * 256);
                }

                // Set font Times New Roman cho tất cả các cell trong sheet
                Font fontAllSheet4 = workbook.createFont();
                fontAllSheet4.setFontName("Times New Roman");
                fontAllSheet4.setFontHeightInPoints((short) 12);
                Font fontAllSheetHeader4 = workbook.createFont();
                fontAllSheetHeader4.setFontName("Times New Roman");
                fontAllSheetHeader4.setFontHeightInPoints((short) 15);
                fontAllSheetHeader4.setBold(true);
                int lastRowNumSheet4 = sheet.getLastRowNum();
                for (int rowIdx = 0; rowIdx <= lastRowNumSheet4; rowIdx++) {
                    Row rowItem = sheet.getRow(rowIdx);
                    if (rowItem != null) {
                        int lastCellNum = rowItem.getLastCellNum();
                        if (lastCellNum < 0) lastCellNum = cellNumberHeader1 + 1;
                        for (int colIdx = 0; colIdx < lastCellNum; colIdx++) {
                            Cell cell = rowItem.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                            if (cell != null) {
                                CellStyle style = workbook.createCellStyle();
                                style.cloneStyleFrom(cell.getCellStyle());
                                if (rowIdx <= 3 || (rowIdx == rowNumberData && colIdx <= 2)) {
                                    style.setFont(fontAllSheetHeader4);
                                } else {
                                    style.setFont(fontAllSheet4);
                                }
                                cell.setCellStyle(style);
                            }
                        }
                    }
                }

                // 5. Ghi workbook ra file
                workbook.write(outputStream);
            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        MultipartFile fileSave = new MockMultipartFile(GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI,
                GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                outputStream.toByteArray());
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(fileSave)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                Status.SYSTEM_FILE, request);
        try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(outputStream.toByteArray())) {
            var pdfBytes = xlsx2PdfService.convert(excelInputStream);
            if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                fileSevices.saveFilePdf(GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI_PDF,
                        GlobalConstant.CONNTENT_TYPE_PDF,
                        pdfBytes,
                        refId, code,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType());
            } else {
                log.info("Lỗi khi chuyển file sang dạng pdf");
            }
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
        }
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        dto.setFileName(GlobalConstant.FILE_NAME_PHAN_BO_THEO_KHOI);
        dto.setFileName(GlobalConstant.CONNTENT_TYPE_XLSX);
        // Chuyển đổi mảng byte sang chuỗi Base64
        String base64Encoded = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        dto.setContentType(base64Encoded);
        return dto;
    }

    public byte[] exportExcelErrorImportBySet(List<InventoryDto> data, byte[] fileBytes, int columnError) {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(data)) {
            try {
                InputStream inputStream = new ByteArrayInputStream(fileBytes);
                Workbook workbook = new XSSFWorkbook(inputStream);
                // get cell style
                // Tạo Font
                Font font = workbook.createFont();
                font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
                font.setFontName("Times New Roman"); // Tên font (tùy chọn)
                font.setColor(IndexedColors.RED.getIndex());
                CellStyle textColorRed = workbook.createCellStyle();
                textColorRed.setWrapText(true); // Bật wrap text
                textColorRed.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
                textColorRed.setBorderBottom(BorderStyle.THIN);
                textColorRed.setBorderLeft(BorderStyle.THIN);
                textColorRed.setBorderRight(BorderStyle.THIN);
                textColorRed.setTopBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setBottomBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setLeftBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setRightBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setFont(font);
                // đọc sheet 1
                Sheet sheet = workbook.getSheetAt(0);
                Row row = sheet.getRow(0);
                if (Objects.isNull(row)) {
                    row = sheet.createRow(0);
                }
                Cell cell = row.createCell(columnError);
                cell.setCellValue("Lỗi");
                cell.setCellStyle(getCellStyleHeaderError(workbook));
                for (InventoryDto inventoryDto : data) {
                    if (Strings.isNotBlank(inventoryDto.getErrorExcel())) {
                        row = sheet.getRow(inventoryDto.getRowNumber());
                        if (Objects.isNull(row)) {
                            row = sheet.createRow(inventoryDto.getRowNumber());
                        }
                        cell = row.createCell(columnError);
                        cell.setCellValue(inventoryDto.getErrorExcel());
                        cell.setCellStyle(textColorRed);
                    }
                }
                sheet.autoSizeColumn(12); // Tự động chỉnh kích thước cột K HoanNNT SSV - 12/05
                // 5. Ghi workbook ra file
                workbook.write(outputStream);
            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        return outputStream.toByteArray();
    }

    public byte[] exportExcelErrorImportByOddLot(List<WhPublicationDetailDto> data, byte[] fileBytes, int columnError) {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (CollectionUtils.isNotEmpty(data)) {
            try {
                InputStream inputStream = new ByteArrayInputStream(fileBytes);
                Workbook workbook = new XSSFWorkbook(inputStream);
                // get cell style
                // Tạo Font
                Font font = workbook.createFont();
                font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
                font.setFontName("Times New Roman"); // Tên font (tùy chọn)
                font.setColor(IndexedColors.RED.getIndex());
                CellStyle textColorRed = workbook.createCellStyle();
                textColorRed.setWrapText(true); // Bật wrap text
                textColorRed.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
                textColorRed.setBorderBottom(BorderStyle.THIN);
                textColorRed.setBorderLeft(BorderStyle.THIN);
                textColorRed.setBorderRight(BorderStyle.THIN);
                textColorRed.setTopBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setBottomBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setLeftBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setRightBorderColor(IndexedColors.BLACK.getIndex());
                textColorRed.setFont(font);
                // đọc sheet 1
                Sheet sheet = workbook.getSheetAt(1);
                Row row = sheet.getRow(0);
                Cell cell = row.createCell(columnError);
                cell.setCellValue("Lỗi");
                cell.setCellStyle(getCellStyleHeaderError(workbook));
                for (WhPublicationDetailDto inventoryDto : data) {
                    if (Strings.isNotBlank(inventoryDto.getErrorExcel())) {
                        row = sheet.getRow(inventoryDto.getRowNumber());
                        if (Objects.isNull(row)) {
                            row = sheet.createRow(inventoryDto.getRowNumber());
                        }
                        cell = row.createCell(columnError);
                        cell.setCellValue(inventoryDto.getErrorExcel());
                        cell.setCellStyle(textColorRed);
                    }
                }
                sheet.autoSizeColumn(10); // Tự động chỉnh kích thước cột K
                // 5. Ghi workbook ra file
                workbook.write(outputStream);
            } catch (Exception e) {
                log.error(MessageConstant.LOI_GENERATE_FILE, e);
            }
        }
        return outputStream.toByteArray();
    }

    public static CellStyle getCellStyleHeader2(Workbook workbook) {
        // Tạo Font
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        font.setBold(true); // In đậm
        font.setFontName("Times New Roman"); // Tên font (tùy chọn)

        // Tạo CellStyle và gắn Font
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT); // Căn giữa ngang
        style.setVerticalAlignment(VerticalAlignment.CENTER); // Căn giữa dọc
        style.setWrapText(true); // Bật wrap text
        style.setFillBackgroundColor(IndexedColors.WHITE.getIndex());

        style.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        return style;
    }

    public static CellStyle getCellStyleHeader1(Workbook workbook) {
        // Tạo Font
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        font.setBold(true); // In đậm
        font.setFontName("Times New Roman"); // Tên font (tùy chọn)

        // Tạo CellStyle và gắn Font
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER); // Căn giữa ngang
        style.setVerticalAlignment(VerticalAlignment.CENTER); // Căn giữa dọc
        style.setWrapText(true); // Bật wrap text
        style.setFillBackgroundColor(IndexedColors.WHITE.getIndex());

        style.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        return style;
    }

    public static CellStyle getCellStyleHeaderError(Workbook workbook) {
        // Tạo Font
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        font.setBold(true); // In đậm
        font.setFontName("Times New Roman"); // Tên font (tùy chọn)
        font.setColor(IndexedColors.RED.getIndex()); // Tên font (tùy chọn)

        // Tạo CellStyle và gắn Font
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER); // Căn giữa ngang
        style.setVerticalAlignment(VerticalAlignment.CENTER); // Căn giữa dọc
        style.setWrapText(true); // Bật wrap text
        style.setFillBackgroundColor(IndexedColors.WHITE.getIndex());

        style.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        return style;
    }

    public static CellStyle getCellStyleWrapText(Workbook workbook) {
        CellStyle wrapText = workbook.createCellStyle();
        wrapText.setWrapText(true); // Bật wrap text
        wrapText.setAlignment(HorizontalAlignment.LEFT); // Căn trái
        wrapText.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        wrapText.setBorderBottom(BorderStyle.THIN);
        wrapText.setBorderLeft(BorderStyle.THIN);
        wrapText.setBorderRight(BorderStyle.THIN);
        wrapText.setTopBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setRightBorderColor(IndexedColors.BLACK.getIndex());
        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        wrapText.setFont(font);
        return wrapText;
    }

    public static String getAlphabetFromIndex(int index) {
        StringBuilder result = new StringBuilder();
        index++; // Điều chỉnh để bắt đầu từ 1 thay vì 0

        while (index > 0) {
            index--; // Điều chỉnh để sử dụng chỉ số bắt đầu từ 0
            char letter = (char) ('A' + (index % 26));
            result.insert(0, letter);
            index /= 26;
        }

        return result.toString();
    }

    public static CellStyle getCellFormatNumber(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        CellStyle numberStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        numberStyle.setAlignment(HorizontalAlignment.RIGHT); // Căn phải
        numberStyle.setDataFormat(format.getFormat("#,##0"));
        numberStyle.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        numberStyle.setBorderBottom(BorderStyle.THIN);
        numberStyle.setBorderLeft(BorderStyle.THIN);
        numberStyle.setBorderRight(BorderStyle.THIN);
        numberStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
        return numberStyle;
    }

    public static CellStyle getCellBold(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontName("Times New Roman"); // Tên font (tùy chọn)
        CellStyle numberStyle = workbook.createCellStyle();
        numberStyle.setFont(font); // Định dạng số với 2 chữ số thập phân
        numberStyle.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        numberStyle.setBorderBottom(BorderStyle.THIN);
        numberStyle.setBorderLeft(BorderStyle.THIN);
        numberStyle.setBorderRight(BorderStyle.THIN);
        numberStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
        return numberStyle;
    }

    // /// CR_017 - BEGIN
    // genedata vào file
    public Resource generateDataToTemplateImportBySet(String path) {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Resource resource = new ClassPathResource(path);
        try {
            Workbook workbook = new XSSFWorkbook(resource.getInputStream()); // Đọc file Excel
            // Generate Data Mã cấp 2
            Sheet sheetCodeL2 = workbook.getSheet(GlobalConstant.SHEET_MA_HH_CAP_2);
            if (Objects.isNull(sheetCodeL2)) {
                sheetCodeL2 = workbook.createSheet(GlobalConstant.SHEET_MA_HH_CAP_2);
            }
            // Lấy data mã cấp 2
            var commodityTypeCategory = disposalCommodityTypeCategoryRepository
                    .findByLevelAndStatusAndDeleted(GlobalConstant.COMMODITY_TYPE_CATEGORY_LEVEL_3,
                            GlobalConstant.PHE_DUYET_DANH_MUC_THE, GlobalConstant.NOT_DELETE);
            int currentRowCodeL2 = 1;
            Row row;
            Cell cell;
            Cell cell1;
            Cell cell2;
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
                for (DisposalCommodityTypeCategory entity : commodityTypeCategory) {
                    row = sheetCodeL2.createRow(currentRowCodeL2);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCode())) {
                        cell.setCellValue(entity.getCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getNameCardPortal())) {
                        cell1.setCellValue(entity.getNameCardPortal());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    cell2 = row.createCell(2);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        cell2.setCellValue(entity.getName());
                    }
                    cell2.setCellStyle(cellStyleWrapText);
                    currentRowCodeL2++;
                }
            }

            // Lấy data Warehouse
            var warehouseData = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE,
                    Status.IS_ACTIVE);
            var dataFilter = warehouseData.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getGLCode()))
                    .filter(el -> !el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                    .distinct()
                    .toList();
            if (CollectionUtils.isNotEmpty(dataFilter)) {
                // Generate Data Chi nhánh nhận
                int currentRowChiNhanhNhan = 1;
                Sheet sheetChiNhanhNhan = workbook.getSheet(GlobalConstant.SHEET_CN_NHAN);
                if (Objects.isNull(sheetChiNhanhNhan)) {
                    sheetChiNhanhNhan = workbook.createSheet(GlobalConstant.SHEET_CN_NHAN);
                }
                for (var entity : dataFilter) {
                    row = sheetChiNhanhNhan.createRow(currentRowChiNhanhNhan);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getGLCode())) {
                        cell.setCellValue(entity.getGLCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        var parts = entity.getName().split(GlobalConstant.TEXT_GACH_CHAN);
                        cell1.setCellValue(
                                parts.length >= 3 ? parts[1] : parts.length >= 1 ? parts[0] : entity.getName());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    currentRowChiNhanhNhan++;
                }

                // Generate Data kho
                int currentRowKho = 1;
                Sheet sheetKho = workbook.getSheet(GlobalConstant.SHEET_DS_KHO);
                if (Objects.isNull(sheetKho)) {
                    sheetKho = workbook.createSheet(GlobalConstant.SHEET_DS_KHO);
                }
                for (var entity : warehouseData) {
                    row = sheetKho.createRow(currentRowKho);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCode())) {
                        cell.setCellValue(entity.getCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        cell1.setCellValue(entity.getName());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    currentRowKho++;
                }
            }
            // Lấy data common
            var commonLst = disposalCommonRepository.findAll();
            if (CollectionUtils.isNotEmpty(commonLst)) {
                var commonNoiIn = commonLst.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_TYPE_NOI_IN.equals(e.getCommonType()))
                        .toList();
                var commonLoaiXuat = commonLst.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_TYPE_LOAI_XUAT.equals(e.getCommonType()))
                        .toList();
                var commonCoSoXuatDung = commonLst.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG.equals(e.getCommonType()))
                        .toList();
                if (CollectionUtils.isNotEmpty(commonNoiIn)) {
                    // Generate Data Nơi in
                    int currentRow = 0;
                    Sheet sheetNoiIn = workbook.getSheet(GlobalConstant.SHEET_NOI_IN);
                    if (Objects.isNull(sheetNoiIn)) {
                        sheetNoiIn = workbook.createSheet(GlobalConstant.SHEET_NOI_IN);
                    }
                    for (var entity : commonNoiIn) {
                        row = sheetNoiIn.createRow(currentRow);
                        cell = row.createCell(0);
                        if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCommonName())) {
                            cell.setCellValue(entity.getCommonName());
                        }
                        cell.setCellStyle(cellStyleWrapText);

                        currentRow++;
                    }
                }
                if (CollectionUtils.isNotEmpty(commonLoaiXuat)) {
                    // Generate Data Loại Xuất
                    int currentRow = 0;
                    Sheet sheetNoiIn = workbook.getSheet(GlobalConstant.SHEET_LOAI_XUAT);
                    if (Objects.isNull(sheetNoiIn)) {
                        sheetNoiIn = workbook.createSheet(GlobalConstant.SHEET_LOAI_XUAT);
                    }
                    for (var entity : commonLoaiXuat) {
                        row = sheetNoiIn.createRow(currentRow);
                        cell = row.createCell(0);
                        if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCommonName())) {
                            cell.setCellValue(entity.getCommonName());
                        }
                        cell.setCellStyle(cellStyleWrapText);

                        currentRow++;
                    }
                }
                if (CollectionUtils.isNotEmpty(commonCoSoXuatDung)) {
                    // Generate Data Cơ Sơ Xuất Dùng
                    int currentRow = 0;
                    Sheet sheetNoiIn = workbook.getSheet(GlobalConstant.SHEET_CO_SO_XUAT_DUNG);
                    if (Objects.isNull(sheetNoiIn)) {
                        sheetNoiIn = workbook.createSheet(GlobalConstant.SHEET_CO_SO_XUAT_DUNG);
                    }
                    for (var entity : commonCoSoXuatDung) {
                        row = sheetNoiIn.createRow(currentRow);
                        cell = row.createCell(0);
                        if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCommonName())) {
                            cell.setCellValue(entity.getCommonName());
                        }
                        cell.setCellStyle(cellStyleWrapText);

                        currentRow++;
                    }
                }
            }
            // 4. Tạo file tạm thời và ghi dữ liệu
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("Lỗi lấy template");
        }
    }

    // genedata vào file
    public Resource generateDataToTemplateImportByOddLot(String path) {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Resource resource = new ClassPathResource(path);
        try {
            Workbook workbook = new XSSFWorkbook(resource.getInputStream()); // Đọc file Excel
            // Generate Data Mã cấp 2
            Sheet sheetCodeL2 = workbook.getSheet(GlobalConstant.SHEET_MA_HH_CAP_2);
            if (Objects.isNull(sheetCodeL2)) {
                sheetCodeL2 = workbook.createSheet(GlobalConstant.SHEET_MA_HH_CAP_2);
            }
            // Lấy data mã cấp 2
            var commodityTypeCategory = disposalCommodityTypeCategoryRepository
                    .findByLevelAndStatusAndDeleted(GlobalConstant.COMMODITY_TYPE_CATEGORY_LEVEL_3,
                            GlobalConstant.PHE_DUYET_DANH_MUC_THE, GlobalConstant.NOT_DELETE);
            int currentRowCodeL2 = 1;
            Row row;
            Cell cell;
            Cell cell1;
            Cell cell2;
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
                for (DisposalCommodityTypeCategory entity : commodityTypeCategory) {
                    row = sheetCodeL2.createRow(currentRowCodeL2);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCode())) {
                        cell.setCellValue(entity.getCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getNameCardPortal())) {
                        cell1.setCellValue(entity.getNameCardPortal());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    cell2 = row.createCell(2);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        cell2.setCellValue(entity.getName());
                    }
                    cell2.setCellStyle(cellStyleWrapText);
                    currentRowCodeL2++;
                }
            }

            // Lấy data Warehouse
            var warehouseData = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE,
                    Status.IS_ACTIVE);
            var dataFilter = warehouseData.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getGLCode()))
                    .filter(el -> !el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                    .distinct()
                    .toList();
            if (CollectionUtils.isNotEmpty(dataFilter)) {
                // Generate Data Chi nhánh nhận
                int currentRowChiNhanhNhan = 1;
                Sheet sheetChiNhanhNhan = workbook.getSheet(GlobalConstant.SHEET_CN_NHAN);
                if (Objects.isNull(sheetChiNhanhNhan)) {
                    sheetChiNhanhNhan = workbook.createSheet(GlobalConstant.SHEET_CN_NHAN);
                }
                for (var entity : dataFilter) {
                    row = sheetChiNhanhNhan.createRow(currentRowChiNhanhNhan);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getGLCode())) {
                        cell.setCellValue(entity.getGLCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        var parts = entity.getName().split(GlobalConstant.TEXT_GACH_CHAN);
                        cell1.setCellValue(
                                parts.length >= 3 ? parts[1] : parts.length >= 1 ? parts[0] : entity.getName());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    currentRowChiNhanhNhan++;
                }

                // Generate Data kho
                int currentRowKho = 1;
                Sheet sheetKho = workbook.getSheet(GlobalConstant.SHEET_DS_KHO);
                if (Objects.isNull(sheetKho)) {
                    sheetKho = workbook.createSheet(GlobalConstant.SHEET_DS_KHO);
                }
                for (var entity : warehouseData) {
                    row = sheetKho.createRow(currentRowKho);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCode())) {
                        cell.setCellValue(entity.getCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        cell1.setCellValue(entity.getName());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    currentRowKho++;
                }
            }
            // Lấy data common
            var commonLst = disposalCommonRepository.findAll();
            if (CollectionUtils.isNotEmpty(commonLst)) {
                var commonNoiIn = commonLst.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_TYPE_NOI_IN.equals(e.getCommonType()))
                        .toList();
                var commonLoaiXuat = commonLst.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_TYPE_LOAI_XUAT.equals(e.getCommonType()))
                        .toList();
                var commonCoSoXuatDung = commonLst.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG.equals(e.getCommonType()))
                        .toList();
                if (CollectionUtils.isNotEmpty(commonNoiIn)) {
                    // Generate Data Nơi in
                    int currentRow = 0;
                    Sheet sheetNoiIn = workbook.getSheet(GlobalConstant.SHEET_NOI_IN);
                    if (Objects.isNull(sheetNoiIn)) {
                        sheetNoiIn = workbook.createSheet(GlobalConstant.SHEET_NOI_IN);
                    }
                    for (var entity : commonNoiIn) {
                        row = sheetNoiIn.createRow(currentRow);
                        cell = row.createCell(0);
                        if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCommonName())) {
                            cell.setCellValue(entity.getCommonName());
                        }
                        cell.setCellStyle(cellStyleWrapText);

                        currentRow++;
                    }
                }
                if (CollectionUtils.isNotEmpty(commonLoaiXuat)) {
                    // Generate Data Loại Xuất
                    int currentRow = 0;
                    Sheet sheetNoiIn = workbook.getSheet(GlobalConstant.SHEET_LOAI_XUAT);
                    if (Objects.isNull(sheetNoiIn)) {
                        sheetNoiIn = workbook.createSheet(GlobalConstant.SHEET_LOAI_XUAT);
                    }
                    for (var entity : commonLoaiXuat) {
                        row = sheetNoiIn.createRow(currentRow);
                        cell = row.createCell(0);
                        if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCommonName())) {
                            cell.setCellValue(entity.getCommonName());
                        }
                        cell.setCellStyle(cellStyleWrapText);

                        currentRow++;
                    }
                }
                if (CollectionUtils.isNotEmpty(commonCoSoXuatDung)) {
                    // Generate Data Cơ Sơ Xuất Dùng
                    int currentRow = 0;
                    Sheet sheetNoiIn = workbook.getSheet(GlobalConstant.SHEET_CO_SO_XUAT_DUNG);
                    if (Objects.isNull(sheetNoiIn)) {
                        sheetNoiIn = workbook.createSheet(GlobalConstant.SHEET_CO_SO_XUAT_DUNG);
                    }
                    for (var entity : commonCoSoXuatDung) {
                        row = sheetNoiIn.createRow(currentRow);
                        cell = row.createCell(0);
                        if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCommonName())) {
                            cell.setCellValue(entity.getCommonName());
                        }
                        cell.setCellStyle(cellStyleWrapText);

                        currentRow++;
                    }
                }
            }
            // 4. Tạo file tạm thời và ghi dữ liệu
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("Lỗi lấy template");
        }
    }
    // /// CR_017 - END

    /// CR_049 - BEGIN
    public byte[] exportDataExportUsingToExcel(String code) {
        // File Excel data theo lệnh
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.FILE_NAME_DATA_EXPORT_USING_TO_EXCEL)
                .toString();

        var dataCard = disposalDisposalUsageDetailsRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        var dataPublication = whPublicationDetailRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        var dataCommondity = disposalCommodityTypeCategoryRepository.findByLevelAndStatusAndDeleted(
                GlobalConstant.LEVEL_3,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE, GlobalConstant.NOT_DELETE);
        var dataCommon = disposalCommonRepository.findAll();

        /// xử lý dataCommondity
        var mapCommondity = dataCommondity.stream()
                .filter(Objects::nonNull)
                .filter(e -> Strings.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(DisposalCommodityTypeCategory::getCode,
                        e -> e,
                        (e1, e2) -> e1));
        /// xử lý dataCommon
        var mapCommon = dataCommon.stream()
                .filter(Objects::nonNull)
                .filter(e -> Strings.isNotBlank(e.getCommonCode()))
                .collect(Collectors.toMap(DisposalCommon::getCommonCode,
                        e -> e,
                        (e1, e2) -> e1));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            Resource resource = new ClassPathResource(fileLocation);
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            CellStyle cellFormatNumber = getCellFormatNumber(workbook);
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            if (CollectionUtils.isNotEmpty(dataCard)) {
                Sheet sheet = workbook.getSheet(GlobalConstant.SHEET_CARD);
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet(GlobalConstant.SHEET_CARD);
                }
                Row rowData;
                Cell cellData;
                int rowIndex = 1;
                final int cellStatus = 0;
                final int cellWarehouseCode = 1;
                final int cellWarehouseName = 2;
                final int cellCodeL2 = 3;
                final int cellNameL2 = 4;
                final int cellNameCardPortal = 5;
                final int cellCustomerName = 6;
                final int cellCustomerCode = 7;
                final int cellFeeCode = 8;
                final int cellContractNo = 9;
                final int cellTag = 10;
                final int cellQuantity = 11;
                final int cellDisposalType = 12;
                final int cellContent = 13;
                final int cellPrintLocation = 14;
                final int cellTotalUsedQuantity = 15;
                final int cellUnitPrice = 16;
                final int cellTotalUnitPricePublication = 17;
                final int cellPersonalizedPrice = 18;
                final int cellTotalAmount = 19;
                final int cellCostReceivingUnitCode = 20;
                final int cellReceivingUnit = 21;
                final int cellWithPublication = 22;
                for (var entity : dataCard) {
                    rowData = sheet.createRow(rowIndex);
                    /// Status
                    cellData = rowData.createCell(cellStatus);
                    cellData.setCellValue(rowIndex);
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Mã kho
                    cellData = rowData.createCell(cellWarehouseCode);
                    cellData.setCellValue(entity.getWarehouseCode());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tên kho
                    cellData = rowData.createCell(cellWarehouseName);
                    cellData.setCellValue(entity.getWarehouseName());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Mã HHDV cấp 2
                    cellData = rowData.createCell(cellCodeL2);
                    cellData.setCellValue(entity.getCommodityCodeL2());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tên HHDV cấp 2
                    cellData = rowData.createCell(cellNameL2);
                    cellData.setCellValue(entity.getCommodityNameL2());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tên CardPortal
                    cellData = rowData.createCell(cellNameCardPortal);
                    if (Strings.isNotBlank(entity.getCommodityCodeL2())
                            && Objects.nonNull(mapCommondity.get(entity.getCommodityCodeL2()))
                            && Strings.isNotBlank(mapCommondity.get(entity.getCommodityCodeL2()).getNameCardPortal())) {
                        cellData.setCellValue(mapCommondity.get(entity.getCommodityCodeL2()).getNameCardPortal());
                    } else {
                        cellData.setCellValue(entity.getCommodityNameL2());
                    }
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tên khách hàng
                    cellData = rowData.createCell(cellCustomerName);
                    cellData.setCellValue(entity.getCustomerName());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Mã khách hàng
                    cellData = rowData.createCell(cellCustomerCode);
                    cellData.setCellValue(entity.getCustomerCode());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Mã phí
                    cellData = rowData.createCell(cellFeeCode);
                    cellData.setCellValue(entity.getCodeFee());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Số hợp đồng
                    cellData = rowData.createCell(cellContractNo);
                    cellData.setCellValue(entity.getContractNo());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// ID thẻ
                    cellData = rowData.createCell(cellTag);
                    cellData.setCellValue(entity.getTag());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Số lượng tồn kho
                    cellData = rowData.createCell(cellQuantity);
                    cellData.setCellValue(entity.getQuantity());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Loại xuất
                    cellData = rowData.createCell(cellDisposalType);
                    if (Strings.isNotBlank(entity.getDisposalType())
                            && Objects.nonNull(mapCommon.get(entity.getDisposalType()))
                            && Strings.isNotBlank(mapCommon.get(entity.getDisposalType()).getCommonName())) {
                        cellData.setCellValue(mapCommon.get(entity.getDisposalType()).getCommonName());
                    } else {
                        cellData.setCellValue(entity.getDisposalType());
                    }
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Cơ sở xuất dùng/Xuất dùng phôi lỗi hỏng
                    cellData = rowData.createCell(cellContent);
                    if (Strings.isNotBlank(entity.getContent())
                            && Objects.nonNull(mapCommon.get(entity.getContent()))
                            && Strings.isNotBlank(mapCommon.get(entity.getContent()).getCommonName())) {
                        cellData.setCellValue(mapCommon.get(entity.getContent()).getCommonName());
                    } else {
                        cellData.setCellValue(entity.getContent());
                    }
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Nơi in
                    cellData = rowData.createCell(cellPrintLocation);
                    if (Strings.isNotBlank(entity.getPrintLocation())
                            && Objects.nonNull(mapCommon.get(entity.getPrintLocation()))
                            && Strings.isNotBlank(mapCommon.get(entity.getPrintLocation()).getCommonName())) {
                        cellData.setCellValue(mapCommon.get(entity.getPrintLocation()).getCommonName());
                    } else {
                        cellData.setCellValue(entity.getPrintLocation());
                    }
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Số lượng xuất
                    cellData = rowData.createCell(cellTotalUsedQuantity);
                    cellData.setCellValue(entity.getTotalUsedQuantity());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Đơn giá hàng hóa
                    cellData = rowData.createCell(cellUnitPrice);
                    cellData.setCellValue(Objects.nonNull(entity.getUnitPrice())
                            ? entity.getUnitPrice().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellData.setCellStyle(cellFormatNumber);
                    /// Đơn giá ấn phẩm
                    cellData = rowData.createCell(cellTotalUnitPricePublication);
                    cellData.setCellValue(Objects.nonNull(entity.getTotalUnitPricePublication())
                            ? entity.getTotalUnitPricePublication().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellData.setCellStyle(cellFormatNumber);
                    /// Chi phí cá thể hóa
                    cellData = rowData.createCell(cellPersonalizedPrice);
                    cellData.setCellValue(
                            Objects.nonNull(entity.getPersonalizedPrice()) ? entity.getPersonalizedPrice().doubleValue()
                                    : 0);
                    cellData.setCellStyle(cellFormatNumber);
                    /// Tổng giá trị xuất dùng
                    cellData = rowData.createCell(cellTotalAmount);
                    cellData.setCellValue(Objects.nonNull(entity.getTotalAmount())
                            ? entity.getTotalAmount().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellData.setCellStyle(cellFormatNumber);
                    /// Mã đơn vị nhận chi phí
                    cellData = rowData.createCell(cellCostReceivingUnitCode);
                    cellData.setCellValue(entity.getCostReceivingUnitCode()
                            + (Strings.isNotBlank(entity.getReceivingUnit()) ? (" - " + entity.getReceivingUnit())
                                    : ""));
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Đơn vị nhận
                    cellData = rowData.createCell(cellReceivingUnit);
                    cellData.setCellValue(entity.getReceivingUnit());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Đơn vị nhận
                    cellData = rowData.createCell(cellWithPublication);
                    if (Objects.nonNull(entity.getWithPublication()) && entity.getWithPublication()) {
                        cellData.setCellValue(GlobalConstant.TEXT_CO);
                    } else {
                        cellData.setCellValue(GlobalConstant.TEXT_KHONG);
                    }
                    cellData.setCellStyle(cellStyleWrapText);

                    rowIndex++;
                }
            }
            if (CollectionUtils.isNotEmpty(dataPublication)) {
                Sheet sheet = workbook.getSheet(GlobalConstant.SHEET_PUBLICATION);
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet(GlobalConstant.SHEET_PUBLICATION);
                }
                Row rowData;
                Cell cellData;
                int rowIndex = 1;
                final int cellStatus = 0;
                final int cellWarehouseCode = 1;
                final int cellWarehouseName = 2;
                final int cellNameL2 = 3;
                final int cellContractNo = 4;
                final int cellQuantity = 5;
                final int cellDisposalType = 6;
                final int cellReasonUsing = 7;
                final int cellTotalPublications = 8;
                final int cellTotalAmount = 9;
                final int cellParentCommodityCodeL2 = 10;
                final int cellReceivingUnit = 11;

                for (var entity : dataPublication) {
                    rowData = sheet.createRow(rowIndex);
                    /// Status
                    cellData = rowData.createCell(cellStatus);
                    cellData.setCellValue(rowIndex);
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Mã kho
                    cellData = rowData.createCell(cellWarehouseCode);
                    cellData.setCellValue(entity.getWarehouseCode());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tên kho
                    cellData = rowData.createCell(cellWarehouseName);
                    cellData.setCellValue(entity.getWarehouseName());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tên ấn phẩm
                    cellData = rowData.createCell(cellNameL2);
                    cellData.setCellValue(entity.getCommodityNameL2());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Hợp đồng
                    cellData = rowData.createCell(cellContractNo);
                    cellData.setCellValue(entity.getContractNo());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Số lượng tồn kho
                    cellData = rowData.createCell(cellQuantity);
                    cellData.setCellValue(entity.getQuantity());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Loại xuất
                    cellData = rowData.createCell(cellDisposalType);
                    if (Strings.isNotBlank(entity.getDisposalType())
                            && Objects.nonNull(mapCommon.get(entity.getDisposalType()))
                            && Strings.isNotBlank(mapCommon.get(entity.getDisposalType()).getCommonName())) {
                        cellData.setCellValue(mapCommon.get(entity.getDisposalType()).getCommonName());
                    } else {
                        cellData.setCellValue(entity.getDisposalType());
                    }
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Cơ sở xuất dùng/Xuất dùng phôi lỗi hỏng
                    cellData = rowData.createCell(cellReasonUsing);
                    if (Strings.isNotBlank(entity.getReasonUsing())
                            && Objects.nonNull(mapCommon.get(entity.getReasonUsing()))
                            && Strings.isNotBlank(mapCommon.get(entity.getReasonUsing()).getCommonName())) {
                        cellData.setCellValue(mapCommon.get(entity.getReasonUsing()).getCommonName());
                    } else {
                        cellData.setCellValue(entity.getReasonUsing());
                    }
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tổng số lượng
                    cellData = rowData.createCell(cellTotalPublications);
                    cellData.setCellValue(entity.getTotalPublications());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Tổng giá trị xuất dùng
                    cellData = rowData.createCell(cellTotalAmount);
                    cellData.setCellValue(Objects.nonNull(entity.getTotalAmount())
                            ? entity.getTotalAmount().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellData.setCellStyle(cellFormatNumber);
                    /// Tên HHDV cấp 2
                    cellData = rowData.createCell(cellParentCommodityCodeL2);
                    cellData.setCellValue(entity.getParentCommodityNameL2());
                    cellData.setCellStyle(cellStyleWrapText);
                    /// Đơn vị nhận
                    cellData = rowData.createCell(cellReceivingUnit);
                    cellData.setCellValue(entity.getReceivingUnit());
                    cellData.setCellStyle(cellStyleWrapText);

                    rowIndex++;
                }
            }

            workbook.write(outputStream);
        } catch (Exception e) {
            log.error(MessageConstant.LOI_GENERATE_FILE, e);
        }
        return outputStream.toByteArray();
    }
    /// CR_049 - END

    /// HoanNNT -- SSV - 15/05 getCellBoldNoBorder
    public static CellStyle getCellBoldNoBorder(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontName("Times New Roman"); // Tên font (tùy chọn)
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        CellStyle cellBoldNoBorderStyle = workbook.createCellStyle();
        // Căn giữa theo chiều ngang
        cellBoldNoBorderStyle.setAlignment(HorizontalAlignment.CENTER);
        // Căn giữa theo chiều dọc
        cellBoldNoBorderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellBoldNoBorderStyle.setFont(font);
        return cellBoldNoBorderStyle;
    }

    public static CellStyle getCellFormatNumberNoBorder(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontName("Times New Roman");
        CellStyle numberStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        numberStyle.setDataFormat(format.getFormat("#,##0"));
        numberStyle.setFont(font);
        return numberStyle;
    }

    public static CellStyle getCellStyleWrapTextNoBorder(Workbook workbook) {
        CellStyle wrapText = workbook.createCellStyle();
        wrapText.setWrapText(true); // Bật wrap text
        wrapText.setAlignment(HorizontalAlignment.LEFT); // Căn trái
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        font.setFontName("Times New Roman");
        wrapText.setFont(font); // Căn trái
        return wrapText;
    }

    public static CellStyle getCellStyleNonWrapTextNoBorder(Workbook workbook) {
        CellStyle wrapText = workbook.createCellStyle();
        wrapText.setWrapText(false); // Bật wrap text
        wrapText.setAlignment(HorizontalAlignment.LEFT); // Căn trái
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        font.setFontName("Times New Roman");
        wrapText.setFont(font); // Căn trái
        return wrapText;
    }

    public static CellStyle getCellFormatNumberAndBold(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        CellStyle numberStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        DataFormat format = workbook.createDataFormat();
        numberStyle.setAlignment(HorizontalAlignment.RIGHT); // Căn phải
        numberStyle.setDataFormat(format.getFormat("#,##0"));
        numberStyle.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        numberStyle.setBorderBottom(BorderStyle.THIN);
        numberStyle.setBorderLeft(BorderStyle.THIN);
        numberStyle.setBorderRight(BorderStyle.THIN);
        numberStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
        numberStyle.setFont(font);
        return numberStyle;
    }

    public ExternalApprovalBase64FileUploadDTO exportBangTongHoCapPhatATMPOSVeCN(String code, Long refId, String type) {
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS)
                .toString();

        var data = nativeQueryRepository.getDataBangTongHopCapPhatVTHoaDonATMPOS(code);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            /// HoanNNT SSV - 14/05 - begin
            LocalDate currentDate = LocalDate.now();
            LocalDate lastMonthDate = currentDate.minusMonths(1);

            String monthFormatted = String.format("%02d", lastMonthDate.getMonthValue());
            int year = lastMonthDate.getYear();
            /// HoanNNT SSV - 14/05 - end
            Resource resource = new ClassPathResource(fileLocation);
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheet("Cap phat vat tu hoa don ATM POS");
            if (Objects.isNull(sheet)) {
                sheet = workbook.createSheet("Cap phat vat tu hoa don ATM POS");
            }

            // Xử lý data
            int newRowIndex = 8;

            if (CollectionUtils.isNotEmpty(data)) {
                var dataGroupByKeyRule = data.stream()
                        .collect(Collectors.groupingBy(
                                QuantityAllocation::getKeyRule,
                                LinkedHashMap::new, // Giữ thứ tự
                                Collectors.collectingAndThen(
                                        Collectors.toList(),
                                        groupedList -> {
                                            if (groupedList.isEmpty()) {
                                                return null;
                                            }
                                            // Lấy object đầu tiên làm base
                                            QuantityAllocation first = groupedList.get(0);
                                            QuantityAllocation result = new QuantityAllocation();

                                            // Copy tất cả fields từ object đầu tiên
                                            result.setCode(first.getCode());
                                            result.setMaPgdC2(first.getMaPgdC2());
                                            result.setPgdC2(first.getPgdC2());
                                            result.setPhoiThe(first.getPhoiThe());
                                            result.setMaPhoiThe(first.getMaPhoiThe());
                                            result.setNhomThe(first.getNhomThe());
                                            result.setTenNhomThe(first.getTenNhomThe());
                                            result.setDonGia(first.getDonGia());
                                            result.setThanhTien(first.getThanhTien());
                                            result.setSoLuong(first.getSoLuong());
                                            result.setKhoi(first.getKhoi());
                                            result.setMaPhi(first.getMaPhi());
                                            result.setTenKhoi(first.getTenKhoi());
                                            result.setMapHead(first.getMapHead());
                                            result.setKeyRule(first.getKeyRule());

                                            // Sum soLuongThe
                                            BigDecimal setSoLuongThe = groupedList.stream()
                                                    .filter(Objects::nonNull)
                                                    .map(QuantityAllocation::getSoLuong)
                                                    .filter(Objects::nonNull)
                                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                                            result.setSoLuong(setSoLuongThe);

                                            // Sum phiPhoiThe
                                            BigDecimal totalPhiPhoiThe = groupedList.stream()
                                                    .filter(Objects::nonNull)
                                                    .map(QuantityAllocation::getPhiPhoiThe)
                                                    .filter(Objects::nonNull)
                                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                                            result.setPhiPhoiThe(totalPhiPhoiThe);

                                            return result;
                                        })))
                        .values()
                        .stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                Map<String, List<QuantityAllocation>> listDataGroupByMaPgdC2 = data.stream()
                        .collect(Collectors
                                .groupingBy(el -> (Strings.isNotBlank(el.getMaPgdC2()) ? el.getMaPgdC2() : "") +
                                        (Strings.isNotBlank(el.getPgdC2()) ? el.getPgdC2() : "")));

                /// Lấy CellStyle
                CellStyle cellFormatNumber = getCellFormatNumber(workbook);
                CellStyle cellStyleHeader1 = getCellStyleHeader1(workbook);
                int cellSLATMNumber = 3;
                int cellTienATMNumber = 4;
                int cellSLPOSNumber = 5;
                int cellTienPOSNumber = 6;
                int cellSumTien = 7;
                var rowSum = sheet.getRow(5);
                if (Objects.isNull(rowSum)) {
                    rowSum = sheet.createRow(5);
                }
                var dataATM = dataGroupByKeyRule.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> GlobalConstant.HD_ATM.equalsIgnoreCase(el.getKeyRule()))
                        .findFirst().orElse(null);
                if (Objects.nonNull(dataATM)) {
                    Cell cellSumSLATM = rowSum.createCell(cellSLATMNumber);
                    cellSumSLATM.setCellValue(Objects.nonNull(dataATM.getSoLuong())
                            ? dataATM.getSoLuong().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellSumSLATM.setCellStyle(cellFormatNumber);

                    Cell cellSumTienATM = rowSum.createCell(cellTienATMNumber);
                    cellSumTienATM.setCellValue(Objects.nonNull(dataATM.getPhiPhoiThe())
                            ? dataATM.getPhiPhoiThe().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellSumTienATM.setCellStyle(cellFormatNumber);
                }
                var dataPOS = dataGroupByKeyRule.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> GlobalConstant.HD_POS.equalsIgnoreCase(el.getKeyRule()))
                        .findFirst().orElse(null);
                if (Objects.nonNull(dataPOS)) {
                    Cell cellSumSLATM = rowSum.createCell(cellSLPOSNumber);
                    cellSumSLATM.setCellValue(Objects.nonNull(dataPOS.getSoLuong())
                            ? dataPOS.getSoLuong().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellSumSLATM.setCellStyle(cellFormatNumber);

                    Cell cellSumTienATM = rowSum.createCell(cellTienPOSNumber);
                    cellSumTienATM.setCellValue(Objects.nonNull(dataPOS.getPhiPhoiThe())
                            ? dataPOS.getPhiPhoiThe().setScale(2, RoundingMode.HALF_UP).doubleValue()
                            : 0);
                    cellSumTienATM.setCellStyle(cellFormatNumber);
                }
                Cell cellSumHeader = rowSum.createCell(cellSumTien);
                cellSumHeader.setCellFormula("SUM(E6,G6)");
                cellSumHeader.setCellStyle(cellFormatNumber);

                int rowIndex = 6;
                Row rowData = null;
                Cell cellData = null;
                Cell cellSum = null;
                int stt = 1;
                if (!listDataGroupByMaPgdC2.isEmpty()) {
                    sheet.shiftRows(rowIndex, sheet.getLastRowNum(), listDataGroupByMaPgdC2.size());
                }
                for (Map.Entry<String, List<QuantityAllocation>> entry : listDataGroupByMaPgdC2.entrySet()) {
                    rowData = sheet.getRow(rowIndex);
                    if (Objects.isNull(rowData)) {
                        rowData = sheet.createRow(rowIndex);
                    }
                    // STT - A
                    cellData = rowData.createCell(0);
                    cellData.setCellValue(stt);
                    cellData.setCellStyle(getCellStyleHeader1(workbook));
                    // MÃ PGD CẤP 2 - B
                    cellData = rowData.createCell(1);
                    cellData.setCellValue(entry.getValue().getFirst().getMaPgdC2());
                    cellData.setCellStyle(getCellStyleHeader1(workbook));
                    // PGD CẤP 2 - C
                    cellData = rowData.getCell(2);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(2);
                    }
                    cellData.setCellValue(entry.getValue().getFirst().getPgdC2());
                    cellData.setCellStyle(getCellStyleHeader2(workbook));
                    // map lại số lượng theo phôi thẻ
                    var dataWithPhoiThe = entry.getValue().stream()
                            .collect(Collectors.toMap(
                                    el -> (Strings.isNotBlank(el.getKeyRule()) ? el.getKeyRule() : ""),
                                    el -> el,
                                    (e1, e2) -> {
                                        e1.setSoLuong(
                                                (Objects.nonNull(e1.getSoLuong()) ? e1.getSoLuong() : BigDecimal.ZERO)
                                                        .add(Objects.nonNull(e2.getSoLuong()) ? e2.getSoLuong()
                                                                : BigDecimal.ZERO));
                                        e1.setPhiPhoiThe((Objects.nonNull(e1.getPhiPhoiThe()) ? e1.getPhiPhoiThe()
                                                : BigDecimal.ZERO)
                                                .add(Objects.nonNull(e2.getPhiPhoiThe()) ? e2.getPhiPhoiThe()
                                                        : BigDecimal.ZERO));
                                        return e1;
                                    }))
                            .values() // Lấy giá trị từ Map
                            .stream() // Chuyển về Stream
                            .toList(); // Chuyển thành List
                    for (QuantityAllocation quantityAllocation : dataWithPhoiThe) {
                        if (Objects.nonNull(quantityAllocation)) {
                            /// ATM
                            if (GlobalConstant.HD_ATM.equalsIgnoreCase(quantityAllocation.getKeyRule())) {
                                cellData = rowData.createCell(cellSLATMNumber);
                                cellData.setCellValue(Objects.nonNull(quantityAllocation.getSoLuong())
                                        ? quantityAllocation.getSoLuong().setScale(2, RoundingMode.HALF_UP)
                                                .doubleValue()
                                        : 0D);
                                cellData.setCellStyle(cellFormatNumber);
                                cellData = rowData.createCell(cellTienATMNumber);
                                cellData.setCellValue(Objects.nonNull(quantityAllocation.getPhiPhoiThe())
                                        ? quantityAllocation.getPhiPhoiThe().setScale(2, RoundingMode.HALF_UP)
                                                .doubleValue()
                                        : 0D);
                                cellData.setCellStyle(cellFormatNumber);
                            } else if (GlobalConstant.HD_POS.equalsIgnoreCase(quantityAllocation.getKeyRule())) {
                                cellData = rowData.createCell(cellSLPOSNumber);
                                cellData.setCellValue(Objects.nonNull(quantityAllocation.getSoLuong())
                                        ? quantityAllocation.getSoLuong().setScale(2, RoundingMode.HALF_UP)
                                                .doubleValue()
                                        : 0D);
                                cellData.setCellStyle(cellFormatNumber);
                                cellData = rowData.createCell(cellTienPOSNumber);
                                cellData.setCellValue(Objects.nonNull(quantityAllocation.getPhiPhoiThe())
                                        ? quantityAllocation.getPhiPhoiThe().setScale(2, RoundingMode.HALF_UP)
                                                .doubleValue()
                                        : 0D);
                                cellData.setCellStyle(cellFormatNumber);
                            }
                        }
                    }
                    cellSum = rowData.createCell(cellSumTien);
                    cellSum.setCellFormula("SUM(E" + (rowIndex + 1) + ","
                            + "G" + (rowIndex + 1) + ")");
                    cellSum.setCellStyle(cellFormatNumber);
                    // Thêm border và giá trị cho các ô nếu trống
                    cellData = rowData.getCell(cellSLATMNumber);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(cellSLATMNumber);
                        cellData.setCellValue(0D);
                        cellData.setCellStyle(cellFormatNumber);
                    }
                    cellData = rowData.getCell(cellTienATMNumber);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(cellTienATMNumber);
                        cellData.setCellValue(0D);
                        cellData.setCellStyle(cellFormatNumber);
                    }
                    cellData = rowData.getCell(cellSLPOSNumber);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(cellSLPOSNumber);
                        cellData.setCellValue(0D);
                        cellData.setCellStyle(cellFormatNumber);
                    }
                    cellData = rowData.getCell(cellTienPOSNumber);
                    if (Objects.isNull(cellData)) {
                        cellData = rowData.createCell(cellTienPOSNumber);
                        cellData.setCellValue(0D);
                        cellData.setCellStyle(cellFormatNumber);
                    }
                    rowIndex++;
                }
                if (!listDataGroupByMaPgdC2.isEmpty()) {
                    newRowIndex = newRowIndex + listDataGroupByMaPgdC2.size() + 5;
                }
            }
            // Fill tên vào ô chữ ký
            var order = disposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            Row row9New = sheet.getRow(newRowIndex);
            if (Objects.isNull(row9New)) {
                row9New = sheet.createRow(newRowIndex);
            }
            Cell cellC9New = row9New.getCell(2); // C = index 2
            if (Objects.isNull(cellC9New)) {
                cellC9New = row9New.createCell(2); // C = index 2
            }
            cellC9New.setCellValue(
                    Strings.isNotBlank(order.getSynthesizeInformationUser()) ? order.getSynthesizeInformationUser()
                            : "");
            cellC9New.setCellStyle(getCellBoldNoBorder(workbook));

            Cell cellE9New = row9New.getCell(4); // E = index 4
            if (Objects.isNull(cellE9New)) {
                cellE9New = row9New.createCell(4); // E = index 4
            }
            cellE9New.setCellValue(Strings.isNotBlank(order.getControlledByUser()) ? order.getControlledByUser() : "");
            cellE9New.setCellStyle(getCellBoldNoBorder(workbook));

            // Auto-fit các cột /// HoanNNT SSV - 16/07 hỗ trợ PDF
            sheet.setColumnWidth(1, 20 * 256);
            sheet.setColumnWidth(2, 30 * 256);
            sheet.setColumnWidth(3, 20 * 256);
            sheet.setColumnWidth(4, 20 * 256);
            sheet.setColumnWidth(5, 20 * 256);
            sheet.setColumnWidth(6, 20 * 256);
            sheet.setColumnWidth(7, 20 * 256);

            // Set font Times New Roman cho tất cả các cell trong sheet
            Font fontAllSheet5 = workbook.createFont();
            fontAllSheet5.setFontName("Times New Roman");
            fontAllSheet5.setFontHeightInPoints((short) 12);
            Font fontAllSheetHeader5 = workbook.createFont();
            fontAllSheetHeader5.setFontName("Times New Roman");
            fontAllSheetHeader5.setFontHeightInPoints((short) 15);
            fontAllSheetHeader5.setBold(true);
            int lastRowNumSheet5 = sheet.getLastRowNum();
            for (int rowIdx = 0; rowIdx <= lastRowNumSheet5; rowIdx++) {
                Row rowItem = sheet.getRow(rowIdx);
                if (rowItem != null) {
                    int lastCellNum = rowItem.getLastCellNum();
                    if (lastCellNum < 0) lastCellNum = 10;
                    for (int colIdx = 0; colIdx < lastCellNum; colIdx++) {
                        Cell cell = rowItem.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (cell != null) {
                            CellStyle style = workbook.createCellStyle();
                            style.cloneStyleFrom(cell.getCellStyle());
                            if (rowIdx <= 2) {
                                style.setFont(fontAllSheetHeader5);
                            } else {
                                style.setFont(fontAllSheet5);
                            }
                            cell.setCellStyle(style);
                        }
                    }
                }
            }

            // 5. Ghi workbook ra file
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error(MessageConstant.LOI_GENERATE_FILE, e);
        }
        MultipartFile fileSave = new MockMultipartFile(GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS,
                GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                outputStream.toByteArray());
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .file(fileSave)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                Status.SYSTEM_FILE, request);
        try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(outputStream.toByteArray())) {
            var pdfBytes = xlsx2PdfService.convert(excelInputStream);
            if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                fileSevices.saveFilePdf(GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS_PDF,
                        GlobalConstant.CONNTENT_TYPE_PDF,
                        pdfBytes,
                        refId, code,
                        (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType());
            } else {
                log.info("Lỗi khi chuyển file sang dạng pdf");
            }
        } catch (IOException e) {
            throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
        }
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        dto.setFileName(GlobalConstant.FILE_NAME_TONG_HOP_CAP_PHAT_VT_HOA_DON_ATM_POS);
        dto.setFileName(GlobalConstant.CONNTENT_TYPE_XLSX);
        // Chuyển đổi mảng byte sang chuỗi Base64
        String base64Encoded = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        dto.setContentType(base64Encoded);
        return dto;
    }

}
