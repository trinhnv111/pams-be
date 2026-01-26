package com.smart.receipt.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.repository.inv.InvGoodsReceiptNoteRepository;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/v1.0/good-receipt-note")
@RestController
public class GoodsReceiptNotesController {
  private final InvGoodsReceiptNoteRepository goodsReceiptNoteRepository;
  private final GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;

  @GetMapping("/find-all")
  public Page<InvGoodsReceiptNote> findAll(Pageable pageable) {
    return goodsReceiptNoteRepository.findAll(pageable);
  }

  @PostMapping("/find-all-assignment-product")
  public List<InvAssignmentProduct> findAllAssignmentProduct(@RequestBody Long[] ids,
                                                                   @RequestParam Integer contractId) {
    return goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);
  }
}
