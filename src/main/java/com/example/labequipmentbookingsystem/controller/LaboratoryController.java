package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.LabRequest;
import com.example.labequipmentbookingsystem.entity.Laboratory;
import com.example.labequipmentbookingsystem.service.LabService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class LaboratoryController {

    private final LabService labService;

    @GetMapping("/api/labs")
    public Result<List<Laboratory>> list() {
        return Result.ok(labService.listAll());
    }

    @PostMapping("/api/admin/labs")
    public Result<Void> create(@Valid @RequestBody LabRequest request) {
        labService.create(request);
        return Result.ok();
    }

    @PutMapping("/api/admin/labs/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody LabRequest request) {
        labService.update(id, request);
        return Result.ok();
    }

    @DeleteMapping("/api/admin/labs/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        labService.delete(id);
        return Result.ok();
    }
}
