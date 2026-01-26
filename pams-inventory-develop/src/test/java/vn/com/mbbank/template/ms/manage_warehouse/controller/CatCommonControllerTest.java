package vn.com.mbbank.template.ms.manage_warehouse.controller;


import com.smart.manage_warehouse.controller.CatCommonController;
import com.smart.manage_warehouse.service.CatCommonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CatCommonControllerTest {

    @InjectMocks
    CatCommonController catCommonController;

    @Mock
    CatCommonService catCommonService;

    @Test
    void getCommonValues_Success(){
        catCommonController.getCommonValues("commonType");
    }
}
