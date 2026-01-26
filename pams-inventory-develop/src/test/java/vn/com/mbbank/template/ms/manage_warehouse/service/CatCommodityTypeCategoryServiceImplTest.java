package vn.com.mbbank.template.ms.manage_warehouse.service;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.manage_warehouse.entity.CatCommodityTypeCategory;
import com.smart.manage_warehouse.entity.CatCommon;
import com.smart.manage_warehouse.model.dto.*;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.manage_warehouse.repository.CatCommodityTypeCategoryRepository;
import com.smart.manage_warehouse.repository.CatCommonRepository;
import com.smart.manage_warehouse.service.impl.CatCommodityTypeCategoryServiceImpl;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.services.AttachmentService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatCommodityTypeCategoryServiceImplTest {

    @InjectMocks
    private CatCommodityTypeCategoryServiceImpl catCommodityTypeCategoryService;

    @Mock
    private CatCommodityTypeCategoryRepository catCommodityTypeCategoryRepository;

    @Mock
    private CatCommonRepository catCommonRepository;

    @Mock
    private PamsInventoryCommonClient pamsInventoryCommonClient;

    @Mock
    private AttachmentService attachmentService;

    @Mock
    private MultipartFile multipartFile;

    private CatCommodityTypeCategory category;
    private CatCommodityTypeCategoryDTO categoryDTO;
    private CatCommodityTypeCategoryListDTO categoryListDTO;

    @BeforeEach
    void setUp() {
        category = new CatCommodityTypeCategory();
        category.setCommodityTypeCategoryId(1);
        category.setCode("CODE001");
        category.setName("Test Category");
        category.setLevel(3);
        category.setStatus(Status.WAITING_APPROVAL);
        category.setApprovalStatus(ApprovalStatus.PENDING);
        category.setDeleted(0);

        categoryDTO = new CatCommodityTypeCategoryDTO();
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setCode("CODE001");
        categoryDTO.setNameLevel3("Test Category");
        categoryDTO.setCodeLevel2("PARENT001");

        categoryListDTO = new CatCommodityTypeCategoryListDTO();
        categoryListDTO.setCommodityTypeCategoryId(1);
        categoryListDTO.setCode("CODE001");
        categoryListDTO.setNameLevel3("Test Category");
        categoryListDTO.setParentID(2);
    }

    // Helper method để tạo ResponseData thành công
    private <T> ResponseData<T> createSuccessResponse(T data) {
        ResponseData<T> response = new ResponseData<>();
        response.setData(data);
        return response;
    }

    @Test
    void search_Success() {
        // Given
        CatCommodityTypeCategorySearchRequest filter = new CatCommodityTypeCategorySearchRequest();
        filter.setNameLevel2("Test");
        Pageable pageable = PageRequest.of(0, 10);

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");
        apiResponse.setCode("PARENT001");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content, pageable, content.size());

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparentV2(eq(filter), any(), eq(pageable)))
                .thenReturn(page);

        // When
        Page<CatCommodityTypeCategoryListDTO> result = catCommodityTypeCategoryService.search(filter, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(pamsInventoryCommonClient).getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class));
        verify(catCommodityTypeCategoryRepository).findLevel3WithParentAndGrandparentV2(eq(filter), any(), eq(pageable));
    }

    @Test
    void search_WithEmptyParentList() {
        // Given
        CatCommodityTypeCategorySearchRequest filter = new CatCommodityTypeCategorySearchRequest();
        filter.setNameLevel2(null);
        Pageable pageable = PageRequest.of(0, 10);

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content, pageable, content.size());

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparentV2(eq(filter), eq(null), eq(pageable)))
                .thenReturn(page);

        // When
        Page<CatCommodityTypeCategoryListDTO> result = catCommodityTypeCategoryService.search(filter, pageable);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).findLevel3WithParentAndGrandparentV2(eq(filter), eq(null), eq(pageable));
    }

    @Test
    void search_WithEmptyApiResponse() {
        // Given
        CatCommodityTypeCategorySearchRequest filter = new CatCommodityTypeCategorySearchRequest();
        filter.setNameLevel2("Test");
        Pageable pageable = PageRequest.of(0, 10);

        List<CatCommodityTypeCategoryAPI> apiList = Collections.emptyList();
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content, pageable, content.size());

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparentV2(eq(filter), any(), eq(pageable)))
                .thenReturn(page);

        // When
        Page<CatCommodityTypeCategoryListDTO> result = catCommodityTypeCategoryService.search(filter, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void search_ThrowsException() {
        // Given
        CatCommodityTypeCategorySearchRequest filter = new CatCommodityTypeCategorySearchRequest();
        Pageable pageable = PageRequest.of(0, 10);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("Connection error"));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.search(filter, pageable);
        });
    }

    @Test
    void exportExcel_Success() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(eq(request), any(Pageable.class)))
                .thenReturn(page);

        // When
        byte[] result = catCommodityTypeCategoryService.exportExcel(request);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void exportExcel_WithPamsConnectionError() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("Connection error"));

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content);

        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(eq(request), any(Pageable.class)))
                .thenReturn(page);

        // When
        byte[] result = catCommodityTypeCategoryService.exportExcel(request);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void getDetailById_Success() {
        // Given
        Integer id = 1;
        CatCommodityTypeCategoryDTO detailDTO = new CatCommodityTypeCategoryDTO();
        detailDTO.setCommodityTypeCategoryId(1);
        detailDTO.setParentID(2);

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setCode("PARENT001");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        Page<AttachmentDTO> attachmentPage = Page.empty();

        when(catCommodityTypeCategoryRepository.findDetailById(id)).thenReturn(Optional.of(detailDTO));
        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(attachmentService.getAttachmentByRefId(anyInt(), eq(id), anyInt(), anyInt())).thenReturn(attachmentPage);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.getDetailById(id);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getCommodityTypeCategoryId());
        verify(catCommodityTypeCategoryRepository).findDetailById(id);
        verify(pamsInventoryCommonClient).getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class));
    }

    @Test
    void getDetailById_NotFound() {
        // Given
        Integer id = 999;
        when(catCommodityTypeCategoryRepository.findDetailById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.getDetailById(id);
        });
    }

    @Test
    void getDetailById_WithNullParentID() {
        // Given
        Integer id = 1;
        CatCommodityTypeCategoryDTO detailDTO = new CatCommodityTypeCategoryDTO();
        detailDTO.setCommodityTypeCategoryId(1);
        detailDTO.setParentID(null); // ParentID là null

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setCode("PARENT001");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        Page<AttachmentDTO> attachmentPage = Page.empty();

        when(catCommodityTypeCategoryRepository.findDetailById(id)).thenReturn(Optional.of(detailDTO));
        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(attachmentService.getAttachmentByRefId(anyInt(), eq(id), anyInt(), anyInt())).thenReturn(attachmentPage);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.getDetailById(id);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getCommodityTypeCategoryId());
        // Không tìm thấy parent nên không set codeLevel2
    }

    @Test
    void save_CreateNew_Success() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(null);
        categoryDTO.setCode("NEWCODE");
        categoryDTO.setLevel2CardHintCode("HINT001");
        categoryDTO.setCodeLevel2("PARENT001");

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).save(any(CatCommodityTypeCategory.class));
    }

    @Test
    void save_Update_Success() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setApprovalStatus(ApprovalStatus.APPROVED);

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(category));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).save(any(CatCommodityTypeCategory.class));
    }

    @Test
    void save_UpdateWithRejectedStatus() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setApprovalStatus(ApprovalStatus.REJECTED);

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(category));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
    }

    @Test
    void save_UpdateWithSuspend() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setIsSuspend(true);

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(category));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
    }

    @Test
    void save_CreateNew_DuplicateCode() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(null);
        categoryDTO.setCode("EXISTING_CODE");

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Arrays.asList(category));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void save_Update_DuplicateCode() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setCode("DIFFERENT_CODE");

        CatCommodityTypeCategory existingCategory = new CatCommodityTypeCategory();
        existingCategory.setCommodityTypeCategoryId(1);
        existingCategory.setCode("ORIGINAL_CODE");

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(existingCategory));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Arrays.asList(category)); // Code đã tồn tại

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void save_ValidationFailed_EmptyCode() {
        // Given
        categoryDTO.setCode("");

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void save_ValidationFailed_CodeTooLong() {
        // Given
        categoryDTO.setCode("A".repeat(31)); // 31 ký tự

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void save_ValidationFailed_EmptyNameLevel3() {
        // Given
        categoryDTO.setCode("VALID_CODE");
        categoryDTO.setNameLevel3("");

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void save_ValidationFailed_EmptyCodeLevel2() {
        // Given
        categoryDTO.setCode("VALID_CODE");
        categoryDTO.setNameLevel3("Valid Name");
        categoryDTO.setCodeLevel2("");

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void getNamesByLevel_Success() {
        // Given
        Integer level = 3;
        List<String> names = Arrays.asList("Name1", "Name2");
        when(catCommodityTypeCategoryRepository.findNamesByLevel(level)).thenReturn(names);

        // When
        List<String> result = catCommodityTypeCategoryService.getNamesByLevel(level);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(catCommodityTypeCategoryRepository).findNamesByLevel(level);
    }

    @Test
    void getNamesByLevel_EmptyResult() {
        // Given
        Integer level = 3;
        when(catCommodityTypeCategoryRepository.findNamesByLevel(level)).thenReturn(Collections.emptyList());

        // When
        List<String> result = catCommodityTypeCategoryService.getNamesByLevel(level);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void delete_Success() {
        // Given
        Integer id = 1;
        category.setApprovalStatus(ApprovalStatus.PENDING);
        category.setStatus(Status.WAITING_APPROVAL);

        when(catCommodityTypeCategoryRepository.findById(id)).thenReturn(Optional.of(category));

        // When
        Boolean result = catCommodityTypeCategoryService.delete(id);

        // Then
        assertTrue(result);
        assertEquals(1, category.getDeleted());
        verify(catCommodityTypeCategoryRepository).save(category);
    }

    @Test
    void delete_AlreadyDeleted() {
        // Given
        Integer id = 1;
        category.setDeleted(1);

        when(catCommodityTypeCategoryRepository.findById(id)).thenReturn(Optional.of(category));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.delete(id);
        });
    }

    @Test
    void delete_InvalidStatus() {
        // Given
        Integer id = 1;
        category.setApprovalStatus(ApprovalStatus.APPROVED);
        category.setStatus(Status.IS_ACTIVE);

        when(catCommodityTypeCategoryRepository.findById(id)).thenReturn(Optional.of(category));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.delete(id);
        });
    }

    @Test
    void delete_NotFound() {
        // Given
        Integer id = 999;
        when(catCommodityTypeCategoryRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.delete(id);
        });
    }

    @Test
    void getDetailById_WithAttachments() {
        // Given
        Integer id = 1;
        CatCommodityTypeCategoryDTO detailDTO = new CatCommodityTypeCategoryDTO();
        detailDTO.setCommodityTypeCategoryId(1);
        detailDTO.setParentID(2);

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setCode("PARENT001");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        AttachmentDTO attachment = new AttachmentDTO();
        attachment.setAttachmentId(1);
        attachment.setFileName("test.pdf");
        attachment.setCreatedBy("user");
        Page<AttachmentDTO> attachmentPage = new PageImpl<>(Arrays.asList(attachment));

        when(catCommodityTypeCategoryRepository.findDetailById(id)).thenReturn(Optional.of(detailDTO));
        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(attachmentService.getAttachmentByRefId(anyInt(), eq(id), anyInt(), anyInt())).thenReturn(attachmentPage);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.getDetailById(id);

        // Then
        assertNotNull(result);
        assertNotNull(result.getListFiles());
        assertEquals(1, result.getListFiles().size());
    }

    @Test
    void exportExcel_ThrowsException() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(eq(request), any(Pageable.class)))
                .thenReturn(page);

        // Mock để throw exception khi workbook.write được gọi
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(() -> System.setProperty(anyString(), anyString()))
                    .thenAnswer(invocation -> {
                        throw new RuntimeException("Test exception during export");
                    });

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.exportExcel(request);
            });
        }
    }

    @Test
    void getCellValueAsString_WithDifferentCellTypes() throws Exception {
        // Sử dụng reflection để test private method
        Method method = CatCommodityTypeCategoryServiceImpl.class.getDeclaredMethod("getCellValueAsString", Cell.class);
        method.setAccessible(true);

        // Test với cell null
        String result = (String) method.invoke(catCommodityTypeCategoryService, (Cell) null);
        assertNull(result);

        // Test với STRING cell type
        Cell stringCell = mock(Cell.class);
        when(stringCell.getCellType()).thenReturn(CellType.STRING);
        when(stringCell.getStringCellValue()).thenReturn("  test value  ");
        result = (String) method.invoke(catCommodityTypeCategoryService, stringCell);
        assertEquals("test value", result);

        // Test với NUMERIC cell type
        Cell numericCell = mock(Cell.class);
        when(numericCell.getCellType()).thenReturn(CellType.NUMERIC);
        when(numericCell.getNumericCellValue()).thenReturn(123.45);
        result = (String) method.invoke(catCommodityTypeCategoryService, numericCell);
        assertEquals("123", result);

        // Test với BOOLEAN cell type
        Cell booleanCell = mock(Cell.class);
        when(booleanCell.getCellType()).thenReturn(CellType.BOOLEAN);
        when(booleanCell.getBooleanCellValue()).thenReturn(true);
        result = (String) method.invoke(catCommodityTypeCategoryService, booleanCell);
        assertEquals("true", result);

        // Test với default cell type (FORMULA, BLANK, etc.)
        Cell defaultCell = mock(Cell.class);
        when(defaultCell.getCellType()).thenReturn(CellType.FORMULA);
        result = (String) method.invoke(catCommodityTypeCategoryService, defaultCell);
        assertNull(result);
    }

    @Test
    void exportExcel_ThrowsExceptionInWorkbookWrite() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(eq(request), any(Pageable.class)))
                .thenReturn(page);

        // Mock để throw exception khi workbook.write được gọi
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(() -> System.setProperty(anyString(), anyString()))
                    .thenAnswer(invocation -> {
                        throw new RuntimeException("Test exception during export");
                    });

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.exportExcel(request);
            });
        }
    }

    @Test
    void importExcel_EmptyFile() throws IOException {
        // Given
        when(multipartFile.getInputStream()).thenThrow(new IOException("Empty file"));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void importExcel_NoSheet() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        when(workbook.getSheetAt(0)).thenReturn(null);

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void importExcel_NoHeader() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(null);

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void importExcel_InsufficientColumns() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(headerRow.getLastCellNum()).thenReturn((short) 10); // Less than expected 16

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void importExcel_PamsConnectionError() throws Exception {
        // Given
        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));

        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();
        request.setType(1);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("PAMS connection error"));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void importExcel_EmptyPamsResponse() throws Exception {
        // Given
        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));

        List<CatCommodityTypeCategoryAPI> emptyList = Collections.emptyList();
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(emptyList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void importExcel_DuplicateCodeInDatabase() throws Exception {

        // Mock duplicate code check
        List<CatCommodityTypeCategory> duplicateList = Arrays.asList(category);
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(duplicateList);

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void importExcel_ValidationErrors() throws Exception {
        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        // Mock empty code to trigger validation error
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void importExcel_SaveToDatabaseError() throws Exception {
        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());

        // Mock repository to throw exception when saving
        when(catCommodityTypeCategoryRepository.saveAll(anyList()))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    private void setupValidExcelImport() throws Exception {
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow);
        when(sheet.getLastRowNum()).thenReturn(1);

        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock cells with valid data
        Cell[] cells = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells[i] = mock(Cell.class);
            when(dataRow.getCell(i)).thenReturn(cells[i]);
        }

        // Setup valid cell values
        when(cells[0].getCellType()).thenReturn(CellType.STRING);
        when(cells[0].getStringCellValue()).thenReturn("CODE001");

        when(cells[1].getCellType()).thenReturn(CellType.STRING);
        when(cells[1].getStringCellValue()).thenReturn("Test Category");

        // ... setup other cells similarly

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);
        }
    }

    @Test
    void search_WithEmptyNameLevel2String() {
        // Given
        CatCommodityTypeCategorySearchRequest filter = new CatCommodityTypeCategorySearchRequest();
        filter.setNameLevel2("   "); // Chuỗi chỉ có khoảng trắng
        Pageable pageable = PageRequest.of(0, 10);

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content, pageable, content.size());

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparentV2(eq(filter), eq(null), eq(pageable)))
                .thenReturn(page);

        // When
        Page<CatCommodityTypeCategoryListDTO> result = catCommodityTypeCategoryService.search(filter, pageable);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).findLevel3WithParentAndGrandparentV2(eq(filter), eq(null), eq(pageable));
    }

    @Test
    void exportExcel_WithNullDataInRows() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        CatCommodityTypeCategoryAPI apiResponse = new CatCommodityTypeCategoryAPI();
        apiResponse.setCommodityTypeCategoryID(2);
        apiResponse.setName("Parent Category");

        List<CatCommodityTypeCategoryAPI> apiList = Arrays.asList(apiResponse);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(apiList);

        // Tạo dữ liệu với các giá trị null
        CatCommodityTypeCategoryListDTO itemWithNulls = new CatCommodityTypeCategoryListDTO();
        itemWithNulls.setCommodityTypeCategoryId(1);
        itemWithNulls.setCode(null);
        itemWithNulls.setNameLevel3(null);
        itemWithNulls.setNameCardPortal(null);
        itemWithNulls.setNameLevel2(null);
        itemWithNulls.setCardGroup(null);
        itemWithNulls.setCardIssuer(null);
        itemWithNulls.setProductLine(null);
        itemWithNulls.setCardRank(null);
        itemWithNulls.setDepartment(null);
        itemWithNulls.setStatus(null);
        itemWithNulls.setApprovalStatus(null);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(itemWithNulls);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(eq(request), any(Pageable.class)))
                .thenReturn(page);

        // When
        byte[] result = catCommodityTypeCategoryService.exportExcel(request);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void save_CreateNew_WithAllFields() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(null);
        categoryDTO.setCode("NEWCODE");
        categoryDTO.setNameLevel3("Test Category");
        categoryDTO.setCodeLevel2("PARENT001");
        categoryDTO.setShortCommodityName("Short Name");
        categoryDTO.setLevel2CardHintCode("HINT001");
        categoryDTO.setFeeCode("FEE001");
        categoryDTO.setCardGroup("Card Group");
        categoryDTO.setNameCardPortal("Card Portal");
        categoryDTO.setProductLine("Product Line");
        categoryDTO.setCardIssuer("Card Issuer");
        categoryDTO.setCardRank("Card Rank");
        categoryDTO.setDepartment("Department");
        categoryDTO.setProductTypeTE66("Product Type");
        categoryDTO.setCardRankTE66("Card Rank TE66");
        categoryDTO.setCardBlankTE66("Card Blank");
        categoryDTO.setBlankTypeTE66("Blank Type");

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).save(any(CatCommodityTypeCategory.class));
    }

    @Test
    void save_Update_WithAllFields() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setCode("UPDATED_CODE");
        categoryDTO.setNameLevel3("Updated Category");
        categoryDTO.setCodeLevel2("PARENT001");
        categoryDTO.setShortCommodityName("Updated Short Name");
        categoryDTO.setLevel2CardHintCode("UPDATED_HINT");
        categoryDTO.setFeeCode("UPDATED_FEE");
        categoryDTO.setCardGroup("Updated Card Group");
        categoryDTO.setNameCardPortal("Updated Card Portal");
        categoryDTO.setProductLine("Updated Product Line");
        categoryDTO.setCardIssuer("Updated Card Issuer");
        categoryDTO.setCardRank("Updated Card Rank");
        categoryDTO.setDepartment("Updated Department");
        categoryDTO.setProductTypeTE66("Updated Product Type");
        categoryDTO.setCardRankTE66("Updated Card Rank TE66");
        categoryDTO.setCardBlankTE66("Updated Card Blank");
        categoryDTO.setBlankTypeTE66("Updated Blank Type");
        categoryDTO.setApprovalStatus(ApprovalStatus.APPROVED);

        CatCommodityTypeCategory existingEntity = new CatCommodityTypeCategory();
        existingEntity.setCommodityTypeCategoryId(1);
        existingEntity.setCode("OLD_CODE");
        existingEntity.setLevel2CardHintCode("OLD_HINT");

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(existingEntity));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).save(any(CatCommodityTypeCategory.class));
    }

    @Test
    void importExcel_WithAllEmptyCells() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow);
        when(sheet.getLastRowNum()).thenReturn(1);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock tất cả cells là empty
        Cell[] cells = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells[i] = mock(Cell.class);
            when(dataRow.getCell(i)).thenReturn(cells[i]);
            when(cells[i].getCellType()).thenReturn(CellType.STRING);
            when(cells[i].getStringCellValue()).thenReturn("");
        }

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When - Should not throw exception for completely empty row
            assertDoesNotThrow(() -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }


    @Test
    void save_ValidationFailed_ForPhoiTheCode_MissingFields() {
        // Given - Test với mã PHOI_THE nhưng thiếu các trường bắt buộc
        categoryDTO.setCode("PHOI_THE_001");
        categoryDTO.setNameLevel3("Test Category");
        categoryDTO.setCodeLevel2("PARENT001");
        // Thiếu: shortCommodityName, level2CardHintCode, feeCode, cardGroup

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void save_ValidationFailed_ForPhoiTheCode_FieldTooLong() {
        // Given - Test với mã PHOI_THE nhưng các trường vượt quá độ dài cho phép
        categoryDTO.setCode("PHOI_THE_001");
        categoryDTO.setNameLevel3("Test Category");
        categoryDTO.setCodeLevel2("PARENT001");
        categoryDTO.setShortCommodityName("A".repeat(251)); // Vượt quá 250 ký tự
        categoryDTO.setLevel2CardHintCode("HINT001");
        categoryDTO.setFeeCode("FEE001");
        categoryDTO.setCardGroup("Card Group");

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void importExcel_WithPartialData() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow);
        when(sheet.getLastRowNum()).thenReturn(1);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock cells với dữ liệu một phần
        Cell[] cells = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells[i] = mock(Cell.class);
            when(dataRow.getCell(i)).thenReturn(cells[i]);
            when(cells[i].getCellType()).thenReturn(CellType.STRING);
            when(cells[i].getStringCellValue()).thenReturn("");
        }

        // Chỉ set một số trường có giá trị
        when(cells[0].getStringCellValue()).thenReturn("CODE001");
        when(cells[1].getStringCellValue()).thenReturn("Test Category");
        when(cells[5].getStringCellValue()).thenReturn("PARENT001");

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.saveAll(anyList())).thenReturn(Collections.singletonList(category));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then - Should process the row with partial data
            assertDoesNotThrow(() -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void getCellValueAsString_WithBlankCell() throws Exception {
        // Sử dụng reflection để test private method
        Method method = CatCommodityTypeCategoryServiceImpl.class.getDeclaredMethod("getCellValueAsString", Cell.class);
        method.setAccessible(true);

        // Test với BLANK cell type
        Cell blankCell = mock(Cell.class);
        when(blankCell.getCellType()).thenReturn(CellType.BLANK);

        String result = (String) method.invoke(catCommodityTypeCategoryService, blankCell);

        assertNull(result);
    }

    @Test
    void delete_WithPendingStatus() {
        // Given
        Integer id = 1;
        category.setApprovalStatus(ApprovalStatus.PENDING);
        category.setStatus(Status.WAITING_APPROVAL);

        when(catCommodityTypeCategoryRepository.findById(id)).thenReturn(Optional.of(category));

        // When
        Boolean result = catCommodityTypeCategoryService.delete(id);

        // Then
        assertTrue(result);
        assertEquals(1, category.getDeleted());
        verify(catCommodityTypeCategoryRepository).save(category);
    }

    @Test
    void getNamesByLevel_WithInvalidLevel() {
        // Given
        Integer level = 999; // Level không tồn tại
        when(catCommodityTypeCategoryRepository.findNamesByLevel(level)).thenReturn(Collections.emptyList());

        // When
        List<String> result = catCommodityTypeCategoryService.getNamesByLevel(level);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void save_UpdateWithNullStatus() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setApprovalStatus(null);
        categoryDTO.setIsSuspend(false);

        CatCommodityTypeCategory existingEntity = new CatCommodityTypeCategory();
        existingEntity.setCommodityTypeCategoryId(1);
        existingEntity.setCode("OLD_CODE");
        existingEntity.setLevel2CardHintCode("OLD_HINT");
        existingEntity.setStatus(Status.WAITING_APPROVAL);

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(existingEntity));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        // Status should remain unchanged when approvalStatus is null and isSuspend is false
    }

    @Test
    void exportExcel_WithWorkbookCreationError() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("PAMS error"));

        // Mock để throw exception khi tạo workbook
        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook()).thenThrow(new RuntimeException("Workbook creation failed"));

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.exportExcel(request);
            });
        }
    }

    @Test
    void importExcel_WithIOException() throws Exception {
        // Given
        when(multipartFile.getInputStream()).thenThrow(new IOException("File read error"));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void importExcel_WithEmptyFile() {
        // Given
        when(multipartFile.isEmpty()).thenReturn(true);

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.importExcel(multipartFile);
        });
    }

    @Test
    void save_UpdateWithRejectedStatusAndNullStatus() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setApprovalStatus(ApprovalStatus.REJECTED);

        CatCommodityTypeCategory existingEntity = new CatCommodityTypeCategory();
        existingEntity.setCommodityTypeCategoryId(1);
        existingEntity.setCode("OLD_CODE");
        existingEntity.setLevel2CardHintCode("OLD_HINT");
        existingEntity.setStatus(Status.WAITING_APPROVAL);

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(existingEntity));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        assertNull(category.getStatus()); // Status should be null for REJECTED
        assertEquals(ApprovalStatus.REJECTED, category.getApprovalStatus());
    }

    @Test
    void save_CreateNew_WithAllCatCommonFields() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(null);
        categoryDTO.setCode("NEWCODE");
        categoryDTO.setNameLevel3("Test Category");
        categoryDTO.setCodeLevel2("PARENT001");
        categoryDTO.setCardGroup("Card Group");
        categoryDTO.setCardIssuer("Card Issuer");
        categoryDTO.setProductLine("Product Line");
        categoryDTO.setCardRank("Card Rank");
        categoryDTO.setDepartment("Department");
        categoryDTO.setPersonalizedPrintingLocation("Printing Location");
        categoryDTO.setPersonalizedPrintingMethod("Printing Method");

        // Mock CatCommon responses
        CatCommon cardGroup = new CatCommon();
        cardGroup.setCommonCode("CARD_GROUP_CODE");
        when(catCommonRepository.findByCommonName("Card Group")).thenReturn(Optional.of(cardGroup));

        CatCommon cardIssuer = new CatCommon();
        cardIssuer.setCommonCode("CARD_ISSUER_CODE");
        when(catCommonRepository.findByCommonName("Card Issuer")).thenReturn(Optional.of(cardIssuer));

        CatCommon productLine = new CatCommon();
        productLine.setCommonCode("PRODUCT_LINE_CODE");
        when(catCommonRepository.findByCommonName("Product Line")).thenReturn(Optional.of(productLine));

        CatCommon cardRank = new CatCommon();
        cardRank.setCommonCode("CARD_RANK_CODE");
        when(catCommonRepository.findByCommonName("Card Rank")).thenReturn(Optional.of(cardRank));

        CatCommon department = new CatCommon();
        department.setCommonCode("DEPARTMENT_CODE");
        when(catCommonRepository.findByCommonName("Department")).thenReturn(Optional.of(department));

        CatCommon printingLocation = new CatCommon();
        printingLocation.setCommonCode("PRINTING_LOCATION_CODE");
        when(catCommonRepository.findByCommonName("Printing Location")).thenReturn(Optional.of(printingLocation));

        CatCommon printingMethod = new CatCommon();
        printingMethod.setCommonCode("PRINTING_METHOD_CODE");
        when(catCommonRepository.findByCommonName("Printing Method")).thenReturn(Optional.of(printingMethod));

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        verify(catCommodityTypeCategoryRepository).save(any(CatCommodityTypeCategory.class));
    }

    @Test
    void importExcel_WithDuplicateHintCodeInFile() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow1 = mock(Row.class);
        Row dataRow2 = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow1);
        when(sheet.getRow(2)).thenReturn(dataRow2);
        when(sheet.getLastRowNum()).thenReturn(2);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock cells với duplicate hint code
        Cell[] cells1 = new Cell[16];
        Cell[] cells2 = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells1[i] = mock(Cell.class);
            cells2[i] = mock(Cell.class);
            when(dataRow1.getCell(i)).thenReturn(cells1[i]);
            when(dataRow2.getCell(i)).thenReturn(cells2[i]);
            when(cells1[i].getCellType()).thenReturn(CellType.STRING);
            when(cells2[i].getCellType()).thenReturn(CellType.STRING);
        }

        when(cells1[0].getStringCellValue()).thenReturn("CODE001");
        when(cells1[1].getStringCellValue()).thenReturn("Name 1");
        when(cells1[4].getStringCellValue()).thenReturn("DUPLICATE_HINT");
        when(cells1[5].getStringCellValue()).thenReturn("PARENT001");

        when(cells2[0].getStringCellValue()).thenReturn("CODE002");
        when(cells2[1].getStringCellValue()).thenReturn("Name 2");
        when(cells2[4].getStringCellValue()).thenReturn("DUPLICATE_HINT");
        when(cells2[5].getStringCellValue()).thenReturn("PARENT001");

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then - Should throw exception for duplicate hint code in file
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void getDetailById_WithPamsConnectionError() {
        // Given
        Integer id = 1;
        CatCommodityTypeCategoryDTO detailDTO = new CatCommodityTypeCategoryDTO();
        detailDTO.setCommodityTypeCategoryId(1);
        detailDTO.setParentID(2);

        when(catCommodityTypeCategoryRepository.findDetailById(id)).thenReturn(Optional.of(detailDTO));
        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("PAMS connection error"));

        // When & Then
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.getDetailById(id);
        });
    }

    @Test
    void save_UpdateWithNullCodeLevel2() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setCode("UPDATED_CODE");
        categoryDTO.setCodeLevel2(null); // null codeLevel2

        CatCommodityTypeCategory existingEntity = new CatCommodityTypeCategory();
        existingEntity.setCommodityTypeCategoryId(1);
        existingEntity.setCode("OLD_CODE");

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(existingEntity));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When & Then - Should throw validation exception
        assertThrows(ApplicationException.class, () -> {
            catCommodityTypeCategoryService.save(categoryDTO);
        });
    }

    @Test
    void importExcel_WithSaveAllException() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow);
        when(sheet.getLastRowNum()).thenReturn(1);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock cells với dữ liệu hợp lệ
        Cell[] cells = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells[i] = mock(Cell.class);
            when(dataRow.getCell(i)).thenReturn(cells[i]);
            when(cells[i].getCellType()).thenReturn(CellType.STRING);
        }

        when(cells[0].getStringCellValue()).thenReturn("CODE001");
        when(cells[1].getStringCellValue()).thenReturn("Test Category");
        when(cells[5].getStringCellValue()).thenReturn("PARENT001");

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());

        // Mock saveAll to throw exception
        when(catCommodityTypeCategoryRepository.saveAll(anyList()))
                .thenThrow(new RuntimeException("Database error"));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then - Should throw exception when saving to database
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void getCellValueAsString_WithErrorCell() throws Exception {
        // Sử dụng reflection để test private method
        Method method = CatCommodityTypeCategoryServiceImpl.class.getDeclaredMethod("getCellValueAsString", Cell.class);
        method.setAccessible(true);

        // Test với ERROR cell type
        Cell errorCell = mock(Cell.class);
        when(errorCell.getCellType()).thenReturn(CellType.ERROR);

        String result = (String) method.invoke(catCommodityTypeCategoryService, errorCell);

        assertNull(result);
    }

    @Test
    void search_WithPamsEmptyResponseButValidData() {
        // Given
        CatCommodityTypeCategorySearchRequest filter = new CatCommodityTypeCategorySearchRequest();
        filter.setNameLevel2("Test");
        Pageable pageable = PageRequest.of(0, 10);

        // PAMS trả về empty list
        List<CatCommodityTypeCategoryAPI> emptyApiList = Collections.emptyList();
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(emptyApiList);

        List<CatCommodityTypeCategoryListDTO> content = Arrays.asList(categoryListDTO);
        Page<CatCommodityTypeCategoryListDTO> page = new PageImpl<>(content, pageable, content.size());

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparentV2(eq(filter), any(), eq(pageable)))
                .thenReturn(page);

        // When
        Page<CatCommodityTypeCategoryListDTO> result = catCommodityTypeCategoryService.search(filter, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        // Should not throw exception even when PAMS returns empty
    }

    @Test
    void exportExcel_WorkbookWriteException() {
        // Given
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(createSuccessResponse(Collections.emptyList()));

        Page<CatCommodityTypeCategoryListDTO> emptyPage = new PageImpl<>(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(eq(request), any(Pageable.class)))
                .thenReturn(emptyPage);

        // Mock để throw exception khi workbook.write được gọi
        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            Workbook mockWorkbook = mock(Workbook.class);
            Sheet mockSheet = mock(Sheet.class);
            Row mockRow = mock(Row.class);

            when(mockWorkbook.createSheet(anyString())).thenReturn(mockSheet);
            when(mockSheet.createRow(anyInt())).thenReturn(mockRow);
            when(mockRow.createCell(anyInt())).thenReturn(mock(Cell.class));

            workbookMock.when(() -> new XSSFWorkbook()).thenReturn(mockWorkbook);

            // Mock để throw exception khi write
            doThrow(new RuntimeException("Write error")).when(mockWorkbook).write(any(ByteArrayOutputStream.class));

            // When & Then
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.exportExcel(request);
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void importExcel_WithCollectionsReverse() throws Exception {
        // Given - Test để cover Collections.reverse(importDTOs)
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow1 = mock(Row.class);
        Row dataRow2 = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow1);
        when(sheet.getRow(2)).thenReturn(dataRow2);
        when(sheet.getLastRowNum()).thenReturn(2);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock 2 dòng dữ liệu
        Cell[] cells1 = new Cell[16];
        Cell[] cells2 = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells1[i] = mock(Cell.class);
            cells2[i] = mock(Cell.class);
            when(dataRow1.getCell(i)).thenReturn(cells1[i]);
            when(dataRow2.getCell(i)).thenReturn(cells2[i]);
            when(cells1[i].getCellType()).thenReturn(CellType.STRING);
            when(cells2[i].getCellType()).thenReturn(CellType.STRING);
        }

        when(cells1[0].getStringCellValue()).thenReturn("CODE001");
        when(cells1[1].getStringCellValue()).thenReturn("Name 1");
        when(cells1[5].getStringCellValue()).thenReturn("PARENT001");

        when(cells2[0].getStringCellValue()).thenReturn("CODE002");
        when(cells2[1].getStringCellValue()).thenReturn("Name 2");
        when(cells2[5].getStringCellValue()).thenReturn("PARENT001");

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock PAMS response
        CatCommodityTypeCategoryAPI pamsApi = new CatCommodityTypeCategoryAPI();
        pamsApi.setCommodityTypeCategoryID(2);
        pamsApi.setCode("PARENT001");
        List<CatCommodityTypeCategoryAPI> pamsList = Arrays.asList(pamsApi);
        ResponseData<List<CatCommodityTypeCategoryAPI>> pamsResponse = createSuccessResponse(pamsList);

        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(pamsResponse);

        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.saveAll(anyList())).thenReturn(Arrays.asList(category, category));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When
            assertDoesNotThrow(() -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });

            // Then
            verify(catCommodityTypeCategoryRepository).saveAll(anyList());
        }
    }

    @Test
    void save_Update_WithNullExistingLevel2CardHintCode() {
        // Given
        categoryDTO.setCommodityTypeCategoryId(1);
        categoryDTO.setCode("UPDATED_CODE");
        categoryDTO.setLevel2CardHintCode("NEW_HINT");

        CatCommodityTypeCategory existingEntity = new CatCommodityTypeCategory();
        existingEntity.setCommodityTypeCategoryId(1);
        existingEntity.setCode("OLD_CODE");
        existingEntity.setLevel2CardHintCode(null); // existing là null

        when(catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(anyInt(), anyInt()))
                .thenReturn(Optional.of(existingEntity));
        when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                .thenReturn(Collections.emptyList());
        when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

        // When
        CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(categoryDTO);

        // Then
        assertNotNull(result);
        // Should check duplicate for new level2CardHintCode even when existing is null
    }

    @Test
    void importExcel_WithEmptyPamsResponseButValidParentCode() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);
        Row dataRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(sheet.getRow(1)).thenReturn(dataRow);
        when(sheet.getLastRowNum()).thenReturn(1);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        // Mock cells
        Cell[] cells = new Cell[16];
        for (int i = 0; i < 16; i++) {
            cells[i] = mock(Cell.class);
            when(dataRow.getCell(i)).thenReturn(cells[i]);
            when(cells[i].getCellType()).thenReturn(CellType.STRING);
        }

        when(cells[0].getStringCellValue()).thenReturn("CODE001");
        when(cells[1].getStringCellValue()).thenReturn("Test Category");
        when(cells[5].getStringCellValue()).thenReturn("PARENT001");

        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock PAMS response với empty data nhưng có map
        when(pamsInventoryCommonClient.getCommodityTypeCategoryV2(any(CatCommodityTypeCategorySearchRequest.class)))
                .thenReturn(createSuccessResponse(Collections.emptyList()));

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then - Should throw exception because parent not found in empty PAMS response
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }

    @Test
    void getCellValueAsString_WithNumericCellHavingDecimal() throws Exception {
        // Sử dụng reflection để test private method
        Method method = CatCommodityTypeCategoryServiceImpl.class.getDeclaredMethod("getCellValueAsString", Cell.class);
        method.setAccessible(true);

        // Test với NUMERIC cell type có số thập phân
        Cell numericCell = mock(Cell.class);
        when(numericCell.getCellType()).thenReturn(CellType.NUMERIC);
        when(numericCell.getNumericCellValue()).thenReturn(123.45);

        String result = (String) method.invoke(catCommodityTypeCategoryService, numericCell);

        assertEquals("123", result); // Should truncate decimal
    }

    @Test
    void save_CreateNew_WithAllGlobalConstantCodeTypes() {
        // Test với các loại mã khác nhau từ GlobalConstant
        String[] testCodes = {"PHOI_THE_001", "53_PHOI_THE_001", "OTHER_CODE"};

        for (String code : testCodes) {
            // Given
            CatCommodityTypeCategoryDTO testDTO = new CatCommodityTypeCategoryDTO();
            testDTO.setCommodityTypeCategoryId(null);
            testDTO.setCode(code);
            testDTO.setNameLevel3("Test Category");
            testDTO.setCodeLevel2("PARENT001");

            // Set required fields based on code type
            if (code.startsWith("PHOI_THE") || code.startsWith("53_PHOI_THE")) {
                testDTO.setShortCommodityName("Short Name");
                testDTO.setLevel2CardHintCode("HINT001");
                testDTO.setFeeCode("FEE001");
                testDTO.setCardGroup("Card Group");
            }

            if (code.startsWith("PHOI_THE")) {
                testDTO.setNameCardPortal("Card Portal");
                testDTO.setProductLine("Product Line");
                testDTO.setCardIssuer("Card Issuer");
                testDTO.setCardRank("Card Rank");
                testDTO.setDepartment("Department");
            }

            when(catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(anyString(), any(), anyInt()))
                    .thenReturn(Collections.emptyList());
            when(catCommodityTypeCategoryRepository.findByLevel2CardHintCodeAndDeletedAndApprovalStatus(anyString(), anyInt(), any()))
                    .thenReturn(Collections.emptyList());
            when(catCommodityTypeCategoryRepository.save(any(CatCommodityTypeCategory.class))).thenReturn(category);

            // When
            CatCommodityTypeCategoryDTO result = catCommodityTypeCategoryService.save(testDTO);

            // Then
            assertNotNull(result);
        }
    }

    @Test
    void importExcel_WithStreamCloseException() throws Exception {
        // Given
        Workbook workbook = mock(XSSFWorkbook.class);
        Sheet sheet = mock(Sheet.class);
        Row headerRow = mock(Row.class);

        when(workbook.getSheetAt(0)).thenReturn(sheet);
        when(sheet.getRow(0)).thenReturn(headerRow);
        when(headerRow.getLastCellNum()).thenReturn((short) 16);

        InputStream mockInputStream = mock(InputStream.class);
        when(multipartFile.getInputStream()).thenReturn(mockInputStream);
        when(multipartFile.isEmpty()).thenReturn(false);

        // Mock để throw exception khi đóng stream
        doThrow(new IOException("Close error")).when(mockInputStream).close();

        try (MockedStatic<XSSFWorkbook> workbookMock = mockStatic(XSSFWorkbook.class)) {
            workbookMock.when(() -> new XSSFWorkbook(any(InputStream.class))).thenReturn(workbook);

            // When & Then - Should handle stream close exception
            assertThrows(ApplicationException.class, () -> {
                catCommodityTypeCategoryService.importExcel(multipartFile);
            });
        }
    }


}