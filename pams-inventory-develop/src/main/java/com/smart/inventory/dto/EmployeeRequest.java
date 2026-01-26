package com.smart.inventory.dto;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class EmployeeRequest {

    List<String> username;
    List<String> empCode;
    List<Integer> empId;
    String search;
    Integer page;
    Integer size;
    Integer organizationID;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "isLeader được kiểm soát và xác thực rõ ràng từ UI"
    )
    Integer isLeader;
}


