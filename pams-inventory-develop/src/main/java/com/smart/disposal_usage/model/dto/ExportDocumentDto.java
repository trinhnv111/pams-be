package com.smart.disposal_usage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportDocumentDto {

    private String code;
    private List<Map<String, Object>>  mapList;
}
