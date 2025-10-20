package com.example.datnspct.Service.login;

import com.example.datnspct.Entity.DiaChiKhachHang;
import com.example.datnspct.Entity.KhachHang;
import com.example.datnspct.Entity.NhanVien;
import com.example.datnspct.Entity.TaiKhoan;
import com.example.datnspct.Repository.DiaChiKhachHangRepository;
import com.example.datnspct.Repository.KhachHangRepository;
import com.example.datnspct.Repository.NhanVienRepository;
import com.example.datnspct.Repository.login.TaiKhoanRepository;
import com.example.datnspct.dto.login.RegisterRequest;
import com.example.datnspct.dto.login.RegisterRequestKhachHang;
import com.example.datnspct.dto.login.UserInfoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AccountDetailService implements UserDetailsService {
    private static final Logger logger = LoggerFactory.getLogger(AccountDetailService.class);

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private DiaChiKhachHangRepository diaChiKhachHangRepository;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String taiKhoan) throws UsernameNotFoundException {
        logger.info("Đang tải thông tin người dùng cho tài khoản: {}", taiKhoan);
        TaiKhoan account = taiKhoanRepository.findByTaiKhoan(taiKhoan)
                .orElseThrow(() -> {
                    logger.error("Tài khoản không tồn tại: {}", taiKhoan);
                    return new UsernameNotFoundException("Tài khoản không tồn tại: " + taiKhoan);
                });

        if (account.getTrangThai() != 1) {
            logger.warn("Tài khoản {} không hoạt động", taiKhoan);
            throw new UsernameNotFoundException("Tài khoản không hoạt động: " + taiKhoan);
        }

        logger.info("Tải thông tin người dùng thành công: {}", taiKhoan);
        return new User(
                account.getTaiKhoan(),
                account.getMatKhau(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + account.getChucVu()))
        );
    }

    public Map<String, Object> registerAdmin(RegisterRequest registerRequest) {
        if (taiKhoanRepository.findByTaiKhoan(registerRequest.getTaiKhoan()).isPresent()) {
            logger.warn("Tên đăng nhập {} đã tồn tại", registerRequest.getTaiKhoan());
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại!");
        }

        String maNV;
        long count = nhanVienRepository.count();
        do {
            maNV = String.format("NV%03d", count + 1);
            count++;
        } while (nhanVienRepository.findByMaNV(maNV).isPresent());

        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setTaiKhoan(registerRequest.getTaiKhoan());
        taiKhoan.setMatKhau(passwordEncoder.encode(registerRequest.getMatKhau()));
        taiKhoan.setChucVu("ADMIN");
        taiKhoan.setTrangThai(1);
        TaiKhoan savedTaiKhoan = taiKhoanRepository.save(taiKhoan);

        NhanVien nhanVien = new NhanVien();
        nhanVien.setMaNV(maNV);
        nhanVien.setTenNV(registerRequest.getTen());
        nhanVien.setGioiTinh(registerRequest.getGioiTinh());
        nhanVien.setSdt(registerRequest.getSdt());
        nhanVien.setNgaySinh(registerRequest.getNgaySinh());
        nhanVien.setDiaChi(registerRequest.getDiaChi());
        nhanVien.setEmail(registerRequest.getEmail());
        nhanVien.setTrangThai(true);
        nhanVien.setTaiKhoan(savedTaiKhoan);
        nhanVienRepository.save(nhanVien);

        Map<String, Object> response = new HashMap<>();
        response.put("idTK", savedTaiKhoan.getIdTK());
        response.put("taiKhoan", savedTaiKhoan.getTaiKhoan());
        response.put("chucVu", savedTaiKhoan.getChucVu());
        response.put("message", "Đăng ký tài khoản admin thành công!");
        return response;
    }

    public Map<String, Object> registerCustomer(RegisterRequestKhachHang registerRequestKhachHang) {
        if (taiKhoanRepository.findByTaiKhoan(registerRequestKhachHang.getTaiKhoan()).isPresent()) {
            logger.warn("Tên đăng nhập {} đã tồn tại", registerRequestKhachHang.getTaiKhoan());
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại!");
        }

        if (registerRequestKhachHang.getTenKH() == null || registerRequestKhachHang.getTenKH().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng là bắt buộc!");
        }
        if (registerRequestKhachHang.getGioiTinh() == null || registerRequestKhachHang.getGioiTinh().isEmpty()) {
            throw new IllegalArgumentException("Giới tính là bắt buộc!");
        }
        if (registerRequestKhachHang.getNgaySinh() == null) {
            throw new IllegalArgumentException("Ngày sinh là bắt buộc!");
        }
        if (registerRequestKhachHang.getSdt() == null || registerRequestKhachHang.getSdt().isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại là bắt buộc!");
        }
        if (registerRequestKhachHang.getEmail() == null || registerRequestKhachHang.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email là bắt buộc!");
        }
        if (registerRequestKhachHang.getDiaChiCuThe() == null || registerRequestKhachHang.getDiaChiCuThe().isEmpty() ||
                registerRequestKhachHang.getTinhThanh() == null || registerRequestKhachHang.getTinhThanh().isEmpty() ||
                registerRequestKhachHang.getPhuongXa() == null || registerRequestKhachHang.getPhuongXa().isEmpty()) {
            throw new IllegalArgumentException("Thông tin địa chỉ không đầy đủ!");
        }

        LocalDate ngaySinh = registerRequestKhachHang.getNgaySinh();
        if (ngaySinh.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày sinh phải trong quá khứ!");
        }

        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setTaiKhoan(registerRequestKhachHang.getTaiKhoan());
        taiKhoan.setMatKhau(passwordEncoder.encode(registerRequestKhachHang.getMatKhau()));
        taiKhoan.setChucVu("KHACH_HANG");
        taiKhoan.setTrangThai(1);
        TaiKhoan savedTaiKhoan = taiKhoanRepository.save(taiKhoan);

        KhachHang khachHang = new KhachHang();
        khachHang.setMaKH(generateCustomerCode());
        khachHang.setTenKH(registerRequestKhachHang.getTenKH());
        khachHang.setGioiTinh(registerRequestKhachHang.getGioiTinh());
        khachHang.setNgaySinh(ngaySinh);
        khachHang.setSdt(registerRequestKhachHang.getSdt());
        khachHang.setEmail(registerRequestKhachHang.getEmail());
        khachHang.setTrangThai(true);
        khachHang.setTaiKhoan(savedTaiKhoan);
        KhachHang savedKhachHang = khachHangRepository.save(khachHang);

        DiaChiKhachHang diaChi = new DiaChiKhachHang();
        diaChi.setKhachHang(savedKhachHang);
        diaChi.setDiaChiCuThe(registerRequestKhachHang.getDiaChiCuThe());
        diaChi.setTinhThanh(registerRequestKhachHang.getTinhThanh());
        diaChi.setPhuongXa(registerRequestKhachHang.getPhuongXa());
        diaChi.setSoDienThoai(registerRequestKhachHang.getSoDienThoai());
        diaChi.setGhiChu(registerRequestKhachHang.getGhiChu());
        diaChi.setTrangThai(true);
        diaChiKhachHangRepository.save(diaChi);

        Map<String, Object> response = new HashMap<>();
        response.put("idTK", savedTaiKhoan.getIdTK());
        response.put("taiKhoan", savedTaiKhoan.getTaiKhoan());
        response.put("chucVu", savedTaiKhoan.getChucVu());
        response.put("idKH", savedKhachHang.getIdKH());
        response.put("message", "Đăng ký thành công!");
        return response;
    }

    private String generateCustomerCode() {
        return "KH" + System.currentTimeMillis();
    }

    public Map<String, Object> getUserInfo(String taiKhoan) {
        TaiKhoan tk = taiKhoanRepository.findByTaiKhoan(taiKhoan)
                .orElseThrow(() -> {
                    logger.error("Tài khoản không tồn tại: {}", taiKhoan);
                    return new UsernameNotFoundException("Tài khoản không tồn tại: " + taiKhoan);
                });

        Map<String, Object> response = new HashMap<>();
        response.put("idTK", tk.getIdTK());
        response.put("taiKhoan", tk.getTaiKhoan());
        response.put("chucVu", tk.getChucVu());

        Optional<KhachHang> khachHang = khachHangRepository.findByTaiKhoanIdTK(tk.getIdTK());
        khachHang.ifPresent(kh -> {
            response.put("idKH", kh.getIdKH());
            response.put("userFullName", kh.getTenKH());
        });

        Optional<NhanVien> nhanVien = nhanVienRepository.findByTaiKhoanIdTK(tk.getIdTK());
        nhanVien.ifPresent(nv -> {
            response.put("idNV", nv.getIdNV());
            response.put("userFullName", nv.getTenNV());
        });

        return response;
    }
}