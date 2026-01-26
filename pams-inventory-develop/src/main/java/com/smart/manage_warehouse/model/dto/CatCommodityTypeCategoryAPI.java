package com.smart.manage_warehouse.model.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatCommodityTypeCategoryAPI {

    Integer commodityTypeCategoryID;
    String code;
    String name;
    String oldName;
    String level;
    String status;
    String normLevelName;
    String normLevelCode;
    String breadCrumb_Code;
    String fullName;
    String parentID;
}
