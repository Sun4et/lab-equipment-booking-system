package com.example.labequipmentbookingsystem.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EquipmentVO {
    private Long id;
    private String name;
    private String model;
    private Long categoryId;
    private String categoryName;
    private Long labId;
    private String labName;
    private Integer totalStock;
    private String status;
    private String description;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
