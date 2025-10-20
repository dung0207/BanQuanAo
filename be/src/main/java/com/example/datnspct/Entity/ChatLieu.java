package com.example.datnspct.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ChatLieu")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
//CREATE TABLE ChatLieu (
//        IdChatLieu INT IDENTITY(1,1) PRIMARY KEY,
//        MaChatLieu VARCHAR(50) UNIQUE NOT NULL,
//        TenChatLieu NVARCHAR(100) NOT NULL,
//        TrangThai BIT DEFAULT 1
public class ChatLieu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdChatLieu")
    private Integer idCL;

    @Column(name = "MaChatLieu", length = 50)
    private String maCL;

    @Column(name = "TenChatLieu", length = 100)
    private String tenCL;

    @Column(name = "TrangThai")
    private Boolean trangThai;
} 