package com.smart.disposal_usage.controller;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.entity.DisposalTransferOrdersEntity;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.service.DisposalTransferOrdersService;
import com.smart.transfer.model.dto.DcTransferOrderDTO;

import java.util.List;

@RequestMapping("/v1.0/transfer")
@RestController
@RequiredArgsConstructor
public class DisposalTransferOrdersController {
    private final DisposalTransferOrdersService disposalTransferOrdersService;


    @GetMapping("/search")
    public ResponseEntity<ResponseData<Page<DisposalTransferOrdersEntity>>> getListTransfer(
            @RequestParam(defaultValue = "") String codeTransfer,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("transferOrderId")));
        return ResponseUtils.success(disposalTransferOrdersService.getListTransfer(codeTransfer, pageable));
    }


    @GetMapping("/export-using")
    public ResponseEntity<ResponseData<DisposalWhDisposalUsageOrders>> getTransferExportUsing(
            @RequestParam List<Integer> dcTransferOrderId
    ) {
        return ResponseUtils.success(disposalTransferOrdersService.getTransferExportUsing(dcTransferOrderId));
    }

    @PostMapping("/search-transfer-for-export-using")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Page<DcTransferOrderDTO>>> getAllDcTransferOrder(@RequestBody DcTransferOrderDTO.Request request) {
        return ResponseUtils.success(disposalTransferOrdersService.getAllDcTransferOrder(request));
    }

}

