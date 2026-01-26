package com.smart.warehouse_return.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.approval_process.model.request.BaseRequest;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReturnReceiptDetailSearchRequest extends BaseRequest {
    Integer returnReceiptId;
    String searchText;
}