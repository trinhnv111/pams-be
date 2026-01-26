package com.smart.inventory.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO implements Serializable {
    private String search;
    private String organizationCode;
    private String userName;
    private String employeeName;
    private String employeeCode;
    private Integer employeeId;
    private Integer parentListID;
    private Integer organizationID;
}

