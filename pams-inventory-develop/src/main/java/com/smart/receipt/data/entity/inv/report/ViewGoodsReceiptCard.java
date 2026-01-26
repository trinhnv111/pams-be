package com.smart.receipt.data.entity.inv.report;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;
import org.springframework.data.annotation.Immutable;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewGoodsReceiptCard {
  private Long id;
  private String code;
  private Instant ngayNhap;
  private String hinhThuc;
  private String hinhThucCode;
  private String loaiThe;
  private String loaiTheCode;
  private String loaiSanPham;
  private String loaiSanPhamCode;
  private String tenPhoi;
  private String tenPhoiCode;
  private String chatLieu;
  private String chatLieuCode;
  private String soHopDong;
  private Instant ngayHopDong;
  private String nhaCungCap;
  private Long slTheoHd;
  private BigDecimal donGiaTheoHd;
  private BigDecimal slThucTe;
  private BigDecimal thanhTienThucTe;
  private String ghiChu;
}
