package com.smart.common.approval_process.controller;

import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.client.utils.Utils;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.service.DisposalUsageBackGroundService;
import com.smart.transfer.service.DCTransferBackgroundService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.common.approval_process.model.dto.MOfficeResultDTO;
import com.smart.common.approval_process.service.ApprovalService;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/v1.0/approval-process")
@RestController
public class ApprovalController {
    private final ApprovalService approvalService;

    @PostMapping("/{refType}/request-signing")
    @Operation(summary = "Trình ký")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Object>> approveStart(
            @PathVariable Integer refType,
            @RequestBody BaseMoRequest request, HttpServletRequest httpRequest) {
        return ResponseUtils.success(approvalService.approveStart(request, refType, httpRequest));
    }

    @PostMapping("/{refType}/update-status-for-mo")
    @Operation(summary = "Cập nhật trạng thái trình ký MO")
    public ResponseEntity<ResponseData<Object>> updateStatusForMo(
            @PathVariable Integer refType,
            @RequestBody MOfficeResultDTO resultDTO, HttpServletRequest httpRequest) {
        return ResponseUtils.success(approvalService.updateStatusForMo(resultDTO, refType, httpRequest));
    }

    @PostMapping("/{type}/update-status-for-external")
    @Operation(summary = "Cập nhật trạng thái trình ký ngoài")
    public ResponseEntity<ResponseData<Object>> updateStatusForExternal(
            @PathVariable Integer refType,
            @RequestBody Long refId) {
        return ResponseUtils.success(approvalService.updateStatusForExternal(refId, refType));
    }

    private final DisposalUsageBackGroundService disposalUsageBackGroundService;

    @PostMapping("/test")
    @Operation(summary = "HSA")
    public ResponseEntity<ResponseData<Object>> testFunction(
            @RequestParam Long refId,
            @RequestParam String code,
            HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization");
        String resourceCode = httpRequest.getHeader("resourceCode");
        String resourceId = httpRequest.getHeader("resourceId");
        String clientMessageId = httpRequest.getHeader("clientMessageId");
        disposalUsageBackGroundService.updaterDisposalDisposalUsageStatus(refId, code,
                "TESST",
                token , resourceCode, resourceId, clientMessageId);
        return ResponseUtils.success("ok");
    }

}
