package vn.com.mbbank.template.ms.warehouse.services;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.common.enums.Status;
import com.smart.common.rest_client.RestClientUtils;
import com.smart.common.rest_client.PamsContractClient;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.docx2Pdf.Docx2PdfService;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import com.smart.receipt.data.repository.inv.InvAssignmentRepository;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;
import com.smart.receipt.service.inv.GoodsReceiptNoteService;
import com.smart.warehouse.entity.WhGoodsReceiptNoteDetailEntity;
import com.smart.warehouse.entity.WhGoodsReceiptNoteEntity;
import com.smart.warehouse.model.dto.*;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.GoodsReceiptNoteDetailRepository;
import com.smart.warehouse.repository.GoodsReceiptNoteRepository;
import com.smart.warehouse.services.impl.TemplateServiceImpl;
import org.apache.poi.xwpf.usermodel.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TemplateServiceImplTest {

    @Mock
    private GoodsReceiptNoteRepository goodsReceiptNoteRepository;

    @Mock
    private GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;

    @Mock
    private FileSevices fileSevices;

    @Mock
    private GoodsReceiptNoteService goodsReceiptNoteService;

    @Mock
    private GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;

    @Mock
    private InvAssignmentRepository invAssignmentRepository;

    @Mock
    private Docx2PdfService docx2PdfService;

    @Mock
    private PamsContractClient pamsContractClient;

    @InjectMocks
    private TemplateServiceImpl templateService;

    private WhGoodsReceiptNoteEntity mockGrn;
    private WhGoodsReceiptNoteDetailEntity mockDetail;
    private InvAssignment mockAssignment;
    private InvAssignmentProduct mockAssignmentProduct;
    private WordDTO mockWordDTO;
    private ListContractProductsDTO mockContractProductDTO;

    private static class TestWordDTO implements WordDTO {
        private final String commodityCodeL2;
        private final BigDecimal unitPrice;
        private final Long quantityDelivered;

        public TestWordDTO(String commodityCodeL2, BigDecimal unitPrice, Long quantityDelivered) {
            this.commodityCodeL2 = commodityCodeL2;
            this.unitPrice = unitPrice;
            this.quantityDelivered = quantityDelivered;
        }

        @Override
        public String getCommodityCodeL2() {
            return commodityCodeL2;
        }

        @Override
        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        @Override
        public Long getQuantityDelivered() {
            return quantityDelivered;
        }
    }

    @BeforeEach
    void setUp() {
        mockGrn = new WhGoodsReceiptNoteEntity();
        mockGrn.setGoodsReceiptNoteId(1);
        mockGrn.setCode("GRN001");
        mockGrn.setContractNo("CONTRACT001");
        mockGrn.setContractId(100);
        mockGrn.setWarehouseId(1);

        mockDetail = new WhGoodsReceiptNoteDetailEntity();
        mockDetail.setGoodsReceiptNoteId(1);
        mockDetail.setAssignmentId(100);

        mockAssignment = new InvAssignment();
        mockAssignment.setAssignmentId(100L);
        mockAssignment.setContractNo("CONTRACT001");
        mockAssignment.setSignDtg(LocalDate.from(LocalDateTime.now()));

        mockAssignmentProduct = new InvAssignmentProduct();
        mockAssignmentProduct.setCommodityCodeL2("CODE001");
        mockAssignmentProduct.setCommodityNameL2("Product Name");
        mockAssignmentProduct.setUnitPrice(BigDecimal.valueOf(1000));
        mockAssignmentProduct.setQuantityImported(10L);
        mockAssignmentProduct.setTotalAmount(10000L);
        mockAssignmentProduct.setSupplierName("Supplier Name");

        mockWordDTO = new TestWordDTO("CODE001", BigDecimal.valueOf(1000), 5L);

        mockContractProductDTO = new ListContractProductsDTO();
        mockContractProductDTO.setCommodityCode("CODE001");
        mockContractProductDTO.setQuantity(BigDecimal.valueOf(20));
        mockContractProductDTO.setUnitPriceWithoutVAT(BigDecimal.valueOf(1000));
        mockContractProductDTO.setCreatedDTG(LocalDateTime.now());
    }

    @Test
    void generateTemplates_Success() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;
        ContractProductDTO contractProductDTO = new ContractProductDTO();
        contractProductDTO.setContractProducts(Arrays.asList(mockContractProductDTO));

        Mockito.when(goodsReceiptNoteRepository.findById(goodsReceiptNoteId))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Arrays.asList(mockAssignment));

        Mockito.when(goodsReceiptNoteFilterService.getInvAssignmentProduct(ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(Arrays.asList(mockAssignmentProduct));

        Mockito.when(goodsReceiptNoteRepository.findQuantityDelivered(
                        ArgumentMatchers.anyString(), ArgumentMatchers.anyInt()))
                .thenReturn(Arrays.asList(mockWordDTO));

        try (MockedStatic<RestClientUtils> restClientUtilsMock = Mockito.mockStatic(RestClientUtils.class)) {
            restClientUtilsMock.when(() -> RestClientUtils.getData(ArgumentMatchers.any()))
                    .thenReturn(contractProductDTO);

            Mockito.when(docx2PdfService.convertToPdf(ArgumentMatchers.any(ByteArrayInputStream.class)))
                    .thenReturn(new byte[]{1, 2, 3});

            // When
            Resource result = templateService.generateTemplates(goodsReceiptNoteId);

            // Then
            Assertions.assertNotNull(result);
            Assertions.assertTrue(result instanceof ByteArrayResource);

            // Verify file saves
            ArgumentCaptor<AttachmentRequest> attachmentCaptor = ArgumentCaptor.forClass(AttachmentRequest.class);
            Mockito.verify(fileSevices, Mockito.atLeast(2)).saveAttachment(
                    ArgumentMatchers.anyString(),
                    ArgumentMatchers.isNull(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.eq(Status.SYSTEM_FILE),
                    attachmentCaptor.capture());
        }
    }

    @Test
    void generateTemplates_GoodsReceiptNoteNotFound() {
        Integer goodsReceiptNoteId = 999;

        Mockito.when(goodsReceiptNoteRepository.findById(goodsReceiptNoteId))
                .thenReturn(Optional.empty());

        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> templateService.generateTemplates(goodsReceiptNoteId));
    }

    @Test
    void generateTemplates_PamsContractClientError() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;

        Mockito.when(goodsReceiptNoteRepository.findById(goodsReceiptNoteId))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Arrays.asList(mockAssignment));

        Mockito.when(goodsReceiptNoteFilterService.getInvAssignmentProduct(ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(Arrays.asList(mockAssignmentProduct));

        Mockito.when(goodsReceiptNoteRepository.findQuantityDelivered(
                        ArgumentMatchers.anyString(), ArgumentMatchers.anyInt()))
                .thenReturn(Arrays.asList(mockWordDTO));

        try (MockedStatic<RestClientUtils> restClientUtilsMock = Mockito.mockStatic(RestClientUtils.class)) {
            restClientUtilsMock.when(() -> RestClientUtils.getData(ArgumentMatchers.any()))
                    .thenThrow(new RuntimeException("PAMS Connection Error"));

            // When & Then
            ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                    () -> templateService.generateTemplates(goodsReceiptNoteId));
        }
    }

    @Test
    void generateTemplates_EmptyContractProducts() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;
        ContractProductDTO contractProductDTO = new ContractProductDTO();
        contractProductDTO.setContractProducts(Collections.emptyList());

        Mockito.when(goodsReceiptNoteRepository.findById(goodsReceiptNoteId))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Arrays.asList(mockAssignment));

        Mockito.when(goodsReceiptNoteFilterService.getInvAssignmentProduct(ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(Arrays.asList(mockAssignmentProduct));

        Mockito.when(goodsReceiptNoteRepository.findQuantityDelivered(
                        ArgumentMatchers.anyString(), ArgumentMatchers.anyInt()))
                .thenReturn(Arrays.asList(mockWordDTO));

        try (MockedStatic<RestClientUtils> restClientUtilsMock = Mockito.mockStatic(RestClientUtils.class)) {
            restClientUtilsMock.when(() -> RestClientUtils.getData(ArgumentMatchers.any()))
                    .thenReturn(contractProductDTO);

            Mockito.when(docx2PdfService.convertToPdf(ArgumentMatchers.any(ByteArrayInputStream.class)))
                    .thenReturn(new byte[]{1, 2, 3});

            // When
            Resource result = templateService.generateTemplates(goodsReceiptNoteId);

            // Then
            Assertions.assertNotNull(result);
            Assertions.assertTrue(result instanceof ByteArrayResource);
        }
    }

    @Test
    void generateTemplates_PdfConversionException() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;
        ContractProductDTO contractProductDTO = new ContractProductDTO();
        contractProductDTO.setContractProducts(Arrays.asList(mockContractProductDTO));

        Mockito.when(goodsReceiptNoteRepository.findById(goodsReceiptNoteId))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Arrays.asList(mockAssignment));

        Mockito.when(goodsReceiptNoteFilterService.getInvAssignmentProduct(ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(Arrays.asList(mockAssignmentProduct));

        Mockito.when(goodsReceiptNoteRepository.findQuantityDelivered(
                        ArgumentMatchers.anyString(), ArgumentMatchers.anyInt()))
                .thenReturn(Arrays.asList(mockWordDTO));

        try (MockedStatic<RestClientUtils> restClientUtilsMock = Mockito.mockStatic(RestClientUtils.class)) {
            restClientUtilsMock.when(() -> RestClientUtils.getData(ArgumentMatchers.any()))
                    .thenReturn(contractProductDTO);

            Mockito.when(docx2PdfService.convertToPdf(ArgumentMatchers.any(ByteArrayInputStream.class)))
                    .thenThrow(new IOException("PDF conversion failed"));

            // When & Then
            ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                    () -> templateService.generateTemplates(goodsReceiptNoteId));

            Assertions.assertEquals(I18n.TEMPLATE_GENERATION_ERROR, exception.getMessage());
        }
    }

    @Test
    void generateTemplates_WordGenerationException() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;

        Mockito.when(goodsReceiptNoteRepository.findById(goodsReceiptNoteId))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Arrays.asList(mockAssignment));

        Mockito.when(goodsReceiptNoteFilterService.getInvAssignmentProduct(ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenThrow(new RuntimeException("Word generation error"));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> templateService.generateTemplates(goodsReceiptNoteId));

        Assertions.assertEquals(I18n.TEMPLATE_GENERATION_ERROR, exception.getMessage());
    }

    @Test
    void getAssignmentIdsByGoodsReceiptNoteId_Success() {
        // Given
        Integer goodsReceiptNoteId = 1;

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Arrays.asList(mockAssignment));

        // When
        ExcelDTO result = templateService.getAssignmentIdsByGoodsReceiptNoteId(goodsReceiptNoteId);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(100, result.getDetailAssignmentId());
        Assertions.assertArrayEquals(new Long[]{100L}, result.getAssignmentIds());
        Assertions.assertEquals("CONTRACT001", result.getContractNo());
        Assertions.assertNotNull(result.getSignDtg());

        Mockito.verify(goodsReceiptNoteDetailRepository).findByGoodsReceiptNoteId(goodsReceiptNoteId);
        Mockito.verify(goodsReceiptNoteRepository).findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0);
        Mockito.verify(invAssignmentRepository).findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(100L, 0, "GRN001");
    }

    @Test
    void getAssignmentIdsByGoodsReceiptNoteId_NoDetails() {
        // Given
        Integer goodsReceiptNoteId = 1;

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Collections.emptyList());

        // When & Then
        RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
                () -> templateService.getAssignmentIdsByGoodsReceiptNoteId(goodsReceiptNoteId));

        Assertions.assertEquals("Không tìm thấy chi tiết phiếu nhập kho", exception.getMessage());
    }

    @Test
    void getAssignmentIdsByGoodsReceiptNoteId_NullAssignmentId() {
        // Given
        Integer goodsReceiptNoteId = 1;
        WhGoodsReceiptNoteDetailEntity detailWithNull = new WhGoodsReceiptNoteDetailEntity();
        detailWithNull.setGoodsReceiptNoteId(1);
        detailWithNull.setAssignmentId(null);

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(detailWithNull));

        // When & Then
        RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
                () -> templateService.getAssignmentIdsByGoodsReceiptNoteId(goodsReceiptNoteId));

        Assertions.assertEquals("assignmentID trong chi tiết là null", exception.getMessage());
    }

    @Test
    void getAssignmentIdsByGoodsReceiptNoteId_GoodsReceiptNoteNotFound() {
        // Given
        Integer goodsReceiptNoteId = 1;

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
                () -> templateService.getAssignmentIdsByGoodsReceiptNoteId(goodsReceiptNoteId));

        Assertions.assertEquals("Không tìm thấy phiếu nhập kho", exception.getMessage());
    }

    @Test
    void getAssignmentIdsByGoodsReceiptNoteId_NoAssignments() {
        // Given
        Integer goodsReceiptNoteId = 1;

        Mockito.when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(Arrays.asList(mockDetail));

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0))
                .thenReturn(Optional.of(mockGrn));

        Mockito.when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                        ArgumentMatchers.eq(100L), ArgumentMatchers.eq(0), ArgumentMatchers.eq("GRN001")))
                .thenReturn(Collections.emptyList());

        // When & Then
        RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
                () -> templateService.getAssignmentIdsByGoodsReceiptNoteId(goodsReceiptNoteId));

        Assertions.assertEquals("Không tìm thấy assignment", exception.getMessage());
    }

    @Test
    void generateRequestForm_Success() throws Exception {
        // Given
        ExcelDTO excelDTO = new ExcelDTO();
        excelDTO.setContractNo("CONTRACT001");
        excelDTO.setSignDtg(LocalDate.now());

        // When
        byte[] result = templateService.generateRequestForm(mockGrn, Arrays.asList(mockAssignmentProduct), excelDTO);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.length > 0);
    }

    @Test
    void generateRequestForm_EmptyProducts() throws Exception {
        // Given
        ExcelDTO excelDTO = new ExcelDTO();
        excelDTO.setContractNo("CONTRACT001");
        excelDTO.setSignDtg(LocalDate.now());

        // When
        byte[] result = templateService.generateRequestForm(mockGrn, Collections.emptyList(), excelDTO);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.length > 0);
    }

    @Test
    void generateWordForm_Success() throws Exception {
        // Given
        ExcelDTO excelDTO = new ExcelDTO();
        excelDTO.setContractNo("CONTRACT001");

        List<WordDTO> wordDTOs = Arrays.asList(mockWordDTO);
        List<ListContractProductsDTO> contractProducts = Arrays.asList(mockContractProductDTO);

        // When
        byte[] result = templateService.generateWordForm(mockGrn, Arrays.asList(mockAssignmentProduct),
                excelDTO, wordDTOs, contractProducts);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.length > 0);
    }

    @Test
    void generateWordForm_EmptyProducts() throws Exception {
        // Given
        ExcelDTO excelDTO = new ExcelDTO();
        excelDTO.setContractNo("CONTRACT001");

        List<WordDTO> wordDTOs = Arrays.asList(mockWordDTO);
        List<ListContractProductsDTO> contractProducts = Arrays.asList(mockContractProductDTO);

        // When
        byte[] result = templateService.generateWordForm(mockGrn, Collections.emptyList(),
                excelDTO, wordDTOs, contractProducts);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.length > 0);
    }

    @Test
    void testFormatBigDecimalThroughWordForm() throws Exception {
        // Given
        ExcelDTO excelDTO = new ExcelDTO();
        excelDTO.setContractNo("CONTRACT001");

        List<WordDTO> wordDTOs = Arrays.asList(mockWordDTO);
        List<ListContractProductsDTO> contractProducts = Arrays.asList(mockContractProductDTO);

        // Tạo product với các giá trị BigDecimal khác nhau để test format
        InvAssignmentProduct productWithDecimal = new InvAssignmentProduct();
        productWithDecimal.setCommodityCodeL2("CODE002");
        productWithDecimal.setCommodityNameL2("Product with Decimal");
        productWithDecimal.setUnitPrice(BigDecimal.valueOf(1234.56));
        productWithDecimal.setQuantityImported(5L);
        productWithDecimal.setTotalAmount(6172L);
        productWithDecimal.setSupplierName("Supplier");

        // When
        byte[] result = templateService.generateWordForm(mockGrn, Arrays.asList(productWithDecimal),
                excelDTO, wordDTOs, contractProducts);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.length > 0);
    }

    @Test
    void testSaveFile() throws Exception {
        // Given
        String fileName = "test.docx";
        String contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        byte[] content = new byte[]{1, 2, 3};
        long refId = 1L;
        String code = "GRN001";

        // When
        invokePrivateSaveFile(fileName, contentType, content, refId, code);

        // Then
        ArgumentCaptor<AttachmentRequest> attachmentCaptor = ArgumentCaptor.forClass(AttachmentRequest.class);
        Mockito.verify(fileSevices).saveAttachment(
                ArgumentMatchers.eq(code),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.anyLong(),
                ArgumentMatchers.eq(Status.SYSTEM_FILE),
                attachmentCaptor.capture());

        AttachmentRequest capturedRequest = attachmentCaptor.getValue();
        Assertions.assertNotNull(capturedRequest);
        Assertions.assertEquals(refId, capturedRequest.getRefId());
    }

    @Test
    void testSaveFilePdf() throws Exception {
        // Given
        String fileName = "test.pdf";
        String contentType = "application/pdf";
        byte[] content = new byte[]{1, 2, 3};
        long refId = 1L;
        String code = "GRN001";

        // When
        invokePrivateSaveFilePdf(fileName, contentType, content, refId, code);

        // Then
        ArgumentCaptor<AttachmentRequest> attachmentCaptor = ArgumentCaptor.forClass(AttachmentRequest.class);
        Mockito.verify(fileSevices).saveAttachment(
                ArgumentMatchers.eq(code),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.anyLong(),
                ArgumentMatchers.eq(Status.SYSTEM_FILE),
                attachmentCaptor.capture());

        AttachmentRequest capturedRequest = attachmentCaptor.getValue();
        Assertions.assertNotNull(capturedRequest);
        Assertions.assertEquals(refId, capturedRequest.getRefId());
    }

    @Test
    void testReplacePlaceholderInParagraph() throws Exception {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run1 = paragraph.createRun();
        run1.setText("Hello {name}");
        XWPFRun run2 = paragraph.createRun();
        run2.setText(", welcome!");

        // When
        invokePrivateReplacePlaceholderInParagraph(paragraph, "{name}", "John");

        // Then
        String resultText = paragraph.getText();
        Assertions.assertEquals("Hello John, welcome!", resultText);
    }

    @Test
    void testReplacePlaceholderInParagraph_NoPlaceholder() throws Exception {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("Hello World");

        // When
        invokePrivateReplacePlaceholderInParagraph(paragraph, "{name}", "John");

        // Then
        String resultText = paragraph.getText();
        Assertions.assertEquals("Hello World", resultText);
    }

    @Test
    void testReplacePlaceholderInParagraph_EmptyRuns() throws Exception {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();

        // When
        invokePrivateReplacePlaceholderInParagraph(paragraph, "{name}", "John");

        // Then
        // Should not throw exception
        Assertions.assertTrue(paragraph.getText().isEmpty());
    }

    @Test
    void testReplacePlaceholderInParagraph_NullText() throws Exception {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(null);

        // When
        invokePrivateReplacePlaceholderInParagraph(paragraph, "{name}", "John");

        // Then
        // Should not throw exception
        Assertions.assertTrue(paragraph.getText().isEmpty());
    }

    @Test
    void testSetCellAlignment() throws Exception {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFTable table = document.createTable(1, 1);
        XWPFTableCell cell = table.getRow(0).getCell(0);
        XWPFParagraph paragraph = cell.addParagraph();

        // When
        invokePrivateSetCellAlignment(cell, ParagraphAlignment.CENTER);

        // Then
        Assertions.assertEquals(ParagraphAlignment.CENTER, paragraph.getAlignment());
    }

    @Test
    void testFormatBigDecimal() throws Exception {
        // Test với số nguyên
        BigDecimal integerValue = BigDecimal.valueOf(1000);
        String result1 = invokePrivateFormatBigDecimal(integerValue);
        Assertions.assertEquals("1,000", result1);

        // Test với số thập phân
        BigDecimal decimalValue = BigDecimal.valueOf(1234.56);
        String result2 = invokePrivateFormatBigDecimal(decimalValue);
        Assertions.assertEquals("1,234.56", result2);

        // Test với null
        String result3 = invokePrivateFormatBigDecimal(null);
        Assertions.assertEquals("0", result3);

        // Test với số 0
        BigDecimal zero = BigDecimal.ZERO;
        String result4 = invokePrivateFormatBigDecimal(zero);
        Assertions.assertEquals("0", result4);
    }

    // Helper methods để gọi các private method thông qua reflection
    private void invokePrivateSaveFile(String fileName, String contentType, byte[] content, long refId, String code) throws Exception {
        Method method = TemplateServiceImpl.class.getDeclaredMethod("saveFile", String.class, String.class, byte[].class, long.class, String.class);
        method.setAccessible(true);
        method.invoke(templateService, fileName, contentType, content, refId, code);
    }

    private void invokePrivateSaveFilePdf(String fileName, String contentType, byte[] content, long refId, String code) throws Exception {
        Method method = TemplateServiceImpl.class.getDeclaredMethod("saveFilePdf", String.class, String.class, byte[].class, long.class, String.class);
        method.setAccessible(true);
        method.invoke(templateService, fileName, contentType, content, refId, code);
    }

    private void invokePrivateReplacePlaceholderInParagraph(XWPFParagraph paragraph, String placeholder, String value) throws Exception {
        Method method = TemplateServiceImpl.class.getDeclaredMethod("replacePlaceholderInParagraph", XWPFParagraph.class, String.class, String.class);
        method.setAccessible(true);
        method.invoke(templateService, paragraph, placeholder, value);
    }

    private void invokePrivateSetCellAlignment(XWPFTableCell cell, ParagraphAlignment alignment) throws Exception {
        Method method = TemplateServiceImpl.class.getDeclaredMethod("setCellAlignment", XWPFTableCell.class, ParagraphAlignment.class);
        method.setAccessible(true);
        method.invoke(templateService, cell, alignment);
    }

    private String invokePrivateFormatBigDecimal(BigDecimal number) throws Exception {
        Method method = TemplateServiceImpl.class.getDeclaredMethod("formatBigDecimal", BigDecimal.class);
        method.setAccessible(true);
        return (String) method.invoke(templateService, number);
    }
}