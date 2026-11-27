package com.maxd.service.selfAdvert;

import com.maxd.error.Result;
import com.maxd.model.Adverti;

public interface AdvertService {
    //列表
    Result findAll(Integer type);

    //查询
    Result findOne(Long id);

    //删除
    Result delete(Long id);

    //添加
    Result saveBody(Adverti entity);

    //修改
    Result updateBody(Adverti entity);

}
