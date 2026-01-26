package com.smart.warehouse_return.model.request;

import lombok.Getter;
import lombok.Setter;
import com.smart.common.approval_process.model.request.BaseRequest;

@Getter
@Setter
public class ReturnReceiptSearchRequest extends BaseRequest {
    Long returnReceiptId;
    String searchText;
}
