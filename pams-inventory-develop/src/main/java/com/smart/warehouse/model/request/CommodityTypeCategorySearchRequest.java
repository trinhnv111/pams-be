package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.approval_process.model.request.BaseRequest;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommodityTypeCategorySearchRequest extends BaseRequest {
    String searchText;
    Integer commodityTypeCategoryId;
    Integer parentId;
}



