package com.smart.warehouse.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;
import com.smart.warehouse.repository.custom.GoodsReceiptNoteDetailRepositoryCustom;
import com.smart.warehouse.services.GoodsReceiptNoteDetailService;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsReceiptNoteDetailServiceImpl implements GoodsReceiptNoteDetailService {

    private final GoodsReceiptNoteDetailRepositoryCustom goodsReceiptNoteRepositoryDetailCustom;

    @Override
    @Transactional(readOnly = true)
    public Page<GoodsReceiptNoteDetailResponse> search(GoodsReceiptNoteDetailSearchRequest request) {
        log.info("Begin search GoodsReceiptNoteDetail with request: {}", request);
        try {
            var result = goodsReceiptNoteRepositoryDetailCustom.search(request);
            // Mock data tạm thời
            result.forEach(el->{
                if (Objects.isNull(el.getHandoverQuantity())) {
                    el.setHandoverQuantity(1);
                }
                if (Objects.isNull(el.getTotalAmountBeforeVat())) {
                    el.setTotalAmountBeforeVat(el.getPriceBeforeVat().multiply(BigDecimal.valueOf(el.getHandoverQuantity())));
                }
                if (Objects.isNull(el.getVat())) {
                    el.setVat(new BigDecimal(0));
                }
                if (Strings.isBlank(el.getCommodityCodeL1())) {
                    el.setCommodityCodeL1("51000");
                }
                if (Strings.isBlank(el.getCommodityCodeL2())) {
                    el.setCommodityCodeL2("510002");
                }
                if (Strings.isBlank(el.getCommodityNameL2())) {
                    el.setCommodityNameL2("Data phôi thẻ");
                }
            });
            // Mock data end
            return result;
        } catch (Exception e) {
            log.error("Error while searching GoodsReceiptNoteDetail: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcel(Integer goodsReceiptNoteId, String searchText) {
        log.info("Begin export excel GoodsReceiptNoteDetail with goodsReceiptNoteId: {}, searchText: {}", goodsReceiptNoteId, searchText);
        try (Workbook workbook = new XSSFWorkbook()) {
            GoodsReceiptNoteDetailSearchRequest request = GoodsReceiptNoteDetailSearchRequest.builder()
                    .goodsReceiptNoteId(goodsReceiptNoteId)
                    .searchText(searchText)
                    .size(1000000) /// set Size = MAX
                    .build();
            Page<GoodsReceiptNoteDetailResponse> details = search(request);

            Sheet sheet = workbook.createSheet("Danh sách hàng hóa");

            // Tạo style cho header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Header row với tên cột mới
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "STT",
                    "Nhóm HHVT",
                    "Tên mã hàng hóa",
                    "Nhà cung cấp",
                    "Số lượng bàn giao",
                    "Đơn giá (trước VAT)",
                    "Thành tiền (trước VAT)",
                    "VAT (%)",
                    "Số lượng thực nhận",
                    "Thành tiền thực nhận (trước VAT)"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Style cho data
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            // Format cho số thập phân
            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.cloneStyleFrom(dataStyle);
            DataFormat format = workbook.createDataFormat();
            numberStyle.setDataFormat(format.getFormat("#,##0"));

            CellStyle styleColumn0 = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setAlignment(HorizontalAlignment.LEFT);    // Căn trái
            int rowNum = 1;
            for (GoodsReceiptNoteDetailResponse detail : details.getContent()) {
                Row row = sheet.createRow(rowNum++);

                // Đổ data theo thứ tự các cột mới
                row.createCell(0).setCellValue((double) rowNum - 1);
                row.createCell(1).setCellValue(
                        (detail.getCommodityCodeL1() != null ? detail.getCommodityCodeL1() : "") + " > " +
                        (detail.getCommodityCodeL2() != null ? detail.getCommodityCodeL2() : "")
                );
                row.createCell(2).setCellValue(detail.getCommodityNameL2() != null ? detail.getCommodityNameL2() : "");
                row.createCell(3).setCellValue(detail.getSupplierName() != null ? detail.getSupplierName() : "");
                row.createCell(4).setCellValue(detail.getHandoverQuantity() != null ? detail.getHandoverQuantity() : 0);

                Cell priceCell = row.createCell(5);
                priceCell.setCellValue(detail.getPriceBeforeVat() != null ? detail.getPriceBeforeVat().doubleValue() : 0.0);
                priceCell.setCellStyle(numberStyle);

                Cell totalAmountCell = row.createCell(6);
                totalAmountCell.setCellValue(detail.getTotalAmountBeforeVat() != null ? detail.getTotalAmountBeforeVat().doubleValue() : 0.0);
                totalAmountCell.setCellStyle(numberStyle);

                row.createCell(7).setCellValue(detail.getVat() != null ? detail.getVat().doubleValue() : 0.0);
                row.createCell(8).setCellValue(detail.getHandoverQuantity() != null ? detail.getHandoverQuantity() : 0);

                Cell actualTotalCell = row.createCell(9);
                actualTotalCell.setCellValue(detail.getTotalAmountBeforeVat() != null ? detail.getTotalAmountBeforeVat().doubleValue() : 0.0);
                actualTotalCell.setCellStyle(numberStyle);

                for (int i = 0; i < headers.length; i++) {
                    Cell cell = row.getCell(i);
                    if (cell.getCellStyle().getDataFormat() == 0) {
                        cell.setCellStyle(styleColumn0);
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.setColumnWidth(i, 20 * 256);
            }
            sheet.setColumnWidth(0, 5 * 256); ///STT
            sheet.setColumnWidth(6, 22 * 256); // Nhà cung cấp
            sheet.setColumnWidth(2, 60 * 256); // Nhà cung cấp
            sheet.setColumnWidth(3, 40 * 256); // Nhà cung cấp
            sheet.setColumnWidth(5, 22 * 256); ///Thành tiền (trước VAT)
            sheet.setColumnWidth(7, 10 * 256); /// VAT
            sheet.setColumnWidth(9, 32 * 256); ///Thành tiền thực nhận (trước VAT)

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error while exporting excel: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
}