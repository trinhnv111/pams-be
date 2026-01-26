package com.smart.transfer.controller;

import com.smart.client.utils.BaseResponseFile;
import com.smart.client.validate.ValidateCreate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.smart.constants.Role;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.dto.TransferDetailGeneralInformationDTO;
import com.smart.transfer.model.dto.TransferOrderGeneralInformationDTO;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.request.TransferSaveRequest;
import com.smart.transfer.model.response.GeneralInfoDetailResponse;
import com.smart.transfer.model.response.GeneralInfoResponse;
import com.smart.transfer.model.response.TransferDetailDTO;
import com.smart.transfer.service.ReceivingTransfersService;
import com.smart.transfer.service.TransferService;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@RequestMapping(Role.V1_TRANSFER)
@RestController
public class TransferController {
    private final TransferService transferService;
    private final ReceivingTransfersService receivingTransfersService;

    @GetMapping("/{id}/list")
    @Operation(summary = "Lấy danh sách phiếu điều chuyển")
    public ResponseEntity<ResponseData<Page<TransferDetailDTO>>> getAll(
            @PathVariable("id") Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseUtils.success(transferService.getAllTransferDetails(id, pageable));
    }
    @GetMapping("/general-info")
    @Operation(summary = "Lấy danh sách thông tin chung")
    public ResponseEntity<ResponseData<GeneralInfoResponse>> getGeneralInfo() {
        return ResponseUtils.success(transferService.getGeneralInfo());
    }

    @PostMapping("/create-inventory-tags")
    @Operation(summary = "Lưu ID thẻ hàng hóa")
    public ResponseEntity<ResponseData<Void>> saveInventoryTags(@Validated(value = ValidateCreate.class) @RequestBody List<TransferDetailDTO> input) {
        transferService.saveInventoryTags(true ,input);
        return ResponseUtils.success();
    }

    @PutMapping("/update-inventory-tags")
    @Operation(summary = "sửa ID thẻ hàng hóa")
    public ResponseEntity<ResponseData<Void>> updateInventoryTags(@Validated(value = ValidateCreate.class) @RequestBody List<TransferDetailDTO> input) {
        transferService.saveInventoryTags(false ,input);
        return ResponseUtils.success();
    }


    @GetMapping("/{id}/transfers-order")
    @Operation(summary = "lấy chi tiết phiếu điều chuyển danh sach thong tin chung")
    public ResponseEntity<ResponseData<GeneralInfoDetailResponse>> getDetailTransferOrder(@PathVariable("id") Integer id) {
        return ResponseUtils.success(transferService.getDetailTransferOrder(id));
    }

    @DeleteMapping("/{id}/delete")
    @Operation(summary = "Xóa phiếu điều chuyển")
    public ResponseEntity<ResponseData<Void>> delete(@PathVariable("id") Integer id) {
        transferService.deleteTransfer(id);
        return ResponseUtils.success();
    }

    @Operation(summary = "Lấy danh sách loại hàng hóa")
    @GetMapping("/commodity-type")
    public ResponseEntity<ResponseData<List<CommodityTypeDTO>>> findAllCommodityType() {
        return ResponseUtils.success(transferService.findAllCommodityType());
    }

    @Operation(summary = "Tìm kiếm danh sách loại hàng hóa")
    @GetMapping("/search-commodity-type")
    public ResponseEntity<ResponseData<List<CommodityTypeDTO>>> commodityTypeSearch(
            @Parameter(description = "breadCrumbCode") @RequestParam String breadCrumbCode) {
        return ResponseUtils.success(transferService.commodityTypeSearch(breadCrumbCode));
    }

    @PostMapping("/{id}/save-transfers-detail")
    @Operation(summary = "Lưu chi tiết phiếu điều chuyển")
    public ResponseEntity<ResponseData<Void>> saveTransfersDetail(@PathVariable("id") Integer id, @Validated(value = ValidateCreate.class) @RequestBody List<CommodityTypeDTO> input) {
        transferService.saveTransferDetail(false, id, input);
        return ResponseUtils.success();
    }
    //huydq_16_04_25
//    @PostMapping("/{id}/save-transfers-detail/import")
//    @Operation(summary = "Lưu chi tiết phiếu điều chuyển từ file excel")
//    public ResponseEntity<ResponseData<InputStream>> saveTransfersDetailImport(@PathVariable("id") Integer id,
//                                                                               @RequestParam("file") MultipartFile file)
//            throws IOException, ApplicationException {
//        return ResponseUtils.success(transferService.importFileExcel(id, file));
//    }
    //huydq_16_04_25


    @GetMapping("/{id}")
    @Operation(summary = "Lấy chi tiết phiếu điều chuyển")
    public ResponseEntity<ResponseData<TransferOrderGeneralInformationDTOCustom>> getDetail(@PathVariable Integer id) {
        return ResponseUtils.success(transferService.getGeneralInformationById(id));
    }

