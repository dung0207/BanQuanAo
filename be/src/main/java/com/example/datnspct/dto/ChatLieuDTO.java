package com.example.datnspct.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatLieuDTO {
    private Integer idCL;
    private String maCL;
    private String tenCL;
    private Boolean trangThai;
} 