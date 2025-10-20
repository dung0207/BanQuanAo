package com.example.datnspct.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KhuyenMaiDTO {
    private Integer id;
    private String tenVoucher;
    private String hinhThucGiam; // PHAN_TRAM, SO_TIEN
    private BigDecimal mucGiam;
    private BigDecimal giaGiam;
    private BigDecimal giaTriDonHangToiThieu;
    private Integer soLuong; // Số lượng còn lại (tongSoLuong - daSuDung)
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private boolean trangThai;
    private boolean daSuDung;
}