package com.smart.disposal_usage.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class QuantityAllocation {
    private String code;
    private String maPgdC2;
    private String pgdC2;
    private String phoiThe;
    private String maPhoiThe;
    private String nhomThe;
    private String tenNhomThe;
    // Data excel bảng kê phân bổ số lượng
    private BigDecimal phiPhoiThe;
    // Data excel Bảng phân bổ theo chi nhánh phát hành
    private BigDecimal donGia;
    private BigDecimal thanhTien;
    // Data excel Bảng phân bổ theo khối
    private BigDecimal soLuong;
    private String khoi;
    private String maPhi;
    private String tenKhoi;
    private String mapHead;
    // Data excel Bảng tông hợp cấp phát VT_HS ATM/POS
    private String keyRule;

}
