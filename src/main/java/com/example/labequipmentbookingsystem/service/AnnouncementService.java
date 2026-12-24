package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.dto.AnnouncementQuery;
import com.example.labequipmentbookingsystem.dto.AnnouncementRequest;
import com.example.labequipmentbookingsystem.entity.Announcement;
import com.example.labequipmentbookingsystem.mapper.AnnouncementMapper;
import com.example.labequipmentbookingsystem.vo.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public PageResult<AnnouncementVO> publicPage(AnnouncementQuery query) {
        query.setStatus(1);
        query.normalize();
        return pageInternal(query);
    }

    public AnnouncementVO publicDetail(Long id) {
        AnnouncementVO vo = announcementMapper.selectVOById(id);
        if (vo == null || vo.getStatus() == null || vo.getStatus() != 1) {
            throw new BusinessException(404, "公告不存在或尚未发布");
        }
        return vo;
    }

    public PageResult<AnnouncementVO> adminPage(AnnouncementQuery query) {
        query.normalize();
        return pageInternal(query);
    }

    private PageResult<AnnouncementVO> pageInternal(AnnouncementQuery query) {
        long total = announcementMapper.countByQuery(query);
        List<AnnouncementVO> records = total == 0 ? List.of() : announcementMapper.selectVOByQuery(query);
        return PageResult.of(total, records);
    }

    @Transactional
    public AnnouncementVO create(AnnouncementRequest request, Long publisherId) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content().trim());
        announcement.setPublisherId(publisherId);
        announcement.setStatus(request.status());
        announcementMapper.insert(announcement);
        return announcementMapper.selectVOById(announcement.getId());
    }

    @Transactional
    public AnnouncementVO update(Long id, AnnouncementRequest request) {
        Announcement announcement = requireAnnouncement(id);
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content().trim());
        announcement.setStatus(request.status());
        announcementMapper.update(announcement);
        return announcementMapper.selectVOById(id);
    }

    @Transactional
    public void delete(Long id) {
        requireAnnouncement(id);
        announcementMapper.deleteById(id);
    }

    private Announcement requireAnnouncement(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        return announcement;
    }
}
