package com.smart.transfer.model.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DataBaoCaoPhoiLoiHongResponse {
    String loaiSanPham;
    String cardGroup;
    String codeL1;
    String nameL1;
    String codeL2;
    String nameL2;
    String nameCardPortal;
    String warehouseName;
    BigDecimal phoiLoi;
    BigDecimal phoiInHong;
    BigDecimal phoiInTest;
    BigDecimal phoiHongTrongQuaTrinhDongGoi;
    BigDecimal phoiThayDoiMauMa;
    BigDecimal phoiKhac;
    BigDecimal tongCong;
    Integer parentID;
    Integer warehouseId;
}
