package com.campus.lostandfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.*;
import com.campus.lostandfound.entity.*;

import java.util.List;

public interface ForumService {
    
    Long createSection(ForumSectionRequest request);
    
    void updateSection(Long sectionId, ForumSectionRequest request);
    
    void deleteSection(Long sectionId);
    
    List<ForumSection> getAllSections();
    
    ForumSection getSectionById(Long sectionId);
    
    void addModerator(Long sectionId, Long userId);
    
    void removeModerator(Long sectionId, Long userId);
    
    Long createPost(Long userId, ForumPostRequest request);
    
    void updatePost(Long userId, Long postId, ForumPostRequest request);
    
    void deletePost(Long userId, Long postId);
    
    ForumPost getPostById(Long postId);
    
    Page<ForumPost> getPostList(Integer page, Integer size, Long sectionId);
    
    Page<ForumPost> searchPosts(String keyword, Integer page, Integer size);
    
    void likePost(Long userId, Long postId);
    
    void unlikePost(Long userId, Long postId);
    
    void favoritePost(Long userId, Long postId);
    
    void unfavoritePost(Long userId, Long postId);
    
    void reportPost(Long userId, ForumReportRequest request);
    
    Long createReply(Long userId, Long postId, ForumReplyRequest request);
    
    void updateReply(Long userId, Long replyId, ForumReplyRequest request);
    
    void deleteReply(Long userId, Long replyId);
    
    List<ForumReply> getRepliesByPostId(Long postId);
    
    void likeReply(Long userId, Long replyId);
    
    void reportReply(Long userId, ForumReportRequest request);
    
    Page<ForumPost> getMyPosts(Long userId, Integer page, Integer size);
    
    Page<ForumReply> getMyReplies(Long userId, Integer page, Integer size);
    
    List<ForumPost> getMyFavorites(Long userId);
    
    Page<ForumPost> getPendingPosts(Integer page, Integer size);
    
    void approvePost(Long postId);
    
    void rejectPost(Long postId, String reason);
    
    void topPost(Long postId);
    
    void untopPost(Long postId);
    
    void essencePost(Long postId);
    
    void unessencePost(Long postId);
    
    Page<ForumReport> getPendingReports(Integer page, Integer size);
    
    void handleReport(Long reportId, String result);
    
    void addModeratorPermission(Long sectionId, Long userId, String permissions);
    
    boolean isModerator(Long sectionId, Long userId);
}
