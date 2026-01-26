package com.smart.warehouse.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.constants.Role;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.BaseResponseFile;
import com.smart.client.utils.ResponseUtils;
import com.smart.warehouse.model.dto.GoodsReceiptNoteDTO;
import com.smart.warehouse.model.dto.HistoryDTO;
import com.smart.warehouse.model.dto.InvoiceDTO;
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;
import com.smart.warehouse.model.response.InvoiceComparisonResponse;
import com.smart.warehouse.services.*;

@RestController
@RequestMapping(Role.V1_GOODS_RECEIPT_NOTE)
@RequiredArgsConstructor
public class GoodsReceiptNoteController {

    private final GoodsReceiptNoteService goodsReceiptNoteService;
    private final GoodsReceiptNoteDetailService goodsReceiptNoteDetailService;
    private final InvoiceService invoiceService;
    private final InvoiceComparisonService invoiceComparisonService;
    private final HistoryService historyService;


    @PostMapping("/search")
    @Operation(summary = "Tìm kiếm hàng hóa vật tư")
    public ResponseEntity<ResponseData<Page<GoodsReceiptNoteDetailResponse>>> search(
            @RequestBody GoodsReceiptNoteDetailSearchRequest request) {
        return ResponseUtils.success(goodsReceiptNoteDetailService.search(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy chi tiết phiếu nhập kho")
    public ResponseEntity<ResponseData<GoodsReceiptNoteDTO>> getDetail(@PathVariable Integer id) {
        return ResponseUtils.success(goodsReceiptNoteService.getDetail(id));
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "Xuất excel phiếu nhập kho")
    public ResponseEntity<Object> exportExcel(
            @PathVariable Integer id,
            @RequestParam(required = false) String searchText) {
        byte[] excelContent = goodsReceiptNoteDetailService.exportExcel(id, searchText);

        BaseResponseFile responseFile = new BaseResponseFile(
                excelContent,
                "goods-receipt-note.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        return ResponseUtils.getResponseStreamingFile(responseFile);
    }

    @GetMapping("/{id}/invoices/search")
    @Operation(summary = "Lấy danh sách hóa đơn của phiếu nhập kho")
    public ResponseEntity<ResponseData<Page<InvoiceDTO>>> searchInvoices(
            @PathVariable("id") Long goodsReceiptNoteId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtils.success(invoiceService.searchInvoices(goodsReceiptNoteId, page, size));
    }

    @PostMapping("/{id}/deleted")
    public ResponseEntity<ResponseData<Void>> deleteGoodsReceiptNote(@PathVariable Integer id) {
        goodsReceiptNoteService.delete(id);
        return ResponseUtils.success();
    }
    @GetMapping("/{id}/comparison")
    @Operation(summary = "So sánh tổng tiền hóa đơn và phiếu nhập kho")
    public ResponseEntity<ResponseData<InvoiceComparisonResponse>> compareAmounts(
            @PathVariable("id") Long goodsReceiptNoteId) {
        return ResponseUtils.success(invoiceComparisonService.compareAmounts(goodsReceiptNoteId));
    }
    @PostMapping("/{id}/update-status/{status}")
    @Operation(summary = "Cập nhật trạng thái phiếu nhập kho")
    public ResponseEntity<ResponseData<Void>> updateStatus(
            @PathVariable("id") Long id,
            @PathVariable("status") Integer status) {
        goodsReceiptNoteService.handleUpdateStatus(id, status);
        return ResponseUtils.success();
    }
    @GetMapping("/{id}/list-history")
    @Operation(summary = "Lấy danh sách lịch sử cập nhật")
    public ResponseEntity<ResponseData<Page<HistoryDTO>>> getListHistory(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseUtils.success(historyService.getListHistory(id, pageable));
    }

}