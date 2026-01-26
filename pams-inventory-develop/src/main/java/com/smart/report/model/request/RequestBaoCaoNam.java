package com.smart.report.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class RequestBaoCaoNam {
    private List<Long> warehouseId;
    private String cardGroup;
    private String commodityCodeL2;
    private String startDate;
    private String endDate;
}
