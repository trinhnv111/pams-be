package com.smart.receipt.controller.inv;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.receipt.data.dto.ReportFilterDTO;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.data.model.response.inv.ContractResponse;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;

@RequiredArgsConstructor
@RequestMapping("/v1.0/inv/goods-receipt-note/filter")
@RestController
public class InvGoodsReceiptFilterController {

  private final GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;

  @GetMapping("/contracts")
  @SuppressFBWarnings(
          value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
          justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
  )
  public ResponseEntity<ResponseData<Page<ContractResponse>>> getContracts(
      GoodsReceiptNoteRequest req,
      @RequestParam(required = false) String keyword,
      Pageable pageable) {
    return goodsReceiptNoteFilterService.getContracts(req, keyword, pageable);
  }

  @GetMapping("/find-by-contract-iD/{contractNo}")
  public ResponseEntity<ResponseData<Page<InvAssignment>>> findByContractID(
      @PathVariable("contractNo") Long contractNo, Pageable pageable) {
    return goodsReceiptNoteFilterService.getByIdContracts(contractNo, pageable);
  }

  @GetMapping("/export")
  public ResponseEntity<ResponseData<ReportFilterDTO>> getFilterExport() {
    return goodsReceiptNoteFilterService.getFilterExport();
  }
}
