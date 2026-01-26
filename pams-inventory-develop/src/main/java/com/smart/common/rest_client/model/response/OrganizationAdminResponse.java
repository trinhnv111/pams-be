package com.smart.common.rest_client.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationAdminResponse{
     String breadCrumb;
     Integer active;
     String code;
     String codeGL;
     String codeGlKeToanNoiBo;
     Integer displayOrder;
     Integer hrisOrgLevelManage;
     String name;
     String hrisOrganizationId;
     Integer organizationId;
}
