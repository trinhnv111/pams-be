package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExcelCommentDTO {
	private int rowIndex;
	private int rowPlus;
	private int colIndex;
	private int colPlus;
	private String author;
	private String comment;
}
