package com.maxd.service.token;

import com.maxd.model.Token;
import com.maxd.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * Token 校验 Redis 缓存，避免每个请求都查远程 MySQL。
 * Redis 不可用时自动降级为直接查库，不影响登录鉴权。
 */
@Slf4j
@Component
public class TokenCacheService {

    private static final String KEY_PREFIX = "token:uuid:";
    /** 与登录态有效期对齐，24 小时 */
    private static final long EXPIRE_SECONDS = 60 * 60 * 24;

    @Autowired
    private RedisUtils redisUtils;

    public String getUserId(String uuid) {
        if (StringUtils.isBlank(uuid)) {
            return null;
        }
        try {
            return redisUtils.get(KEY_PREFIX + uuid);
        } catch (Exception e) {
            log.warn("token cache read failed, fallback to db: {}", e.getMessage());
            return null;
        }
    }

    public void put(Token token) {
        if (token == null || StringUtils.isBlank(token.getUuid())) {
            return;
        }
        String userId = token.getUserId() != null ? token.getUserId() : token.getAdminId();
        if (userId == null) {
            return;
        }
        try {
            redisUtils.set(KEY_PREFIX + token.getUuid(), userId, EXPIRE_SECONDS);
        } catch (Exception e) {
            log.warn("token cache write failed: {}", e.getMessage());
        }
    }

    public void evict(String uuid) {
        if (StringUtils.isBlank(uuid)) {
            return;
        }
        try {
            redisUtils.delete(KEY_PREFIX + uuid);
        } catch (Exception e) {
            log.warn("token cache evict failed: {}", e.getMessage());
        }
    }

    public void evictAll(Collection<Token> tokens) {
        if (tokens == null) {
            return;
        }
        for (Token token : tokens) {
            evict(token.getUuid());
        }
    }
}
