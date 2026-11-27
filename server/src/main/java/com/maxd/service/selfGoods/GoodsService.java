package com.maxd.service.selfGoods;

import com.maxd.error.Result;
import com.maxd.model.Goods;
import com.maxd.model.SelfGoodsAttr;

public interface GoodsService {

    Result selectGoodsMinJiFen();

    //后台管理商品列表
    Result findAll(Integer page, Integer size, String title, String type, String status, String isJiFenGoods,String activityId,String notActivityId);

    Result selectGoodsListGroupType();

    //虚拟商品列表
    Result goodsVirtualList(Integer page, Integer size, String title, String type, Integer status, Integer isExpress, Integer isJiFenGoods);

    //用户端商品列表
    Result findAllByUser(Integer page, Integer size, String type,String brandId ,String title, String sort, Integer isJiFenGoods);

    Result updateGoodsActivity(Integer type, Long goodsId, String activityId);

    //品牌列表
    Result searchBrandList(String title);

    //查询
    Result findOne(Long id);

    //删除
    Result delete(Long id);

    //添加
    Result saveBody(Goods entity);

    //修改
    Result updateBody(Goods entity);

    //精选商品
    Result selectGoods(Integer page, Integer size, String sort);

    //热卖榜单
    Result selling(Integer page, Integer size, String sort);

    //每日上新
    Result news(Integer page, Integer size, String sort);

    //每日推荐
    Result recommend(Integer page, Integer size, String sort);

    //首页商品
    Result homeGoods(Integer page, Integer size);

    //添加精选好物
    Result addSelectGoods(Long id);

    //删除精选好物
    Result deleteSelectGoods(String ids);

    //后台管理添加每日推荐
    Result addRecommend(Long id);

    //后台管理删除每日推荐
    Result deleteRecommend(String ids);

    //商品销量增加购买个数
    void salesAdd(Long id, Integer number);

    //生成属性
    Result isFormatAttr(SelfGoodsAttr attr, String coverImg, String originalPrice, String price, String memberPrice,String agencyPrice);

    //单规格生成属性
    Result onlyFormatAttr(String coverImg, String originalPrice, String price, String memberPrice,String agencyPrice);

    //回显属性
    Result formatAttr(Long goodsId);

    //回显属性值
    Result findAttrValue(Long goodsId);

    //商品上下架
    Result updateStatus(Long goodsId);

    Result updateGoodsStatus(String goodsIds,Integer status);

}
