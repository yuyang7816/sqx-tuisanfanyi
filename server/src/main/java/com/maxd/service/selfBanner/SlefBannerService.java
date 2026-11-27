package com.maxd.service.selfBanner;

import com.maxd.error.Result;
import com.maxd.model.SelfBanner;

public interface SlefBannerService {
    //列表
    Result findAll(Integer type);

    //查询
    Result findOne(Long id);

    //删除
    Result delete(Long id);

    //添加
    Result saveBody(SelfBanner entity);

    //修改
    Result updateBody(SelfBanner entity);

}
