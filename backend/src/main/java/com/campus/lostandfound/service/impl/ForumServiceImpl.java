package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.*;
import com.campus.lostandfound.entity.*;
import com.campus.lostandfound.exception.BusinessException;
import com.campus.lostandfound.mapper.*;
import com.campus.lostandfound.service.ForumService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ForumServiceImpl implements ForumService {

    private static final Logger logger = LoggerFactory.getLogger(ForumServiceImpl.class);

    @Autowired
    private ForumSectionMapper sectionMapper;

    @Autowired
    private ForumModeratorMapper moderatorMapper;

    @Autowired
    private ForumPostMapper postMapper;

    @Autowired
    private ForumReplyMapper replyMapper;

    @Autowired
    private ForumLikeMapper likeMapper;

    @Autowired
    private ForumFavoriteMapper favoriteMapper;

    @Autowired
    private ForumReportMapper reportMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Long createSection(ForumSectionRequest request) {
        logger.info("创建论坛版块：{}", request.getName());

        ForumSection section = new ForumSection();
        section.setName(request.getName());
        section.setDescription(request.getDescription());
        section.setIcon(request.getIcon());
        section.setColor(request.getColor());
        section.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        section.setTopicCount(0);
        section.setPostCount(0);
        section.setStatus("ACTIVE");
        section.setCreatedAt(LocalDateTime.now());

        sectionMapper.insert(section);
        logger.info("版块创建成功，ID：{}", section.getId());
        return section.getId();
    }

    @Override
    @Transactional
    public void updateSection(Long sectionId, ForumSectionRequest request) {
        logger.info("更新论坛版块：{}", sectionId);

        ForumSection section = sectionMapper.selectById(sectionId);
        if (section == null) {
            throw new BusinessException("版块不存在");
        }

        section.setName(request.getName());
        section.setDescription(request.getDescription());
        section.setIcon(request.getIcon());
        section.setColor(request.getColor());
        section.setSortOrder(request.getSortOrder());
        section.setUpdatedAt(LocalDateTime.now());

        sectionMapper.updateById(section);
        logger.info("版块更新成功");
    }

    @Override
    @Transactional
    public void deleteSection(Long sectionId) {
        logger.info("删除论坛版块：{}", sectionId);

        ForumSection section = sectionMapper.selectById(sectionId);
        if (section == null) {
            throw new BusinessException("版块不存在");
        }

        moderatorMapper.delete(new QueryWrapper<ForumModerator>().eq("section_id", sectionId));
        sectionMapper.deleteById(sectionId);
        logger.info("版块删除成功");
    }

    @Override
    public List<ForumSection> getAllSections() {
        QueryWrapper<ForumSection> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "ACTIVE");
        queryWrapper.orderByAsc("sort_order");
        return sectionMapper.selectList(queryWrapper);
    }

    @Override
    public ForumSection getSectionById(Long sectionId) {
        return sectionMapper.selectById(sectionId);
    }

    @Override
    @Transactional
    public void addModerator(Long sectionId, Long userId) {
        logger.info("添加版主，版块：{}，用户：{}", sectionId, userId);

        QueryWrapper<ForumModerator> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("section_id", sectionId).eq("user_id", userId);
        if (moderatorMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("该用户已是版主");
        }

        ForumModerator moderator = new ForumModerator();
        moderator.setSectionId(sectionId);
        moderator.setUserId(userId);
        moderator.setAppointedAt(LocalDateTime.now());
        moderator.setStatus("ACTIVE");

        moderatorMapper.insert(moderator);
        logger.info("版主添加成功");
    }

    @Override
    @Transactional
    public void removeModerator(Long sectionId, Long userId) {
        logger.info("移除版主，版块：{}，用户：{}", sectionId, userId);

        QueryWrapper<ForumModerator> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("section_id", sectionId).eq("user_id", userId);
        moderatorMapper.delete(queryWrapper);
        logger.info("版主移除成功");
    }

    @Override
    @Transactional
    public Long createPost(Long userId, ForumPostRequest request) {
        logger.info("创建帖子，用户：{}，标题：{}", userId, request.getTitle());

        ForumPost post = new ForumPost();
        post.setSectionId(request.getSectionId());
        post.setUserId(userId);
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImages(request.getImages());
        // 修复空标签JSON错误，确保空标签转换为[]
        post.setTags(request.getTags() != null && !request.getTags().isEmpty() ? request.getTags() : "[]");
        post.setViewCount(0);
        post.setReplyCount(0);
        post.setLikeCount(0);
        post.setDislikeCount(0);
        post.setFavoriteCount(0);
        post.setShareCount(0);
        post.setStatus("PENDING");
        post.setIsTop(false);
        post.setIsEssence(false);
        post.setPublishedAt(LocalDateTime.now());
        post.setCreatedAt(LocalDateTime.now());

        postMapper.insert(post);

        ForumSection section = sectionMapper.selectById(request.getSectionId());
        if (section != null) {
            section.setTopicCount(section.getTopicCount() + 1);
            section.setLastPostTime(LocalDateTime.now());
            sectionMapper.updateById(section);
        }

        logger.info("帖子创建成功，ID：{}", post.getId());
        return post.getId();
    }

    @Override
    @Transactional
    public void updatePost(Long userId, Long postId, ForumPostRequest request) {
        logger.info("更新帖子，用户：{}，帖子：{}", userId, postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("无权限修改此帖子");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImages(request.getImages());
        post.setTags(request.getTags());
        post.setUpdatedAt(LocalDateTime.now());

        postMapper.updateById(post);
        logger.info("帖子更新成功");
    }

    @Override
    @Transactional
    public void deletePost(Long userId, Long postId) {
        logger.info("删除帖子，用户：{}，帖子：{}", userId, postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        if (!post.getUserId().equals(userId) && !isModerator(post.getSectionId(), userId)) {
            throw new BusinessException("无权限删除此帖子");
        }

        replyMapper.delete(new QueryWrapper<ForumReply>().eq("post_id", postId));
        favoriteMapper.delete(new QueryWrapper<ForumFavorite>().eq("post_id", postId));
        likeMapper.delete(new QueryWrapper<ForumLike>().eq("target_id", postId).eq("target_type", "POST"));
        reportMapper.delete(new QueryWrapper<ForumReport>().eq("target_id", postId).eq("target_type", "POST"));
        postMapper.deleteById(postId);

        ForumSection section = sectionMapper.selectById(post.getSectionId());
        if (section != null && section.getTopicCount() > 0) {
            section.setTopicCount(section.getTopicCount() - 1);
            sectionMapper.updateById(section);
        }

        logger.info("帖子删除成功");
    }

    @Override
    public ForumPost getPostById(Long postId) {
        ForumPost post = postMapper.selectById(postId);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            postMapper.updateById(post);
            if (post.getUserId() != null) {
                User user = userMapper.selectById(post.getUserId());
                if (user != null) {
                    post.setUserName(user.getName());
                }
            }
        }
        return post;
    }

    @Override
    public Page<ForumPost> getPostList(Integer page, Integer size, Long sectionId) {
        Page<ForumPost> pageParam = new Page<>(page, size);
        QueryWrapper<ForumPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "PUBLISHED");
        if (sectionId != null) {
            queryWrapper.eq("section_id", sectionId);
        }
        queryWrapper.orderByDesc("is_top").orderByDesc("is_essence").orderByDesc("last_reply_time");
        return postMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public Page<ForumPost> searchPosts(String keyword, Integer page, Integer size) {
        Page<ForumPost> pageParam = new Page<>(page, size);
        QueryWrapper<ForumPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "PUBLISHED");
        queryWrapper.and(w -> w.like("title", keyword).or().like("content", keyword));
        queryWrapper.orderByDesc("created_at");
        return postMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    @Transactional
    public void likePost(Long userId, Long postId) {
        logger.info("点赞帖子，用户：{}，帖子：{}", userId, postId);

        QueryWrapper<ForumLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("target_id", postId).eq("target_type", "POST");
        ForumLike existingLike = likeMapper.selectOne(queryWrapper);

        if (existingLike != null) {
            if ("DISLIKE".equals(existingLike.getAction())) {
                existingLike.setAction("LIKE");
                likeMapper.updateById(existingLike);

                ForumPost post = postMapper.selectById(postId);
                post.setLikeCount(post.getLikeCount() + 1);
                post.setDislikeCount(post.getDislikeCount() - 1);
                postMapper.updateById(post);
            }
            return;
        }

        ForumLike like = new ForumLike();
        like.setUserId(userId);
        like.setTargetId(postId);
        like.setTargetType("POST");
        like.setAction("LIKE");
        like.setCreatedAt(LocalDateTime.now());
        likeMapper.insert(like);

        ForumPost post = postMapper.selectById(postId);
        post.setLikeCount(post.getLikeCount() + 1);
        postMapper.updateById(post);

        logger.info("点赞成功");
    }

    @Override
    @Transactional
    public void unlikePost(Long userId, Long postId) {
        logger.info("取消点赞，用户：{}，帖子：{}", userId, postId);

        QueryWrapper<ForumLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("target_id", postId).eq("target_type", "POST");
        ForumLike like = likeMapper.selectOne(queryWrapper);

        if (like != null) {
            likeMapper.deleteById(like.getId());

            ForumPost post = postMapper.selectById(postId);
            if ("LIKE".equals(like.getAction())) {
                post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            } else {
                post.setDislikeCount(Math.max(0, post.getDislikeCount() - 1));
            }
            postMapper.updateById(post);
        }

        logger.info("取消点赞成功");
    }

    @Override
    @Transactional
    public void favoritePost(Long userId, Long postId) {
        logger.info("收藏帖子，用户：{}，帖子：{}", userId, postId);

        QueryWrapper<ForumFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("post_id", postId);
        if (favoriteMapper.selectCount(queryWrapper) > 0) {
            return;
        }

        ForumFavorite favorite = new ForumFavorite();
        favorite.setUserId(userId);
        favorite.setPostId(postId);
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(favorite);

        ForumPost post = postMapper.selectById(postId);
        post.setFavoriteCount(post.getFavoriteCount() + 1);
        postMapper.updateById(post);

        logger.info("收藏成功");
    }

    @Override
    @Transactional
    public void unfavoritePost(Long userId, Long postId) {
        logger.info("取消收藏，用户：{}，帖子：{}", userId, postId);

        QueryWrapper<ForumFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("post_id", postId);
        favoriteMapper.delete(queryWrapper);

        ForumPost post = postMapper.selectById(postId);
        if (post != null && post.getFavoriteCount() > 0) {
            post.setFavoriteCount(post.getFavoriteCount() - 1);
            postMapper.updateById(post);
        }

        logger.info("取消收藏成功");
    }

    @Override
    @Transactional
    public void reportPost(Long userId, ForumReportRequest request) {
        logger.info("举报帖子，用户：{}，帖子：{}", userId, request.getTargetId());

        ForumReport report = new ForumReport();
        report.setReporterId(userId);
        report.setTargetType(request.getTargetType());
        report.setTargetId(request.getTargetId());
        report.setReason(request.getReason());
        report.setDescription(request.getDescription());
        report.setEvidence(request.getEvidence());
        report.setStatus("PENDING");
        report.setCreatedAt(LocalDateTime.now());

        reportMapper.insert(report);
        logger.info("举报成功");
    }

    @Override
    @Transactional
    public Long createReply(Long userId, Long postId, ForumReplyRequest request) {
        logger.info("创建回复，用户：{}，帖子：{}", userId, postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        ForumReply reply = new ForumReply();
        reply.setPostId(postId);
        reply.setUserId(userId);
        reply.setParentId(request.getParentId());
        reply.setContent(request.getContent());
        reply.setImages(request.getImages());
        reply.setLikeCount(0);
        reply.setStatus("PUBLISHED");
        reply.setPublishedAt(LocalDateTime.now());
        reply.setCreatedAt(LocalDateTime.now());

        if (request.getParentId() != null) {
            ForumReply parentReply = replyMapper.selectById(request.getParentId());
            if (parentReply != null) {
                reply.setRootId(parentReply.getRootId() != null ? parentReply.getRootId() : parentReply.getId());
                reply.setReplyToUserId(parentReply.getUserId());
            }
        }

        replyMapper.insert(reply);

        post.setReplyCount(post.getReplyCount() + 1);
        post.setLastReplyTime(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("回复创建成功，ID：{}", reply.getId());
        return reply.getId();
    }

    @Override
    @Transactional
    public void updateReply(Long userId, Long replyId, ForumReplyRequest request) {
        logger.info("更新回复，用户：{}，回复：{}", userId, replyId);

        ForumReply reply = replyMapper.selectById(replyId);
        if (reply == null) {
            throw new BusinessException("回复不存在");
        }
        if (!reply.getUserId().equals(userId)) {
            throw new BusinessException("无权限修改此回复");
        }

        reply.setContent(request.getContent());
        reply.setImages(request.getImages());
        reply.setUpdatedAt(LocalDateTime.now());

        replyMapper.updateById(reply);
        logger.info("回复更新成功");
    }

    @Override
    @Transactional
    public void deleteReply(Long userId, Long replyId) {
        logger.info("删除回复，用户：{}，回复：{}", userId, replyId);

        ForumReply reply = replyMapper.selectById(replyId);
        if (reply == null) {
            throw new BusinessException("回复不存在");
        }
        if (!reply.getUserId().equals(userId) && !isModerator(replyMapper.selectById(replyId).getPostId(), userId)) {
            throw new BusinessException("无权限删除此回复");
        }

        likeMapper.delete(new QueryWrapper<ForumLike>().eq("target_id", replyId).eq("target_type", "REPLY"));
        replyMapper.deleteById(replyId);

        ForumPost post = postMapper.selectById(reply.getPostId());
        if (post != null && post.getReplyCount() > 0) {
            post.setReplyCount(post.getReplyCount() - 1);
            postMapper.updateById(post);
        }

        logger.info("回复删除成功");
    }

    @Override
    public List<ForumReply> getRepliesByPostId(Long postId) {
        QueryWrapper<ForumReply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("post_id", postId);
        queryWrapper.orderByAsc("created_at");
        List<ForumReply> replies = replyMapper.selectList(queryWrapper);

        for (ForumReply reply : replies) {
            if (reply.getUserId() != null) {
                User user = userMapper.selectById(reply.getUserId());
                if (user != null) {
                    reply.setUserName(user.getName());
                }
            }
        }
        return replies;
    }

    @Override
    @Transactional
    public void likeReply(Long userId, Long replyId) {
        logger.info("点赞回复，用户：{}，回复：{}", userId, replyId);

        ForumReply reply = replyMapper.selectById(replyId);
        if (reply == null) {
            throw new BusinessException("回复不存在");
        }

        QueryWrapper<ForumLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("target_id", replyId).eq("target_type", "REPLY");
        ForumLike existingLike = likeMapper.selectOne(queryWrapper);

        if (existingLike != null) {
            return;
        }

        ForumLike like = new ForumLike();
        like.setUserId(userId);
        like.setTargetId(replyId);
        like.setTargetType("REPLY");
        like.setAction("LIKE");
        like.setCreatedAt(LocalDateTime.now());
        likeMapper.insert(like);

        reply.setLikeCount(reply.getLikeCount() + 1);
        replyMapper.updateById(reply);

        logger.info("点赞成功");
    }

    @Override
    @Transactional
    public void reportReply(Long userId, ForumReportRequest request) {
        logger.info("举报回复，用户：{}，回复：{}", userId, request.getTargetId());

        ForumReport report = new ForumReport();
        report.setReporterId(userId);
        report.setTargetType(request.getTargetType());
        report.setTargetId(request.getTargetId());
        report.setReason(request.getReason());
        report.setDescription(request.getDescription());
        report.setEvidence(request.getEvidence());
        report.setStatus("PENDING");
        report.setCreatedAt(LocalDateTime.now());

        reportMapper.insert(report);
        logger.info("举报成功");
    }

    @Override
    public Page<ForumPost> getMyPosts(Long userId, Integer page, Integer size) {
        Page<ForumPost> pageParam = new Page<>(page, size);
        QueryWrapper<ForumPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return postMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public Page<ForumReply> getMyReplies(Long userId, Integer page, Integer size) {
        Page<ForumReply> pageParam = new Page<>(page, size);
        QueryWrapper<ForumReply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return replyMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public List<ForumPost> getMyFavorites(Long userId) {
        QueryWrapper<ForumFavorite> favQuery = new QueryWrapper<>();
        favQuery.eq("user_id", userId);
        List<ForumFavorite> favorites = favoriteMapper.selectList(favQuery);

        List<ForumPost> posts = new ArrayList<>();
        for (ForumFavorite fav : favorites) {
            ForumPost post = postMapper.selectById(fav.getPostId());
            if (post != null) {
                posts.add(post);
            }
        }
        return posts;
    }

    @Override
    public Page<ForumPost> getPendingPosts(Integer page, Integer size) {
        Page<ForumPost> pageParam = new Page<>(page, size);
        QueryWrapper<ForumPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "PENDING");
        queryWrapper.orderByDesc("created_at");
        return postMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    @Transactional
    public void approvePost(Long postId) {
        logger.info("审核通过帖子：{}", postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setStatus("PUBLISHED");
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("帖子审核通过");
    }

    @Override
    @Transactional
    public void rejectPost(Long postId, String reason) {
        logger.info("审核拒绝帖子：{}，原因：{}", postId, reason);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setStatus("DELETED");
        post.setRejectReason(reason);
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("帖子审核拒绝");
    }

    @Override
    @Transactional
    public void topPost(Long postId) {
        logger.info("置顶帖子：{}", postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setIsTop(true);
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("帖子置顶成功");
    }

    @Override
    @Transactional
    public void untopPost(Long postId) {
        logger.info("取消置顶帖子：{}", postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setIsTop(false);
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("帖子取消置顶成功");
    }

    @Override
    @Transactional
    public void essencePost(Long postId) {
        logger.info("设置精华帖子：{}", postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setIsEssence(true);
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("帖子设置精华成功");
    }

    @Override
    @Transactional
    public void unessencePost(Long postId) {
        logger.info("取消精华帖子：{}", postId);

        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        post.setIsEssence(false);
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);

        logger.info("帖子取消精华成功");
    }

    @Override
    public Page<ForumReport> getPendingReports(Integer page, Integer size) {
        Page<ForumReport> pageParam = new Page<>(page, size);
        QueryWrapper<ForumReport> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "PENDING");
        queryWrapper.orderByDesc("created_at");
        return reportMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    @Transactional
    public void handleReport(Long reportId, String result) {
        logger.info("处理举报：{}，结果：{}", reportId, result);

        ForumReport report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException("举报不存在");
        }

        report.setStatus("PROCESSED");
        report.setHandlerResult(result);
        report.setProcessedAt(LocalDateTime.now());
        reportMapper.updateById(report);

        logger.info("举报处理成功");
    }

    @Override
    @Transactional
    public void addModeratorPermission(Long sectionId, Long userId, String permissions) {
        QueryWrapper<ForumModerator> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("section_id", sectionId).eq("user_id", userId);
        ForumModerator moderator = moderatorMapper.selectOne(queryWrapper);

        if (moderator != null) {
            moderator.setPermissions(permissions);
            moderatorMapper.updateById(moderator);
        }
    }

    @Override
    public boolean isModerator(Long sectionId, Long userId) {
        QueryWrapper<ForumModerator> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("section_id", sectionId).eq("user_id", userId).eq("status", "ACTIVE");
        return moderatorMapper.selectCount(queryWrapper) > 0;
    }
}
