package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExcelCellFormularDTO {
	private int rowIndex;
	private int colIndex;
	private String formular;
}
