package com.example.labequipmentbookingsystem.mapper;

import com.example.labequipmentbookingsystem.dto.AnnouncementQuery;
import com.example.labequipmentbookingsystem.entity.Announcement;
import com.example.labequipmentbookingsystem.vo.AnnouncementVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnnouncementMapper {

    long countByQuery(AnnouncementQuery query);

    List<AnnouncementVO> selectVOByQuery(AnnouncementQuery query);

    AnnouncementVO selectVOById(@Param("id") Long id);

    Announcement selectById(@Param("id") Long id);

    int insert(Announcement announcement);

    int update(Announcement announcement);

    int deleteById(@Param("id") Long id);

    long countByPublisher(@Param("publisherId") Long publisherId);
}
