package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExcelDrawBase64DTO {
	private String base64;
	private int beginColIndex;
	private int beginRowIndex;
	private int endColIndex;
	private int endRowIndex;
}
