package com.smart.common.approval_process.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
@RequiredArgsConstructor
public enum StatusInvGoodsReceiptNoteEnum {
  S1_TAO_MOI(1, "Tạo mới"),
  P2_CHO_TCKT(2, "Chờ TCKT nhập kho"),
  P3_DA_HACH_TOAN(3, "Đã hạch toán"),
  P4_YC_BO_SUNG_HO_SO(4, "Yêu cầu bổ sung hồ sơ"),
  P5_TU_CHOI(5, "Từ chối"),
  P6_GHI_NHAN_CHI_PHI(6, "Ghi nhận chi phí"),
  P_OTHER(-1, "Khác");

  private static final Map<Integer, StatusInvGoodsReceiptNoteEnum> mapIds =
      Arrays.stream(values())
          .collect(Collectors.toMap(StatusInvGoodsReceiptNoteEnum::getStatus, Function.identity()));
  private final Integer status;

  private final String statusName;

  public static StatusInvGoodsReceiptNoteEnum get(Integer status) {
    return mapIds.get(status);
  }

  public static StatusInvGoodsReceiptNoteEnum getOrDefault(Integer status) {
    return mapIds.getOrDefault(status, P_OTHER);
  }
}
