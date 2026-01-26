package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.approval_process.model.request.BaseRequest;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoodsReceiptNoteDetailSearchRequest extends BaseRequest {
    Integer goodsReceiptNoteId;
    String searchText;
}
