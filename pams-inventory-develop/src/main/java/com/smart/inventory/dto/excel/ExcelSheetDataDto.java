package com.smart.inventory.dto.excel;


import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;


@Getter
@Setter
public class ExcelSheetDataDto<T> {
    private int sheetIndex; // Số thứ tự sheet trong workbook
    private Map<String, String> cellMapping; // Map <Tên field, Vị trí ô Excel>
    private Map<String, Integer> columnMapping; // Map <Tên field, Số cột>
    private List<T> dataList; // Danh sách dữ liệu cần điền vào sheet
    private int startRow; // Dòng bắt đầu điền dữ liệu danh sách
    private int lastCol; // Dòng bắt đầu điền dữ liệu danh sách
}


