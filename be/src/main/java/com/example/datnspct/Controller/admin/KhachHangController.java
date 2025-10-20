package com.example.datnspct.Controller.admin;

import com.example.datnspct.Repository.KhachHangRepository;
import com.example.datnspct.Service.KhachHangService;
import com.example.datnspct.dto.KhachHangDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import jakarta.validation.ConstraintViolationException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/api/khachhang")
public class KhachHangController {

    @Autowired
    private KhachHangService khachHangService;

    @Autowired
    private KhachHangRepository khachHangRepository;

    // Tạo mới
    @PostMapping
    public ResponseEntity<KhachHangDTO> taoKhachHang(@Valid @RequestBody KhachHangDTO khachHangDTO) {
        KhachHangDTO khachHangDaTao = khachHangService.taoKhachHang(khachHangDTO);
        return ResponseEntity.ok(khachHangDaTao);
    }

    // Lấy theo ID
    @GetMapping("/{id}")
    public ResponseEntity<KhachHangDTO> layKhachHangTheoId(@PathVariable Integer id) {
        KhachHangDTO khachHangDTO = khachHangService.layKhachHangTheoId(id);
        return ResponseEntity.ok(khachHangDTO);
    }

    // Lấy tất cả hoặc tìm kiếm với trạng thái
    @GetMapping
    public ResponseEntity<Page<KhachHangDTO>> layTatCaKhachHang(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean trangThai) {
        Pageable pageable = PageRequest.of(page, size);
        Page<KhachHangDTO> khachHangPage;
        if (search != null && !search.isEmpty() || trangThai != null) {
            khachHangPage = khachHangService.searchKhachHang(search != null ? search : "", trangThai, pageable);
        } else {
            khachHangPage = khachHangService.layTatCaKhachHang(pageable);
        }
        return ResponseEntity.ok(khachHangPage);
    }

    @GetMapping("/khuyen-mai")
    public ResponseEntity<Page<KhachHangDTO>> layTatCaKHInKhuyenMai(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean trangThai) {
        Pageable pageable = PageRequest.of(page, size);
        Page<KhachHangDTO> khachHangPage;
        if (search != null && !search.isEmpty()) {
            khachHangPage = khachHangService.searchKhachHang(search, trangThai, pageable);
        } else {
            khachHangPage = khachHangService.layTatCaKhachHang(pageable);
        }
        return ResponseEntity.ok(khachHangPage);
    }

    // Cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<KhachHangDTO> capNhatKhachHang(@PathVariable Integer id, @Valid @RequestBody KhachHangDTO khachHangDTO) {
        KhachHangDTO khachHangDaCapNhat = khachHangService.capNhatKhachHang(id, khachHangDTO);
        return ResponseEntity.ok(khachHangDaCapNhat);
    }

    // Xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> xoaKhachHang(@PathVariable Integer id) {
        khachHangService.xoaKhachHang(id);
        return ResponseEntity.noContent().build();
    }

    // Exception handler cho validation errors
    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> 
            errors.put(violation.getPropertyPath().toString(), violation.getMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}