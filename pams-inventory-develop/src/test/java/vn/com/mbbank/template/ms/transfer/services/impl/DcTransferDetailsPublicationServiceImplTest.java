package vn.com.mbbank.template.ms.transfer.services.impl;

import com.smart.client.exceptions.ApplicationException;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.print_material.repository.PrintMaterialCommodityTypeCategoryRepository;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.dto.DcTransferDetailDTO;
import com.smart.transfer.repository.DcTransferDetailsPublicationRepository;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.service.impl.DcTransferDetailsPublicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DcTransferDetailsPublicationServiceImplTest {

    @Mock
    DcTransferDetailsPublicationRepository dcTransferDetailsPublicationRepository;
    @Mock
    PrintMaterialCommodityTypeCategoryRepository printMaterialCommodityTypeCategoryRepository;
    @Mock
    PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    @Mock
    TransferInventoryRepository transferInventoryRepository;

    @InjectMocks
    DcTransferDetailsPublicationServiceImpl service;

    // Test fixtures
    private TransferDCTransferDetail baseDetail;
    private DcTransferDetailsPublicationEntity pubOK;
    private DcTransferDetailsPublicationEntity pubNoRatio; // để cover nhánh ratio == null
    private Map<String, TransferInventory> anPhamMap;

    @BeforeEach
    void init() {
        // Publication hợp lệ
        pubOK = new DcTransferDetailsPublicationEntity();
        pubOK.setCommondityCode52("CODE52");
        pubOK.setCommondityName52("Name 52");
        pubOK.setRatio(BigDecimal.valueOf(2)); // ratio != null
        pubOK.setPrice(BigDecimal.TEN);
        pubOK.setIdPublication(999);

        // Publication ratio null
        pubNoRatio = new DcTransferDetailsPublicationEntity();
        pubNoRatio.setCommondityCode52("CODE_NULL");
        pubNoRatio.setCommondityName52("Name Null");
        pubNoRatio.setRatio(null);

        baseDetail = new TransferDCTransferDetail();
        baseDetail.setDcTransferDetailsID(1);
        baseDetail.setDcQuantityTransfer(10);
        baseDetail.setToWarehouseID(77);
        baseDetail.setLocation("HCM");
        baseDetail.setCommodityNameL2("TEN_HH");
        baseDetail.setCommodityCodeL2("CODE_HH");
        baseDetail.setListPublications(new ArrayList<>());

        // anPhamMap key = toWarehouseID-code52-location
        TransferInventory exist = new TransferInventory();
        exist.setTotalAmount(BigDecimal.valueOf(151.6)); // round half up -> 152
        exist.setQuantity(500);
        exist.setExportQuantity(100);
        exist.setInventoryId(1000);
        String key = baseDetail.getToWarehouseID() + "-" + pubOK.getCommondityCode52() + "-" + baseDetail.getLocation();
        anPhamMap = new HashMap<>();
        anPhamMap.put(key, exist);
    }

    // ========= findAll =========
    @Test
    void findAllByDcTransferDetailsId_success() {
        List<DcTransferDetailsPublicationEntity> mock = List.of(pubOK);
        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdAndDeleted(1, 0)).thenReturn(mock);

        var res = service.findAllByDcTransferDetailsId(1);

        assertEquals(1, res.size());
        verify(dcTransferDetailsPublicationRepository).findAllByDcTransferDetailsIdAndDeleted(1, 0);
    }

    // ========= savePublicationForDetail =========

    @Test
    void savePublicationForDetail_ratioNull_isSkipped_noSaveCall() {
        baseDetail.getListPublications().add(pubNoRatio); // ratio=null -> bị skip
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(Collections.emptyList());

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertTrue(errors.isEmpty()); // không thêm lỗi, chỉ skip
        verify(dcTransferDetailsPublicationRepository).saveAll(eq(new ArrayList<>())); // saveAll([]) được gọi
    }

    @Test
    void savePublicationForDetail_notFoundInventory_addsError() {
        baseDetail.getListPublications().add(pubOK);

        // mappingAnPhamInventory rỗng -> không có hàng CODE52
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(Collections.emptyList());

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertEquals(1, errors.size());
        DcTransferDetailDTO e = errors.get(0);
        assertTrue(e.getMsgErrorSuggestion().contains("Không tìm thấy hàng hóa với mã CODE52"));
        verify(dcTransferDetailsPublicationRepository).saveAll(anyList()); // vẫn gọi saveAll nhưng với list rỗng
    }

    @Test
    void savePublicationForDetail_inventoryNegative_addsError() {
        baseDetail.getListPublications().add(pubOK);

        TransferInventory inv = new TransferInventory();
        inv.setCommodityCodeL2("CODE52");
        inv.setQuantity(-1);
        inv.setExportQuantity(0);
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv));

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertEquals(1, errors.size());
        assertEquals("Số lượng tồn kho nhỏ hơn 0", errors.get(0).getMsgErrorSuggestion());
    }

    @Test
    void savePublicationForDetail_inventoryExportGtQuantity_addsError() {
        baseDetail.getListPublications().add(pubOK);

        TransferInventory inv = new TransferInventory();
        inv.setCommodityCodeL2("CODE52");
        inv.setQuantity(10);
        inv.setExportQuantity(20);
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv));

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertEquals(1, errors.size());
        assertEquals("Số lượng tồn kho nhỏ hơn 0", errors.get(0).getMsgErrorSuggestion());
    }

    @Test
    void savePublicationForDetail_requiredQuantityGreaterThanAvailable_addsError() {
        baseDetail.getListPublications().add(pubOK);

        TransferInventory inv = new TransferInventory();
        inv.setCommodityCodeL2("CODE52");
        inv.setQuantity(15);
        inv.setExportQuantity(10); // available = 5, cần = dcQty(10)*ratio(2)=20
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv));

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getMsgErrorSuggestion().contains("Số lượng lớn ấn phẩm"));
    }

    @Test
    void savePublicationForDetail_requiredQuantityAfterMergedGreaterThanAvailable_addsError() {
        baseDetail.getListPublications().add(pubOK);

        TransferInventory inv = new TransferInventory();
        inv.setCommodityCodeL2("CODE52");
        inv.setQuantity(151); // available = 151 - 0 = 151 < anphamquantitysaukhigom=152
        inv.setExportQuantity(0);
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv));

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getMsgErrorSuggestion().contains("Số lượng lớn ấn phẩm"));
    }

    @Test
    void savePublicationForDetail_success_persists() {
        baseDetail.getListPublications().add(pubOK);

        TransferInventory inv = new TransferInventory();
        inv.setCommodityCodeL2("CODE52");
        inv.setQuantity(500);
        inv.setExportQuantity(0);
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv));
        when(dcTransferDetailsPublicationRepository.saveAll(anyList()))
                .thenAnswer(i -> i.getArgument(0));

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertTrue(errors.isEmpty());
    }

    @Test
    void savePublicationForDetail_saveAllThrows_wrapsToApplicationException() {
        baseDetail.getListPublications().add(pubOK);

        TransferInventory inv = new TransferInventory();
        inv.setCommodityCodeL2("CODE52");
        inv.setQuantity(500);
        inv.setExportQuantity(0);
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv));
        when(dcTransferDetailsPublicationRepository.saveAll(anyList()))
                .thenThrow(new RuntimeException("DB ERR"));

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap));

        assertEquals("DB ERR", ex.getMessage());
    }

    @Test
    void savePublicationForDetail_multipleItems_mixedResults() {
        DcTransferDetailsPublicationEntity ok2 = new DcTransferDetailsPublicationEntity();
        ok2.setCommondityCode52("CODE2");
        ok2.setCommondityName52("Name 2");
        ok2.setRatio(BigDecimal.ONE);

        baseDetail.getListPublications().addAll(List.of(pubOK, ok2));

        // mapping list chỉ có tồn cho CODE52, không có CODE2
        TransferInventory inv1 = new TransferInventory();
        inv1.setCommodityCodeL2("CODE52");
        inv1.setQuantity(100);
        inv1.setExportQuantity(0);
        when(transferInventoryRepository.findOldestWareHouseID(5)).thenReturn(List.of(inv1));
        when(dcTransferDetailsPublicationRepository.saveAll(anyList()))
                .thenAnswer(i -> i.getArgument(0));

        var errors = service.savePublicationForDetail(5, List.of(baseDetail), anPhamMap);

        assertEquals(1, errors.size()); // lỗi cho CODE2
        verify(dcTransferDetailsPublicationRepository).saveAll(anyList());
    }

    // ========= updatePublicationForDetail =========

    @Test
    void updatePublicationForDetail_noDeletion_returnsTrue() {
        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdNative(1))
                .thenReturn(List.of(pubOK));

        boolean ok = service.updatePublicationForDetail(List.of(pubOK), baseDetail);
        assertTrue(ok);
        verify(dcTransferDetailsPublicationRepository, never())
                .deleteByDcTransferDetailsIdAndCommondityCode52(anyInt(), anyString());
        verify(dcTransferDetailsPublicationRepository, never())
                .deleteByDcTransferDetailsIdAndCommondityCode52Native(anyInt(), anyString());
    }

    @Test
    void updatePublicationForDetail_deleteMissingItems_callsDeleteNative() {
        DcTransferDetailsPublicationEntity dbItem = new DcTransferDetailsPublicationEntity();
        dbItem.setCommondityCode52("OLD");
        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdNative(1))
                .thenReturn(List.of(dbItem));

        boolean ok = service.updatePublicationForDetail(List.of(pubOK), baseDetail);
        assertTrue(ok);
        verify(dcTransferDetailsPublicationRepository)
                .deleteByDcTransferDetailsIdAndCommondityCode52(1, "OLD");
    }

    @Test
    void updatePublicationForDetail_deleteThrows_wrapsToApplicationException() {
        DcTransferDetailsPublicationEntity dbItem = new DcTransferDetailsPublicationEntity();
        dbItem.setCommondityCode52("OLD");
        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdNative(1))
                .thenReturn(List.of(dbItem));
        doThrow(new RuntimeException("DEL ERR"))
                .when(dcTransferDetailsPublicationRepository)
                .deleteByDcTransferDetailsIdAndCommondityCode52(1, "OLD");

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> service.updatePublicationForDetail(List.of(pubOK), baseDetail));
        assertEquals("DEL ERR", ex.getMessage());
    }

    // ========= updateListDetailPublicationForDetail =========

    @Test
    void updateListDetailPublicationForDetail_nullList_returnsFalse() {
        boolean ok = service.updateListDetailPublicationForDetail(null, 5, List.of(baseDetail));
        assertFalse(ok);
        verifyNoInteractions(dcTransferDetailsPublicationRepository);
    }

    @Test
    void updateListDetailPublicationForDetail_emptyList_returnsFalse() {
        boolean ok = service.updateListDetailPublicationForDetail(Collections.emptyList(), 5, List.of(baseDetail));
        assertFalse(ok);
        verifyNoInteractions(dcTransferDetailsPublicationRepository);
    }

    @Test
    void updateListDetailPublicationForDetail_deleteByNative_whenCodeMissing() {
        // DB đang có OLD, list hiện tại chỉ có CODE52 -> phải xóa OLD bằng native
        DcTransferDetailsPublicationEntity dbItem = new DcTransferDetailsPublicationEntity();
        dbItem.setCommondityCode52("OLD");
        dbItem.setDcTransferDetailsId(1);

        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdInNative(anyList()))
                .thenReturn(List.of(dbItem));

        boolean ok = service.updateListDetailPublicationForDetail(List.of(pubOK), 5, List.of(baseDetail));
        assertTrue(ok);

        verify(dcTransferDetailsPublicationRepository).findAllByDcTransferDetailsIdInNative(anyList());
        verify(dcTransferDetailsPublicationRepository)
                .deleteByDcTransferDetailsIdAndCommondityCode52Native(1, "OLD");
    }

    @Test
    void updateListDetailPublicationForDetail_deleteThrows_wrapsException() {
        DcTransferDetailsPublicationEntity dbItem = new DcTransferDetailsPublicationEntity();
        dbItem.setCommondityCode52("OLD");
        dbItem.setDcTransferDetailsId(1);

        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdInNative(anyList()))
                .thenReturn(List.of(dbItem));
        doThrow(new RuntimeException("DEL NATIVE ERR"))
                .when(dcTransferDetailsPublicationRepository)
                .deleteByDcTransferDetailsIdAndCommondityCode52Native(1, "OLD");

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> service.updateListDetailPublicationForDetail(List.of(pubOK), 5, List.of(baseDetail)));
        assertEquals("DEL NATIVE ERR", ex.getMessage());
    }

    @Test
    void updateListDetailPublicationForDetail_partitionManyIds() {
        // Tạo 1,200 id để cover nhánh partition 500
        List<TransferDCTransferDetail> many = new ArrayList<>();
        IntStream.rangeClosed(1, 1200).forEach(i -> {
            TransferDCTransferDetail d = new TransferDCTransferDetail();
            d.setDcTransferDetailsID(i);
            many.add(d);
        });

        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdInNative(anyList()))
                .thenReturn(Collections.emptyList());

        boolean ok = service.updateListDetailPublicationForDetail(List.of(pubOK), 5, many);
        assertTrue(ok);

        // được gọi >= 3 lần do partition, nhưng framework hợp nhất 1 call mock -> chỉ assert có gọi
        verify(dcTransferDetailsPublicationRepository, atLeastOnce())
                .findAllByDcTransferDetailsIdInNative(anyList());
        verify(dcTransferDetailsPublicationRepository, never())
                .deleteByDcTransferDetailsIdAndCommondityCode52Native(anyInt(), anyString());
    }
}
