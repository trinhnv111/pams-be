package com.smart.receipt.service.inv;

import com.smart.disposal_usage.util.DisposalDateUtils;
import com.smart.receipt.data.model.contanst.GlobalConstant;
import com.smart.receipt.data.repository.inv.InvNativeQueryRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;
import com.smart.common.utils.ExcelUtil;
import com.smart.common.utils.StringUtil;
import com.smart.receipt.data.entity.inv.report.ViewGoodsReceiptCard;
import com.smart.receipt.data.model.request.inv.InvReportRequest;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsReceiptReportService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneOffset.systemDefault());

    private final InvNativeQueryRepository invNativeQueryRepository;

    private final String templateFile = "template/export/bc_nhap_kho_phoi_the.xlsx";


    public ResponseEntity<ByteArrayResource> export(
            LocalDate from,
            LocalDate to,
            String group,
            String cType,
            String name,
            String location,
            String material,
            String rType) {
        log.debug(
                "export {}, {}, {}, {}, {}, {}, {}, {}",
                from,
                to,
                group,
                cType,
                name,
                location,
                material,
                rType);
        return ResponseEntity.ok(new ByteArrayResource(readTemplate()));
    }

    public ResponseEntity<ByteArrayResource> export(InvReportRequest req) {
        log.debug("export req {}", req);
        return ResponseEntity.ok(this.createReport(req));
    }

    @SneakyThrows
    private ByteArrayResource createReport(InvReportRequest req) {
        try (final Workbook wb = readTemplateToWorkbook()) {
            this.fill(wb, req);
            return saveData(wb);
        }
    }

    @SneakyThrows
    private ByteArrayResource saveData(Workbook workbook) {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        log.debug("saveData before {}", workbook);
        workbook.write(bos);
        log.debug("saveData saved to byte array resource");
        return new ByteArrayResource(bos.toByteArray());
    }

    private void fill(Workbook wb, InvReportRequest req) {
        log.debug("fill data begin");
        final List<ViewGoodsReceiptCard> data = this.invNativeQueryRepository.getReceiptCards(req);
        final var ws = wb.getSheetAt(0);
        final AtomicInteger index = new AtomicInteger(0);
        final int rowStart = 18 - 1;
        final Supplier<Row> getRow =
                () -> {
                    final int rowIndex = index.get() + rowStart;
                    if (rowIndex > 25) {
                        ws.shiftRows(rowIndex, rowIndex + 1, 1);
                    }
                    return ExcelUtil.getRowOrCreate(ws, rowIndex);
                };
        /// fill Từ ngày đến ngày
        Row rowDate = ws.getRow(15);
        if (Objects.isNull(rowDate)) {
            rowDate = ws.createRow(15);
        }
        Cell cellDate = rowDate.getCell(0);
        if (Objects.isNull(cellDate)) {
            cellDate = rowDate.createCell(0);
        }
        cellDate.setCellValue("Từ ngày "
        + DisposalDateUtils.formatDateToString(req.getFromDate())
                + " đến ngày "
                + DisposalDateUtils.formatDateToString(req.getToDate()));
        /// end Từ ngày đến ngày
        final var style = createCellStyle(wb);
        while (index.get() < data.size()) {
            final int rowIndex = index.getAndIncrement();
            final ViewGoodsReceiptCard rowData = data.get(rowIndex);

            final Row row = getRow.get();
            actionWithRowData(rowData, row, rowIndex, style);
        }
        log.debug("fill done");
    }

    private CellStyle createCellStyle(Workbook wb) {
        final var style = wb.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }

    private String formatDate(Instant time) {
        if (Objects.isNull(time)) {
            return StringUtil.EMPTY_STRING;
        }
        return DATE_TIME_FORMATTER.format(time);
    }

    private <T> T escapeNull(T num, T def) {
        Objects.requireNonNull(def);
        return Objects.isNull(num) ? def : num;
    }

    private Cell createCell(Row row, int index, CellStyle style) {
        log.debug("createCell begin index {}, row {}", index, row);
        final var cell = row.createCell(index);
        cell.setCellStyle(style);
        return cell;
    }

    private void actionWithRowData(ViewGoodsReceiptCard rowData, Row row, int index, CellStyle style) {
        createCell(row, 0, style).setCellValue((double) index + 1);
        createCell(row, 1, style).setCellValue(this.formatDate(rowData.getNgayNhap()));
        createCell(row, 2, style).setCellValue(rowData.getHinhThuc());
        createCell(row, 3, style).setCellValue(rowData.getLoaiThe());
        createCell(row, 4, style).setCellValue(rowData.getLoaiSanPham());
        createCell(row, 5, style).setCellValue(rowData.getTenPhoi());
        if (Strings.isNotBlank(rowData.getChatLieu())) {
            List<String> chatLieuLst = Arrays.stream(rowData.getChatLieu()
                    .split(GlobalConstant.SEPARATOR_CATEGORY_CODE)).toList();
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(chatLieuLst)
                    && chatLieuLst.size() > 1) {
                createCell(row, 6, style).setCellValue(chatLieuLst.get(chatLieuLst.size() - 2).trim());
            } else {
                createCell(row, 6, style).setCellValue(rowData.getChatLieu());
            }
        }
        createCell(row, 7, style).setCellValue(rowData.getSoHopDong());
        createCell(row, 8, style).setCellValue(this.formatDate(rowData.getNgayHopDong()));
        createCell(row, 9, style).setCellValue(rowData.getNhaCungCap());
        final Long slHd = escapeNull(rowData.getSlTheoHd(), 0L);
        createCell(row, 10, style).setCellValue(slHd);
        final BigDecimal donGiaHd = escapeNull(rowData.getDonGiaTheoHd(), BigDecimal.ZERO);
        createCell(row, 11, style).setCellValue(donGiaHd.doubleValue());
        final var totalMoney = donGiaHd.multiply(BigDecimal.valueOf(slHd));
        createCell(row, 12, style).setCellValue(totalMoney.doubleValue());
        createCell(row, 13, style).setCellValue(escapeNull(rowData.getSlThucTe(), 0L).doubleValue());
        createCell(row, 14, style)
                .setCellValue(escapeNull(rowData.getThanhTienThucTe(), BigDecimal.ZERO).doubleValue());

    /*final var region = new CellRangeAddress(row.getRowNum(), row.getRowNum(), 0, 15);
    RegionUtil.setBorderTop(BorderStyle.THIN, region, row.getSheet());
    RegionUtil.setBorderLeft(BorderStyle.THIN, region, row.getSheet());
    RegionUtil.setBorderRight(BorderStyle.THIN, region, row.getSheet());
    RegionUtil.setBorderBottom(BorderStyle.THIN, region, row.getSheet());*/
    }

    @SneakyThrows
    private Workbook readTemplateToWorkbook() {
        Resource resource = new ClassPathResource(templateFile);
        if (!resource.exists()) {
            throw new IllegalArgumentException("Template file not found in classpath: " + templateFile);
        }

        // Đọc trực tiếp từ InputStream của resource
        try (var inputStream = resource.getInputStream();
             var wb = WorkbookFactory.create(inputStream)) {
            final var out = new ByteArrayOutputStream();
            wb.write(out);
            return WorkbookFactory.create(new ByteArrayInputStream(out.toByteArray()));
        }
    }


    @SneakyThrows
    private byte[] readTemplate() {
        return FileUtils.readFileToByteArray(ResourceUtils.getFile(templateFile));
    }
}
