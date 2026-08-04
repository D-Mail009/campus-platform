package com.campus.lostandfound.controller;

import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.PostImage;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.PostImageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private PostImageMapper postImageMapper;

    @Autowired
    private ItemPostMapper itemPostMapper;

    @GetMapping("/check-images")
    public Map<String, Object> checkImages() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<PostImage> images = postImageMapper.selectList(null);
            result.put("imageCount", images.size());
            result.put("images", images);

            List<ItemPost> posts = itemPostMapper.selectList(null);
            result.put("postCount", posts.size());
            result.put("posts", posts);

            System.out.println("【测试】数据库中有 " + images.size() + " 张图片");
            System.out.println("【测试】数据库中有 " + posts.size() + " 条帖子");

        } catch (Exception e) {
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }
}
