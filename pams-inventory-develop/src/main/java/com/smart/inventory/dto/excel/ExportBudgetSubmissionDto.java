package com.smart.inventory.dto.excel;

import lombok.Data;

@Data
public class ExportBudgetSubmissionDto {

    private Integer year;
    private Long planMonthProgId;
    private Long progTypeId;
    private String type;
    private Long lecturerId;
    private Long learningOrgId;

}
