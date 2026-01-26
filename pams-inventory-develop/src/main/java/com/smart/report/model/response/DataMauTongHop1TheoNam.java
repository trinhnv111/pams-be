package com.smart.report.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataMauTongHop1TheoNam {

    /// Data thẻ Thường + Thẻ Hi
    private String code; ///Mã hàng
    private String name; ///Tên hàng hóa
    private String cardGroup; ///Loại sản phẩm ( thuộc tính 1)
    private String nameCardPortal; ///Tên CardPortal
    private String cardIssuer; ///Tổ chức PH thẻ ( thuộc tính 3)
    private String material; ///Chất liệu (thuộc tính 5)
    /// số lượng tồn kho năm trước
    private Long slTonKhoNamCu; ///Số lượng tồn kho năm cũ - G~6
    /// Tổng SL đã nhập kho
    private Long slNhapKho; ///Số lượng nhập kho N~13
    private Long slNhapKhoThucTe; ///Số lượng nhập kho thực tế P~15
    /// SL XUẤT DÙNG TRONG KỲ
    private Long tongSLSuDung; ///Tổng số lượng sử dụng Q~16
    private Long sLInThanhCongHO; ///Số lượng in HO R~17
    private Long sLInThueNgoai; ///Số lượng in thuê ngoài S~18
    private Long sLInLoi; ///Số lượng in lỗi T~19
    private Long sLXuatCNInPhanTan; ///Số lượng in phân tán U~20
    private Long slTonKhoHO; ///Số lượng tồn kho HO V~21
    /// CHI TIẾT XUẤT DÙNG THÀNH CÔNG TỪNG THÁNG Y~24->AJ~35
    private Long soLuongTCThang1; /// Số lượng xuất dùng thành công tháng 1
    private Long soLuongTCThang2; /// Số lượng xuất dùng thành công tháng 2
    private Long soLuongTCThang3; /// Số lượng xuất dùng thành công tháng 3
    private Long soLuongTCThang4; /// Số lượng xuất dùng thành công tháng 4
    private Long soLuongTCThang5; /// Số lượng xuất dùng thành công tháng 5
    private Long soLuongTCThang6; /// Số lượng xuất dùng thành công tháng 6
    private Long soLuongTCThang7; /// Số lượng xuất dùng thành công tháng 7
    private Long soLuongTCThang8; /// Số lượng xuất dùng thành công tháng 8
    private Long soLuongTCThang9; /// Số lượng xuất dùng thành công tháng 9
    private Long soLuongTCThang10; /// Số lượng xuất dùng thành công tháng 10
    private Long soLuongTCThang11; /// Số lượng xuất dùng thành công tháng 11
    private Long soLuongTCThang12; /// Số lượng xuất dùng thành công tháng 12
    private Long tongSoLuongTCCaNam; /// Tổng Số lượng xuất dùng thành công cả năm
    /// CHI TIẾT XUẤT LỖI HỎNG TEST TỪNG THÁNG AL~37->AW~48
    private Long soLuongLoiThang1 ; /// Số lượng xuất lỗi tháng 1
    private Long soLuongLoiThang2 ; /// Số lượng xuất lỗi tháng 2
    private Long soLuongLoiThang3 ; /// Số lượng xuất lỗi tháng 3
    private Long soLuongLoiThang4 ; /// Số lượng xuất lỗi tháng 4
    private Long soLuongLoiThang5 ; /// Số lượng xuất lỗi tháng 5
    private Long soLuongLoiThang6 ; /// Số lượng xuất lỗi tháng 6
    private Long soLuongLoiThang7 ; /// Số lượng xuất lỗi tháng 7
    private Long soLuongLoiThang8 ; /// Số lượng xuất lỗi tháng 8
    private Long soLuongLoiThang9 ; /// Số lượng xuất lỗi tháng 9
    private Long soLuongLoiThang10 ; /// Số lượng xuất lỗi tháng 10
    private Long soLuongLoiThang11 ; /// Số lượng xuất lỗi tháng 11
    private Long soLuongLoiThang12 ; /// Số lượng xuất lỗi tháng 12
    private Long tongSoLuongLoiCaNam; /// Tổng Số lượng xuất lỗi cả năm
}
