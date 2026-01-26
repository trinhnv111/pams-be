package vn.com.mbbank.template.ms.transfer.services;

import com.smart.client.utils.ResponseData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.transfer.entity.TransferCommon;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.dto.ReportFilterDTO;
import com.smart.transfer.repository.DcTransferOrderRepository;
import com.smart.transfer.repository.TransferCommonRepository;
import com.smart.transfer.repository.TransferTransferOrderRepository;
import com.smart.transfer.service.TransferFilterService;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransferFilterServiceTest {

    @Mock
    private TransferCommonRepository transferCommonRepository;

    @Mock
    private TransferTransferOrderRepository transferTransferOrderRepository;

    @Mock
    private DcTransferOrderRepository dcTransferOrderRepository;

    @InjectMocks
    private TransferFilterService transferFilterService;

    private List<TransferCommon> mockTypeInputFormList;
    private List<TransferCommon> mockTransferTypeList;
    private List<InvTransferOrderDTO> mockCreatedFullNameList;
    private List<DcTransferOrderDTO> mockCreatedByList;
    private List<InvTransferOrderDTO> mockFromWarehouseList;

    @BeforeEach
    void setUp() {
        // Initialize mock data with correct types
        mockTypeInputFormList = Arrays.asList(
                createTransferCommon("CODE1", "Type 1"),
                createTransferCommon("CODE2", "Type 2")
        );

        mockTransferTypeList = Arrays.asList(
                createTransferCommon("TRANS1", "Transfer Type 1"),
                createTransferCommon("TRANS2", "Transfer Type 2")
        );

        mockCreatedFullNameList = Arrays.asList(
                createInvTransferOrderDTO("User 1"),
                createInvTransferOrderDTO("User 2")
        );

        mockCreatedByList = Arrays.asList(
                createDcTransferOrderDTO("Creator 1"),
                createDcTransferOrderDTO("Creator 2")
        );

        mockFromWarehouseList = Arrays.asList(
                createInvTransferOrderDTO("Warehouse 1"),
                createInvTransferOrderDTO("Warehouse 2")
        );
    }

    private TransferCommon createTransferCommon(String commonCode, String commonName) {
        TransferCommon common = new TransferCommon();
        common.setCommonCode(commonCode);
        common.setCommonName(commonName);
        return common;
    }

    private InvTransferOrderDTO createInvTransferOrderDTO(String createdFullName) {
        InvTransferOrderDTO dto = new InvTransferOrderDTO();
        dto.setCreatedFullName(createdFullName);
        return dto;
    }

    private DcTransferOrderDTO createDcTransferOrderDTO(String createdBy) {
        DcTransferOrderDTO dto = new DcTransferOrderDTO();
        dto.setCreatedBy(createdBy);
        return dto;
    }

    @Test
    void testGetFilterExport_Success() {
        // Mock repository responses
        when(transferCommonRepository.findAllByCommonType("CM002"))
                .thenReturn(mockTypeInputFormList);
        when(transferCommonRepository.findAllByCommonType("CM001"))
                .thenReturn(mockTransferTypeList);
        when(transferTransferOrderRepository.findCreatedFullName())
                .thenReturn(mockCreatedFullNameList);
        when(dcTransferOrderRepository.findCreatedFullName())
                .thenReturn(mockCreatedByList);
        when(transferTransferOrderRepository.findFromWarehouseName())
                .thenReturn(mockFromWarehouseList);

        // Execute the method
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                transferFilterService.getFilterExport();

        // Verify the response
        assertNotNull(response);
        assertNotNull(response.getBody());

        ResponseData<ReportFilterDTO> responseData = response.getBody();
        assertNotNull(responseData.getData());

        ReportFilterDTO reportFilterDTO = responseData.getData();

        // Verify all fields are populated correctly
        assertNotNull(reportFilterDTO.getTypeInputForm());
        assertEquals(mockTypeInputFormList, reportFilterDTO.getTypeInputForm());

        assertNotNull(reportFilterDTO.getListTransferType());
        assertEquals(mockTransferTypeList, reportFilterDTO.getListTransferType());

        assertNotNull(reportFilterDTO.getListCreatedFullName());
        assertEquals(mockCreatedFullNameList, reportFilterDTO.getListCreatedFullName());

        assertNotNull(reportFilterDTO.getListCreatedBy());
        assertEquals(mockCreatedByList, reportFilterDTO.getListCreatedBy());

        assertNotNull(reportFilterDTO.getListFromWarehouse());
        assertEquals(mockFromWarehouseList, reportFilterDTO.getListFromWarehouse());
    }

    @Test
    void testGetFilterExport_WithEmptyListsFromRepositories() {
        // Mock repository responses with empty lists
        when(transferCommonRepository.findAllByCommonType("CM002"))
                .thenReturn(Collections.emptyList());
        when(transferCommonRepository.findAllByCommonType("CM001"))
                .thenReturn(Collections.emptyList());
        when(transferTransferOrderRepository.findCreatedFullName())
                .thenReturn(Collections.emptyList());
        when(dcTransferOrderRepository.findCreatedFullName())
                .thenReturn(Collections.emptyList());
        when(transferTransferOrderRepository.findFromWarehouseName())
                .thenReturn(Collections.emptyList());

        // Execute the method
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                transferFilterService.getFilterExport();

        // Verify the response
        assertNotNull(response);
        assertNotNull(response.getBody());

        ResponseData<ReportFilterDTO> responseData = response.getBody();
        assertNotNull(responseData.getData());

        ReportFilterDTO reportFilterDTO = responseData.getData();

        // Verify that empty collections are handled correctly
        assertNotNull(reportFilterDTO.getTypeInputForm());
        assertTrue(reportFilterDTO.getTypeInputForm().isEmpty());

        assertNotNull(reportFilterDTO.getListTransferType());
        assertTrue(reportFilterDTO.getListTransferType().isEmpty());

        assertNotNull(reportFilterDTO.getListCreatedFullName());
        assertTrue(reportFilterDTO.getListCreatedFullName().isEmpty());

        assertNotNull(reportFilterDTO.getListCreatedBy());
        assertTrue(reportFilterDTO.getListCreatedBy().isEmpty());

        assertNotNull(reportFilterDTO.getListFromWarehouse());
        assertTrue(reportFilterDTO.getListFromWarehouse().isEmpty());
    }

    @Test
    void testGetFilterExport_WithMixedData() {
        // Create lists with some null values to test filtering
        List<TransferCommon> mixedTypeInputForm = Arrays.asList(
                createTransferCommon("CODE1", "Type 1"),
                null,
                createTransferCommon("CODE3", "Type 3")
        );

        List<TransferCommon> mixedTransferType = Arrays.asList(
                null,
                createTransferCommon("TRANS2", "Transfer Type 2")
        );

        List<InvTransferOrderDTO> mixedCreatedFullName = Arrays.asList(
                createInvTransferOrderDTO("User 1"),
                null,
                null
        );

        List<DcTransferOrderDTO> mixedCreatedBy = Arrays.asList(
                null,
                createDcTransferOrderDTO("Creator 2")
        );

        List<InvTransferOrderDTO> mixedFromWarehouse = Arrays.asList(
                createInvTransferOrderDTO("Warehouse 1"),
                null,
                createInvTransferOrderDTO("Warehouse 3")
        );

        when(transferCommonRepository.findAllByCommonType("CM002"))
                .thenReturn(mixedTypeInputForm);
        when(transferCommonRepository.findAllByCommonType("CM001"))
                .thenReturn(mixedTransferType);
        when(transferTransferOrderRepository.findCreatedFullName())
                .thenReturn(mixedCreatedFullName);
        when(dcTransferOrderRepository.findCreatedFullName())
                .thenReturn(mixedCreatedBy);
        when(transferTransferOrderRepository.findFromWarehouseName())
                .thenReturn(mixedFromWarehouse);

        // Execute the method
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                transferFilterService.getFilterExport();

        // Verify the response
        assertNotNull(response);
        assertNotNull(response.getBody());

        ResponseData<ReportFilterDTO> responseData = response.getBody();
        assertNotNull(responseData.getData());

        ReportFilterDTO reportFilterDTO = responseData.getData();

        // Verify that null values are filtered out and non-null values are preserved
        assertNotNull(reportFilterDTO.getTypeInputForm());
        assertEquals(2, reportFilterDTO.getTypeInputForm().size()); // null should be filtered

        assertNotNull(reportFilterDTO.getListTransferType());
        assertEquals(1, reportFilterDTO.getListTransferType().size()); // null should be filtered

        assertNotNull(reportFilterDTO.getListCreatedFullName());
        assertEquals(1, reportFilterDTO.getListCreatedFullName().size()); // nulls should be filtered

        assertNotNull(reportFilterDTO.getListCreatedBy());
        assertEquals(1, reportFilterDTO.getListCreatedBy().size()); // null should be filtered

        assertNotNull(reportFilterDTO.getListFromWarehouse());
        assertEquals(2, reportFilterDTO.getListFromWarehouse().size()); // null should be filtered
    }

    @Test
    void testGetFilterExport_VerifyRepositoryCalls() {
        // Mock repository responses
        when(transferCommonRepository.findAllByCommonType("CM002"))
                .thenReturn(mockTypeInputFormList);
        when(transferCommonRepository.findAllByCommonType("CM001"))
                .thenReturn(mockTransferTypeList);
        when(transferTransferOrderRepository.findCreatedFullName())
                .thenReturn(mockCreatedFullNameList);
        when(dcTransferOrderRepository.findCreatedFullName())
                .thenReturn(mockCreatedByList);
        when(transferTransferOrderRepository.findFromWarehouseName())
                .thenReturn(mockFromWarehouseList);

        // Execute the method
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                transferFilterService.getFilterExport();

        // Verify the response is successful
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        ReportFilterDTO reportFilterDTO = response.getBody().getData();

        // Verify that all expected data is present
        assertNotNull(reportFilterDTO.getTypeInputForm());
        assertNotNull(reportFilterDTO.getListTransferType());
        assertNotNull(reportFilterDTO.getListCreatedFullName());
        assertNotNull(reportFilterDTO.getListCreatedBy());
        assertNotNull(reportFilterDTO.getListFromWarehouse());
    }
}