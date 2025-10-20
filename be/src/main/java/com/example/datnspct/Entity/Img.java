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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Img")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Img {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdImg")
    private Integer idImg;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IdSPCT", referencedColumnName = "IdSPCT", nullable = false)
    @JsonIgnore
    private SanPhamChiTiet sanPhamChiTiet;

    @Column(name = "link", length = 500, nullable = false)
    private String link;

    @Column(name = "daiDien", nullable = false)
    private Boolean daiDien = false; // true = ảnh đại diện, false = ảnh phụ
}
