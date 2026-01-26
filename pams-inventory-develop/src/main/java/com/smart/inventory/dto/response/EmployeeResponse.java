package com.smart.inventory.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeResponse {
    private String organizationCode;
    private String userName;
    private String name;
    private String employeeCode;
    private Integer employeeId;
    private Integer organizationID;
    private String breadCrumb;
    private String organizationName;
    private String positionCode;
    private String positionName;
    private String hrisPositionCode;
    private String codeGl;
    private String codeGlAccount1;
    private String codeGlAccount2;
    private String codeGlAccount3;
    private String codeGlAccount4;
    private String accountNo;
    private Integer level;
    private Integer gender;
    private String notes;
    private Integer status;
    private String email;
    private String mobile;
    private String phone;
    private Integer sector;
    private Integer donviId;
    private Integer khoiId;
    private String code;
    private Integer parentId;
    private Integer donviQLTSId;
    private String parentList;
}

