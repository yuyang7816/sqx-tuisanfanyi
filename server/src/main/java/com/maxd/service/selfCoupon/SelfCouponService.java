package com.maxd.service.selfCoupon;

import com.maxd.error.Result;
import com.maxd.model.SelfCoupon;

public interface SelfCouponService {
    //列表
    Result findAll(Integer page, Integer size);

    //查询
    Result findOne(Long id);

    //删除
    Result delete(Long id);

    //添加
    Result saveBody(SelfCoupon entity);

    //修改
    Result updateBody(SelfCoupon entity);

    Result sendUserCoupon(String userIds,String couponIds,Integer type);

}
