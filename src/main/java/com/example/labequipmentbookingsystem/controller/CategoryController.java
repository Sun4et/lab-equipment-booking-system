package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.CategoryRequest;
import com.example.labequipmentbookingsystem.entity.Category;
import com.example.labequipmentbookingsystem.service.CategoryService;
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
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/api/categories")
    public Result<List<Category>> list() {
        return Result.ok(categoryService.listAll());
    }

    @PostMapping("/api/admin/categories")
    public Result<Void> create(@Valid @RequestBody CategoryRequest request) {
        categoryService.create(request);
        return Result.ok();
    }

    @PutMapping("/api/admin/categories/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        categoryService.update(id, request);
        return Result.ok();
    }

    @DeleteMapping("/api/admin/categories/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }
}
