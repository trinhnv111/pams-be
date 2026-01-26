package vn.com.mbbank.template.ms.manage_warehouse.controller;


import com.smart.manage_warehouse.controller.CatCommodityTypeCategoryController;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryDTO;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.manage_warehouse.service.CatCommodityTypeCategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class CatCommodityTypeCategoryControllerTest {

    @InjectMocks
    CatCommodityTypeCategoryController catCommodityTypeCategoryController;

    @Mock
    CatCommodityTypeCategoryService catCommodityTypeCategoryService;


    @Test
    void search_Success(){
        Pageable pageable = PageRequest.of(0, 10);
        catCommodityTypeCategoryController.search(new CatCommodityTypeCategorySearchRequest(),pageable);
    }

    @Test
    void exportExcel_Success(){
        catCommodityTypeCategoryController.exportExcel(new CatCommodityTypeCategorySearchRequest());
    }

    @Test
    void getDetailById_Success(){
        catCommodityTypeCategoryController.getDetailById(1);
    }

    @Test
    void save_Success(){
        catCommodityTypeCategoryController.save(new CatCommodityTypeCategoryDTO());
    }

    @Test
    void delete_Success(){
        catCommodityTypeCategoryController.delete(1);
    }
    @Test
    void testImportExcel_Success() {
        catCommodityTypeCategoryController.importExcel(mock(MultipartFile.class));
    }

    @Test
    void testDownloadTemplate_Success() throws Exception {

        catCommodityTypeCategoryController.downloadTemplate();
    }
}
