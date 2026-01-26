package com.smart.receipt.controller.inv;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.receipt.data.model.request.inv.InvReportRequest;
import com.smart.receipt.service.inv.GoodsReceiptReportService;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1.0/inv/report")
public class InvReportController {

  private final GoodsReceiptReportService goodsReceiptReportService;

  /**
   * @param from - Thời gian
   * @param to
   * @param group - Loại thẻ
   * @param cType - Card type - Loại sản phẩm
   * @param name - Tên phôi
   * @param location - Điểm in thẻ
   * @param material - Chất liệu
   * @param rType - Reicept type - Hình thức
   * @return
   */
  @PostMapping("/goods-receipt-cards-old")
  public ResponseEntity<ByteArrayResource> exportGoodsReceiptCardsOld(
      @RequestParam(required = false) LocalDate from,
      @RequestParam(required = false) LocalDate to,
      @RequestParam(required = false) String group,
      @RequestParam(required = false) String cType,
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String location,
      @RequestParam(required = false) String material,
      @RequestParam(required = false) String rType) {
    return goodsReceiptReportService.export(
        from, to, group, cType, name, location, material, rType);
  }

  @PostMapping("/goods-receipt-cards")
  public ResponseEntity<ByteArrayResource> exportGoodsReceiptCards(
      @RequestBody InvReportRequest req) {
    return goodsReceiptReportService.export(req);
  }
}
