package com.example.datnspct.Service;

import com.example.datnspct.Entity.GioHang;
import com.example.datnspct.Entity.GioHangCT;
import com.example.datnspct.Entity.Img;
import com.example.datnspct.Entity.KhachHang;
import com.example.datnspct.Entity.MauSac;
import com.example.datnspct.Entity.SanPham;
import com.example.datnspct.Entity.SanPhamChiTiet;
import com.example.datnspct.Entity.Size;
import com.example.datnspct.Entity.TaiKhoan;
import com.example.datnspct.Repository.GioHangCTRepository;
import com.example.datnspct.Repository.GioHangRepository;
import com.example.datnspct.Repository.ImgRepository;
import com.example.datnspct.Repository.KhachHangRepository;
import com.example.datnspct.Repository.MauSacRepository;
import com.example.datnspct.Repository.SanPhamChiTietRepository;
import com.example.datnspct.Repository.SizeRepository;
import com.example.datnspct.Repository.login.TaiKhoanRepository;
import com.example.datnspct.dto.GioHangCTDTO;
import com.example.datnspct.dto.GioHangDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GioHangService {
    @Autowired
    private GioHangRepository gioHangRepository;
    @Autowired
    private TaiKhoanRepository taiKhoanRepository;
    @Autowired
    private KhachHangRepository khachHangRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private GioHangCTRepository gioHangCTRepository;
    @Autowired
    private MauSacRepository mauSacRepository;
    @Autowired
    private SizeRepository sizeRepository;
    @Autowired
    private ImgRepository imgRepository;

    private GioHang toEntity(GioHangDTO dto) {
        GioHang entity = new GioHang();
        entity.setIdGH(dto.getIdGH());
        entity.setMaGH(dto.getMaGH());
        entity.setKhachHang(dto.getIdKH() != null ? khachHangRepository.findById(dto.getIdKH()).orElse(null) : null);
        entity.setTrangThai(dto.getTrangThai());
        entity.setNgayTao(dto.getNgayTao());
        entity.setNgaySua(dto.getNgaySua());
        return entity;
    }

    private GioHangDTO toDTO(GioHang entity) {
        GioHangDTO dto = new GioHangDTO();
        dto.setIdGH(entity.getIdGH());
        dto.setMaGH(entity.getMaGH());
        dto.setIdKH(entity.getKhachHang() != null ? entity.getKhachHang().getIdKH() : null);
        dto.setTrangThai(entity.getTrangThai());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgaySua(entity.getNgaySua());
        List<GioHangCT> chiTiets = entity.getGioHangChiTiets();
        System.out.println("toDTO: Fetched chiTiets for idGH=" + entity.getIdGH() + ", count=" + (chiTiets != null ? chiTiets.size() : 0));
        if (chiTiets != null && !chiTiets.isEmpty()) {
            chiTiets.forEach(ct -> {
                System.out.println("toDTO: Processing ChiTiet idGHCT=" + ct.getIdGHCT() + ", idSPCT=" + (ct.getSanPhamChiTiet() != null ? ct.getSanPhamChiTiet().getId() : "null"));
            });
            dto.setChiTiets(chiTiets.stream()
                    .filter(ct -> {
                        try {
                            toGioHangCTDTO(ct);
                            return true;
                        } catch (Exception e) {
                            System.out.println("toDTO: Skipping invalid ChiTiet idGHCT=" + ct.getIdGHCT() + ", error=" + e.getMessage());
                            return false;
                        }
                    })
                    .map(this::toGioHangCTDTO)
                    .collect(Collectors.toList()));
        } else {
            System.out.println("toDTO: No chiTiets found for idGH=" + entity.getIdGH());
            dto.setChiTiets(List.of());
        }
        System.out.println("toDTO: Returning ChiTiets count=" + dto.getChiTiets().size());
        return dto;
    }

    private GioHangCTDTO toGioHangCTDTO(GioHangCT chiTiet) {
        GioHangCTDTO dto = new GioHangCTDTO();
        dto.setIdGHCT(chiTiet.getIdGHCT());
        dto.setIdGH(chiTiet.getGioHang() != null ? chiTiet.getGioHang().getIdGH() : null);
        SanPhamChiTiet spct = chiTiet.getSanPhamChiTiet();

        if (spct == null) {
            System.out.println("toGioHangCTDTO: SanPhamChiTiet is null for idGHCT=" + chiTiet.getIdGHCT());
            dto.setTenSP("Sản phẩm không xác định");
            dto.setLink("https://placehold.co/150");
            dto.setMauSac("Mặc định");
            dto.setKichThuoc("M");
            dto.setSoLuong(chiTiet.getSoLuong());
            dto.setDonGia(chiTiet.getDonGia() != null ? chiTiet.getDonGia() : BigDecimal.valueOf(0));
            dto.setSanPhamCTSoLuong(0); // Gán mặc định nếu spct null
            return dto;
        }

        dto.setIdSPCT(spct.getId());
        SanPham sanPham = spct.getSanPham();

        if (sanPham == null) {
            System.out.println("toGioHangCTDTO: SanPham is null for idSPCT=" + spct.getId());
            dto.setTenSP("Sản phẩm không xác định");
        } else {
            dto.setTenSP(sanPham.getTenSP());
        }

        Img firstImage = imgRepository.findFirstBySanPhamChiTietId(spct.getId());
        dto.setLink(firstImage != null ? firstImage.getLink() : "https://placehold.co/150");

        MauSac mauSac = spct.getMauSac();
        dto.setMauSac(mauSac != null ? mauSac.getTenMS() : "Mặc định");

        Size size = spct.getSize();
        dto.setKichThuoc(size != null ? size.getTenSize() : "M");

        dto.setSoLuong(chiTiet.getSoLuong());
        dto.setDonGia(chiTiet.getDonGia() != null ? chiTiet.getDonGia() : BigDecimal.valueOf(0));
        dto.setSanPhamCTSoLuong(spct.getSoLuong()); // Thêm số lượng tồn kho

        System.out.println("toGioHangCTDTO: Converted idGHCT=" + dto.getIdGHCT() + ", tenSP=" + dto.getTenSP() + ", link=" + dto.getLink() + ", sanPhamCTSoLuong=" + dto.getSanPhamCTSoLuong());
        return dto;
    }

    @Transactional
    public GioHangDTO getByKHId(Integer idKH) {
        System.out.println("getByTaiKhoanId: Starting for idTK=" + idKH);

        GioHang gioHang = gioHangRepository.findByKhachHangIdKH(idKH)
                .orElseThrow(() -> {
                    RuntimeException e = new RuntimeException("Không tìm thấy giỏ hàng cho idTK=" + idKH);
                    System.out.println("getByTaiKhoanId: Error - " + e.getMessage());
                    return e;
                });

        GioHangDTO dto = toDTO(gioHang);
        System.out.println("getByTaiKhoanId: Returning GioHangDTO with id=" + dto.getIdGH() + ", chiTiets count=" + dto.getChiTiets().size());
        return dto;
    }

//    public void addToCart(Integer khachHang, String maKH, Integer idSPCT, Integer soLuong, String mauSac, String kichThuoc) {
//        System.out.println("addToCart: Starting for Customer=" + maKH + ", idSpct=" + idSPCT + ", soLuong=" + soLuong);
//        KhachHang kh = khachHangRepository.findByKhachHangIdKH(khachHang)
//                .orElseThrow(() -> {
//                    RuntimeException e = new RuntimeException("Khách hàng không tồn tại: " + maKH);
//                    System.out.println("getOrCreateByTaiKhoan: Error - " + e.getMessage());
//                    return e;
//                });
//
//        GioHang gioHang = gioHangRepository.findByKhachHangIdKH(kh.getIdKH())
//                .orElseGet(() -> {
//                    System.out.println("addToCart: Creating new GioHang for Customer=" + maKH);
//                    GioHang newGioHang = new GioHang();
//                    newGioHang.setMaGH("GH-" + maKH + "-" + System.currentTimeMillis());
//                    newGioHang.setIdKH(khachHang);
//                    newGioHang.setTrangThai(true);
//                    newGioHang.setNgayTao(LocalDateTime.now());
//                    newGioHang.setNgaySua(LocalDateTime.now());
//                    GioHang saved = gioHangRepository.save(newGioHang);
//                    System.out.println("addToCart: Created GioHang with id=" + saved.getIdGH());
//                    return saved;
//                });
//
//        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(idSPCT)
//                .orElseThrow(() -> {
//                    RuntimeException e = new RuntimeException("Không tìm thấy sản phẩm chi tiết: " + idSPCT);
//                    System.out.println("addToCart: Error - " + e.getMessage());
//                    return e;
//                });
//
//        GioHangCT gioHangCT = gioHangCTRepository.findByGioHangIdGHAndSanPhamChiTietId(gioHang.getIdGH(), idSPCT)
//                .orElseGet(() -> {
//                    System.out.println("addToCart: Creating new GioHangCT for GioHang id=" + gioHang.getIdGH());
//                    GioHangCT newChiTiet = new GioHangCT();
//                    newChiTiet.setGioHang(gioHang);
//                    newChiTiet.setSanPhamChiTiet(sanPhamChiTiet);
//                    newChiTiet.setSoLuong(0);
//                    newChiTiet.setDonGia(sanPhamChiTiet.getGia());
//                    return newChiTiet;
//                });
//
//        gioHangCT.setSoLuong(gioHangCT.getSoLuong() + soLuong);
//        gioHangCT.setDonGia(sanPhamChiTiet.getGia());
//        gioHangCTRepository.save(gioHangCT);
//        System.out.println("addToCart: Saved GioHangCT with idGH=" + gioHang.getIdGH() + ", idSpct=" + idSPCT);
//    }
//
//    public GioHangDTO getOrCreateByKhachHang(Integer khachHang, String maKH) {
//        System.out.println("getOrCreateByTaiKhoan: Starting for khachHang=" + khachHang);
//        KhachHang kh = khachHangRepository.findByKhachHangIdKH(khachHang)
//                .orElseThrow(() -> {
//                    RuntimeException e = new RuntimeException("Tài khoản không tồn tại: " + maKH);
//                    System.out.println("getOrCreateByTaiKhoan: Error - " + e.getMessage());
//                    return e;
//                });
//
//        GioHang gioHang = gioHangRepository.findByKhachHangIdKH(kh.getIdKH())
//                .orElseGet(() -> {
//                    System.out.println("getOrCreateByTaiKhoan: Creating new GioHang for taiKhoan=" + maKH);
//                    GioHang newGioHang = new GioHang();
//                    newGioHang.setMaGH("GH-" + maKH + "-" + System.currentTimeMillis());
//                    newGioHang.setIdKH(khachHang);
//                    newGioHang.setTrangThai(true);
//                    newGioHang.setNgayTao(LocalDateTime.now());
//                    newGioHang.setNgaySua(LocalDateTime.now());
//                    GioHang saved = gioHangRepository.save(newGioHang);
//                    System.out.println("getOrCreateByTaiKhoan: Created GioHang with id=" + saved.getIdGH());
//                    return saved;
//                });
//
//        if (gioHang.getKhachHang() == null) {
//            System.out.println("getOrCreateByTaiKhoan: Updating GioHang with KhachHang for taiKhoan=" + maKH);
//            gioHang.setIdKH(khachHang);
//            gioHang.setNgaySua(LocalDateTime.now());
//            gioHang = gioHangRepository.save(gioHang);
//        }
//
//        GioHangDTO dto = toDTO(gioHang);
//        System.out.println("getOrCreateByTaiKhoan: Returning GioHangDTO with id=" + dto.getIdGH());
//        return dto;
//    }

    public GioHangDTO create(GioHangDTO dto) {
        GioHang entity = toEntity(dto);
        GioHang saved = gioHangRepository.save(entity);
        return toDTO(saved);
    }

    public GioHangDTO getById(Integer id) {
        GioHang entity = gioHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));
        return toDTO(entity);
    }

    public List<GioHangDTO> getAll() {
        return gioHangRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public GioHangDTO update(Integer id, GioHangDTO dto) {
        GioHang entity = gioHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));
        entity.setMaGH(dto.getMaGH());
        entity.setKhachHang(dto.getIdKH() != null ? khachHangRepository.findById(dto.getIdKH()).orElse(null) : null);
        entity.setTrangThai(dto.getTrangThai());
        entity.setNgaySua(LocalDateTime.now());
        GioHang updated = gioHangRepository.save(entity);
        return toDTO(updated);
    }

    public void delete(Integer id) {
        GioHang entity = gioHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));
        gioHangRepository.delete(entity);
    }
}