package com.example.labequipmentbookingsystem.mapper;

import com.example.labequipmentbookingsystem.entity.Laboratory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LaboratoryMapper {

    List<Laboratory> selectAll();

    Laboratory selectById(@Param("id") Long id);

    long countByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    int insert(Laboratory laboratory);

    int update(Laboratory laboratory);

    int deleteById(@Param("id") Long id);
}
