package com.smart.report.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataMauTongHop2TheoNam {

    private String month; /// Tháng trong năm B~1
    private Long phoiThuongInMB; /// Phôi thường in MB C~2
    private Long inPhanTanMB; /// In phân tán tại MB D~3
    private Long theHiKimLoaiInMB; /// Thẻ HI kim loại in MB E~4
    private Long theLienKetInOutsource; /// thẻ liên kết in outsource F~5
    private Long theHybridInOutsource; /// thẻ Hybrid in outsource G~6
    private Long theHybridInMB; /// Thẻ Hybrid PVC in tại MB (app & lô) I~8
    private Long tongTinhPhi; /// Tổng tính phí J~9
    private Long tongTheInHOvaOutsource; /// Tổng thẻ in HO và outsource K~10
    private Long phoiInLoi; /// Phôi in lỗi/ hỏng/test L~11
}