    @PostMapping("/search")
    @Operation(summary = "Tìm kiếm danh sách phiếu điều chuyển")
    public ResponseEntity<ResponseData<Page<TransferDetailGeneralInformationDTO>>> search(
            @RequestBody TransferDetailSearchRequest request) {
        return ResponseUtils.success(transferService.search(request));
    }
    @GetMapping("/{id}/export")
    @Operation(summary = "Xuất excel danh sách điều chuyển")
    public ResponseEntity<Object> exportExcel(
            @PathVariable Integer id,
            @RequestParam(required = false) String searchText,
            @RequestParam Boolean status) {
        byte[] excelContent = transferService.exportExcel(id, searchText, status);

        BaseResponseFile responseFile = new BaseResponseFile(
                excelContent,
                "transfer-detail.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        return ResponseUtils.getResponseStreamingFile(responseFile);
    }
    @PostMapping("/{id}/deleted")
    public ResponseEntity<ResponseData<Void>> deleteTransferOrder(@PathVariable Integer id) {
        transferService.deleteTransferOrder(id);
        return ResponseUtils.success();
    }
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ResponseData<Void>> cancelTransferOrder(@PathVariable Integer id) {
        transferService.cancelTransferOrder(id);
        return ResponseUtils.success();
    }
    @PostMapping("/{id}/cancel-dc")
    public ResponseEntity<ResponseData<Void>> cancelTransferOrderDc(@PathVariable Integer id) {
        transferService.cancelTransferOrderDc(id);
        return ResponseUtils.success();
    }
    @PostMapping("/{id}/send-tckt-transfer")
    public ResponseEntity<ResponseData<Void>> sendTCKTTransfer(@PathVariable Integer id) {
        transferService.sendTCKTTransfer(id);
        return ResponseUtils.success();
    }
    @PostMapping("/{id}/send-tckt-transferdc")
    public ResponseEntity<ResponseData<Void>> sendTCKTTransferDC(@PathVariable Integer id) {
        transferService.sendTCKTTransferDC(id);
        return ResponseUtils.success();
    }

    @GetMapping("/{id}/accessories")
    @Operation(summary = "Lấy danh sách ấn phẩm được cấu hình cho phiếu điều chuyển")
    public ResponseEntity<ResponseData<List<AccessoryDTO>>> getCommodityAccessories(
            @PathVariable("id") Integer id) {
        return ResponseUtils.success(transferService.getCommodityAccessories(id));
    }
    @GetMapping("/{transferDetailId}/inventory")
    public ResponseEntity<ResponseData<List<InventoryContractDTO>>> getInventoryContracts(
            @PathVariable Integer transferDetailId) {
        return ResponseUtils.success(transferService.getInventoryContracts(transferDetailId));
    }
    @PostMapping("/save-transfer")
    @Operation(summary = "Lưu thông tin điều chuyển hàng hóa và ấn phẩm")
    public ResponseEntity<ResponseData<Void>> saveTransfer(@RequestBody TransferSaveRequest request) {
        receivingTransfersService.saveReceivingTransfers(request);
        return ResponseUtils.success();
    }
    @PostMapping("/{transferOrderId}/save-inventory-contract")
    @Operation(summary = "Lưu thông tin điều chuyển hàng hóa và ấn phẩm")
    public ResponseEntity<ResponseData<Void>> saveTransferInventoryContract(@PathVariable Integer transferOrderId) {
        receivingTransfersService.saveTransferInventoryContract(transferOrderId);
        return ResponseUtils.success();
    }
    @GetMapping("/{id}/list-history")
    @Operation(summary = "Lấy danh sách lịch sử cập nhật")
    public ResponseEntity<ResponseData<Page<InvHistoryDTO>>> getListHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseUtils.success(transferService.getListHistory(id, pageable));
    }
    @GetMapping("/{id}/list-history-for-dc")
    @Operation(summary = "Lấy danh sách lịch sử cập nhật")
    public ResponseEntity<ResponseData<Page<InvHistoryDTO>>> getListHistoryForDc(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseUtils.success(transferService.getListHistoryForDc(id, pageable));
    }

    @GetMapping("/get-transfer-order")
    @Operation(summary = "Lấy thông phiếu")
    public ResponseEntity<ResponseData<TransferOrderDTO>> getTransferOrder(@RequestParam Integer transferOrderId) {
        if (Objects.isNull(transferOrderId)) {
            return ResponseUtils.success(new TransferOrderDTO());
        }
        TransferOrderDTO transferOrderResponse = transferService.getTransferOrderDTOById(transferOrderId);
        return ResponseUtils.success(transferOrderResponse);
    }

    @PostMapping("/start-dc-ngam-noi-bo")
    @Operation(summary = "Chạy luồng điều chuyển nội bộ")
    public ResponseEntity<ResponseData<TransferOrderDTO>> startLuongDCNgam(@RequestParam Integer transferOrderId,
                                                                           HttpServletRequest httpRequest) {
        if (Objects.isNull(transferOrderId)) {
            return ResponseUtils.error(400,"Thiếu id lệnh", HttpStatus.BAD_REQUEST);
        }
        TransferOrderDTO transferOrderResponse = transferService.startLuongDCNgam(transferOrderId, httpRequest);
        return ResponseUtils.success(transferOrderResponse);
    }

}
