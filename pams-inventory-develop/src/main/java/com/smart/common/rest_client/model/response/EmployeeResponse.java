package com.smart.common.rest_client.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse implements Serializable {
     String organizationCode;
     String userName;
     String name;
     String employeeCode;
     Integer employeeId;
     Integer organizationID;
     String breadCrumb;
     String organizationName;
     String positionCode;
     String positionName;
     String hrisPositionCode;
     String codeGl;
     String codeGlAccount1;
     String codeGlAccount2;
     String codeGlAccount3;
     String codeGlAccount4;
     String accountNo;
     Integer level;
     Integer gender;
     String notes;
     Integer status;
     String email;
     String mobile;
     String phone;
     Integer sector;
     Integer donviId;
     Integer khoiId;
     String code;
     Integer parentId;
     Integer donviQLTSId;
     String parentList;
}
