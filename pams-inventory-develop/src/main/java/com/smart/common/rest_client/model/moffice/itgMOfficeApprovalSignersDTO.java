package com.smart.common.rest_client.model.moffice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class itgMOfficeApprovalSignersDTO {
    private Integer mOfficeApprovalID;
    private Integer refID;
    private Integer refType;

}
