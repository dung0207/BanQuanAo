package com.example.datnspct.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "DanhMuc")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
//CREATE TABLE DanhMuc (
//        IdDM INT IDENTITY(1,1) PRIMARY KEY,
//        TenDM NVARCHAR(100) UNIQUE NOT NULL,
//        MaDM VARCHAR(50) NOT NULL UNIQUE,
//        TrangThai BIT DEFAULT 1
//        );
public class DanhMuc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdDM")
    private Integer idDM;

    @Column(name = "TenDM", length = 100)
    private String tenDM;

    @Column(name = "MaDM")
    private String maDM;

    @Column(name = "TrangThai")
    private Boolean trangThai;

}
