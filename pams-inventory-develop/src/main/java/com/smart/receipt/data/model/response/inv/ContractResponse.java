package com.smart.receipt.data.model.response.inv;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContractResponse {

  private Long id;

  private String contractNo;

  private String title;

  private Long contractId;

}
