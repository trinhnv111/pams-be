package com.smart.warehouse_return.model.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReturnReceiptResponse {

    Integer warehouseId;
    List<ReturnReceiptDetailResponse> successList;
    List<CustomErrorResponse> errorList;
    List<OrderInfo> sharedOrderInfos;
    List<AssignmentCode> sharedAssignmentCodes;

    @Getter
    @Setter
    public static class CustomErrorResponse {
        String errorMsg;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class AssignmentCode {
        String assignmentCodes;

        // Ensure this constructor is public
        public AssignmentCode(String assignmentCodes) {
            this.assignmentCodes = assignmentCodes;
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class OrderInfo {
        Integer id;
        String orderCode;
    }

    @Getter
    @Setter
    public static class TransferOrderQuantity {
        Integer transferOrderQuantity;
        String unitPrice;
    }

}
