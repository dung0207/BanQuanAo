package com.example.datnspct.Repository;

import com.example.datnspct.Entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {
    boolean existsByMaHD(String maHD);
    
    // Đếm hóa đơn theo khoảng thời gian
    long countByNgayTaoBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Tính tổng doanh thu theo khoảng thời gian
    @Query("SELECT COALESCE(SUM(h.tongTien), 0) FROM HoaDon h WHERE h.ngayTao BETWEEN :startDate AND :endDate AND h.trangThai = 'Hoàn thành'")
    BigDecimal sumTongTienByNgayTaoBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Lấy hóa đơn theo idKH, sắp xếp theo ngày tạo giảm dần
    List<HoaDon> findByKhachHangIdKHOrderByNgayTaoDesc(Integer idKH);

    @Query("SELECT COUNT(h) FROM HoaDon h WHERE h.maHD LIKE :prefix%")
    long countByMaHDStartingWith(@Param("prefix") String prefix);
}
