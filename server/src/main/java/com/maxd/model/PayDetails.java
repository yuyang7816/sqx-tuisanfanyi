package com.maxd.model;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *  充值记录
 * @author 房 2020-05-14
 */
@Data
@Entity
public class PayDetails implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 充值记录id
     */
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 分类（1微信 2支付宝）
     */
    @Column
    private Integer classify;

    /**
     * 订单id
     */
    @Column
    private String orderId;

    /**
     * 充值金额
     */
    @Column
    private Double money;

    /**
     * 用户id
     */
    @Column
    private Long userId;

    /**
     * 0待支付 1支付成功 2失败
     */
    @Column
    private Integer state;

    /**
     * 创建时间
     */
    @Column
    private String createTime;

    @Column
    private Integer type;

    @Column
    private Integer member;

    /**
     * 支付时间
     */
    @Column
    private String payTime;

    @Column
    private String remark;



}
