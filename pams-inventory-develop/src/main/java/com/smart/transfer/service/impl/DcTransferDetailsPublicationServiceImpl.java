package com.smart.transfer.service.impl;

import com.smart.disposal_usage.model.constant.GlobalConstant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.print_material.repository.PrintMaterialCommodityTypeCategoryRepository;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.dto.DcTransferDetailDTO;
import com.smart.transfer.repository.DcTransferDetailsPublicationRepository;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.service.DcTransferDetailsPublicationService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DcTransferDetailsPublicationServiceImpl implements DcTransferDetailsPublicationService {

    private final DcTransferDetailsPublicationRepository dcTransferDetailsPublicationRepository;
    private final PrintMaterialCommodityTypeCategoryRepository printMaterialCommodityTypeCategoryRepository;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    private final TransferInventoryRepository transferInventoryRepository;

    @Override
    public List<DcTransferDetailsPublicationEntity> findAllByDcTransferDetailsId(Integer dcTransferDetailsId) {
        return dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdAndDeleted(dcTransferDetailsId, 0);
    }

    @Override
    @Transactional
    public List<DcTransferDetailDTO> savePublicationForDetail(Integer fromWareHouse,
                                                              List<TransferDCTransferDetail> details,
                                                              Map<String, TransferInventory> anPhamMap ) {


        List<TransferInventory> lstAnPhamInventory = transferInventoryRepository.findOldestWareHouseID(fromWareHouse);
        Map<String, TransferInventory> mappingAnPhamInventory = lstAnPhamInventory.stream()
                .filter(Objects::nonNull)
                .filter(el-> Strings.isNotBlank(el.getCommodityCodeL2()))
                .collect(Collectors.toMap(TransferInventory::getCommodityCodeL2,e->e,(e1,e2)->e1));

        List<DcTransferDetailDTO> transferDetailsError = new ArrayList<>();

        List<DcTransferDetailsPublicationEntity> res = new ArrayList<>();
        for (TransferDCTransferDetail detail : details) {
            var list = detail.getListPublications();
            if (CollectionUtils.isNotEmpty(list)) {
                list.forEach(t -> {
                    TransferDCTransferDetail clone = new TransferDCTransferDetail();
                    BeanUtils.copyProperties(detail, clone);
                    DcTransferDetailDTO inv = new DcTransferDetailDTO();
                    String key = detail.getToWarehouseID() + "-" + t.getCommondityCode52() + "-" + detail.getLocation();
                    TransferInventory existing = anPhamMap.get(key);
                    /// so luong sau khi nhan ratio
                    BigDecimal roundedUpsaukhigom = existing.getTotalAmount().setScale(0, RoundingMode.HALF_UP);
                    Integer anphamquantitysaukhigom = roundedUpsaukhigom.intValue();


                    if (t.getRatio() == null) {
                        log.info("An pham - detail khong co ratio");
                        return;
                    }
                    TransferInventory anphamInventory = mappingAnPhamInventory.get(t.getCommondityCode52());
                    BigDecimal result = BigDecimal.valueOf(detail.getDcQuantityTransfer())
                            .multiply(t.getRatio());
                    BigDecimal roundedUp = result.setScale(0, RoundingMode.HALF_UP);
                    int anphamquantity = roundedUp.intValue();

                    if (anphamInventory == null) {
//                throw new ApplicationException("Không tìm thấy hàng hóa với mã " + t.getCommondityCode52() + " trong kho");
//                log.error("Không tìm thấy hàng hóa với mã " + t.getCommondityCode52() + " trong kho");
                        inv.setMsgErrorSuggestion("Không tìm thấy hàng hóa với mã " + t.getCommondityCode52() + " trong kho");
                        inv.setCommodityNameL2(t.getCommondityName52());
//                inv.setCommodityCodeL2("Ấn phẩm: " + t.getCommondityCode52());
                        inv.setCommodityCodeL2(t.getCommondityCode52());
                        inv.setInventoryID(t.getIdPublication());

                        inv.setContractNo(detail.getCommodityNameL2()); // tên hàng hóa
                        inv.setAssignmentCode(detail.getCommodityCodeL2()); // code hàng hóa
                        inv.setLocation(detail.getLocation()); // Nơi in

                        log.error("Không tìm thấy hàng hóa với mã {} trong kho", t.getCommondityCode52());
                        transferDetailsError.add(inv);

                    } else if (anphamInventory.getQuantity() < 0 || anphamInventory.getQuantity() < anphamInventory.getExportQuantity()) {
                        inv.setMsgErrorSuggestion("Số lượng tồn kho nhỏ hơn 0");
                        inv.setCommodityNameL2(t.getCommondityName52());
                        inv.setCommodityCodeL2(t.getCommondityCode52());

                        inv.setContractNo(detail.getCommodityNameL2()); // tên hàng hóa
                        inv.setAssignmentCode(detail.getCommodityCodeL2()); // code hàng hóa
                        inv.setLocation(detail.getLocation()); // Nơi in
                        log.error("Số lượng tồn kho nhỏ hơn 0");
                        transferDetailsError.add(inv);
                    } else if (anphamquantity > anphamInventory.getQuantity() - anphamInventory.getExportQuantity()) {
                        inv.setMsgErrorSuggestion("Số lượng lớn ấn phẩm sẽ lớn hơn số lượng tồn kho");
                        inv.setCommodityNameL2(t.getCommondityName52());
                        inv.setCommodityCodeL2(t.getCommondityCode52());

                        inv.setContractNo(detail.getCommodityNameL2()); // tên hàng hóa
                        inv.setAssignmentCode(detail.getCommodityCodeL2()); // code hàng hóa
                        inv.setLocation(detail.getLocation()); // Nơi in
                        log.error("Số lượng lớn ấn phẩm sẽ lớn hơn số lượng tồn kho");
                        transferDetailsError.add(inv);
                    } else if (anphamquantitysaukhigom > anphamInventory.getQuantity() - anphamInventory.getExportQuantity()) {
                        inv.setMsgErrorSuggestion("Số lượng lớn ấn phẩm sẽ lớn hơn số lượng tồn kho");
                        inv.setCommodityNameL2(t.getCommondityName52());
                        inv.setCommodityCodeL2(t.getCommondityCode52());

                        inv.setContractNo(detail.getCommodityNameL2()); // tên hàng hóa
                        inv.setAssignmentCode(detail.getCommodityCodeL2()); // code hàng hóa
                        inv.setLocation(detail.getLocation()); // Nơi in
                        log.error("Số lượng lớn ấn phẩm sẽ lớn hơn số lượng tồn kho");
                        transferDetailsError.add(inv);
                    } else {
                        DcTransferDetailsPublicationEntity entity = new DcTransferDetailsPublicationEntity();
                        entity.setIdPublication(anphamInventory.getInventoryId());
                        entity.setDcTransferDetailsId(clone.getDcTransferDetailsID());
                        entity.setCommondityCode52(t.getCommondityCode52());
                        entity.setCommondityName52(t.getCommondityName52());
//                entity.setCommonGroupCode(t.getCommonGroupCode());
                        entity.setPrice(t.getPrice());
                        entity.setRatio(t.getRatio());
                        entity.setDeleted(GlobalConstant.NOT_DELETE);

                        res.add(entity);
                    }
                });
            }
        }

        try {
            dcTransferDetailsPublicationRepository.saveAll(res);
        } catch (Exception ex) {
            throw new ApplicationException(ex.getMessage());
        }
        return transferDetailsError;

    }


    @Override
    @Transactional
    public Boolean updatePublicationForDetail(List<DcTransferDetailsPublicationEntity> list,
                                              TransferDCTransferDetail detail
    ) {
        List<DcTransferDetailsPublicationEntity> dbList = dcTransferDetailsPublicationRepository
//                .findAllByDcTransferDetailsIdAndDeleted(detail.getDcTransferDetailsID(), 0);
                .findAllByDcTransferDetailsIdNative(detail.getDcTransferDetailsID());

        List<String> currentCodes = list.stream()
                .map(DcTransferDetailsPublicationEntity::getCommondityCode52)
                .toList();

        // Xoá các bản ghi trong DB mà không có trong list mới
        dbList.forEach(dbItem -> {
            if (!currentCodes.contains(dbItem.getCommondityCode52())) {
                try {
                    dcTransferDetailsPublicationRepository
                            .deleteByDcTransferDetailsIdAndCommondityCode52(detail.getDcTransferDetailsID(), dbItem.getCommondityCode52());

                } catch (Exception ex) {
                    throw new ApplicationException(ex.getMessage());
                }
            }
        });
        return true;
    }


    @Override
    @Transactional
    public Boolean updateListDetailPublicationForDetail(List<DcTransferDetailsPublicationEntity> list,
                                                        Integer fromWareHouse,
                                                        List<TransferDCTransferDetail> detailList
    ) {
        if(list == null || list.isEmpty()) {return false;}
        var lstDcTransferDetailsID = detailList.stream()
                        .filter(Objects::nonNull)
                                .map(TransferDCTransferDetail::getDcTransferDetailsID)
                                        .filter(Objects::nonNull).distinct().toList();
        if (CollectionUtils.isNotEmpty(lstDcTransferDetailsID)) {
            var lstDcTransferDetailsIDPartition = ListUtils.partition(lstDcTransferDetailsID, 500);
            var dbList = new ArrayList<>(lstDcTransferDetailsIDPartition.stream()
                    .flatMap(ids -> dcTransferDetailsPublicationRepository
                            .findAllByDcTransferDetailsIdInNative(ids).stream())
                    .toList());
            if (CollectionUtils.isNotEmpty(dbList)) {
                List<String> currentCodes = list.stream()
                        .map(DcTransferDetailsPublicationEntity::getCommondityCode52)
                        .collect(Collectors.toList());
                dbList.forEach(dbItem -> {
                    if (!currentCodes.contains(dbItem.getCommondityCode52())) {
                        try {
                            dcTransferDetailsPublicationRepository
//                                .deleteByDcTransferDetailsIdAndCommondityCode52(detail.getDcTransferDetailsID(), dbItem.getCommondityCode52());
                                    .deleteByDcTransferDetailsIdAndCommondityCode52Native(dbItem.getDcTransferDetailsId(), dbItem.getCommondityCode52());
                        } catch (Exception ex) {
                            log.error(ex.getMessage());
                            throw new ApplicationException(ex.getMessage());
                        }
                    }
                });
            }
        }
//        detailList.forEach(detail -> {
//            List<DcTransferDetailsPublicationEntity> dbList = dcTransferDetailsPublicationRepository
////                    .findAllByDcTransferDetailsIdAndDeleted(detail.getDcTransferDetailsID(), 0);
//                    .findAllByDcTransferDetailsIdNative(detail.getDcTransferDetailsID());
//
//            List<String> currentCodes = list.stream()
//                    .map(DcTransferDetailsPublicationEntity::getCommondityCode52)
//                    .collect(Collectors.toList());
//
//            // Xoá các bản ghi trong DB mà không có trong list mới
//            dbList.forEach(dbItem -> {
//                if (!currentCodes.contains(dbItem.getCommondityCode52())) {
//                    try {
//                        dcTransferDetailsPublicationRepository
////                                .deleteByDcTransferDetailsIdAndCommondityCode52(detail.getDcTransferDetailsID(), dbItem.getCommondityCode52());
//                                .deleteByDcTransferDetailsIdAndCommondityCode52Native(detail.getDcTransferDetailsID(), dbItem.getCommondityCode52());
//                    } catch (Exception ex) {
//                        log.error(ex.getMessage());
//                        throw new ApplicationException(ex.getMessage());
//                    }
//                }
//            });
//        });

        return true;
    }

}
