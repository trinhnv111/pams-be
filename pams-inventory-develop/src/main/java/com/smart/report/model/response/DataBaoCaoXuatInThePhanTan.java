package com.smart.report.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataBaoCaoXuatInThePhanTan {

    private String ngayThangXuatKho; /// Ngày tháng XK B~1
    private String maHangHoa; /// Mã hàng C~2
    private String tenHangHoa; /// Tên hàng hóa D~3
    private String nameCardPortal; /// Tên CardPortal E~4
    private String maCN; /// Mã CN F~5
    private String tenCN; /// Tên CN F~6
    private Long activePlus; /// Active Plus G~7
    private Long visaMDY; /// Visa MDY H~8
    private Long jcbMDY; /// JCB MDY I~9
    private Long ruyBangMuc; /// Ruy băng mực M~13
    private Long theCon; /// Thẻ cồn vệ sinh máy N~14
}
