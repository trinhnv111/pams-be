package vn.com.mbbank.template.ms.report.controller;

import com.smart.report.controller.RpCommodityTypeCategoryController;
import com.smart.report.service.RPCommodityTypeCategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class RpCommodityTypeCategoryControllerTest {

    @Mock
    private RPCommodityTypeCategoryService commodityService;

    @InjectMocks
    private RpCommodityTypeCategoryController controller;

    @Test
    void testGetCardGroups_Success() {
        controller.getCardGroups();
    }

    @Test
    void testGetNamesByCardGroup_Success() {
        controller.getNamesByCardGroup("cardGroup");
    }
}