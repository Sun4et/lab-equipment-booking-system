package com.example.labequipmentbookingsystem.mapper;

import com.example.labequipmentbookingsystem.dto.EquipmentQuery;
import com.example.labequipmentbookingsystem.entity.Equipment;
import com.example.labequipmentbookingsystem.vo.EquipmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface EquipmentMapper {

    long countByQuery(EquipmentQuery query);

    List<EquipmentVO> selectVOByQuery(EquipmentQuery query);

    Equipment selectById(@Param("id") Long id);

    Equipment selectByIdForUpdate(@Param("id") Long id);

    int insert(Equipment equipment);

    int update(Equipment equipment);

    int deleteById(@Param("id") Long id);

    long countByCategoryId(@Param("categoryId") Long categoryId);

    long countByLabId(@Param("labId") Long labId);

    long sumActiveQuantity(@Param("equipmentId") Long equipmentId,
                           @Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime);

    long sumActiveFutureQuantity(@Param("equipmentId") Long equipmentId);
}
