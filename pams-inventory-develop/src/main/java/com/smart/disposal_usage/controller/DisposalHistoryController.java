package com.smart.disposal_usage.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.disposal_usage.model.dto.DisposalHistoryDTO;
import com.smart.disposal_usage.service.DisposalHistoryService;

@RequestMapping("/v1.0/history")
@RestController
@RequiredArgsConstructor
public class DisposalHistoryController {

    private final DisposalHistoryService disposalHistoryService;


    @GetMapping("/{code}/list-history")
    @Operation(summary = "Lấy danh sách lịch sử cập nhật")
    public ResponseEntity<ResponseData<Page<DisposalHistoryDTO>>> getListHistory(
            @PathVariable String code,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseUtils.success(disposalHistoryService.getListHistory(code, pageable));
    }
}
