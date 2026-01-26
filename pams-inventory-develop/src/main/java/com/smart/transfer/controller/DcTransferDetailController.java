package com.smart.transfer.controller;

import com.smart.transfer.model.dto.*;
import com.smart.transfer.utils.ExcelUtils;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.response.InventoryInforBBBGDto;
import com.smart.transfer.repository.TransferOrderRepository;
import com.smart.transfer.service.DcTransferDetailService;
import com.smart.transfer.model.request.DefectiveCardBlankTransferReportRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/dc-transfer-detail")
public class DcTransferDetailController {

    private final DcTransferDetailService dcTransferDetailService;
    private final ExcelUtils excelUtils;

    @PostMapping("/create")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DcTransferDetailDTO>> createDcTransferDetail(@RequestBody DcTransferDetailDTO transferDetailDTO) {
        return ResponseUtils.success(dcTransferDetailService.createDcTransferDetail(transferDetailDTO));
    }

    @PutMapping("/update")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DcTransferDetailDTO>> updateDcTransferDetail(@RequestBody DcTransferDetailDTO transferDetailDTO) {
        return ResponseUtils.success(dcTransferDetailService.updateDcTransferDetail(transferDetailDTO));
    }

    @PutMapping("/update-cth-type2")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DcTransferDetailDTO>> updateDcTransferDetailCTHType2(@RequestBody DcTransferDetailDTO transferDetailDTO) {
        return ResponseUtils.success(dcTransferDetailService.updateDcTransferDetailCTHType2(transferDetailDTO));
    }

    @PutMapping("/delete-cth-type2")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<Boolean>> deleteDcTransferDetailCTHType2(@RequestBody DcTransferDetailDTO transferDetailDTO) {
        return ResponseUtils.success(dcTransferDetailService.deleteDcTransferDetailCTHType2(transferDetailDTO));

    }

