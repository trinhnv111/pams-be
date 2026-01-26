package vn.com.mbbank.template.ms.manage_warehouse.service;

import com.smart.manage_warehouse.model.dto.CommonDTO;
import com.smart.manage_warehouse.repository.CatCommonRepository;
import com.smart.manage_warehouse.service.impl.CatCommonServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatCommonServiceImplTest {

    @Mock
    private CatCommonRepository catCommonRepository;

    @InjectMocks
    private CatCommonServiceImpl catCommonService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetCommonValues_ReturnsData() {
        // given
        String commonType = "TYPE_A";
        List<CommonDTO> expectedList = Arrays.asList(
                new CommonDTO("CODE1", "NAME1"),
                new CommonDTO("CODE2", "NAME2")
        );

        when(catCommonRepository.findByCommonType(commonType)).thenReturn(expectedList);

        // when
        List<CommonDTO> result = catCommonService.getCommonValues(commonType);

        // then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("CODE1", result.get(0).getCommonCode());
        assertEquals("NAME2", result.get(1).getCommonName());
        verify(catCommonRepository, times(1)).findByCommonType(commonType);
        verifyNoMoreInteractions(catCommonRepository);
    }

    @Test
    void testGetCommonValues_ReturnsEmptyList() {
        // given
        String commonType = "UNKNOWN";
        when(catCommonRepository.findByCommonType(commonType)).thenReturn(Collections.emptyList());

        // when
        List<CommonDTO> result = catCommonService.getCommonValues(commonType);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(catCommonRepository, times(1)).findByCommonType(commonType);
        verifyNoMoreInteractions(catCommonRepository);
    }

    @Test
    void testGetCommonValues_NullType() {
        // given
        when(catCommonRepository.findByCommonType(null)).thenReturn(Collections.emptyList());

        // when
        List<CommonDTO> result = catCommonService.getCommonValues(null);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(catCommonRepository, times(1)).findByCommonType(null);
        verifyNoMoreInteractions(catCommonRepository);
    }
}