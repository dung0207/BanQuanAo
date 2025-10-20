package com.example.datnspct.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "GioHangCT")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
//CREATE TABLE GioHangCT (
//        IdGHCT INT IDENTITY(1,1) PRIMARY KEY,
//        IdGH INT NOT NULL,
//        IdSPCT INT NOT NULL,
//        SoLuong INT NOT NULL,
//        DonGia DECIMAL(18,2) NOT NULL,
//        FOREIGN KEY (IdGH) REFERENCES GioHang(IdGH),
//        FOREIGN KEY (IdSPCT) REFERENCES SanPhamCT(IdSPCT)
//        );
public class GioHangCT {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idGHCT;

    @ManyToOne
    @JoinColumn(name = "IdGH", referencedColumnName = "IdGH")
    private GioHang gioHang;

    @ManyToOne
    @JoinColumn(name = "IdSPCT", referencedColumnName = "IdSPCT")
    private SanPhamChiTiet sanPhamChiTiet;

    @Column(name = "SoLuong")
    private Integer soLuong;

    @Column(name = "DonGia")
    private BigDecimal donGia;
} 