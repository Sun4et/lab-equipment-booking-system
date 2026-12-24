package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.TextUtils;
import com.example.labequipmentbookingsystem.dto.EquipmentQuery;
import com.example.labequipmentbookingsystem.dto.EquipmentRequest;
import com.example.labequipmentbookingsystem.entity.Equipment;
import com.example.labequipmentbookingsystem.mapper.BookingMapper;
import com.example.labequipmentbookingsystem.mapper.CategoryMapper;
import com.example.labequipmentbookingsystem.mapper.EquipmentMapper;
import com.example.labequipmentbookingsystem.mapper.LaboratoryMapper;
import com.example.labequipmentbookingsystem.vo.AvailabilityVO;
import com.example.labequipmentbookingsystem.vo.EquipmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final CategoryMapper categoryMapper;
    private final LaboratoryMapper laboratoryMapper;
    private final BookingMapper bookingMapper;

    public PageResult<EquipmentVO> page(EquipmentQuery query) {
        query.normalize();
        long total = equipmentMapper.countByQuery(query);
        List<EquipmentVO> records = total == 0 ? List.of() : equipmentMapper.selectVOByQuery(query);
        return PageResult.of(total, records);
    }

    public AvailabilityVO availability(Long equipmentId, LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new BusinessException("请选择正确的开始时间和结束时间");
        }
        Equipment equipment = requireEquipment(equipmentId);
        long booked = equipmentMapper.sumActiveQuantity(equipmentId, startTime, endTime);
        long available = Math.max(0, equipment.getTotalStock() - booked);
        boolean bookable = Constants.EQUIPMENT_AVAILABLE.equals(equipment.getStatus()) && available > 0;
        return new AvailabilityVO(equipmentId, equipment.getTotalStock(), booked, available, equipment.getStatus(), bookable);
    }

    @Transactional
    public void create(EquipmentRequest request) {
        validateReferences(request);
        Equipment equipment = new Equipment();
        applyRequest(equipment, request);
        equipmentMapper.insert(equipment);
    }

    @Transactional
    public void update(Long id, EquipmentRequest request) {
        Equipment equipment = requireEquipment(id);
        validateReferences(request);
        long activeFuture = equipmentMapper.sumActiveFutureQuantity(id);
        if (request.totalStock() < activeFuture) {
            throw new BusinessException("设备总数量不能小于当前有效预约数量（" + activeFuture + " 台）");
        }
        applyRequest(equipment, request);
        equipmentMapper.update(equipment);
    }

    @Transactional
    public void delete(Long id) {
        requireEquipment(id);
        if (bookingMapper.countByEquipmentId(id) > 0) {
            throw new BusinessException("该设备已有预约记录，无法删除，请将设备状态改为停用");
        }
        equipmentMapper.deleteById(id);
    }

    private void validateReferences(EquipmentRequest request) {
        if (categoryMapper.selectById(request.categoryId()) == null) {
            throw new BusinessException("所选设备分类不存在");
        }
        if (laboratoryMapper.selectById(request.labId()) == null) {
            throw new BusinessException("所选实验室不存在");
        }
    }

    private void applyRequest(Equipment equipment, EquipmentRequest request) {
        equipment.setName(request.name().trim());
        equipment.setModel(TextUtils.trimToNull(request.model()));
        equipment.setCategoryId(request.categoryId());
        equipment.setLabId(request.labId());
        equipment.setTotalStock(request.totalStock());
        equipment.setStatus(request.status());
        equipment.setDescription(TextUtils.trimToNull(request.description()));
    }

    private Equipment requireEquipment(Long id) {
        Equipment equipment = equipmentMapper.selectById(id);
        if (equipment == null) {
            throw new BusinessException(404, "设备不存在");
        }
        return equipment;
    }
}
