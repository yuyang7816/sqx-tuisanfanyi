package com.maxd.service.cash;

import com.maxd.error.Result;



public interface ICashService {
    /**
     * 获取一个对象
     */
    Result findOne(long id);

    /**
     * 删除一个
     */
    Result delete(long id);
    /**
     * 通过私域id获取对象
     */
    Result findOne(String relationId);
    /**
     * 通过手机号获取
     */
    Result findByPhone(String phone);
    /**
     * 更新提现状态
     */
    Result updateIsOut(Boolean isOut, Long id);

}
