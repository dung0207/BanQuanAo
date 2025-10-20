package com.example.datnspct.Service;

import com.example.datnspct.Entity.HoaDon;
import com.example.datnspct.Entity.HoaDonChiTiet;
import com.example.datnspct.Entity.Img;
import com.example.datnspct.Entity.KhachHang;
import com.example.datnspct.Entity.NhanVien;
import com.example.datnspct.Entity.PhuongTT;
import com.example.datnspct.Entity.SanPhamChiTiet;
import com.example.datnspct.Repository.GioHangCTRepository;
import com.example.datnspct.Repository.HoaDonChiTietRepository;
import com.example.datnspct.Repository.HoaDonRepository;
import com.example.datnspct.Repository.KhachHangRepository;
import com.example.datnspct.Repository.NhanVienRepository;
import com.example.datnspct.Repository.PhuongThucThanhToanRepository;
import com.example.datnspct.Repository.SanPhamChiTietRepository;
import com.example.datnspct.dto.HoaDonChiTietDTO;
import com.example.datnspct.dto.HoaDonDTO;
import com.example.datnspct.dto.OrderRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class HoaDonService {

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private PhuongThucThanhToanRepository phuongThanhToanRepository;


    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private GioHangCTRepository gioHangCTRepository;



    // Phương thức tạo mã hóa đơn
    private String generateMaHD() {
        LocalDate today = LocalDate.now();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = today.format(dateFormatter);
        long count = hoaDonRepository.countByMaHDStartingWith("HD" + datePart);
        String sequencePart = String.format("%03d", count + 1);
        return "HD" + datePart + sequencePart;
    }

    // Chuyển đổi LocalDateTime sang Date
    private Date convertToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    // Phương thức xóa sản phẩm chi tiết giỏ hàng sau khi thanh toán thành công
    private void deleteCartItemsAfterOrder(List<OrderRequestDTO.OrderItemDTO> items) {
        System.out.println("deleteCartItemsAfterOrder: Starting to delete " + items.size() + " cart items");

        for (OrderRequestDTO.OrderItemDTO item : items) {
            try {
                if (item.getIdGHCT() != null) {
                    if (gioHangCTRepository.existsById(item.getIdGHCT())) {
                        gioHangCTRepository.deleteById(item.getIdGHCT());
                        System.out.println("deleteCartItemsAfterOrder: Successfully deleted GioHangChiTiet idGHCT: " + item.getIdGHCT());
                    } else {
                        System.out.println("deleteCartItemsAfterOrder: Warning - GioHangChiTiet idGHCT: " + item.getIdGHCT() + " not found, may have been already deleted");
                    }
                } else {
                    System.out.println("deleteCartItemsAfterOrder: Warning - idGHCT is null for item idSPCT: " + item.getIdSPCT());
                }
            } catch (Exception e) {
                System.err.println("deleteCartItemsAfterOrder: Error deleting GioHangChiTiet idGHCT: " + item.getIdGHCT() + " - " + e.getMessage());
            }
        }

        System.out.println("deleteCartItemsAfterOrder: Completed");
    }

    @Transactional
    public HoaDon createHoaDon(OrderRequestDTO request) {
        List<String> errors = new ArrayList<>();
        System.out.println("createHoaDon: Starting with request: " + request);

        // Kiểm tra khách hàng (chỉ bắt buộc nếu có idTK)
        Optional<KhachHang> khachHangOpt = Optional.empty();
        if (request.getIdTK() != null) {
            khachHangOpt = khachHangRepository.findByTaiKhoanIdTK(request.getIdTK());
            if (!khachHangOpt.isPresent()) {
                errors.add("Không tìm thấy khách hàng với idTK: " + request.getIdTK());
            }
        }

        // Kiểm tra phương thức thanh toán
        Optional<PhuongTT> phuongTTOpt = phuongThanhToanRepository.findByIdPTT(request.getPaymentMethod());
        if (!phuongTTOpt.isPresent()) {
            errors.add("Phương thức thanh toán không hợp lệ: " + request.getPaymentMethod());
        }

        // Kiểm tra số lượng tồn kho và tính tổng phụ
        BigDecimal calculatedSubTotal = BigDecimal.ZERO;
        for (OrderRequestDTO.OrderItemDTO item : request.getItems()) {
            Optional<SanPhamChiTiet> sanPhamCTOpt = sanPhamChiTietRepository.findById(item.getIdSPCT());
            if (!sanPhamCTOpt.isPresent()) {
                errors.add("Không tìm thấy sản phẩm chi tiết với idSPCT: " + item.getIdSPCT());
            } else {
                SanPhamChiTiet sanPhamCT = sanPhamCTOpt.get();
                if (sanPhamCT.getSoLuong() < item.getSoLuong()) {
                    errors.add("Số lượng tồn kho không đủ cho sản phẩm idSPCT: " + item.getIdSPCT());
                }
                if (item.getSoLuong() <= 0) {
                    errors.add("Số lượng sản phẩm idSPCT: " + item.getIdSPCT() + " phải lớn hơn 0");
                }
                BigDecimal itemTotal = item.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong()));
                calculatedSubTotal = calculatedSubTotal.add(itemTotal);
            }
        }

        if (!errors.isEmpty()) {
            throw new RuntimeException("Lỗi khi tạo hóa đơn: " + String.join("; ", errors));
        }

        // Tạo hóa đơn
        HoaDon hoaDon = new HoaDon();
        hoaDon.setMaHD("HD" + UUID.randomUUID().toString().substring(0, 8));
        hoaDon.setIdNhanVien(null);
        hoaDon.setNgaySua(LocalDateTime.now());
        hoaDon.setTongTien(request.getTotal());
        hoaDon.setTrangThai("CHO_XAC_NHAN");
        hoaDon.setLoaiHoaDon("Trực tuyến");
        hoaDon.setPhuongThucThanhToan(phuongTTOpt.get());
        if (khachHangOpt.isPresent()) {
            hoaDon.setKhachHang(khachHangOpt.get());
        }

        hoaDon = hoaDonRepository.save(hoaDon);

        // Xử lý chi tiết hóa đơn
        for (OrderRequestDTO.OrderItemDTO item : request.getItems()) {
            SanPhamChiTiet sanPhamCT = sanPhamChiTietRepository.findById(item.getIdSPCT()).get();
            int newSoLuong = sanPhamCT.getSoLuong() - item.getSoLuong();
            if (newSoLuong < 0) {
                throw new RuntimeException("Số lượng tồn kho không đủ cho sản phẩm idSPCT: " + item.getIdSPCT());
            }
            sanPhamCT.setSoLuong(newSoLuong);
            sanPhamChiTietRepository.save(sanPhamCT);

            HoaDonChiTiet hoaDonCT = new HoaDonChiTiet();
            hoaDonCT.setHoaDon(hoaDon);
            hoaDonCT.setSanPhamCT(sanPhamCT);
            hoaDonCT.setSoLuong(item.getSoLuong());
            hoaDonCT.setDonGia(item.getDonGia());
            BigDecimal thanhTien = item.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong()));
            hoaDonCT.setThanhTien(thanhTien);
            hoaDonCT.setNgayTao(LocalDateTime.now());
            hoaDonCT.setNgaySua(LocalDateTime.now());
            hoaDonChiTietRepository.save(hoaDonCT);
        }

        deleteCartItemsAfterOrder(request.getItems());
        return hoaDon;
    }

    public Page<HoaDonDTO> filterHoaDon(String keyword, String status, String type, String dateFrom, String dateTo, Pageable pageable) {
        List<HoaDon> all = hoaDonRepository.findAll();
        Stream<HoaDon> stream = all.stream();

        // Lọc theo keyword (nếu có)
        if (keyword != null && !keyword.isEmpty()) {
            String kw = keyword.toLowerCase();
            stream = stream.filter(hd ->
                    (hd.getMaHD() != null && hd.getMaHD().toLowerCase().contains(kw)) ||
                            (hd.getKhachHang() != null && hd.getKhachHang().getTenKH() != null && hd.getKhachHang().getTenKH().toLowerCase().contains(kw))
            );
        }

        // Lọc theo danh sách trạng thái
        if (status != null && !status.isEmpty()) {
            List<String> statuses = Arrays.asList(status.split(","));
            stream = stream.filter(hd -> statuses.stream().anyMatch(s -> s.equalsIgnoreCase(hd.getTrangThai())));
        }

        // Lọc theo loại hóa đơn (nếu có)
        if (type != null && !type.isEmpty()) {
            stream = stream.filter(hd -> type.trim().equalsIgnoreCase(hd.getLoaiHoaDon().trim()));
        }

        // Thêm log chi tiết
        List<HoaDonDTO> filtered = stream.map(this::convertToDTO).collect(Collectors.toList());
        System.out.println("Danh sách hóa đơn sau lọc: " + filtered.size() + " hóa đơn");
        filtered.forEach(hd -> System.out.println("Hóa đơn: idHD=" + hd.getIdHD() + ", maHD=" + hd.getMaHD() + ", trangThai=" + hd.getTrangThai()));

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filtered.size());
        List<HoaDonDTO> pageContent = start >= end ? new ArrayList<>() : filtered.subList(start, end);
        return new PageImpl<>(pageContent, pageable, filtered.size());
    }

    public HoaDonDTO getHoaDonById(Integer id) {
        HoaDon hoaDon = hoaDonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hóa đơn không tìm thấy"));
        return convertToDTO(hoaDon);
    }

    public List<HoaDonDTO> getAllHoaDon() {
        return hoaDonRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public HoaDonDTO capNhatHoaDon(Integer id, HoaDonDTO dto) {
        HoaDon hoaDon = hoaDonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hóa đơn không tồn tại: " + id));
        String oldStatus = hoaDon.getTrangThai();
        String newStatus = dto.getTrangThai();

        // Cập nhật thông tin cơ bản
        hoaDon.setMaHD(dto.getMaHD());
        hoaDon.setIdNhanVien(dto.getIdNhanVien());
        hoaDon.setLoaiHoaDon(dto.getLoaiHoaDon());
        hoaDon.setNgaySua(LocalDateTime.now());
        hoaDon.setTrangThai(newStatus);

        // Cập nhật khách hàng
        if (dto.getIdKhachHang() != null) {
            KhachHang khachHang = khachHangRepository.findById(dto.getIdKhachHang())
                    .orElseThrow(() -> new RuntimeException("Khách hàng không tồn tại: " + dto.getIdKhachHang()));
            hoaDon.setKhachHang(khachHang);
        } else {
            hoaDon.setKhachHang(null);
        }

        // Cập nhật phương thức thanh toán
        if (dto.getIdPT() != null) {
            PhuongTT ptt = phuongThanhToanRepository.findById(dto.getIdPT())
                    .orElseThrow(() -> new RuntimeException("Phương thức thanh toán không tồn tại: " + dto.getIdPT()));
            hoaDon.setPhuongThucThanhToan(ptt);
        } else {
            hoaDon.setPhuongThucThanhToan(null);
        }

        // Xử lý chi tiết hóa đơn
        boolean isCompleting = !"HOAN_THANH".equals(oldStatus) && "HOAN_THANH".equals(newStatus);

        // Chỉ bắt buộc chi tiết hóa đơn khi hoàn thành
        if ("HOAN_THANH".equals(newStatus) && (dto.getChiTietSanPham() == null || dto.getChiTietSanPham().isEmpty())) {
            throw new RuntimeException("Danh sách chi tiết hóa đơn không được rỗng khi hoàn thành hóa đơn");
        }

        // Lưu trữ chi tiết cũ để so sánh
        Map<Integer, Integer> oldQuantities = new HashMap<>();
        for (HoaDonChiTiet oldCt : hoaDon.getChiTietSanPham()) {
            oldQuantities.put(oldCt.getSanPhamCT().getId(), oldCt.getSoLuong());
        }

        List<HoaDonChiTiet> chiTietList = new ArrayList<>();
        List<Integer> newIds = new ArrayList<>();

        BigDecimal tongTien = BigDecimal.ZERO;

        if (dto.getChiTietSanPham() != null && !dto.getChiTietSanPham().isEmpty()) {
            for (HoaDonChiTietDTO ctDto : dto.getChiTietSanPham()) {
                if (ctDto.getIdCtSanPham() == null) {
                    throw new RuntimeException("idCtSanPham không được null");
                }
                if (ctDto.getSoLuong() == null || ctDto.getSoLuong() <= 0) {
                    throw new RuntimeException("Số lượng sản phẩm phải lớn hơn 0");
                }
                if (ctDto.getDonGia() == null || ctDto.getDonGia().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RuntimeException("Đơn giá không hợp lệ");
                }
                if (ctDto.getThanhTien() == null || ctDto.getThanhTien().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RuntimeException("Thành tiền không hợp lệ");
                }

                HoaDonChiTiet hdct;
                boolean isNewItem = false;
                if (ctDto.getIdHDCT() != null) {
                    hdct = hoaDonChiTietRepository.findById(ctDto.getIdHDCT())
                            .orElseThrow(() -> new RuntimeException("Chi tiết hóa đơn không tồn tại: " + ctDto.getIdHDCT()));
                    newIds.add(ctDto.getIdHDCT());
                } else {
                    hdct = new HoaDonChiTiet();
                    hdct.setHoaDon(hoaDon);
                    isNewItem = true;
                }

                SanPhamChiTiet spct = sanPhamChiTietRepository.findById(ctDto.getIdCtSanPham())
                        .orElseThrow(() -> new RuntimeException("Sản phẩm chi tiết không tồn tại: " + ctDto.getIdCtSanPham()));

                // Xử lý số lượng tồn kho
                int oldQuantity = oldQuantities.getOrDefault(ctDto.getIdCtSanPham(), 0);
                int newQuantity = ctDto.getSoLuong();
                int quantityDifference = newQuantity - oldQuantity;

                // Kiểm tra tồn kho trước khi trừ
                if (quantityDifference > 0 && spct.getSoLuong() < quantityDifference) {
                    throw new RuntimeException("Số lượng tồn kho không đủ cho sản phẩm idSPCT: " + ctDto.getIdCtSanPham() +
                            ". Còn lại: " + spct.getSoLuong() + ", cần thêm: " + quantityDifference);
                }

                // Trừ/hoàn số lượng sản phẩm
                if (quantityDifference != 0) {
                    spct.setSoLuong(spct.getSoLuong() - quantityDifference);
                    sanPhamChiTietRepository.save(spct);
                    System.out.println("Cập nhật tồn kho sản phẩm " + ctDto.getIdCtSanPham() +
                            ": " + (quantityDifference > 0 ? "trừ" : "hoàn") + " " + Math.abs(quantityDifference));
                }

                hdct.setSanPhamCT(spct);
                hdct.setSoLuong(ctDto.getSoLuong());
                hdct.setDonGia(ctDto.getDonGia());
                hdct.setThanhTien(ctDto.getThanhTien());
                hdct.setNgayTao(ctDto.getNgayTao() != null ? ctDto.getNgayTao() : LocalDateTime.now());
                hdct.setNgaySua(LocalDateTime.now());
                chiTietList.add(hdct);

                // Cộng dồn thành tiền
                tongTien = tongTien.add(ctDto.getThanhTien());
            }

            // Xóa các bản ghi chi tiết không còn trong danh sách mới
            List<HoaDonChiTiet> chiTietToRemove = hoaDon.getChiTietSanPham().stream()
                    .filter(ct -> !newIds.contains(ct.getIdHDCT()))
                    .collect(Collectors.toList());
            for (HoaDonChiTiet removedCt : chiTietToRemove) {
                SanPhamChiTiet spct = removedCt.getSanPhamCT();
                spct.setSoLuong(spct.getSoLuong() + removedCt.getSoLuong());
                sanPhamChiTietRepository.save(spct);
                System.out.println("Hoàn lại số lượng cho sản phẩm " + spct.getId() + ": +" + removedCt.getSoLuong());
                hoaDonChiTietRepository.delete(removedCt);
            }

            hoaDon.getChiTietSanPham().removeIf(ct -> !newIds.contains(ct.getIdHDCT()));
            hoaDon.getChiTietSanPham().addAll(chiTietList);
        } else {
            // Nếu không có chi tiết hóa đơn, đặt tổng tiền về 0
            tongTien = BigDecimal.ZERO;
            // Xóa tất cả chi tiết hóa đơn cũ
            for (HoaDonChiTiet removedCt : hoaDon.getChiTietSanPham()) {
                SanPhamChiTiet spct = removedCt.getSanPhamCT();
                spct.setSoLuong(spct.getSoLuong() + removedCt.getSoLuong());
                sanPhamChiTietRepository.save(spct);
                System.out.println("Hoàn lại số lượng cho sản phẩm " + spct.getId() + ": +" + removedCt.getSoLuong());
            }
            hoaDon.getChiTietSanPham().clear();
            hoaDonChiTietRepository.deleteByHoaDonIdHD(hoaDon.getIdHD());
        }

        // Cập nhật tổng tiền
        hoaDon.setTongTien(tongTien);

        HoaDon saved = hoaDonRepository.save(hoaDon);
        return convertToDTO(saved);
    }


    @Transactional
    public void deleteHoaDon(Integer id) {
        HoaDon hoaDon = hoaDonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hóa đơn không tồn tại"));

        // Hoàn lại số lượng cho tất cả sản phẩm trong hóa đơn
        for (HoaDonChiTiet chiTiet : hoaDon.getChiTietSanPham()) {
            SanPhamChiTiet spct = chiTiet.getSanPhamCT();
            spct.setSoLuong(spct.getSoLuong() + chiTiet.getSoLuong());
            sanPhamChiTietRepository.save(spct);
            System.out.println("Hoàn lại số lượng cho sản phẩm " + spct.getId() + ": +" + chiTiet.getSoLuong());
        }

        hoaDonRepository.delete(hoaDon);
    }
    //tạo hóa đơn tại quầy
    public HoaDonDTO createHoaDon(HoaDonDTO dto) {
        HoaDon hoaDon = convertToEntity(dto);
        hoaDon.setNgaySua(LocalDateTime.now());
        HoaDon savedHoaDon = hoaDonRepository.save(hoaDon);
        return convertToDTO(savedHoaDon);
    }

    public void updateOrderStatus(Integer idHD, String newStatus, String ghiChu) {
        HoaDon hoaDon = hoaDonRepository.findById(idHD)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + idHD));
        hoaDon.setTrangThai(newStatus);
        hoaDon.setNgaySua(LocalDateTime.now());
        hoaDonRepository.save(hoaDon);
    }

    // Lấy danh sách hóa đơn theo idKH
    public List<HoaDonDTO> getHoaDonByKhachHang(Integer idKH) {
        List<HoaDon> hoaDons = hoaDonRepository.findByKhachHangIdKHOrderByNgayTaoDesc(idKH);
        return hoaDons.stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    // Tạo hóa đơn tại quầy
    @Transactional
    public HoaDonDTO createHoaDonTaiQuay(HoaDonDTO dto) {
        System.out.println("Bắt đầu tạo hóa đơn tại quầy với DTO: " + dto);

        // Kiểm tra dữ liệu đầu vào
        if (dto.getIdNhanVien() == null || dto.getIdNhanVien() <= 0) {
            throw new IllegalArgumentException("ID nhân viên không hợp lệ");
        }
        if (dto.getTrangThai() == null || dto.getTrangThai().isEmpty()) {
            throw new IllegalArgumentException("Trạng thái hóa đơn không được để trống");
        }
        if (dto.getLoaiHoaDon() == null || dto.getLoaiHoaDon().isEmpty()) {
            throw new IllegalArgumentException("Loại hóa đơn không được để trống");
        }
        if (dto.getTongTien() == null) {
            throw new IllegalArgumentException("Tổng tiền không được để trống");
        }
        if (!nhanVienRepository.existsById(dto.getIdNhanVien())) {
            throw new IllegalArgumentException("Nhân viên không tồn tại: " + dto.getIdNhanVien());
        }
        HoaDon hoaDon = convertToEntity(dto);
        hoaDon.setMaHD(generateMaHD()); // Tự động tạo mã hóa đơn
        hoaDon.setIdNhanVien(dto.getIdNhanVien());
        hoaDon.setIdKhachHang(dto.getIdKhachHang());
        hoaDon.setNgayTao(dto.getNgayTao() != null ? convertToDate(dto.getNgayTao()) : new Date());
        hoaDon.setNgaySua(LocalDateTime.now());
        hoaDon.setTongTien(dto.getTongTien());

        System.out.println("HoaDon entity trước khi lưu: " + hoaDon);
        HoaDon savedHoaDon = hoaDonRepository.save(hoaDon);
        System.out.println("Lưu hóa đơn thành công: " + savedHoaDon);
        return convertToDTO(savedHoaDon);
    }

    // Chuyển đổi HoaDonDTO sang HoaDon entity
    private HoaDon convertToEntity(HoaDonDTO dto) {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setIdHD(dto.getIdHD());
        hoaDon.setIdNhanVien(dto.getIdNhanVien()); // Đã có
        // Thêm ánh xạ đối tượng nhân viên:
        if (dto.getIdNhanVien() != null) {
            NhanVien nv = nhanVienRepository.findById(dto.getIdNhanVien())
                    .orElseThrow(() -> new IllegalArgumentException("Nhân viên không tồn tại: " + dto.getIdNhanVien()));
            hoaDon.setNhanVien(nv); // <-- THÊM DÒNG NÀY
        }
        hoaDon.setNgayTao(dto.getNgayTao() != null ? convertToDate(dto.getNgayTao()) : new Date());
        hoaDon.setNgaySua(dto.getNgaySua() != null ? dto.getNgaySua() : LocalDateTime.now());
        hoaDon.setTongTien(dto.getTongTien() != null ? dto.getTongTien() : BigDecimal.ZERO);
        hoaDon.setTrangThai(dto.getTrangThai());
        hoaDon.setLoaiHoaDon(dto.getLoaiHoaDon());

        // Ánh xạ các trường quan hệ
        if (dto.getIdKhachHang() != null) {
            KhachHang khachHang = khachHangRepository.findById(dto.getIdKhachHang())
                    .orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại: " + dto.getIdKhachHang()));
            hoaDon.setKhachHang(khachHang);
        }
        if (dto.getIdPT() != null) {
            PhuongTT ptt = phuongThanhToanRepository.findById(dto.getIdPT())
                    .orElseThrow(() -> new IllegalArgumentException("Phương thức thanh toán không tồn tại: " + dto.getIdPT()));
            hoaDon.setPhuongThucThanhToan(ptt);
        }
        return hoaDon;
    }

    // Chuyển đổi HoaDon entity sang DTO
    private HoaDonDTO convertToDTO(HoaDon hoaDon) {
        HoaDonDTO dto = new HoaDonDTO();
        dto.setIdHD(hoaDon.getIdHD());
        dto.setMaHD(hoaDon.getMaHD());
        if (hoaDon.getKhachHang() != null) {
            dto.setIdKhachHang(hoaDon.getKhachHang().getIdKH());
            dto.setCustomerName(hoaDon.getKhachHang().getTenKH());
        } else {
            dto.setIdKhachHang(null);
            dto.setCustomerName("Khách lẻ");
        }
        dto.setIdNhanVien(hoaDon.getIdNhanVien());
        dto.setNgayTao(hoaDon.getNgayTao() != null
                ? hoaDon.getNgayTao().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                : null);
        dto.setNgaySua(hoaDon.getNgaySua());
        dto.setTongTien(hoaDon.getTongTien());
        dto.setTrangThai(hoaDon.getTrangThai());
        dto.setLoaiHoaDon(hoaDon.getLoaiHoaDon());
        dto.setTotalProducts(hoaDonChiTietRepository.getTotalProductsByHoaDonId(hoaDon.getIdHD()));
        dto.setIdPT(hoaDon.getPhuongThucThanhToan() != null ? hoaDon.getPhuongThucThanhToan().getIdPTT() : null);
        dto.setMaGiaoDich(hoaDon.getMaHD());

        List<HoaDonChiTietDTO> chiTietDTOs = hoaDonChiTietRepository.findByHoaDonId(hoaDon.getIdHD())
                .stream()
                .map(ct -> {
                    HoaDonChiTietDTO ctDTO = new HoaDonChiTietDTO();
                    ctDTO.setIdHDCT(ct.getIdHDCT());
                    ctDTO.setIdHD(ct.getHoaDon().getIdHD());
                    ctDTO.setIdCtSanPham(ct.getSanPhamCT().getId());
                    ctDTO.setIdSP(ct.getSanPhamCT().getSanPham().getId());
                    ctDTO.setMaSPCT(ct.getSanPhamCT().getMaSPCT());
                    ctDTO.setTenSanPham(ct.getSanPhamCT().getSanPham() != null ? ct.getSanPhamCT().getSanPham().getTenSP() : "N/A");
                    ctDTO.setDonGia(ct.getDonGia());
                    ctDTO.setSoLuong(ct.getSoLuong());
                    ctDTO.setThanhTien(ct.getThanhTien());
                    ctDTO.setTenSize(ct.getSanPhamCT().getSize() != null ? ct.getSanPhamCT().getSize().getTenSize() : "N/A");
                    ctDTO.setTenMauSac(ct.getSanPhamCT().getMauSac() != null ? ct.getSanPhamCT().getMauSac().getTenMS() : "N/A");
                    ctDTO.setTenThuongHieu(ct.getSanPhamCT().getSanPham() != null && ct.getSanPhamCT().getSanPham().getThuongHieu() != null
                            ? ct.getSanPhamCT().getSanPham().getThuongHieu().getTenTH() : "N/A");
                    ctDTO.setTenChatLieu(ct.getSanPhamCT().getSanPham() != null && ct.getSanPhamCT().getSanPham().getChatLieu() != null
                            ? ct.getSanPhamCT().getSanPham().getChatLieu().getTenCL() : "N/A");
                    String defaultImg = "https://via.placeholder.com/60";
                    if (ct.getSanPhamCT().getImages() != null && !ct.getSanPhamCT().getImages().isEmpty()) {
                        String img = ct.getSanPhamCT().getImages().stream()
                                .filter(imgLink -> imgLink.getDaiDien() != null && imgLink.getDaiDien())
                                .findFirst()
                                .map(Img::getLink)
                                .orElseGet(() -> ct.getSanPhamCT().getImages().iterator().next().getLink());
                        ctDTO.setAnhGiay(img);
                    } else {
                        ctDTO.setAnhGiay(defaultImg);
                    }
                    ctDTO.setSoLuongTonKho(ct.getSanPhamCT().getSoLuong());
                    ctDTO.setNgayTao(ct.getNgayTao());
                    ctDTO.setNgaySua(ct.getNgaySua());
                    ctDTO.setTrangThai(true);
                    return ctDTO;
                })
                .collect(Collectors.toList());
        dto.setChiTietSanPham(chiTietDTOs);
        return dto;
    }
}