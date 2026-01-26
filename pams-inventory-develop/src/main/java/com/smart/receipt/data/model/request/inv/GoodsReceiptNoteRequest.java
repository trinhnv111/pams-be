package com.smart.receipt.data.model.request.inv;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsReceiptNoteRequest {

  private String code;

  @SuppressFBWarnings(
          value = "SECSENSITIVEFIELD",
          justification = "contractNo được kiểm soát và xác thực rõ ràng từ UI"
  )
  private String contractNo;

  private String supplier;

  private Integer supplierId;

  private LocalDate fromDate;

  private LocalDate toDate;

  private String createdBy;

  private Long warehouseId;
  private List<Long> warehouse;

  private Integer status;

  private String keyword;
}
