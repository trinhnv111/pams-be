package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExcelDataValidationDTO {
	private int firstRow;
	private int lastRow;
	private int firstCol;
	private int lastCol;
	private String formula;
}
