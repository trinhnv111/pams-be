package com.smart.inventory.dto.excel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExcelErrorResponseDTO {

	private List<ExcelImportErrorDTO> errors;
	private String fileExcelBase64;

}
