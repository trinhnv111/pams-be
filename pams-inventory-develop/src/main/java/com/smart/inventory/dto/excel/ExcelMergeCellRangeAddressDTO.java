package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExcelMergeCellRangeAddressDTO {
	private int firstRow;
	private int lastRow;
	private int firstCol;
	private int lastCol;
	private String text; // Văn bản muốn thêm vào ô

	public ExcelMergeCellRangeAddressDTO(int firstRow, int lastRow, int firstCol, int lastCol) {
		this.firstRow = firstRow;
		this.lastRow = lastRow;
		this.firstCol = firstCol;
		this.lastCol = lastCol;
	}
}
