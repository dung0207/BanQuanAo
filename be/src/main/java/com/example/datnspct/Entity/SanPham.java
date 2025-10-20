package com.example.datnspct.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
import lombok.Data;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "SanPham")
@Data
public class SanPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdSP")
    private Integer id;

    @Column(name = "MaSP", nullable = false, unique = true, length = 50)
    private String maSP;

    @Column(name = "TenSP", nullable = false, length = 100)
    private String tenSP;

    // Quan hệ với Thương hiệu
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "IdThuongHieu", nullable = false)
    private ThuongHieu thuongHieu;

    // Quan hệ với Danh mục
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "IdDM", nullable = false)
    private DanhMuc danhMuc;

    // Quan hệ với Chất liệu
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "IdChatLieu", nullable = false)
    private ChatLieu chatLieu;

    @Column(name = "NgayTao")
    private Date ngayTao;

    @Column(name = "MoTa", columnDefinition = "NVARCHAR(MAX)")
    private String moTa;

    @Column(name = "TrangThai")
    private Boolean trangThai;

    // Liên kết với bảng SanPhamCT
    @OneToMany(mappedBy = "sanPham", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<SanPhamChiTiet> sanPhamCTs;
}
