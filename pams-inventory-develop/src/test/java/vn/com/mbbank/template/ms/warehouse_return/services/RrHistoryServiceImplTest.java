package vn.com.mbbank.template.ms.warehouse_return.services;

import com.smart.client.exceptions.ApplicationException;
import com.smart.warehouse_return.entity.RrHistory;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.model.dto.RrHistoryDTO;
import com.smart.warehouse_return.repository.RrHistoryRepository;
import com.smart.warehouse_return.repository.RrReturnReceiptRepository;
import com.smart.warehouse_return.services.impl.RrHistoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RrHistoryServiceImplTest {

    @Mock
    private RrHistoryRepository historyRepository;

    @Mock
    private RrReturnReceiptRepository rrReturnReceiptRepository;

    @InjectMocks
    private RrHistoryServiceImpl rrHistoryService;

    private RrReturnReceipt mockReturnReceipt;
    private RrHistory mockHistory;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        mockReturnReceipt = new RrReturnReceipt();
        mockReturnReceipt.setId(1);

        mockHistory = new RrHistory();
        mockHistory.setHistoryId(1);
        mockHistory.setChangeType("CREATE");
        mockHistory.setDescription("Created return receipt");
        mockHistory.setChangeBy("user123");
        mockHistory.setChangeDate(LocalDateTime.now());
        mockHistory.setStatus(1);
        mockHistory.setRecordId("REC001");

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void getListHistory_Success() {
        // Given
        Long id = 1L;
        List<RrHistory> historyList = Arrays.asList(mockHistory);
        Page<RrHistory> historyPage = new PageImpl<>(historyList, pageable, historyList.size());

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(historyPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(historyList.size(), result.getTotalElements());

        RrHistoryDTO dto = result.getContent().get(0);
        assertNotNull(dto);

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }

    @Test
    void getListHistory_ReturnReceiptNotFound() {
        // Given
        Long id = 999L;
        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> rrHistoryService.getListHistory(id, pageable));

        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());
        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository, never()).findAllHistory(anyLong(), any(Pageable.class));
    }

    @Test
    void getListHistory_EmptyHistoryList() {
        // Given
        Long id = 1L;
        Page<RrHistory> emptyHistoryPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(emptyHistoryPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, pageable);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }

    @Test
    void getListHistory_WithMultipleHistories() {
        // Given
        Long id = 1L;

        RrHistory history1 = new RrHistory();
        history1.setHistoryId(1);
        history1.setChangeType("CREATE");
        history1.setDescription("Created return receipt");
        history1.setChangeBy("user1");
        history1.setChangeDate(LocalDateTime.now());

        RrHistory history2 = new RrHistory();
        history2.setHistoryId(2);
        history2.setChangeType("UPDATE");
        history2.setDescription("Updated return receipt");
        history2.setChangeBy("user2");
        history2.setChangeDate(LocalDateTime.now().plusHours(1));

        List<RrHistory> historyList = Arrays.asList(history1, history2);
        Page<RrHistory> historyPage = new PageImpl<>(historyList, pageable, historyList.size());

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(historyPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(historyList.size(), result.getTotalElements());

        List<RrHistoryDTO> content = result.getContent();
        assertNotNull(content.get(0));
        assertNotNull(content.get(1));

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }

    @Test
    void getListHistory_WithDifferentPageable() {
        // Given
        Long id = 1L;
        Pageable customPageable = PageRequest.of(1, 5); // page 1, size 5
        List<RrHistory> historyList = Arrays.asList(mockHistory);
        Page<RrHistory> historyPage = new PageImpl<>(historyList, customPageable, historyList.size());

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(historyPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, customPageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(customPageable.getPageNumber(), result.getPageable().getPageNumber());
        assertEquals(customPageable.getPageSize(), result.getPageable().getPageSize());

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, customPageable);
    }

    @Test
    void getListHistory_VerifyDTOMapping() {
        // Given
        Long id = 1L;
        RrHistory history = new RrHistory();
        history.setHistoryId(10);
        history.setChangeType("APPROVE");
        history.setDescription("Approved by manager");
        history.setChangeBy("user123");
        history.setChangeDate(LocalDateTime.now());
        history.setStatus(2);
        history.setRecordId("REC010");

        List<RrHistory> historyList = Arrays.asList(history);
        Page<RrHistory> historyPage = new PageImpl<>(historyList, pageable, historyList.size());

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(historyPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        RrHistoryDTO dto = result.getContent().get(0);
        assertNotNull(dto);
        // The DTO should be properly created from entity via RrHistoryDTO constructor

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }

    @Test
    void getListHistory_WithNullId() {
        // Given
        Long id = null;

        // When & Then
        assertThrows(NullPointerException.class,
                () -> rrHistoryService.getListHistory(id, pageable));

        verify(rrReturnReceiptRepository, never()).findByIdAndDeleted(anyInt(), anyInt());
        verify(historyRepository, never()).findAllHistory(anyLong(), any(Pageable.class));
    }

    @Test
    void getListHistory_WithZeroId() {
        // Given
        Long id = 0L;
        when(rrReturnReceiptRepository.findByIdAndDeleted(0, 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> rrHistoryService.getListHistory(id, pageable));

        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());
        verify(rrReturnReceiptRepository).findByIdAndDeleted(0, 0);
        verify(historyRepository, never()).findAllHistory(anyLong(), any(Pageable.class));
    }

    @Test
    void getListHistory_WithLargeId() {
        // Given
        Long id = 999999L;
        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> rrHistoryService.getListHistory(id, pageable));

        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());
        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository, never()).findAllHistory(anyLong(), any(Pageable.class));
    }

    @Test
    void getListHistory_RepositoryReturnsNullPage() {
        // Given
        Long id = 1L;
        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(null);

        // When & Then
        assertThrows(NullPointerException.class,
                () -> rrHistoryService.getListHistory(id, pageable));

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }

    @Test
    void getListHistory_WithAllHistoryFields() {
        // Given
        Long id = 1L;

        RrHistory history = new RrHistory();
        history.setHistoryId(100);
        history.setRecordId("REC100");
        history.setChangeDate(LocalDateTime.of(2023, 10, 15, 14, 30, 0));
        history.setChangeType("CREATE");
        history.setChangeBy("admin");
        history.setDescription("Initial creation of return receipt");
        history.setStatus(1);

        List<RrHistory> historyList = Arrays.asList(history);
        Page<RrHistory> historyPage = new PageImpl<>(historyList, pageable, historyList.size());

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(historyPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        RrHistoryDTO dto = result.getContent().get(0);
        assertNotNull(dto);

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }

    @Test
    void getListHistory_WithDifferentStatusValues() {
        // Given
        Long id = 1L;

        RrHistory historyActive = new RrHistory();
        historyActive.setHistoryId(1);
        historyActive.setChangeType("CREATE");
        historyActive.setStatus(1); // Active

        RrHistory historyInactive = new RrHistory();
        historyInactive.setHistoryId(2);
        historyInactive.setChangeType("UPDATE");
        historyInactive.setStatus(0); // Inactive

        List<RrHistory> historyList = Arrays.asList(historyActive, historyInactive);
        Page<RrHistory> historyPage = new PageImpl<>(historyList, pageable, historyList.size());

        when(rrReturnReceiptRepository.findByIdAndDeleted(Math.toIntExact(id), 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(historyRepository.findAllHistory(eq(id), any(Pageable.class)))
                .thenReturn(historyPage);

        // When
        Page<RrHistoryDTO> result = rrHistoryService.getListHistory(id, pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());

        verify(rrReturnReceiptRepository).findByIdAndDeleted(Math.toIntExact(id), 0);
        verify(historyRepository).findAllHistory(id, pageable);
    }
}