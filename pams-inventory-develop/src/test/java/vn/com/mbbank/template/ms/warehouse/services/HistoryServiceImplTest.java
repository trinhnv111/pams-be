package vn.com.mbbank.template.ms.warehouse.services;

import com.smart.warehouse.entity.WhHistory;
import com.smart.warehouse.model.dto.HistoryDTO;
import com.smart.warehouse.repository.HistoryRepository;
import com.smart.warehouse.services.impl.HistoryServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class HistoryServiceImplTest {

    @Mock
    private HistoryRepository historyRepository;

    @InjectMocks
    private HistoryServiceImpl historyService;

    private WhHistory whHistory1;
    private WhHistory whHistory2;
    private WhHistory whHistory3;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        // Tạo dữ liệu test theo entity WhHistory mới
        whHistory1 = new WhHistory();
        whHistory1.setHistoryId(1);
        whHistory1.setRecordId("REC001");
        whHistory1.setChangeDate(LocalDateTime.now());
        whHistory1.setChangeType("CREATE");
        whHistory1.setChangeBy("user1");
        whHistory1.setDescription("Created new warehouse item");
        whHistory1.setStatus(1); // Tạo mới

        whHistory2 = new WhHistory();
        whHistory2.setHistoryId(2);
        whHistory2.setRecordId("REC001");
        whHistory2.setChangeDate(LocalDateTime.now().minusHours(1));
        whHistory2.setChangeType("UPDATE");
        whHistory2.setChangeBy("user2");
        whHistory2.setDescription("Updated warehouse item quantity");
        whHistory2.setStatus(2); // Cập nhật

        whHistory3 = new WhHistory();
        whHistory3.setHistoryId(3);
        whHistory3.setRecordId("REC002");
        whHistory3.setChangeDate(LocalDateTime.now().minusDays(1));
        whHistory3.setChangeType("CREATE");
        whHistory3.setChangeBy("user3");
        whHistory3.setDescription("Created another warehouse item");
        whHistory3.setStatus(1); // Tạo mới

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void testGetListHistory_Success() {
        // Given
        Integer id = 1;
        List<WhHistory> whHistoryList = Arrays.asList(whHistory1, whHistory2);
        Page<WhHistory> mockPage = new PageImpl<>(whHistoryList, pageable, whHistoryList.size());

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, pageable);

        // Then
           Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getContent().size());
        Assertions.assertEquals(whHistoryList.size(), result.getTotalElements());
        Assertions.assertEquals(pageable, result.getPageable());
    }

    @Test
    void testGetListHistory_EmptyResult() {
        // Given
        Integer id = 999;
        Page<WhHistory> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(emptyPage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, pageable);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.getContent().isEmpty());
        Assertions.assertEquals(0, result.getTotalElements());
        Assertions.assertEquals(0, result.getTotalPages());
    }

    @Test
    void testGetListHistory_SingleItem() {
        // Given
        Integer id = 2;
        List<WhHistory> singleItemList = Collections.singletonList(whHistory1);
        Page<WhHistory> singlePage = new PageImpl<>(singleItemList, pageable, 1);

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(singlePage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, pageable);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.getContent().size());
        Assertions.assertEquals(1, result.getTotalElements());
        Assertions.assertEquals(1, result.getTotalPages());

        HistoryDTO historyDTO = result.getContent().get(0);
        Assertions.assertNotNull(historyDTO);
        Assertions.assertEquals("CREATE", historyDTO.getChangeType());
        Assertions.assertEquals("Created new warehouse item", historyDTO.getDescription());
        Assertions.assertEquals("user1", historyDTO.getChangeBy());
        Assertions.assertEquals("Tạo mới", historyDTO.getStatus());
        Assertions.assertEquals("REC001", historyDTO.getRecordId());
    }

    @Test
    void testGetListHistory_WithNullId() {
        // Given
        Integer id = null;
        List<WhHistory> whHistoryList = Arrays.asList(whHistory1, whHistory2);
        Page<WhHistory> mockPage = new PageImpl<>(whHistoryList, pageable, whHistoryList.size());

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, pageable);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getContent().size());
        Assertions.assertFalse(result.getContent().isEmpty());
    }

    @Test
    void testGetListHistory_VerifyPagination() {
        // Given
        Integer id = 1;
        Pageable customPageable = PageRequest.of(1, 5); // Page 1, size 5
        List<WhHistory> whHistoryList = Arrays.asList(whHistory1, whHistory2);
        Page<WhHistory> mockPage = new PageImpl<>(whHistoryList, customPageable, 15); // Total 15 elements

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, customPageable);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getContent().size()); // Current page content size
        Assertions.assertEquals(15, result.getTotalElements()); // Total elements in database
        Assertions.assertEquals(1, result.getPageable().getPageNumber()); // Current page number
        Assertions.assertEquals(5, result.getPageable().getPageSize()); // Page size
        Assertions.assertEquals(3, result.getTotalPages()); // Total pages (15 elements / 5 per page = 3 pages)
    }

    @Test
    void testGetListHistory_HistoryDTOMapping_Status1() {
        // Given
        Integer id = 1;
        List<WhHistory> singleItemList = Collections.singletonList(whHistory1);
        Page<WhHistory> mockPage = new PageImpl<>(singleItemList, pageable, 1);

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, pageable);
        HistoryDTO historyDTO = result.getContent().get(0);

        // Then - Verify that HistoryDTO constructor properly maps all fields for status = 1
        Assertions.assertNotNull(historyDTO);
        Assertions.assertEquals(whHistory1.getHistoryId(), historyDTO.getHistoryId());
        Assertions.assertEquals(whHistory1.getRecordId(), historyDTO.getRecordId());
        Assertions.assertEquals(whHistory1.getChangeDate(), historyDTO.getChangeDate());
        Assertions.assertEquals(whHistory1.getChangeType(), historyDTO.getChangeType());
        Assertions.assertEquals(whHistory1.getChangeBy(), historyDTO.getChangeBy());
        Assertions.assertEquals(whHistory1.getDescription(), historyDTO.getDescription());
        Assertions.assertEquals("Tạo mới", historyDTO.getStatus()); // Status mapping for value 1
    }

    @Test
    void testGetListHistory_MultipleRecords() {
        // Given
        Integer id = 1;
        List<WhHistory> whHistoryList = Arrays.asList(whHistory1, whHistory2, whHistory3);
        Page<WhHistory> mockPage = new PageImpl<>(whHistoryList, pageable, whHistoryList.size());

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, pageable);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(3, result.getContent().size());
        Assertions.assertEquals(3, result.getTotalElements());

        // Verify all records are properly mapped
        List<HistoryDTO> content = result.getContent();
        Assertions.assertEquals("REC001", content.get(0).getRecordId());
        Assertions.assertEquals("REC001", content.get(1).getRecordId());
        Assertions.assertEquals("REC002", content.get(2).getRecordId());
    }

    @Test
    void testGetListHistory_LargePage() {
        // Given
        Integer id = 1;
        Pageable largePageable = PageRequest.of(0, 100);
        List<WhHistory> largeList = Arrays.asList(whHistory1, whHistory2, whHistory3);
        Page<WhHistory> largePage = new PageImpl<>(largeList, largePageable, largeList.size());

        Mockito.when(historyRepository.findAllHistory(ArgumentMatchers.eq(id), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(largePage);

        // When
        Page<HistoryDTO> result = historyService.getListHistory(id, largePageable);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(3, result.getContent().size());
        Assertions.assertEquals(100, result.getPageable().getPageSize());
    }
}