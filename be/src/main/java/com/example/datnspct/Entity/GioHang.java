package com.example.datnspct.Entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "GioHang")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
//CREATE TABLE GioHang (
//        IdGH INT IDENTITY(1,1) PRIMARY KEY,
//        MaGH VARCHAR(50) UNIQUE NOT NULL,
//        IdKH INT NOT NULL,
//        TrangThai BIT DEFAULT 1,
//        NgayTao DATETIME DEFAULT GETDATE(),
//        NgaySua DATETIME NULL,
//        FOREIGN KEY (IdKH) REFERENCES KhachHang(IdKH)
//        );
public class GioHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdGH")
    private Integer idGH;

    @Column(name = "MaGH")
    private String maGH;

    @ManyToOne
    @JoinColumn(name = "IdKH", referencedColumnName = "IdKH")
    private KhachHang khachHang;

    @Column(name = "TrangThai")
    private Boolean trangThai;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgaySua")
    private LocalDateTime ngaySua;

    @OneToMany(mappedBy = "gioHang", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<GioHangCT> gioHangChiTiets;
}