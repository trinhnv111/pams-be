package com.smart.receipt.data.model.request.inv;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNoteDetail;
import com.smart.receipt.data.entity.inv.InvInvoice;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsReceiptNoteCreateRequest {
  //new input

  private Long id;
  private Long assignmentId;
  private Integer status;
  private Long contractId;

  private Collection<InvGoodsReceiptNoteDetail> invGoodsReceiptNoteDetails = Collections.emptyList();

  private Collection<InvInvoice> invoices = Collections.emptyList();

  private Long warehouseId;
  private String creatorId;
  private Instant signDTGInstant;
  private String createTableUser;
  private String digitalOperationCardServiceCenterUser;
}
