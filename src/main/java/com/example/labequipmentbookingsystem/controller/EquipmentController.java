package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.EquipmentQuery;
import com.example.labequipmentbookingsystem.dto.EquipmentRequest;
import com.example.labequipmentbookingsystem.service.EquipmentService;
import com.example.labequipmentbookingsystem.vo.AvailabilityVO;
import com.example.labequipmentbookingsystem.vo.EquipmentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping("/api/equipment")
    public Result<PageResult<EquipmentVO>> page(EquipmentQuery query) {
        return Result.ok(equipmentService.page(query));
    }

    @GetMapping("/api/equipment/{id}/availability")
    public Result<AvailabilityVO> availability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.ok(equipmentService.availability(id, startTime, endTime));
    }

    @PostMapping("/api/admin/equipment")
    public Result<Void> create(@Valid @RequestBody EquipmentRequest request) {
        equipmentService.create(request);
        return Result.ok();
    }

    @PutMapping("/api/admin/equipment/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        equipmentService.update(id, request);
        return Result.ok();
    }

    @DeleteMapping("/api/admin/equipment/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return Result.ok();
    }
}
