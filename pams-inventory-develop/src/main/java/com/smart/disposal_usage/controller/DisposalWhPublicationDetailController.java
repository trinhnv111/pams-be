package com.smart.disposal_usage.controller;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.service.DisposalWhPublicationService;

import java.util.List;

@RequestMapping("/v1.0/publications")
@RestController
@RequiredArgsConstructor
public class DisposalWhPublicationDetailController {

    private final DisposalWhPublicationService disposalWhPublicationService;

    @GetMapping("/get-list-publications-by-code")
    public ResponseEntity<ResponseData<List<WhPublicationDetailDto>>> getListPublicationsByCode(
            @RequestParam String code
    ) {
        return ResponseUtils.success(disposalWhPublicationService.getListPublicationsByCode(code));
    }



    @PutMapping("/update")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<WhPublicationDetailDto>> update(@RequestBody WhPublicationDetailDto dto, @RequestParam Long id) {
        return ResponseUtils.success(disposalWhPublicationService.updatePublicationDetail(id,dto));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ResponseData<Void>> delete(@RequestParam Long id) {
        disposalWhPublicationService.deletePublicationDetail(id);
        return ResponseUtils.success();
    }

    @PostMapping("/create")
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
    public ResponseEntity<ResponseData<WhPublicationDetailDto>> create(@RequestBody WhPublicationDetailDto dto) {
        return ResponseUtils.success(disposalWhPublicationService.createPublicationDetail(dto));
    }
}
