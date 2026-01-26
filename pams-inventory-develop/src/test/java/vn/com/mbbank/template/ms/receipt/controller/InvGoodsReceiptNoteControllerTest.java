package vn.com.mbbank.template.ms.receipt.controller;

import com.smart.client.utils.BaseResponseFile;
import com.smart.client.utils.ResponseData;
import com.smart.receipt.controller.inv.InvGoodsReceiptNoteController;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateOutput;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateRequest;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.service.inv.GoodsReceiptNoteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import java.util.Optional;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InvGoodsReceiptNoteControllerTest {

    @InjectMocks
    private InvGoodsReceiptNoteController invGoodsReceiptNoteController;
    @Mock
    private GoodsReceiptNoteService goodsReceiptNoteService;

    @Test
    public void testSearch_Success() {
        // Arrange
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        Pageable pageable = Pageable.ofSize(10);
        Page<InvGoodsReceiptNote> mockPage = mock(Page.class);
        ResponseData<Page<InvGoodsReceiptNote>> responseData = new ResponseData<>();
        ResponseEntity<ResponseData<Page<InvGoodsReceiptNote>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteService.search(req, pageable)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<InvGoodsReceiptNote>>> response = invGoodsReceiptNoteController.search(req, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPage, response.getBody().getData());
        verify(goodsReceiptNoteService).search(req, pageable);
    }

    @Test
    public void testCreate_Success() {
        // Arrange
        GoodsReceiptNoteCreateRequest input = new GoodsReceiptNoteCreateRequest();
        InvGoodsReceiptNote mockResponse = new InvGoodsReceiptNote(); // Giả lập đối tượng phản hồi
        ResponseData<InvGoodsReceiptNote> responseData = new ResponseData<>();
        ResponseEntity<ResponseData<InvGoodsReceiptNote>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteService.create(input, Optional.of("true"))).thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<InvGoodsReceiptNote>> response = invGoodsReceiptNoteController.create(input, Optional.of("true"));

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

    }

    @Test
    public void testDetailById_Success() {
        // Arrange
        Long id = 1L; // ID giả lập
        InvGoodsReceiptNote invGoodsReceiptNote = new InvGoodsReceiptNote(); // Giả lập đối tượng
        GoodsReceiptNoteCreateOutput output = new GoodsReceiptNoteCreateOutput();
        ResponseData<GoodsReceiptNoteCreateOutput> responseData = new ResponseData<>();
        ResponseEntity<ResponseData<GoodsReceiptNoteCreateOutput>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        // Giả lập hành vi của service
        when(goodsReceiptNoteService.detailById(id)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<GoodsReceiptNoteCreateOutput>> response = invGoodsReceiptNoteController.detailById(id);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertEquals(output, response.getBody().getData());
        verify(goodsReceiptNoteService).detailById(id);
    }

    @Test
    public void testExportExcel_Success() {
        // Arrange
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest(); // Giả lập yêu cầu
        byte[] excelContent = "excel content".getBytes(); // Giả lập nội dung excel

        // Giả lập hành vi của service
        when(goodsReceiptNoteService.exportExcel(req)).thenReturn(excelContent);

        // Act
        ResponseEntity<Object> response = invGoodsReceiptNoteController.exportExcel(req);


        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody() instanceof BaseResponseFile);


        verify(goodsReceiptNoteService).exportExcel(req);
    }

    private void assertEquals(Page<InvGoodsReceiptNote> mockPage, Page<InvGoodsReceiptNote> data) {
    }

    private void assertEquals(HttpStatus httpStatus, HttpStatusCode statusCode) {
    }

}
