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
public class OrganizationResponse implements Serializable {

     int organizationId;

     String code;

     String name;

     String breadCrumb;

     String codeGL;

     String breadCrumbChild;

     String breadCrumbParent;

     Integer levelChild;

     Integer levelParent;

     Integer condition;

     Integer level;

     String codeglAccount1;

     String codeglAccount2;

     String codeglAccount3;

     String codeglAccount4;
}
