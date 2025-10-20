package com.example.datnspct.Service;

import com.example.datnspct.Entity.Img;
import com.example.datnspct.Entity.SanPham;
import com.example.datnspct.Entity.SanPhamChiTiet;
import com.example.datnspct.Entity.DanhMuc;
import com.example.datnspct.Entity.ThuongHieu;
import com.example.datnspct.Entity.ChatLieu;
import com.example.datnspct.Repository.ImgRepository;
import com.example.datnspct.Repository.SanPhamChiTietRepository;
import com.example.datnspct.Repository.SanPhamRepository;
import com.example.datnspct.Repository.DanhMucRepository;
import com.example.datnspct.Repository.ThuongHieuRepository;
import com.example.datnspct.Repository.ChatLieuRepository;
import com.example.datnspct.dto.SanPhamDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SanPhamService {

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private ThuongHieuRepository thuongHieuRepository;

    @Autowired
    private ChatLieuRepository chatLieuRepository;

    @Autowired
    private ImgRepository imgRepository;

    private SanPhamDTO chuyenSangDTO(SanPham sanPham) {
        SanPhamDTO dto = new SanPhamDTO();
        dto.setIdSP(sanPham.getId());
        dto.setMaSP(sanPham.getMaSP());
        dto.setTenSP(sanPham.getTenSP());
        dto.setNgayTao(sanPham.getNgayTao());
        dto.setMoTa(sanPham.getMoTa());
        dto.setTrangThai(sanPham.getTrangThai());

        // Tính tổng số lượng từ SanPhamChiTiet
        List<SanPhamChiTiet> chiTiets = sanPhamChiTietRepository.findBySanPhamId(sanPham.getId());
        int tongSoLuong = chiTiets.stream()
                .mapToInt(SanPhamChiTiet::getSoLuong)
                .sum();
        dto.setTongSoLuongSanPham(tongSoLuong);

        // Tính giá trung bình từ SanPhamChiTiet
        if (!chiTiets.isEmpty()) {
            BigDecimal giaTrungBinh = chiTiets.stream()
                    .map(SanPhamChiTiet::getGia)
                    .filter(gia -> gia != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(chiTiets.size()), 2, BigDecimal.ROUND_HALF_UP);
            dto.setGia(giaTrungBinh);
        } else {
            dto.setGia(BigDecimal.ZERO);
        }

        // Thiết lập các trường quan hệ
        if (sanPham.getDanhMuc() != null) {
            dto.setIdDanhMuc(sanPham.getDanhMuc().getIdDM());
        }
        if (sanPham.getThuongHieu() != null) {
            dto.setIdThuongHieu(sanPham.getThuongHieu().getIdTH());
        }
        if (sanPham.getChatLieu() != null) {
            dto.setIdChatLieu(sanPham.getChatLieu().getIdCL());
        }

        return dto;
    }

    private SanPham chuyenSangEntity(SanPhamDTO dto) {
        SanPham sanPham = new SanPham();
        sanPham.setId(dto.getIdSP());
        sanPham.setMaSP(dto.getMaSP());
        sanPham.setTenSP(dto.getTenSP());
        sanPham.setNgayTao(dto.getNgayTao());
        sanPham.setMoTa(dto.getMoTa());
        sanPham.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : true);

        // Thiết lập các trường quan hệ
        if (dto.getIdDanhMuc() != null) {
            DanhMuc danhMuc = danhMucRepository.findById(dto.getIdDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
            sanPham.setDanhMuc(danhMuc);
        }
        if (dto.getIdThuongHieu() != null) {
            ThuongHieu thuongHieu = thuongHieuRepository.findById(dto.getIdThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại"));
            sanPham.setThuongHieu(thuongHieu);
        }
        if (dto.getIdChatLieu() != null) {
            ChatLieu chatLieu = chatLieuRepository.findById(dto.getIdChatLieu())
                    .orElseThrow(() -> new RuntimeException("Chất liệu không tồn tại"));
            sanPham.setChatLieu(chatLieu);
        }

        return sanPham;
    }

    public SanPhamDTO taoSanPham(SanPhamDTO dto) {
        // Kiểm tra dữ liệu đầu vào
        if (dto.getTenSP() == null || dto.getTenSP().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }

        SanPham sanPham = new SanPham();
        sanPham.setTenSP(dto.getTenSP());
        sanPham.setMoTa(dto.getMoTa());
        sanPham.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : true);
        sanPham.setMaSP(generateMaSP());
        sanPham.setNgayTao(new Date());

        // Thiết lập các trường quan hệ
        if (dto.getIdDanhMuc() != null) {
            DanhMuc danhMuc = danhMucRepository.findById(dto.getIdDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
            sanPham.setDanhMuc(danhMuc);
        }
        if (dto.getIdThuongHieu() != null) {
            ThuongHieu thuongHieu = thuongHieuRepository.findById(dto.getIdThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại"));
            sanPham.setThuongHieu(thuongHieu);
        }
        if (dto.getIdChatLieu() != null) {
            ChatLieu chatLieu = chatLieuRepository.findById(dto.getIdChatLieu())
                    .orElseThrow(() -> new RuntimeException("Chất liệu không tồn tại"));
            sanPham.setChatLieu(chatLieu);
        }

        SanPham sanPhamDaLuu = sanPhamRepository.save(sanPham);
        return chuyenSangDTO(sanPhamDaLuu);
    }

    private String generateMaSP() {
        Long count = sanPhamRepository.count();
        return String.format("SP%03d", count + 1);
    }

    public SanPhamDTO laySanPhamTheoId(Integer id) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        return chuyenSangDTO(sanPham);
    }

    public List<SanPhamDTO> layTatCaSanPham() {
        return sanPhamRepository.findAll().stream()
                .map(this::chuyenSangDTO)
                .collect(Collectors.toList());
    }

    public Page<SanPhamDTO> findByFilters(Pageable pageable, String keyword, Boolean status, Integer[] danhMuc, Integer[] thuongHieu, Integer[] chatLieu) {
        Page<SanPham> sanPhamPage = sanPhamRepository.findByFilters(keyword, status, danhMuc, thuongHieu, chatLieu, pageable);
        return sanPhamPage.map(this::chuyenSangDTO);
    }

    public SanPhamDTO capNhatSanPham(Integer id, SanPhamDTO dto) {
        // Tìm sản phẩm
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        // Kiểm tra dữ liệu đầu vào
        if (dto.getTenSP() == null || dto.getTenSP().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }

        // Cập nhật các trường
        sanPham.setTenSP(dto.getTenSP());
        sanPham.setMoTa(dto.getMoTa());
        sanPham.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : true);

        // Cập nhật các trường quan hệ
        if (dto.getIdDanhMuc() != null) {
            DanhMuc danhMuc = danhMucRepository.findById(dto.getIdDanhMuc())
                    .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại"));
            sanPham.setDanhMuc(danhMuc);
        }
        if (dto.getIdThuongHieu() != null) {
            ThuongHieu thuongHieu = thuongHieuRepository.findById(dto.getIdThuongHieu())
                    .orElseThrow(() -> new RuntimeException("Thương hiệu không tồn tại"));
            sanPham.setThuongHieu(thuongHieu);
        }
        if (dto.getIdChatLieu() != null) {
            ChatLieu chatLieu = chatLieuRepository.findById(dto.getIdChatLieu())
                    .orElseThrow(() -> new RuntimeException("Chất liệu không tồn tại"));
            sanPham.setChatLieu(chatLieu);
        }

        SanPham sanPhamDaCapNhat = sanPhamRepository.save(sanPham);
        return chuyenSangDTO(sanPhamDaCapNhat);
    }

    public void xoaSanPham(Integer id) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        sanPhamRepository.delete(sanPham);
    }

    public Page<SanPhamDTO> findAll(String tenSP, Boolean status, Pageable pageable) {
        // Xử lý trường hợp status null
        if (status == null) {
            return sanPhamRepository.findByTenSPContainingAndTrangThai(tenSP != null ? tenSP : "", null, pageable)
                    .map(this::chuyenSangDTO);
        } else {
            return sanPhamRepository.findByTenSPContainingAndTrangThai(tenSP != null ? tenSP : "", status, pageable)
                    .map(this::chuyenSangDTO);
        }
    }
}