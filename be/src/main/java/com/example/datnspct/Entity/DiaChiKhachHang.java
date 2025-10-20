package com.example.datnspct.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "DiaChiKhachHang")
@Data
//CREATE TABLE DiaChiKhachHang (
//        IdDiaChi INT IDENTITY(1,1) PRIMARY KEY,
//        IdKH INT NOT NULL,
//        DiaChiCuThe NVARCHAR(255) NOT NULL,
//        TinhThanh NVARCHAR(100) NOT NULL,
//        PhuongXa NVARCHAR(100) NOT NULL,
//        SoDienThoai VARCHAR(20),
//        GhiChu NVARCHAR(255),
//        TrangThai BIT DEFAULT 1,
//        FOREIGN KEY (IdKH) REFERENCES KhachHang(IdKH)
//        );
public class DiaChiKhachHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDiaChi;

    @ManyToOne
    @JoinColumn(name = "IdKH")
    private KhachHang khachHang;

    @Column(name = "DiaChiCuThe")
    private String diaChiCuThe;

    @Column(name = "TinhThanh")
    private String tinhThanh;

    @Column(name = "PhuongXa")
    private String phuongXa;

    @Column(name = "SoDienThoai")
    private String soDienThoai;

    @Column(name = "GhiChu")
    private String ghiChu;

    @Column(name = "macDinh")
    private Boolean macDinh;

    @Column(name = "TrangThai")
    private Boolean trangThai = true;

}
