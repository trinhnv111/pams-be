package com.smart.report.model.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Getter
@Setter
public class ReportMonthResponse {
    String cardGroup;
    String cardIssuer;
    String commodityNameL2;
    String commodityCodeL2;
    String nameCardPortal; // Tên CardPortal - lấy từ wh_CommodityTypeCategory.NameCardPortal
    Integer parentID;
    String wareHouseName;
    Integer wareHouseID;

    Double slDuDauKy; // SL dư đầu kỳ (1)
    Double nhapTrongKy; // Nhập trong kỳ (2)
    Double xuatDieuChuyenInThanhCong; // Xuất điều chuyển in thành công (3)
    Double inApp; // IN APP
    Double inLo; // In LÔ
    Double inOutsource; // In outsource
    Double tongTheIn; // Tổng thẻ In
    Double xuatDieuChuyenChiNhanh; // Xuất điều chuyển chi nhánh (4)
    Double duCuoiKy; // Dư cuối kỳ (5)
    Double phoiLoi; // Phôi lỗi (6)
    Double phoiInHong; // Phôi in hỏng (7)
    Double phoiInTest; // Phôi in test (8)
    Double tongCongPhoiLoiHong; // Tổng cộng phôi lỗi hỏng (9)

//    @Column(name = "slTonKhoHienTai")
    Double slTonKhoHienTai;
    Double slNhapKhoTuNgayDenHienTai;
    Double slTaiNhapTuNgayDenHienTai;
    Double slDCDenTuNgayDenHienTai;
    Double slXuatDungThanhLyTuNgayDenHienTai;
    Double slDCDiTuNgayDenHienTai;

    Double slXuatDungThanhLyBiHold;
    Double slDCDiBiHold;
    Double slAnPhamXuatDungTuDC;
    Double slAnPhamXuatDungTuDCBiHold;

    LocalDate ngay;
    Double soLuongDC;
    Double soLuongPhoiTheoNgay;
    
    /**
     * Setter đặc biệt để handle việc convert từ java.sql.Date/java.util.Date sang LocalDate
     * Hibernate natDive query trả về java.sql.ate cho CAST(... AS DATE)
     */
    public void setNgay(Object ngayObj) {
        if (ngayObj == null) {
            this.ngay = null;
        } else if (ngayObj instanceof LocalDate) {
            this.ngay = (LocalDate) ngayObj;
        } else if (ngayObj instanceof java.sql.Date) {
            this.ngay = ((java.sql.Date) ngayObj).toLocalDate();
        } else if (ngayObj instanceof Date) {
            this.ngay = ((Date) ngayObj).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        } else {
            // Fallback: try to parse as string
            this.ngay = LocalDate.parse(ngayObj.toString());
        }
    }
}
