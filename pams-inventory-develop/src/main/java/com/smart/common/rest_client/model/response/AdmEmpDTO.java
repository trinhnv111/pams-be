package com.smart.common.rest_client.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdmEmpDTO implements Serializable {

    @Serial
     static final long serialVersionUID = 1L;

     Integer employeeId;
     String employeeCode;
     String userName;
     String name;
     String fullName;
     String dob;
     String gender;
     String mobile;
     String address;
     String email;

     Integer positionId;
     String positionCode;
     String positionName;

     Integer organizationId;
     String organizationCode;
     String organizationName;
     Integer donViId;
     String parentList;
     Integer orgType;
     String breadCrumb;

     Long flagStatus;
     Long status;
     String type;

     String quotaName;
     Integer quotaId;
     Integer quotaDetailId;
     String budget;
     String totalPrice;
     Boolean isCheckNew;

     String codeglAccount1;

     String codeglAccount2;


}
