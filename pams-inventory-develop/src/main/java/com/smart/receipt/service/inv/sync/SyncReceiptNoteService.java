package com.smart.receipt.service.inv.sync;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import com.smart.client.utils.Utils;
import com.smart.constants.Constant;
import com.smart.receipt.data.dto.InputSyncGoodReceiptDTO;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNoteDetail;
import com.smart.receipt.data.entity.inv.InvInventory;
import com.smart.receipt.data.repository.inv.InvAssignmentProductRepository;
import com.smart.receipt.data.repository.inv.InvGoodsReceiptNoteDetailRepository;
import com.smart.receipt.data.repository.inv.InvGoodsReceiptNoteRepository;
import com.smart.receipt.data.repository.inv.InvInventoryRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class SyncReceiptNoteService {
  private final InvGoodsReceiptNoteRepository invGoodsReceiptNoteRepository;
  private final InvGoodsReceiptNoteDetailRepository invGoodsReceiptNoteDetailRepository;
  private final InvInventoryRepository invInventoryRepository;
  private final InvAssignmentProductRepository invAssignmentProductRepository;

  public List<String> getDataWaitingSync() {
    List<Integer> statusWaiting =
        List.of(
            Constant.InvGoodsReceiptStatus.INV_STATUS_5_WAITING_ACCOUNTING.getStatus(),
            Constant.InvGoodsReceiptStatus.INV_STATUS_6_ACCOUNTANT_REJECT.getStatus(),
            Constant.InvGoodsReceiptStatus.INV_STATUS_7_ENTRY_CREATED.getStatus(),
            Constant.InvGoodsReceiptStatus.INV_STATUS_8_WAITING_CONTROLLER_APPROVE.getStatus(),
            Constant.InvGoodsReceiptStatus.INV_STATUS_9_CONTROLLER_APPROVING.getStatus(),
            Constant.InvGoodsReceiptStatus.INV_STATUS_10_CONTROLLER_REJECT.getStatus(),
            Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());
    List<InvGoodsReceiptNote> goodReceiptDTOS =
        invGoodsReceiptNoteRepository.findAllByStatusInAndDeleted(statusWaiting, 0);
    if (CollectionUtils.isEmpty(goodReceiptDTOS)) {
      return Collections.emptyList();
    }
    return goodReceiptDTOS.stream().map(InvGoodsReceiptNote::getCode).collect(Collectors.toList());
  }

  public void updateStatusGoodsReceiptSync(List<InputSyncGoodReceiptDTO> goodReceiptDTOS) {
    Map<String, InputSyncGoodReceiptDTO> codes =
        goodReceiptDTOS.stream()
            .collect(
                toMap(
                    InputSyncGoodReceiptDTO::getGoodReceiptCode,
                    Function.identity(),
                    (r1, r2) -> r1));
    if (codes.isEmpty()) {
      return;
    }
    List<InvGoodsReceiptNote> dataGoodsReceiptNote =
        invGoodsReceiptNoteRepository.findAllByCodeIn(codes.keySet());
    if (CollectionUtils.isEmpty(dataGoodsReceiptNote)) {
      return;
    }
    for (InvGoodsReceiptNote goodReceiptDTO : dataGoodsReceiptNote) {
      if (codes.containsKey(goodReceiptDTO.getCode())) {
        goodReceiptDTO.setStatus(codes.get(goodReceiptDTO.getCode()).getStatus());
      }
    }
    invGoodsReceiptNoteRepository.saveAll(dataGoodsReceiptNote);
    // inset Inventory
    insertInventory(dataGoodsReceiptNote);
  }

  private void insertInventory(List<InvGoodsReceiptNote> dataGoodsReceiptNote) {
    if (CollectionUtils.isEmpty(dataGoodsReceiptNote)) {
      return;
    }
    LocalDateTime now = LocalDateTime.now();
    List<Long> goodsReceiptNoteId =
        dataGoodsReceiptNote.stream().map(InvGoodsReceiptNote::getId).toList();
    List<InvGoodsReceiptNoteDetail> receiptNoteDetailList =
        invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(goodsReceiptNoteId);
    Map<Long, List<InvGoodsReceiptNoteDetail>> receiptNoteDetailMap =
        receiptNoteDetailList.stream()
            .collect(
                Collectors.groupingBy(
                    InvGoodsReceiptNoteDetail::getGoodsReceiptNoteID,
                    Collectors.toCollection(ArrayList::new)));
    List<InvInventory> invInventories = new ArrayList<>();
    Map<Long, InvAssignmentProduct> assignmentProductMap =
        getInvAssignmentProducts(receiptNoteDetailList);

    for (InvGoodsReceiptNote goodsReceiptNote : dataGoodsReceiptNote) {
      if (Objects.equals(
          goodsReceiptNote.getStatus(),
          Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus())) {
        for (InvGoodsReceiptNoteDetail detail :
            receiptNoteDetailMap.get(goodsReceiptNote.getId())) {
          if (!Objects.isNull(detail)) {
            InvAssignmentProduct invAssignmentProduct =
                assignmentProductMap.getOrDefault(detail.getAssignmentProductId(), null);
            String inventoryParentId = null;
            if (!Objects.isNull(invAssignmentProduct)) {
              Optional<InvInventory> optional =
                  invInventoryRepository
                      .findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(
                          invAssignmentProduct.getCommodityTypeCategoryIDL2());
              if (optional.isPresent()) {
                inventoryParentId = optional.get().getInventoryParentId();
              }
              invInventories.add(
                  InvInventory.builder()
                      .commodityCodeL1(invAssignmentProduct.getCommodityCodeL1())
                      .commodityCodeL2(invAssignmentProduct.getCommodityCodeL2())
                      .commodityTypeCategoryID(invAssignmentProduct.getCommodityTypeCategoryIDL2())
                      .wareHouseID(goodsReceiptNote.getWarehouseID())
                      .goodsReceiptNoteDetailID(goodsReceiptNote.getId())
                      .commodityTypeCategoryIDL1(
                          invAssignmentProduct.getCommodityTypeCategoryIDL1())
                      .commodityTypeCategoryIDL2(
                          invAssignmentProduct.getCommodityTypeCategoryIDL2())
                      .commodityNameL1(invAssignmentProduct.getCommodityNameL1())
                      .commodityNameL2(invAssignmentProduct.getCommodityNameL2())
                      .quantity(invAssignmentProduct.getQuantity())
                      .unitPrice(invAssignmentProduct.getUnitPrice())
                      .totalAmount(invAssignmentProduct.getTotalQuantity())
                      .createdBy(Utils.currentUserId())
                      .deleted(0)
                      .createdDTG(now)
                      .inventoryParentId(inventoryParentId)
                      .build());
            }
          }
        }
      }
    }
    invInventoryRepository.saveAll(invInventories);
  }

  private Map<Long, InvAssignmentProduct> getInvAssignmentProducts(
      List<InvGoodsReceiptNoteDetail> receiptNoteDetailList) {
    if (CollectionUtils.isEmpty(receiptNoteDetailList)) {
      return new HashMap<>();
    }
    Set<Long> idAssignments =
        receiptNoteDetailList.stream()
            .map(InvGoodsReceiptNoteDetail::getAssignmentProductId)
            .collect(toSet());
    return invAssignmentProductRepository.findByAssignmentIdIn(idAssignments).stream()
        .collect(toMap(InvAssignmentProduct::getAssignmentProductId, Function.identity()));
  }
}
