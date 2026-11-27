package com.maxd.model;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 自营商城商品分类
 */
@Data
@Entity
public class Goods implements Serializable {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //id
    @Column
    private String merchants; //商户号
    @Column
    private String typeId; //商品类型id
    @Transient
    private GoodsType type; //商品类型id
    @Column
    private String createAt; //创建时间
    @Column
    private String title; //商品标题
    @Column(columnDefinition="text")
    private String buyReason; //必买理由
    @Column
    private String coverImg; //商品封面图片
    @Column(columnDefinition="text")
    private String img; //商品图片
    @Column(columnDefinition="text")
    private String descrition; //商品描述
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal originalPrice; //商品原价
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal price; //商品价格
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal memberPrice; //会员价格
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal agencyPrice; //加盟商价格
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal commissionPrice; //商品佣金
    @Column
    private Integer sales; //商品销量
    @Column
    private Integer status; //商品状态(默认1正常 2下架)
    @Column
    private Integer isSelect; //精选好物(0默认 1精选好物)
    @Column
    private Integer homeGoods; //首页商品(0默认 1是首页商品)
    @Column
    private Integer isRecommend; //每日推荐(0默认 1推荐商品)
    @Column
    private Integer isExpress; //是否需要发货(1普通商品需要发货 2虚拟商品无需发货 3线下门店核销)
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal postagePrice; //邮费

    @Transient
    private List<SelfGoodsAttr> attr; //规格
    @Transient
    private List<SelfGoodsSku> sku; //sku
    /**品牌*/
    @Column
    private String brandId; //品牌id
    @Transient
    private List<SelfGoodsBrand> brand; //品牌实体
    /**虚拟商品*/
    @Transient
    private Integer virtualSum; //虚拟商品总数
    @Transient
    private Integer virtualCount; //虚拟商品库存
    @Column(columnDefinition = "int default 0")
    private Integer browse; //浏览次数
    /**积分商城*/
    @Column
    private Integer isJiFenGoods; //是否积分商品（1积分商城商品）
    @Transient
    private String repeat; //复购率
    @Column
    private String activityIds;
    @Column
    private Integer isHelpGoods;
    @Column(name = "is_tsfy")
    private Integer isTsfy; //是否参与推三返一 1是0否
}
