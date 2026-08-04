package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.ForumSectionRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.ForumSection;
import com.campus.lostandfound.service.ForumService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/forum/section")
public class ForumSectionController {

    private static final Logger logger = LoggerFactory.getLogger(ForumSectionController.class);

    @Autowired
    private ForumService forumService;

    @PostMapping
    public Result<Long> createSection(@RequestBody ForumSectionRequest request) {
        Long sectionId = forumService.createSection(request);
        return Result.success(sectionId);
    }

    @GetMapping
    public Result<List<ForumSection>> getAllSections() {
        List<ForumSection> sections = forumService.getAllSections();
        return Result.success(sections);
    }

    @GetMapping("/{id}")
    public Result<ForumSection> getSectionById(@PathVariable Long id) {
        ForumSection section = forumService.getSectionById(id);
        return Result.success(section);
    }

    @PutMapping("/{id}")
    public Result<Void> updateSection(@PathVariable Long id, @RequestBody ForumSectionRequest request) {
        forumService.updateSection(id, request);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteSection(@PathVariable Long id) {
        forumService.deleteSection(id);
        return Result.success(null);
    }

    @PostMapping("/{id}/moderator")
    public Result<Void> addModerator(@PathVariable Long id, @RequestParam Long userId) {
        forumService.addModerator(id, userId);
        return Result.success(null);
    }

    @DeleteMapping("/{id}/moderator/{userId}")
    public Result<Void> removeModerator(@PathVariable Long id, @PathVariable Long userId) {
        forumService.removeModerator(id, userId);
        return Result.success(null);
    }
}
