package com.smart.report.model.request;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportRequest {
    Integer warehouseId;
    Integer commodityTypeCategoryId;
    String startDate;
    String endDate;
    List<Integer> commodityTypes;
    List<Integer> warehouseIds;
    ///Bổ sung cho báo cáo tồn kho
    String cardGroup;
    String cardIssuer;
    List<String> codeL2;
    List<Integer> parentID;

    ///Bổ sung cho báo cáo tháng
    String month;

    List<String> codeL1; // Tiêu chí 1: Tìm kiếm theo mã nhóm HHDV cấp 1
    String nameL1; // Tiêu chí 1: Tìm kiếm theo tên nhóm HHDV cấp 1 (tìm gần đúng)
    String nameL2; // Tiêu chí 2: Tìm kiếm theo tên nhóm HHDV cấp 2 (tìm gần đúng)
    // Tiêu chí 3: Lọc theo tháng -> dùng field month
    // Tiêu chí 4: Lọc theo loại sản phẩm -> dùng field cardGroup
    // Tiêu chí 5: TCPH tìm kiếm gần đúng -> dùng field cardIssuer

}
