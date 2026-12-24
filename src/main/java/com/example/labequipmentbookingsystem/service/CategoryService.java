package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.TextUtils;
import com.example.labequipmentbookingsystem.dto.CategoryRequest;
import com.example.labequipmentbookingsystem.entity.Category;
import com.example.labequipmentbookingsystem.mapper.CategoryMapper;
import com.example.labequipmentbookingsystem.mapper.EquipmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final EquipmentMapper equipmentMapper;

    public List<Category> listAll() {
        return categoryMapper.selectAll();
    }

    @Transactional
    public void create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryMapper.countByName(name, null) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(TextUtils.trimToNull(request.description()));
        category.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        try {
            categoryMapper.insert(category);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("分类名称已存在");
        }
    }

    @Transactional
    public void update(Long id, CategoryRequest request) {
        Category category = requireCategory(id);
        String name = request.name().trim();
        if (categoryMapper.countByName(name, id) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        category.setName(name);
        category.setDescription(TextUtils.trimToNull(request.description()));
        category.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        try {
            categoryMapper.update(category);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("分类名称已存在");
        }
    }

    @Transactional
    public void delete(Long id) {
        requireCategory(id);
        if (equipmentMapper.countByCategoryId(id) > 0) {
            throw new BusinessException("该分类下存在设备，无法删除，请先调整设备分类");
        }
        categoryMapper.deleteById(id);
    }

    private Category requireCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "设备分类不存在");
        }
        return category;
    }
}
