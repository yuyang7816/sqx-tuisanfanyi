package com.maxd.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 自营商城订单
 */
@Data
@Entity
public class Orders {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //id
    @Column
    private String orderNum; //订单号
    @Column
    private String payNum; //支付单号
    @Column
    private String descrition; //订单备注
    @Column
    private Integer number; //商品个数
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal payMoney; //支付金额
    @Column
    private Integer status; //订单状态（1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中 10已评价 11已同意退款待上传退款单号 12用户已上传单号待商家确认 13）
    @Column
    private Integer oldStatus;
    @Column
    private Integer payWay; //支付方式（1app微信 2微信公众号 3微信小程序 4app支付宝 5H5支付宝 6零钱 7积分）
    @Column
    private String createAt; //创建时间
    @Column
    private String payTime; //支付时间
    @Column
    private String finishTime; //完成时间
    /**收货信息*/
    @Column
    private String consignee; //收货人
    @Column
    private String mobile; //手机号
    @Column
    private String provinces; //省
    @Column
    private String city;//市
    @Column
    private String district;//区
    @Column
    private String detail; //详细地址
    @Column
    private String details;//详细地址 包括省市区
    /**用户信息*/
    @Column
    private Long userId; //用户id
    @Transient
    private UserInfo userInfo;
    @Column
    private String relationId; //分销id(拿到返利的人)
    /**物流发货信息*/
    @Column
    private Integer isExpress; //是否需要发货(1需要发货 2无需发货 3核销订单)
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal postagePrice; //邮费
    @Column
    private String expressName; //快递名称
    @Column
    private String expressNumber; //快递单号
    @Column
    private String expressTime; //发货时间
    @Column
    private Long virtualId; //虚拟商品id
    /**退款*/
    @Column
    private Integer isRefund; //是否可以退款（2不可退款）
    @Column
    private String refund; //退款理由
    @Column
    private String refusedRefund; //拒绝退款理由
    /**商品*/
    @Column
    private Long goodsId; //商品id
    @Column
    private Long skuId; //商品skuId
    @Column
    private String detailJson; //商品sku信息
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal commissionPrice; //订单佣金
    @Column
    private Long type; //商品类型id
    @Column
    private String title; //商品标题
    @Column
    private String img; //商品图片
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal price; //商品价格
    /**拼团*/
    @Column
    private Integer orderType; //订单类型（1普通订单 2拼团订单 3秒杀订单 4积分订单 6助力订单 7盲盒订单）
    @Column
    private Long groupId; //拼团商品Id
    @Column
    private Long groupPinkId; //加入拼团团体id
    /**秒杀*/
    @Column
    private Long secKillId; //秒杀商品id
    /**优惠券*/
    @Column
    private Long userCouponsId; //用户优惠券id
    @Column(columnDefinition="decimal(18,2)")
    private BigDecimal couponMoney; //优惠券优惠金额
    /**分销*/
    @Transient
    private List<SelfOrderRelation> relationList; //订单分销列表
    /**多商户*/
    @Column
    private Long merchantId; //商户id
    /**店铺信息*/
    @Column
    private Long storeId; //店铺id
    @Column
    private String storeName; //店铺名称
    @Column
    private Integer isRepeat; //是否复购（1普通购买 2复购）
    /**是否购物车订单*/
    @Column(columnDefinition="int(1) comment'购物车订单 1'")
    private Integer isCart;
    @Column
    private String startTime;//配送时间
    @Column
    private Integer sendWay;//1自提 2配送
    @Column
    @ApiModelProperty("是否是第三方配送 0:不是 1是")
    private Integer isThirdParty;
    @Column
    private Double longitude;
    @Column
    private Double latitude;
    @Column
    private String distance;
    @Column
    private Long zhiUserId;
    @Column
    private String zhiUserName;
    @Column
    private BigDecimal zhiMoney;
    @Column
    private Long feiUserId;
    @Column
    private String feiUserName;
    @Column
    private BigDecimal feiMoney;
    @Column
    @ApiModelProperty("退款方式 1退货退款 2仅退款")
    private Integer refundType;
    @Column
    @ApiModelProperty("退款金额")
    private BigDecimal refundMoney;
    @Column
    @ApiModelProperty("退款图片")
    private String refundImg;
    @Column
    @ApiModelProperty("退款联系方式")
    private String refundPhone;
    @Column
    @ApiModelProperty("退货退款单号")
    private String refundOrderNum;
    @Column
    @ApiModelProperty("仅退款货物状态 1收到货 2未收到货 ")
    private String refundGoodsStatus;
    @Column
    @ApiModelProperty("仅退款申请原因")
    private String refundReason;
    @Column
    @ApiModelProperty("盲盒分类id")
    private Long mysteryBoxTypeId;
    @Column(name = "tsfy_campaign_id")
    private Long tsfyCampaignId; //推三返一活动单

}
