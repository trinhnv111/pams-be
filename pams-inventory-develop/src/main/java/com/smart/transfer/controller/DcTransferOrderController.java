package com.smart.transfer.controller;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.service.DcTransferOrderService;
import com.smart.transfer.service.InvTransferOrderService;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/dc-transfer-order")
public class DcTransferOrderController {

    private final DcTransferOrderService dcTransferOrderService;
    private final InvTransferOrderService invTransferOrderService;

    @PostMapping("/import-transfer-card")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> importTransferCard(
            @RequestParam MultipartFile file,
            @RequestParam Integer dcTransferOrderId
    ) {
        return ResponseUtils.success(dcTransferOrderService.importTransferCard(file, dcTransferOrderId));
    }

    @PostMapping("/import-transfer-no-card")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> importTransferNoCard(
            @RequestParam MultipartFile file, @RequestParam Integer dcTransferOrderId) {
        return ResponseUtils.success(dcTransferOrderService.importTransferNoCard(file, dcTransferOrderId));
    }


    @GetMapping("/transfer-detail")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> getDetailDcTransferOrder(
            @RequestParam Integer id,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String code,
            @RequestParam(defaultValue = "") String tag,
            Pageable pageable) {
        //  23/04/2025 Mkhai BEGINNNNNNNNNNNNNNNNNNNNNNNN
        return ResponseUtils.success(dcTransferOrderService.getDetailDcTransferOrder(id,name,code,tag, PageRequest.of(0,10000)));
        //  23/04/2025 Mkhai ENDDDDDDDDDDDDDDDDDDDD

    }


    @GetMapping("/search-transfer-detail")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> searchDetailDcTransferOrder(
            @RequestParam Integer id,
            @RequestParam() String text,
            Pageable pageable) {
        return ResponseUtils.success(dcTransferOrderService.searchDetailDcTransferOrder(id, text, pageable));
    }


    @PostMapping("/create-draft")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> saveTransferOrderDraft(
            @RequestBody DcTransferOrderDTO dcTransferOrderDTO) {
        return ResponseUtils.success(dcTransferOrderService.saveTransferOrderDraft(dcTransferOrderDTO));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ResponseData<Void>> deleteTransferOrder(
            @RequestParam Integer id) {
        dcTransferOrderService.deleteTransferOrder(id);
        return ResponseUtils.success();
    }

    @PostMapping("/submit-order")
    public ResponseEntity<ResponseData<Void>> submitTransferOrder(@RequestParam Integer id) {
        dcTransferOrderService.submitTransferOrder(id);
        return ResponseUtils.success();
    }

    @PostMapping("/search")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Page<DcTransferOrderDTO>>> getAllDcTransferOrder(@RequestBody DcTransferOrderDTO.Request request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        return ResponseUtils.success(dcTransferOrderService.getAllDcTransferOrder(request, pageable));
    }


    @PostMapping("/transfer-suggestion-search")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> searchSuggestion(@RequestBody InvTransferOrderDTO.Request request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        return ResponseUtils.success(invTransferOrderService.searchForDcTransfer(request, pageable));
    }

    @PostMapping("/transfer-suggestion-search-v2")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> searchSuggestionV2(@RequestBody InvTransferOrderDTO.Request request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        return ResponseUtils.success(invTransferOrderService.searchForDcTransferV2(request, pageable));
    }
    @PostMapping("/transfer-suggestion")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> saveSuggestion(
            @RequestParam Integer fromWarehouseId,
            @RequestParam String transferType,
            @RequestParam Integer type,
            @RequestParam String transferBase,
            @RequestParam(defaultValue = "false") Boolean personalizedCard,
            @RequestParam(required = false) Integer dcTransferOrderID,
            @RequestParam List<Integer> transferOrderIds,
            @RequestParam(defaultValue = "0") int isViewList,
            @RequestParam(required = false) String transferorFullNameUser,
            @RequestParam(required = false) String transferorPosition,
            @RequestParam(required = false) String transfereeFullNameUser,
            @RequestParam(required = false) String transfereePosition,
            @RequestParam(required = false) String transferorFullNameUser2,
            @RequestParam(required = false) String transferorPosition2,
            @RequestParam(required = false) String transfereeFullNameUser2,
            @RequestParam(required = false) String transfereePosition2,
            @RequestParam(required = false) String requestForIssuanceUser, @RequestParam(required = false) String createTableUser,
            @RequestParam(required = false) String controlledByUser, @RequestParam(required = false) String deptManagerOperationsSupportUser,
            @RequestParam(required = false) String issuingPartyUser, @RequestParam(required = false) String receivingPartyUser,
            @RequestParam(required = false) String platformMerchantManagerUser, @RequestParam(required = false) String executiveBoardDigitalOpsCardCenterUser
    ) {
        return ResponseUtils.success(dcTransferOrderService.saveSuggestion(fromWarehouseId, transferType, type,
                personalizedCard, transferOrderIds,transferBase,dcTransferOrderID, isViewList,
                transferorFullNameUser, transferorPosition, transfereeFullNameUser, transfereePosition,
                transferorFullNameUser2, transferorPosition2, transfereeFullNameUser2, transfereePosition2,
                requestForIssuanceUser,createTableUser,controlledByUser,deptManagerOperationsSupportUser,
                issuingPartyUser,receivingPartyUser,platformMerchantManagerUser,executiveBoardDigitalOpsCardCenterUser));
    }

    @GetMapping("/export-excel-transfer")
    public ResponseEntity<Object> exportExcelTransfer(DcTransferOrderDTO.Request request) throws IOException {
        byte[] excelContent = dcTransferOrderService.exportExcelDcTransfer(request);
        return new ResponseEntity<>(excelContent, HttpStatus.OK);
    }

    @PostMapping("/approval")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Void>> approvalTransfer(@RequestParam int id, BaseMoRequest baseMoRequest){
        dcTransferOrderService.approvalDcTransfer(id, baseMoRequest);
        return ResponseUtils.success();
    }

//    private final ApprovalServiceImpl approvalService;
//    @PostMapping("/test")
//    public ResponseEntity<ResponseData<Void>> approvalTransfer(@RequestParam int id,@RequestParam int status) {
//        approvalService.updateTransferReceiptStatusAndInsertInventory((long) id, status, null);
//        return ResponseUtils.success();
//    }
    @PostMapping("/update-file-info-order")
    public ResponseEntity<ResponseData<DcTransferOrderDTO>> updateFileInfoOrder(
            @RequestBody DcTransferOrderDTO dcTransferOrderDTO
    ) {
        return ResponseUtils.success(dcTransferOrderService.updateFileInfoOrder(dcTransferOrderDTO));
    }

}


