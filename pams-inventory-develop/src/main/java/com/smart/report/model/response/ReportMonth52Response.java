package com.smart.report.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReportMonth52Response {
    String code;
    String commondityCode52;
    String commondityName52;
    Double ratio;
    Double price;
    LocalDate ngay;
    Integer wareHouseID;

    Long soLuongThe;
    Long sldikemchuaNhnTyLe;
    Double slAnPhamDiKem;
    Double slAnPhamDiKem2;

    /**
     * Setter đặc biệt để handle việc convert từ java.sql.Date/java.util.Date sang LocalDate
     * Hibernate native query trả về java.sql.Date cho CAST(... AS DATE)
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
            this.ngay = LocalDate.parse(ngayObj.toString());
        }
    }
}


