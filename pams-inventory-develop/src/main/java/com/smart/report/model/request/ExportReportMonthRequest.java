package com.smart.report.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExportReportMonthRequest {
    
    @NotEmpty(message = "Danh sách kho không được để trống")
    List<Integer> warehouseIds;
    
    @NotBlank(message = "Tháng không được để trống")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Format tháng không hợp lệ. Vui lòng nhập theo định dạng MM/yyyy (ví dụ: 03/2025)")
    String month;
    
    String cardGroup;
    String cardIssuer;
    List<String> codeL2;
    List<Integer> parentID;
    List<String> codeL1;
    String nameL1;
    String nameL2;
}

