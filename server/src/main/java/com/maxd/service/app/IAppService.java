package com.maxd.service.app;

import com.maxd.error.Result;
import com.maxd.model.App;
import com.maxd.model.Banner;

public interface IAppService {
    /**
     * 获取全部的轮播图信息
     *
     * @return
     */
    Result findAll();

    /**
     * 保存banner对象
     *
     * @param
     */
    Result saveBody(App app);

    /**
     * 获取一个banner对象
     */
    Result findOne(long id);

    /**
     * 删除一个banner
     */
    Result delete(long id);

    /**
     * 修改
     */
    Result updateBody(Banner banner);


}
