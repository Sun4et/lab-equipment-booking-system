package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.AnnouncementQuery;
import com.example.labequipmentbookingsystem.dto.AnnouncementRequest;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.AnnouncementService;
import com.example.labequipmentbookingsystem.vo.AnnouncementVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping("/api/announcements")
    public Result<PageResult<AnnouncementVO>> publicPage(AnnouncementQuery query) {
        return Result.ok(announcementService.publicPage(query));
    }

    @GetMapping("/api/announcements/{id}")
    public Result<AnnouncementVO> publicDetail(@PathVariable Long id) {
        return Result.ok(announcementService.publicDetail(id));
    }

    @GetMapping("/api/admin/announcements")
    public Result<PageResult<AnnouncementVO>> adminPage(AnnouncementQuery query) {
        return Result.ok(announcementService.adminPage(query));
    }

    @PostMapping("/api/admin/announcements")
    public Result<AnnouncementVO> create(@Valid @RequestBody AnnouncementRequest request) {
        return Result.ok("公告发布成功", announcementService.create(request, UserContext.require().id()));
    }

    @PutMapping("/api/admin/announcements/{id}")
    public Result<AnnouncementVO> update(@PathVariable Long id, @Valid @RequestBody AnnouncementRequest request) {
        return Result.ok("公告已更新", announcementService.update(id, request));
    }

    @DeleteMapping("/api/admin/announcements/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.ok();
    }
}
