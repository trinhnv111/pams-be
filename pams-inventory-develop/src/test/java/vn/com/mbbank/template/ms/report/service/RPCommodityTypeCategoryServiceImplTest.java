package vn.com.mbbank.template.ms.report.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.report.entity.RpCommon;
import com.smart.report.repository.RpCommodityTypeCategoryRepository;
import com.smart.report.repository.RpCommonRepository;
import com.smart.report.service.impl.RPCommodityTypeCategoryServiceImpl;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RPCommodityTypeCategoryServiceImplTest {

    @InjectMocks
    private RPCommodityTypeCategoryServiceImpl service;

    @Mock
    private RpCommodityTypeCategoryRepository commodityTypeCategoryRepository;

    @Mock
    private RpCommonRepository commonRepository;

    @Test
    void testGetCardGroupsForCombobox1_success() {
        List<String> mockCardGroups = List.of("CG01", "CG02");
        when(commodityTypeCategoryRepository.findAllCardGroups()).thenReturn(mockCardGroups);

        RpCommon common1 = new RpCommon();
        common1.setCommonCode("CG01");
        common1.setCommonName("Card Group 1");

        RpCommon common2 = new RpCommon();
        common2.setCommonCode("CG02");
        common2.setCommonName("Card Group 2");

        when(commonRepository.findByCommonCode("CG01")).thenReturn(common1);
        when(commonRepository.findByCommonCode("CG02")).thenReturn(common2);

        List<Map<String, String>> result = service.getCardGroupsForCombobox1();

        assertEquals(2, result.size());

        assertEquals("CG01", result.get(0).get("cardGroup"));
        assertEquals("Card Group 1", result.get(0).get("commonName"));

        assertEquals("CG02", result.get(1).get("cardGroup"));
        assertEquals("Card Group 2", result.get(1).get("commonName"));

        verify(commodityTypeCategoryRepository, times(1)).findAllCardGroups();
        verify(commonRepository, times(1)).findByCommonCode("CG01");
        verify(commonRepository, times(1)).findByCommonCode("CG02");
    }

    @Test
    void testGetCardGroupsForCombobox1_withNullCommon() {
        List<String> mockCardGroups = List.of("CG01", "CG02");
        when(commodityTypeCategoryRepository.findAllCardGroups()).thenReturn(mockCardGroups);

        when(commonRepository.findByCommonCode("CG01")).thenReturn(null);
        when(commonRepository.findByCommonCode("CG02")).thenReturn(null);

        List<Map<String, String>> result = service.getCardGroupsForCombobox1();

        assertTrue(result.isEmpty());

        verify(commodityTypeCategoryRepository).findAllCardGroups();
        verify(commonRepository).findByCommonCode("CG01");
        verify(commonRepository).findByCommonCode("CG02");
    }

    @Test
    void testGetNamesByCardGroup(){
//        when(commodityTypeCategoryRepository.findNamesByCardGroup("AA")).thenReturn(List.of("AA"));
        service.getNamesByCardGroup("AA");
    }
}
