package com.smart.receipt.controller.inv;

import com.smart.client.utils.BaseResponseFile;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateOutput;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateRequest;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.service.inv.GoodsReceiptNoteService;

import java.util.Optional;

@RequiredArgsConstructor
@RequestMapping("/v1.0/inv/goods-receipt-note")
@RestController
public class InvGoodsReceiptNoteController {

  private final GoodsReceiptNoteService goodsReceiptNoteService;

  @PostMapping("/search")
  @SuppressFBWarnings(
          value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
          justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
  )
  public ResponseEntity<ResponseData<Page<InvGoodsReceiptNote>>> search(
      @RequestBody GoodsReceiptNoteRequest req, Pageable pageable) {
    return goodsReceiptNoteService.search(req, pageable);
  }

  @PostMapping("/create")
  public ResponseEntity<ResponseData<InvGoodsReceiptNote>> create(
      @RequestBody GoodsReceiptNoteCreateRequest input,
      @RequestParam(required = false, defaultValue = "true") Optional<String> setDefault) {
    return goodsReceiptNoteService.create(input, setDefault);
  }

  @GetMapping("/detail/{id}")
  public ResponseEntity<ResponseData<GoodsReceiptNoteCreateOutput>> detailById(
      @PathVariable Long id) {
    return goodsReceiptNoteService.detailById(id);
  }

  @PostMapping("/export")
  @SuppressFBWarnings(
          value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
          justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
  )
  public ResponseEntity<Object> exportExcel(
          @RequestBody GoodsReceiptNoteRequest req) {
    byte[] excelContent = goodsReceiptNoteService.exportExcel(req);
    BaseResponseFile responseFile = new BaseResponseFile(
            excelContent,
            "xuat_excel_phieu_nhap_kho.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    return ResponseUtils.getResponseStreamingFile(responseFile);
  }
}
