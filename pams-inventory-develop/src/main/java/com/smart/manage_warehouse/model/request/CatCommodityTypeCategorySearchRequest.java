package com.smart.manage_warehouse.model.request;

import lombok.Getter;
import lombok.Setter;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;

@Getter
@Setter
public class CatCommodityTypeCategorySearchRequest {
    String code;
    String nameLevel3;
    String nameCardPortal;
    String nameLevel2;
    String nameGroupLevel1;
    String cardGroup;
    String cardIssuer;
    String productLine;
    String cardRank;
    String cardLine;
    String department;
    String personalizedPrintingLocation;
    String personalizedPrintingMethod;
    Status status;
    ApprovalStatus approvalStatus;
    String createdDTG;
    String createdBy;

    String text = "";
    Integer type;
}

