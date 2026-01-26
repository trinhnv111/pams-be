package com.smart.report.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.approval_process.model.request.BaseRequest;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RpInventorySearchRequest extends BaseRequest {
    private List<Integer> warehouseIds;
    String commodityNameL2;
}