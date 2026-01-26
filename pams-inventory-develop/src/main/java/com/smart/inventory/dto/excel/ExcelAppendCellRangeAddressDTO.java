package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExcelAppendCellRangeAddressDTO {
	private String sheetName;
	private int firstRow;
	private int lastRow;
	private int firstCol;
	private int lastCol;
}
