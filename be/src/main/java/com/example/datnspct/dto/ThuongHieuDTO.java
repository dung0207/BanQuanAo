package com.example.datnspct.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThuongHieuDTO {
    private Integer idTH;
    private String maTH;
    private String tenTH;
    private Boolean trangThai;
}
