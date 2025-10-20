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
@Table(name = "ThuongHieu")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ThuongHieu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdThuongHieu")
    private Integer idTH;

    @Column(name = "MaThuongHieu", length = 50)
    private String maTH;

    @Column(name = "TenThuongHieu", length = 100)
    private String tenTH;

    @Column(name = "TrangThai")
    private Boolean trangThai;

}
