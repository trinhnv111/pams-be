package com.smart.report.model.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryReportResponse {
    
    String cardGroup;
    String cardIssuer;
    String commodityNameL2;
    String nameCardPortal;
    Double totalQuantity;
    String commodityNameL1;
    String commodityCodeL1;
    String commodityCodeL2;
    Integer parentID;
    String wareHouseName;
    Integer wareHouseID;
    Double soTonDauKy;
    Double soLuongNhapKho;
    Double soLuongTaiNhap;
    Double soLuongDCDen;
    Double soLuongXuatKho;
    Double soLuongDCDi;

    // ==== BỔ SUNG PHỤC VỤ TÍNH TỒN ĐẦU KỲ (đồng bộ logic với báo cáo tháng) ====
    // Các trường này được fill từ các native query riêng (hold / ấn phẩm đi kèm)
    Double slXuatDungThanhLyBiHold;
    Double slDCDiBiHold;
    Double slAnPhamXuatDungTuDC;
    Double slAnPhamXuatDungTuDCBiHold;

}
