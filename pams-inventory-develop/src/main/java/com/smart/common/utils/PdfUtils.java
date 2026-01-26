package com.smart.common.utils;//package vn.com.mbbank.pams.ms.common.utils;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayInputStream;
//import java.io.ByteArrayOutputStream;
//import java.io.IOException;
//
//@Service
//@Slf4j
//public class PdfUtils {
//
//
//    public byte[] convertToPdf(byte[] excelBytes) throws IOException {
//        if (excelBytes == null || excelBytes.length == 0) {
//            throw new IllegalArgumentException("Dữ liệu Excel đầu vào không hợp lệ");
//        }
//
//        Workbook workbook = new Workbook();
//        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(excelBytes)) {
//            workbook.loadFromStream(inputStream);
//        }
//
//        workbook.getConverterSetting().setSheetFitToPage(true);
//
//        // Lưu workbook dưới dạng PDF vào ByteArrayOutputStream
//        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
//            workbook.saveToStream(outputStream, FileFormat.PDF);
//            return outputStream.toByteArray();
//        }
//    }
//
//}
