package com.example.datnspct.Service;

import com.example.datnspct.Entity.HoaDon;
import com.example.datnspct.Entity.HoaDonChiTiet;
import com.example.datnspct.Entity.Img;
import com.example.datnspct.Entity.SanPhamChiTiet;
import com.example.datnspct.Repository.HoaDonChiTietRepository;
import com.example.datnspct.Repository.HoaDonRepository;
import com.example.datnspct.Repository.SanPhamChiTietRepository;
import com.example.datnspct.dto.HoaDonChiTietDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HoaDonChiTietService {

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Transactional
    public HoaDonChiTietDTO createHoaDonChiTiet(HoaDonChiTietDTO dto) {
        System.out.println("Nhận yêu cầu tạo chi tiết hóa đơn: " + dto);

        // Kiểm tra tính hợp lệ
        HoaDon hoaDon = hoaDonRepository.findById(dto.getIdHD())
                .orElseThrow(() -> new IllegalArgumentException("Hóa đơn không tồn tại: " + dto.getIdHD()));
        SanPhamChiTiet sanPhamct = sanPhamChiTietRepository.findById(dto.getIdCtSanPham())
                .orElseThrow(() -> new IllegalArgumentException("Sản phẩm chi tiết không tồn tại: " + dto.getIdCtSanPham()));

        // Kiểm tra tồn kho
        if (sanPhamct.getSoLuong() < dto.getSoLuong()) {
            throw new IllegalArgumentException("Số lượng tồn kho không đủ: " + sanPhamct.getSoLuong() + " cho sản phẩm " + dto.getIdCtSanPham());
        }

        // Trừ số lượng tồn kho
        sanPhamct.setSoLuong(sanPhamct.getSoLuong() - dto.getSoLuong());
        sanPhamChiTietRepository.save(sanPhamct);
        System.out.println("Trừ số lượng tồn kho sản phẩm id=" + sanPhamct.getId() + ": từ " + (sanPhamct.getSoLuong() + dto.getSoLuong()) + " thành " + sanPhamct.getSoLuong());

        HoaDonChiTiet entity = new HoaDonChiTiet();
        entity.setHoaDon(hoaDon);
        entity.setSanPhamCT(sanPhamct);
        entity.setSoLuong(dto.getSoLuong());
        entity.setDonGia(dto.getDonGia());
        entity.setThanhTien(dto.getThanhTien() != null ? dto.getThanhTien() : dto.getDonGia().multiply(BigDecimal.valueOf(dto.getSoLuong())));
        entity.setNgayTao(dto.getNgayTao() != null ? dto.getNgayTao() : LocalDateTime.now());
        entity.setNgaySua(LocalDateTime.now());

        HoaDonChiTiet saved = hoaDonChiTietRepository.save(entity);
        System.out.println("Lưu chi tiết hóa đơn thành công: " + saved);
        return convertToDTO(saved);
    }

    private HoaDonChiTietDTO convertToDTO(HoaDonChiTiet entity) {
        HoaDonChiTietDTO dto = new HoaDonChiTietDTO();
        dto.setIdHDCT(entity.getIdHDCT());
        dto.setIdHD(entity.getHoaDon().getIdHD());
        dto.setIdCtSanPham(entity.getSanPhamCT().getId());
        dto.setIdSP(entity.getSanPhamCT().getSanPham().getId() != null ? entity.getSanPhamCT().getSanPham().getId() : null);
        dto.setMaSPCT(entity.getSanPhamCT().getMaSPCT());
        dto.setTenSanPham(entity.getSanPhamCT().getSanPham() != null ? entity.getSanPhamCT().getSanPham().getTenSP() : "N/A");
        dto.setTenSize(entity.getSanPhamCT().getSize() != null ? entity.getSanPhamCT().getSize().getTenSize() : "N/A");
        dto.setTenMauSac(entity.getSanPhamCT().getMauSac() != null ? entity.getSanPhamCT().getMauSac().getTenMS() : "N/A");
        dto.setTenThuongHieu(entity.getSanPhamCT().getSanPham() != null && entity.getSanPhamCT().getSanPham().getThuongHieu() != null
                ? entity.getSanPhamCT().getSanPham().getThuongHieu().getTenTH() : "N/A");
        dto.setTenChatLieu(entity.getSanPhamCT().getSanPham() != null && entity.getSanPhamCT().getSanPham().getChatLieu() != null
                ? entity.getSanPhamCT().getSanPham().getChatLieu().getTenCL() : "N/A");
        // Xử lý Ảnh Giày: Lấy link của ảnh đại diện (daiDien=true) hoặc ảnh đầu tiên
        String defaultImage = "https://via.placeholder.com/60";
        if (entity.getSanPhamCT().getImages() != null && !entity.getSanPhamCT().getImages().isEmpty()) {
            String imageLink = entity.getSanPhamCT().getImages().stream()
                    .filter(Img::getDaiDien)
                    .findFirst()
                    .map(Img::getLink)
                    .orElseGet(() -> entity.getSanPhamCT().getImages().iterator().next().getLink());
            dto.setAnhGiay(imageLink);
        } else {
            dto.setAnhGiay(defaultImage);
        }
        dto.setSoLuongTonKho(entity.getSanPhamCT().getSoLuong());
        dto.setSoLuong(entity.getSoLuong());
        dto.setDonGia(entity.getDonGia());
        dto.setThanhTien(entity.getThanhTien());
        dto.setNgayTao(entity.getNgayTao());
        dto.setNgaySua(entity.getNgaySua());
        dto.setTrangThai(true);
        return dto;
    }

    public HoaDonChiTietDTO layHoaDonChiTietTheoId(Integer id) {
        HoaDonChiTiet entity = hoaDonChiTietRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn chi tiết: " + id));
        return convertToDTO(entity);
    }

    public List<HoaDonChiTietDTO> layTatCaHoaDonChiTiet() {
        return hoaDonChiTietRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public HoaDonChiTietDTO capNhatHoaDonChiTiet(Integer id, HoaDonChiTietDTO dto) {
        HoaDon hoaDon = hoaDonRepository.findById(dto.getIdHD())
                .orElseThrow(() -> new IllegalArgumentException("Hóa đơn không tồn tại: " + dto.getIdHD()));
        HoaDonChiTiet entity = hoaDonChiTietRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn chi tiết: " + id));
        SanPhamChiTiet sanPham = sanPhamChiTietRepository.findById(dto.getIdCtSanPham())
                .orElseThrow(() -> new IllegalArgumentException("Sản phẩm chi tiết không tồn tại: " + dto.getIdCtSanPham()));

        // Xử lý số lượng tồn kho
        int oldSoLuong = entity.getSoLuong();
        int newSoLuong = dto.getSoLuong();
        int quantityDifference = newSoLuong - oldSoLuong;

        // Kiểm tra tồn kho nếu số lượng mới lớn hơn số lượng cũ
        if (quantityDifference > 0 && sanPham.getSoLuong() < quantityDifference) {
            throw new IllegalArgumentException("Số lượng tồn kho không đủ: còn " + sanPham.getSoLuong() + " cho sản phẩm " + dto.getIdCtSanPham());
        }
        entity.setHoaDon(hoaDon);
        entity.setSanPhamCT(sanPham);
        entity.setSoLuong(dto.getSoLuong());
        entity.setDonGia(dto.getDonGia());
        entity.setThanhTien(dto.getThanhTien() != null ? dto.getThanhTien() : dto.getDonGia().multiply(BigDecimal.valueOf(dto.getSoLuong())));
        entity.setNgaySua(LocalDateTime.now());

        HoaDonChiTiet saved = hoaDonChiTietRepository.save(entity);
        System.out.println("Cập nhật chi tiết hóa đơn thành công: " + saved);
        return convertToDTO(saved);
    }

    @Transactional
    public void xoaHoaDonChiTiet(Integer id) {
        HoaDonChiTiet entity = hoaDonChiTietRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn chi tiết: " + id));
        hoaDonChiTietRepository.deleteById(id);
        System.out.println("Xóa chi tiết hóa đơn id=" + id + " thành công");
    }

    public List<HoaDonChiTietDTO> getByHoaDonId(Integer idHD) {
        List<HoaDonChiTiet> list = hoaDonChiTietRepository.findByHoaDonId(idHD);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
}