package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * Redis缓存使用示例
 * 
 * 主要注解说明：
 * @Cacheable：在方法执行前查看是否有缓存，有则直接返回缓存；没有则执行方法并将结果存入缓存
 * @CachePut：每次都会执行方法，并将结果存入缓存（用于更新）
 * @CacheEvict：删除缓存
 */
@Service
public class CacheExampleService {

    @Autowired
    private RedisUtil redisUtil;

    // ============================= 使用缓存注解的方式 =============================

    /**
     * 示例1：使用@Cacheable获取用户信息
     * 
     * value = "users"：指定缓存的名称（对应RedisConfig中配置的"users"缓存）
     * key = "#id"：使用方法参数id作为缓存的key
     * 
     * 第一次调用时，会执行方法并将结果存入Redis
     * 第二次调用时，直接从Redis返回，不再执行方法
     */
    @Cacheable(value = "users", key = "#id")
    public User getUserById(Long id) {
        // 模拟从数据库查询
        System.out.println("从数据库查询用户：" + id);
        User user = new User();
        user.setId(id);
        user.setName("测试用户");
        return user;
    }

    /**
     * 示例2：使用@CachePut更新用户信息
     * 
     * 每次都会执行方法，并将返回值更新到缓存
     */
    @CachePut(value = "users", key = "#user.id")
    public User updateUser(User user) {
        // 模拟更新数据库
        System.out.println("更新用户信息：" + user.getId());
        return user;
    }

    /**
     * 示例3：使用@CacheEvict删除缓存
     * 
     * 删除指定key的缓存
     */
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        // 模拟删除数据库
        System.out.println("删除用户：" + id);
    }

    /**
     * 示例4：删除该缓存名称下的所有缓存
     * 
     * allEntries = true：删除整个"users"缓存
     */
    @CacheEvict(value = "users", allEntries = true)
    public void clearAllUsersCache() {
        System.out.println("清空所有用户缓存");
    }

    // ============================= 使用RedisUtil的方式 =============================

    /**
     * 示例5：使用RedisUtil手动操作缓存
     */
    public void manualCacheExample() {
        // 1. 设置字符串缓存
        redisUtil.set("key1", "value1", 3600); // 1小时过期

        // 2. 获取字符串缓存
        Object value = redisUtil.get("key1");
        System.out.println("获取缓存：" + value);

        // 3. 设置对象缓存
        User user = new User();
        user.setId(100L);
        user.setName("手动缓存用户");
        redisUtil.set("user:100", user, 1800); // 30分钟过期

        // 4. 获取对象缓存
        User cachedUser = (User) redisUtil.get("user:100");
        System.out.println("获取缓存用户：" + cachedUser);

        // 5. 删除缓存
        redisUtil.del("key1", "user:100");

        // 6. 判断key是否存在
        boolean exists = redisUtil.hasKey("key1");
        System.out.println("key1是否存在：" + exists);

        // 7. Hash操作
        redisUtil.hset("user:1", "name", "张三");
        redisUtil.hset("user:1", "age", 20);
        Object name = redisUtil.hget("user:1", "name");
        System.out.println("Hash获取姓名：" + name);

        // 8. List操作
        redisUtil.lSet("list:1", "item1");
        redisUtil.lSet("list:1", "item2");
        List<Object> list = redisUtil.lGet("list:1", 0, -1);
        System.out.println("List内容：" + list);

        // 9. Set操作
        redisUtil.sSet("set:1", "member1", "member2");
        Set<Object> set = redisUtil.sGet("set:1");
        System.out.println("Set内容：" + set);
    }

    /**
     * 示例6：使用缓存的条件判断
     * 
     * condition：只有满足条件才缓存（这里只缓存id大于10的用户）
     * unless：满足条件则不缓存（这里不缓存名称为空的用户）
     */
    @Cacheable(value = "users", key = "#id", 
        condition = "#id > 10", 
        unless = "#result == null || #result.name == null")
    public User getUserWithCondition(Long id) {
        System.out.println("从数据库查询用户（带条件）：" + id);
        User user = new User();
        user.setId(id);
        user.setName("条件测试用户");
        return user;
    }

    /**
     * 示例7：组合使用缓存注解
     * 
     * 先执行@CacheEvict清除缓存，再执行方法
     * beforeInvocation = true：在方法执行前就清除缓存
     */
    @CacheEvict(value = "users", key = "#user.id", beforeInvocation = true)
    @CachePut(value = "users", key = "#user.id")
    public User updateUserAndRefreshCache(User user) {
        System.out.println("更新用户并刷新缓存：" + user.getId());
        return user;
    }
}
