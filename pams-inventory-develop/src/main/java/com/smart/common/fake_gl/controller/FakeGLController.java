package com.smart.common.fake_gl.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.common.fake_gl.service.FakeGLService;
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/v1.0/fake-gl")
@RestController
public class FakeGLController {
    private final FakeGLService fakeGLService;

    @PostMapping("/refType={refType}/id={id}")
    @Operation(summary = "Trình ký")
    public ResponseEntity<ResponseData<Object>> fakeGL(
            @PathVariable Integer refType,
            @PathVariable Integer id) {
        return ResponseUtils.success(fakeGLService.fakeGL(id, refType));
    }
}