    @DeleteMapping("/delete")
    public ResponseEntity<ResponseData<Void>> deleteDcTransferDetail(@RequestParam Integer id) {
        dcTransferDetailService.deleteDcTransferDetail(id);
        return ResponseUtils.success();
    }
    @PostMapping("/export-assignment-card-branch/{dcTransferOrderId}")
    public ResponseEntity<byte[]> exportToExcelForAssignmentCardBranch(@PathVariable Integer dcTransferOrderId) {
        try {
            byte[] excelContent = dcTransferDetailService.exportToExcelForAssignmentCardBranch(dcTransferOrderId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Bien_ban_ban_giao_phoi_vat_tu_the_ve_CN_" + dcTransferOrderId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }
    @PostMapping("/export-material-transfer-receipt/{dcTransferOrderId}")
    public ResponseEntity<byte[]> exportToExcelForMaterialTransferReceipt(@PathVariable Integer dcTransferOrderId) {
        try {
            byte[] excelContent = dcTransferDetailService.exportToExcelForMaterialTransferReceipt(dcTransferOrderId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Phieu_In_gui_vat_tu_(2.2)_" + dcTransferOrderId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }
    @PostMapping("/export-card-material-delivery-dispatch-details/{dcTransferOrderId}")
    public ResponseEntity<byte[]> exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(@PathVariable Integer dcTransferOrderId) {
        try {
            byte[] excelContent = dcTransferDetailService.exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "In_phieu_giao_chuyen_phat_vat_tu_(2.5)_" + dcTransferOrderId + ".xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }
    @PostMapping("/export-excel/{dcTransferOrderId}")
    public ResponseEntity<byte[]> exportToExcelByOrderId(@PathVariable Integer dcTransferOrderId) {
        try {
            byte[] excelContent = dcTransferDetailService.exportToExcelByOrderId(dcTransferOrderId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/pdf"));
            headers.setContentDispositionFormData("attachment", "DIEUCHUYEN_KHO_HO01_HO02_Phieu_xuat_kho_in_HO_hang_ngay_" + dcTransferOrderId + ".pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất Excel: " + e.getMessage());
        }
    }

    @PostMapping("/export-defective-card-blank")
    @Operation(summary = "Xuất báo cáo điều chuyển phôi lỗi hỏng theo KHO & khoảng thời gian" )
    public ResponseEntity<byte[]> exportDefectiveCardBlankTransferToExcel(
            @Valid  @RequestBody DefectiveCardBlankTransferReportRequest request
    ) {
        try {
            byte[] excelContent = dcTransferDetailService.exportDefectiveCardBlankTransferToExcel(request);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Bang_ke_phoi_an_pham_the_loi_hong.xlsx");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi xuất báo cáo: " + e.getMessage());
        }
    }



    @Operation(summary = "Trả template file Excel theo loại thẻ")
    @GetMapping("/download-template")
    public ResponseEntity<Resource> downloadTemplateForCard() {
        try {
            Resource resource = new ClassPathResource("template/import/template_dieu_chuyen.xlsx");
            String fileName = "template_dieu_chuyen.xlsx";
            var result =  excelUtils.generateDataTemplateDC(resource);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    ///  26/04/2025 Mkhai BEGINNNNNNNN
    @GetMapping("/get-stella-price")
    public ResponseEntity<ResponseData<InventoryInforBBBGDto.IStellaPrice>> getBBCByGoodsReceiptNoteDetailID(@RequestParam Integer wareHouseId) {
        return ResponseUtils.success(dcTransferDetailService.getStellaPrice(wareHouseId));
    }

    private final TransferOrderRepository transferOrderRepository;
    @GetMapping("/get-list-suggestion-by-list-id")
    public ResponseEntity<ResponseData<List<TransferTransferOrder>>> getListSuggestionByListIds(@RequestParam List<Integer> ids) {
//        return ResponseUtils.success(dcTransferDetailService.getStellaPrice());
        return ResponseUtils.success(transferOrderRepository.findByTransferOrderIdIn(ids));
    }
    ///  26/04/2025 Mkhai ENDDDDD


    ///  05/05/2025 Mkhai BEGINNNNNNNN
    @PostMapping("/save-list")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<DcTransferDetailsV2DTO.saveListResponse>> createListDcTransferDetail(@RequestBody List<DcTransferDetailDTO> list) {
        return ResponseUtils.success(dcTransferDetailService.createListDcTransferDetail(list));
    }
    ///  05/05/2025 Mkhai ENDDDDDDDD



    ///  23/05/2025 Mkhai BEGINNNNNNNN
    @GetMapping("/get-list-publication")
    public ResponseEntity<ResponseData<List<DcTransferDetailsV2DTO.publicationForDetail>>> getListPublication(
            @RequestParam Integer dcTransferDetailsId,
            @RequestParam Integer wareHouseId,
            @RequestParam String printLocation

    ) {
        return ResponseUtils.success(dcTransferDetailService.getListPublication(dcTransferDetailsId,wareHouseId,printLocation));
    }
    ///  23/05/2025 Mkhai ENDDDDDDDD

    @GetMapping("/get-map-list-publication")
    public ResponseEntity<ResponseData<Map<String,List<DcTransferDetailsV2DTO.publicationForDetail>>>> getMapListPublication(
            @RequestParam(required = false) List<Integer> dcTransferDetailsId

    ) {
        return ResponseUtils.success(dcTransferDetailService.getMapListPublication(dcTransferDetailsId));
    }




    @PostMapping("/get-list-ncc")
    public ResponseEntity<ResponseData<List<DcTransferDetailsV2DTO.getListNccResponse>>> getListNcc(@RequestBody DcTransferDetailsV2DTO.getListNccRequest request) {
        return ResponseUtils.success(dcTransferDetailService.getListNcc(request));
    }


    @PostMapping("/get-by-tag")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<TransferDCTransferDetail>> getByTag(@RequestBody DcTransferDetailsV2DTO.getByTag request) {
        return ResponseUtils.success(dcTransferDetailService.getByTag(request, new ArrayList<>()));
    }


    @Value("${custom.opn.dctransfer.stop-step}")
    private boolean stopStep;
    @GetMapping("/next")
    public ResponseEntity<ResponseData<Boolean>> checkNextStep(@RequestParam("err") Integer hasError,
                                                               @RequestParam("id") Integer dcTransferOrderId) {
        Boolean success = dcTransferDetailService.checkNextStep(hasError,dcTransferOrderId);
        if(success) {
            return ResponseUtils.success(true);
        }
        return ResponseUtils.error(HttpStatus.BAD_REQUEST.value(), "Có lỗi xảy ra", HttpStatus.BAD_REQUEST);
    }


    @PostMapping("/saveAll/{id}")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<List<DcTransferDetailDTO> >> saveAll(
            @RequestBody List<DcTransferDetailDTO> list,
            @PathVariable Integer id
    ) {
        return ResponseUtils.success(dcTransferDetailService.saveAll(list,id));
    }

    @PostMapping("/get-list-ncc-theo-kho")
    public ResponseEntity<ResponseData<List<DCSupplierResponse>>> getListNccTheoKho(@RequestParam Integer wareHouseId,
                                                                                    @RequestParam String transferBase) {
        return ResponseUtils.success(dcTransferDetailService.getListNccTheoKho(wareHouseId, transferBase));
    }

    @PostMapping("/get-list-ncc-theo-hh-va-kho")
    public ResponseEntity<ResponseData<List<DCInventoryBySupplierResponse>>> getListHangHoaTheoNccVaKho(
            @RequestBody DCInventoryBySupplierRequest request) {
        return ResponseUtils.success(dcTransferDetailService.getListHangHoaTheoNccVaKho(request.getWarehouseId(), request.getSupplierID(),
                                                                                        request.getTransferBase()));
    }

    @GetMapping("/validate-data-db")
    public ResponseEntity<ResponseData<List<DcTransferDetailDTO>>> apiValidateDataInDb(@RequestParam Integer dcTransferOrderID) {
        return ResponseUtils.success(dcTransferDetailService.apiValidateDataInDb(dcTransferOrderID));
    }

}


