package com.smart.common.approval_process.controller;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.common.approval_process.model.dto.MOfficeResultDTO;
import com.smart.common.approval_process.service.ApprovalService;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApprovalControllerTest {

    @Mock
    private ApprovalService approvalService;

    @InjectMocks
    private ApprovalController approvalController;

    private BaseMoRequest baseMoRequest;
    private MOfficeResultDTO mOfficeResultDTO;
    private final Integer REF_TYPE = 1;
    private final Long REF_ID = 123L;

    @BeforeEach
    void setUp() {
        baseMoRequest = new BaseMoRequest();
        mOfficeResultDTO = new MOfficeResultDTO();
    }

    @Test
    void approveStart_Success_ShouldReturnSuccessResponse() {
        // Arrange
        Object expectedResult = new Object();
        when(approvalService.approveStart(baseMoRequest, REF_TYPE)).thenReturn(expectedResult);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.approveStart(REF_TYPE, baseMoRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(expectedResult, responseBody.getData());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());
        assertNotNull(responseBody.getTimestamp());
        assertNull(responseBody.getClientMessageId());
        assertNull(responseBody.getTransactionId());
        assertNull(responseBody.getPath());

        verify(approvalService, times(1)).approveStart(baseMoRequest, REF_TYPE);
    }

    @Test
    void approveStart_ServiceThrowsException_ShouldPropagate() {
        // Arrange
        when(approvalService.approveStart(baseMoRequest, REF_TYPE))
                .thenThrow(new ApplicationException("Service error"));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                approvalController.approveStart(REF_TYPE, baseMoRequest));
        assertEquals("Service error", exception.getMessage());

        verify(approvalService, times(1)).approveStart(baseMoRequest, REF_TYPE);
    }

    @Test
    void updateStatusForMo_Success_ShouldReturnSuccessResponse() {
        // Arrange
        Object expectedResult = new Object();
        when(approvalService.updateStatusForMo(mOfficeResultDTO, REF_TYPE)).thenReturn(expectedResult);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.updateStatusForMo(REF_TYPE, mOfficeResultDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(expectedResult, responseBody.getData());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());
        assertNotNull(responseBody.getTimestamp());
        assertNull(responseBody.getClientMessageId());
        assertNull(responseBody.getTransactionId());
        assertNull(responseBody.getPath());

        verify(approvalService, times(1)).updateStatusForMo(mOfficeResultDTO, REF_TYPE);
    }

    @Test
    void updateStatusForMo_ServiceThrowsException_ShouldPropagate() {
        // Arrange
        when(approvalService.updateStatusForMo(mOfficeResultDTO, REF_TYPE))
                .thenThrow(new ApplicationException("Service error"));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                approvalController.updateStatusForMo(REF_TYPE, mOfficeResultDTO));
        assertEquals("Service error", exception.getMessage());

        verify(approvalService, times(1)).updateStatusForMo(mOfficeResultDTO, REF_TYPE);
    }

    @Test
    void updateStatusForExternal_Success_ShouldReturnSuccessResponse() {
        // Arrange
        Object expectedResult = new Object();
        when(approvalService.updateStatusForExternal(REF_ID, REF_TYPE)).thenReturn(expectedResult);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.updateStatusForExternal(REF_TYPE, REF_ID);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(expectedResult, responseBody.getData());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());
        assertNotNull(responseBody.getTimestamp());
        assertNull(responseBody.getClientMessageId());
        assertNull(responseBody.getTransactionId());
        assertNull(responseBody.getPath());

        verify(approvalService, times(1)).updateStatusForExternal(REF_ID, REF_TYPE);
    }

    @Test
    void updateStatusForExternal_ServiceThrowsException_ShouldPropagate() {
        // Arrange
        when(approvalService.updateStatusForExternal(REF_ID, REF_TYPE))
                .thenThrow(new ApplicationException("Service error"));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                approvalController.updateStatusForExternal(REF_TYPE, REF_ID));
        assertEquals("Service error", exception.getMessage());

        verify(approvalService, times(1)).updateStatusForExternal(REF_ID, REF_TYPE);
    }

    @Test
    void updateStatusForExternal_WithDifferentRefTypeAndRefId_ShouldCallServiceWithCorrectParameters() {
        // Arrange
        Integer differentRefType = 2;
        Long differentRefId = 456L;
        Object expectedResult = new Object();

        when(approvalService.updateStatusForExternal(differentRefId, differentRefType))
                .thenReturn(expectedResult);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.updateStatusForExternal(differentRefType, differentRefId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(expectedResult, responseBody.getData());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        verify(approvalService, times(1))
                .updateStatusForExternal(differentRefId, differentRefType);
    }

    @Test
    void approveStart_WithDifferentRefType_ShouldCallServiceWithCorrectParameters() {
        // Arrange
        Integer differentRefType = 3;
        Object expectedResult = new Object();

        when(approvalService.approveStart(baseMoRequest, differentRefType))
                .thenReturn(expectedResult);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.approveStart(differentRefType, baseMoRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(expectedResult, responseBody.getData());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        verify(approvalService, times(1))
                .approveStart(baseMoRequest, differentRefType);
    }

    @Test
    void updateStatusForMo_WithDifferentRefType_ShouldCallServiceWithCorrectParameters() {
        // Arrange
        Integer differentRefType = 4;
        Object expectedResult = new Object();

        when(approvalService.updateStatusForMo(mOfficeResultDTO, differentRefType))
                .thenReturn(expectedResult);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.updateStatusForMo(differentRefType, mOfficeResultDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(expectedResult, responseBody.getData());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        verify(approvalService, times(1))
                .updateStatusForMo(mOfficeResultDTO, differentRefType);
    }

    @Test
    void approveStart_VerifyResponseDataStructure() {
        // Arrange
        String expectedData = "Test Data";
        when(approvalService.approveStart(baseMoRequest, REF_TYPE)).thenReturn(expectedData);

        // Act
        ResponseEntity<ResponseData<Object>> response =
                approvalController.approveStart(REF_TYPE, baseMoRequest);

        // Assert - Kiểm tra toàn bộ cấu trúc ResponseData
        ResponseData<Object> responseBody = response.getBody();
        assertNotNull(responseBody);

        // Kiểm tra dữ liệu
        assertEquals(expectedData, responseBody.getData());

        // Kiểm tra các giá trị mặc định thành công
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        // Kiểm tra timestamp có định dạng đúng
        assertNotNull(responseBody.getTimestamp());
        assertTrue(responseBody.getTimestamp().matches("\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}:\\d{2}"));

        // Kiểm tra các field null
        assertNull(responseBody.getClientMessageId());
        assertNull(responseBody.getTransactionId());
        assertNull(responseBody.getPath());

        verify(approvalService, times(1)).approveStart(baseMoRequest, REF_TYPE);
    }
}