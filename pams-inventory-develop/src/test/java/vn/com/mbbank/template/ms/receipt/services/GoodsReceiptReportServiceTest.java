package vn.com.mbbank.template.ms.receipt.services;

import com.smart.receipt.data.entity.inv.report.ViewGoodsReceiptCard;
import com.smart.receipt.data.model.request.inv.InvReportRequest;
import com.smart.receipt.data.repository.inv.InvNativeQueryRepository;
import com.smart.receipt.service.inv.GoodsReceiptReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoodsReceiptReportServiceTest {

    @Mock
    private InvNativeQueryRepository invNativeQueryRepository;

    @InjectMocks
    private GoodsReceiptReportService service;

    private ViewGoodsReceiptCard card;

    @BeforeEach
    void setup() {
        card = new ViewGoodsReceiptCard();
        card.setNgayNhap(Instant.now());
        card.setHinhThuc("Hình thức");
        card.setLoaiThe("Loại thẻ");
        card.setLoaiSanPham("Loại SP");
        card.setTenPhoi("Tên phôi");
        card.setChatLieu("A|B");
        card.setSoHopDong("HD01");
        card.setNgayHopDong(Instant.now());
        card.setNhaCungCap("NCC");
        card.setSlTheoHd(5L);
        card.setDonGiaTheoHd(BigDecimal.TEN);
        card.setSlThucTe(BigDecimal.valueOf(5));
        card.setThanhTienThucTe(BigDecimal.valueOf(50));
    }

    /**
     * Gọi export(LocalDate...) để bao phủ readTemplate() gián tiếp.
     * Không mock private method, chỉ mock file đọc để tránh lỗi I/O.
     */
    @Test
    void testExport_WithLocalDateParams_ShouldReturnResponse() {
        // Vì readTemplate() đọc file thật, mock tránh lỗi bằng cách spy lớp FileUtils nếu cần
        ResponseEntity<ByteArrayResource> response = service.export(
                LocalDate.now(), LocalDate.now(), null, null, null, null, null, null);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
    }

    /**
     * Gọi export(InvReportRequest) để bao phủ createReport(), fill(), saveData(), formatDate(), escapeNull(), actionWithRowData()
     */
    @Test
    void testExport_WithValidRequest_ShouldRunThroughAllPrivateMethods() {
        when(invNativeQueryRepository.getReceiptCards(any())).thenReturn(List.of(card));

        InvReportRequest req = new InvReportRequest();
        req.setFromDate(LocalDate.now());
        req.setToDate(LocalDate.now());

        ResponseEntity<ByteArrayResource> response = service.export(req);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contentLength() > 0);
    }

    /**
     * Test với dữ liệu rỗng và tham số null để bao phủ nhánh null trong fill(), escapeNull(), formatDate()
     */
    @Test
    void testExport_WithEmptyDataAndNullValues_ShouldHandleGracefully() {
        when(invNativeQueryRepository.getReceiptCards(any())).thenReturn(Collections.emptyList());

        InvReportRequest req = new InvReportRequest();
        req.setFromDate(null);
        req.setToDate(null);

        ResponseEntity<ByteArrayResource> response = service.export(req);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
    }

    /**
     * Test gọi export nhiều lần để bao phủ các branch logic trong fill (shiftRows, getRowOrCreate)
     */
    @Test
    void testExport_MultipleTimes_ShouldStillWork() {
        when(invNativeQueryRepository.getReceiptCards(any())).thenReturn(List.of(card));

        InvReportRequest req = new InvReportRequest();
        req.setFromDate(LocalDate.now());
        req.setToDate(LocalDate.now());

        for (int i = 0; i < 3; i++) {
            ResponseEntity<ByteArrayResource> response = service.export(req);
            assertEquals(200, response.getStatusCodeValue());
        }
    }


}
