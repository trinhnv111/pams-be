package com.smart.disposal_usage.controller;

import com.nimbusds.oauth2.sdk.http.HTTPResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DisposalUsageOrdersDto;
import com.smart.disposal_usage.model.dto.LiquidationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.request.DataLiquidationFull;
import com.smart.disposal_usage.model.request.DisposalUsageOrderSearchParam;
import com.smart.disposal_usage.model.response.IMbOption;
import com.smart.disposal_usage.service.DisposalDisposalUsageOrdersService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RequestMapping("/v1.0/disposal-usage-order")
@RestController
@RequiredArgsConstructor
public class DisposalDisposalUsageOrdersController {

    private final DisposalDisposalUsageOrdersService disposalDisposalUsageOrdersService;

    @PostMapping("/get-list-suggestions")
    public ResponseEntity<ResponseData<Page<DisposalUsageOrdersDto>>> getListSuggestions
            (@RequestBody DisposalUsageOrderSearchParam requestParam) {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.getListSuggestions(requestParam));
    }

    @GetMapping("/get-list-option")
    public ResponseEntity<ResponseData<List<IMbOption>>> getOptionDisposalUsageOrders (
            @RequestParam String optionType) {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.getOptionDisposalUsageOrders(optionType));
    }

    @GetMapping("/search")
    public ResponseEntity<ResponseData<List<DisposalUsageOrdersDto>>> getListDisposalUsageOrders (
            @RequestParam String startTime,
            @RequestParam String endTime
    ) {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.getListDisposalUsageOrders(startTime,endTime));
    }



    @PostMapping("/delete-by-code")
    public ResponseEntity<ResponseData<Object>> deleteByCode
            (@RequestParam String code) throws Exception {
        disposalDisposalUsageOrdersService.deleteByCode(code);
        return ResponseUtils.success("OK");
    }
    @PostMapping("/destroy-by-code")
    public ResponseEntity<ResponseData<Object>> destroyByCode
            (@RequestParam String code) {
        disposalDisposalUsageOrdersService.destroyByCode(code);
        return ResponseUtils.success("OK");
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<ResponseData< LiquidationDetailDto>> getDetailDisposalUsageOrder (@PathVariable("id") String disposalUsageOrdersCode ) {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.getDetailDisposalUsageOrder(disposalUsageOrdersCode));
    }

    @PostMapping("/submit")
    public ResponseEntity<ResponseData<Void>> submitOrder (@RequestParam String code) {
        disposalDisposalUsageOrdersService.submitOrder(code);
        return ResponseUtils.success();
    }
    @PostMapping("/save-draft")
    public ResponseEntity<ResponseData<DisposalWhDisposalUsageOrders>> saveDraft () {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.saveDraft());
    }

    @PostMapping("/export")
    public ResponseEntity<Object> exportDisposalUsageOrders (@RequestBody DisposalUsageOrderSearchParam requestParam) {
        byte[] excelContent = disposalDisposalUsageOrdersService.exportExcel(requestParam);
        return ResponseEntity.ok(excelContent);
    }

    @GetMapping("/get-disposal-usage-order")
    public ResponseEntity<ResponseData<DisposalUsageOrdersDto>> getDisposalUsageOrderByCode (
            @RequestParam String code) {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE));
    }

    /// CR_024 - BEGIN
    @PostMapping("/update-data-liquidation-full")
    public ResponseEntity<ResponseData<Object>> updateDataLiquidationFull (@RequestBody DataLiquidationFull dataLiquidationFull) {
        disposalDisposalUsageOrdersService.updateDataLiquidationFull(dataLiquidationFull);
        return ResponseUtils.success(HTTPResponse.SC_OK);
    }
    /// CR_024 - END
    @PostMapping("/upload-file-bs-ho-so")
    public ResponseEntity<ResponseData<Void>> uploadFileBoSungHoSo( @RequestParam("file") MultipartFile file,
                                                                    @RequestParam String code) {
        disposalDisposalUsageOrdersService.uploadFileBoSungHoSo(file, code);
        return ResponseUtils.success();
    }

    @PostMapping("/send-tckt")
    public ResponseEntity<ResponseData<Void>> sendTCKT( @RequestParam String code) {
        disposalDisposalUsageOrdersService.sendTCKT(code);
        return ResponseUtils.success();
    }

    @PostMapping("/update-disposal-order")
    public ResponseEntity<ResponseData<DisposalUsageOrdersDto>> updateDisposalOrder
            (@RequestBody DisposalUsageOrdersDto data) {
        return ResponseUtils.success(disposalDisposalUsageOrdersService.updateDisposalOrder(data));
    }

}
