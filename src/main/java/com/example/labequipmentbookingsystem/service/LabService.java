package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.TextUtils;
import com.example.labequipmentbookingsystem.dto.LabRequest;
import com.example.labequipmentbookingsystem.entity.Laboratory;
import com.example.labequipmentbookingsystem.mapper.EquipmentMapper;
import com.example.labequipmentbookingsystem.mapper.LaboratoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LabService {

    private final LaboratoryMapper laboratoryMapper;
    private final EquipmentMapper equipmentMapper;

    public List<Laboratory> listAll() {
        return laboratoryMapper.selectAll();
    }

    @Transactional
    public void create(LabRequest request) {
        String name = request.name().trim();
        if (laboratoryMapper.countByName(name, null) > 0) {
            throw new BusinessException("实验室名称已存在");
        }
        Laboratory lab = new Laboratory();
        lab.setName(name);
        lab.setLocation(request.location().trim());
        lab.setDescription(TextUtils.trimToNull(request.description()));
        lab.setStatus(request.status());
        try {
            laboratoryMapper.insert(lab);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("实验室名称已存在");
        }
    }

    @Transactional
    public void update(Long id, LabRequest request) {
        Laboratory lab = requireLab(id);
        String name = request.name().trim();
        if (laboratoryMapper.countByName(name, id) > 0) {
            throw new BusinessException("实验室名称已存在");
        }
        lab.setName(name);
        lab.setLocation(request.location().trim());
        lab.setDescription(TextUtils.trimToNull(request.description()));
        lab.setStatus(request.status());
        try {
            laboratoryMapper.update(lab);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("实验室名称已存在");
        }
    }

    @Transactional
    public void delete(Long id) {
        requireLab(id);
        if (equipmentMapper.countByLabId(id) > 0) {
            throw new BusinessException("该实验室下存在设备，无法删除，请先调整设备所属实验室");
        }
        laboratoryMapper.deleteById(id);
    }

    private Laboratory requireLab(Long id) {
        Laboratory lab = laboratoryMapper.selectById(id);
        if (lab == null) {
            throw new BusinessException(404, "实验室不存在");
        }
        return lab;
    }
}
