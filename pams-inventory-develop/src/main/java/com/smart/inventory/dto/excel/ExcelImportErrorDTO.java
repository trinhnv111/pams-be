package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExcelImportErrorDTO {

	private int row;
	private int column;
	private String content;
	private String description;
	private String columnLabel;

}
