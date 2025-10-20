package com.example.datnspct.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class KhachHangDTO {
    private Integer idKH;
    private String maKH;
    
    @NotBlank(message = "Tên khách hàng không được để trống")
    private String tenKH;
    
    private String gioiTinh;
    private LocalDate ngaySinh;
    
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;
    
    @NotBlank(message = "Số điện thoại không được để trống")
    private String sdt;
    
    private Integer idTK;
    private Boolean trangThai;
    private List<DiaChiKhachHangDTO> diaChiList;
}
