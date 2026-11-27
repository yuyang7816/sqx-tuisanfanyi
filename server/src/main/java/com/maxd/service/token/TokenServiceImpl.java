package com.maxd.service.token;

import com.maxd.error.ExceptionEnum;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.Token;
import com.maxd.respository.token.TokenJpaRepository;
import com.maxd.respository.token.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 全局token的实现类
 */
@Service
public class TokenServiceImpl implements ITokenService {
    @Autowired
    private TokenJpaRepository tokenJpaRepository;
    @Autowired
    private TokenRepository tokenRepository;
    @Autowired
    private TokenCacheService tokenCacheService;

    @Override
    public void saveBody(Token coupon) {
        Token saved = tokenJpaRepository.save(coupon);
        tokenCacheService.put(saved);
    }

    @Override
    public void delete(long id) {
        tokenJpaRepository.findById(id).ifPresent(token -> tokenCacheService.evict(token.getUuid()));
        tokenJpaRepository.deleteById(id);
    }

    @Override
    public String getUserByUuid(String uuid) {
        String cached = tokenCacheService.getUserId(uuid);
        if (cached != null) {
            return cached;
        }
        Token byId = tokenRepository.findOne(uuid);
        if (byId != null) {
            String userId = byId.getUserId() == null ? byId.getAdminId() : byId.getUserId();
            tokenCacheService.put(byId);
            return userId;
        }
        return null;
    }

    @Override
    public Result removeToken(String uuid) {
        Token byId = tokenRepository.findOne(uuid);
        if (byId != null) {
            tokenCacheService.evict(uuid);
            tokenJpaRepository.deleteById(byId.getId());
            return ResultUtil.success();
        } else {
            return ResultUtil.error(ExceptionEnum.WRONT_TOKEN);
        }
    }
}
