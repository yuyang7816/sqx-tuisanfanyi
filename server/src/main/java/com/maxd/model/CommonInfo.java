package com.maxd.model;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

/**
 * 通用配置管理
 */
@Data
@Entity
public class CommonInfo implements Serializable {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column
    private String createAt;
    @Column
    private Integer type; //1表示客服二维码 2表示公众号二维码 3表示全局佣金是否开启 4注册客服渠道id配置 5、佣金规则 6、
    @Column
    private String value;
    @Column
    private String max;
    @Column
    private String min;
    @Column
    private String conditionFrom;
    @Transient
    private List<SelfCoupon> selfCouponList;


}

