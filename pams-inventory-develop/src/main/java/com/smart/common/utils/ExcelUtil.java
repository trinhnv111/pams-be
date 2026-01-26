package com.smart.common.utils;

import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExcelUtil {

  @SneakyThrows
  public static Workbook readFile(File file) {
    //    try (final var opc = OPCPackage.open(file)) {
    //      final var wb = new XSSFWorkbook(opc);
    //      return wb;
    //    }

    final var opc = OPCPackage.open(file);
    final var wb = new XSSFWorkbook(opc);
    return wb;
  }

  public static Row getRowOrCreate(Sheet sheet, int rowNum) {
    log.info("getRowOrCreate [1] {}", rowNum);
    final var row = sheet.getRow(rowNum);
    log.info("getRowOrCreate [2] {}, row {}", rowNum, Objects.nonNull(row));
    final Supplier<Row> createRow =
        () -> {
          log.info("getRowOrCreate [3] creating row {}", rowNum);
          return sheet.createRow(rowNum);
        };
    return Optional.ofNullable(row).orElseGet(createRow);
  }

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class Config {
    private int rStart;
    private int cStart;
    private int rEnd;

    private Consumer<Row> actionWithRow;

    private IntFunction<String> getColumnValue;
  }
}
