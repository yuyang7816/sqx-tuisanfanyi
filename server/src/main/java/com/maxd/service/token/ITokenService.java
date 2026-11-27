package com.maxd.service.token;

import com.maxd.error.Result;
import com.maxd.model.Token;


public interface ITokenService {
    /**
     * 保存对象
     *
     * @param coupon
     */
    void saveBody(Token coupon);

    /**
     * 删除
     */
    void delete(long id);


    String getUserByUuid(String uuid);

    Result removeToken(String uuid);
}
