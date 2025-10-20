package com.example.datnspct.Service;

import com.example.datnspct.Entity.ChatLieu;
import com.example.datnspct.Repository.ChatLieuRepository;
import com.example.datnspct.dto.ChatLieuDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatLieuService {

    @Autowired
    private ChatLieuRepository repository;

    // Sinh mã chất liệu tự động
    private String generateMaChatLieu() {
        long count = repository.count();
        return String.format("CL%03d", count + 1); // Ví dụ: CL001, CL002
    }

    // Entity -> DTO
    private ChatLieuDTO toDTO(ChatLieu entity) {
        ChatLieuDTO dto = new ChatLieuDTO();
        dto.setIdCL(entity.getIdCL());
        dto.setMaCL(entity.getMaCL());
        dto.setTenCL(entity.getTenCL());
        dto.setTrangThai(entity.getTrangThai());
        return dto;
    }

    // DTO -> Entity
    private ChatLieu toEntity(ChatLieuDTO dto) {
        ChatLieu entity = new ChatLieu();
        entity.setIdCL(dto.getIdCL());
        entity.setTenCL(dto.getTenCL());
        entity.setTrangThai(dto.getTrangThai());
        return entity;
    }

    // Tạo mới
    public ChatLieuDTO create(ChatLieuDTO dto) {
        ChatLieu entity = toEntity(dto);
        entity.setMaCL(generateMaChatLieu()); // Tự động sinh mã
        entity.setTrangThai(true);
        ChatLieu saved = repository.save(entity);
        return toDTO(saved);
    }

    // Lấy theo ID
    public ChatLieuDTO getById(Integer id) {
        ChatLieu entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chất liệu"));
        return toDTO(entity);
    }

    // Lấy tất cả
    public List<ChatLieuDTO> getAll() {
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    // Cập nhật
    public ChatLieuDTO update(Integer id, ChatLieuDTO dto) {
        ChatLieu entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chất liệu"));
        entity.setTenCL(dto.getTenCL()); // Chỉ cập nhật tên
        entity.setTrangThai(dto.getTrangThai());
        ChatLieu updated = repository.save(entity);
        return toDTO(updated);
    }

    // Xóa
    public void delete(Integer id) {
        ChatLieu entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chất liệu"));
        repository.delete(entity);
    }
}