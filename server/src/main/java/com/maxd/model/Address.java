package com.maxd.model;

import lombok.Data;

import javax.persistence.*;

/**
 * 自营商城我的地址
 */
@Data
@Entity
public class Address {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //id
    @Column
    private Long userId; //用户id
    @Column
    private String createAt; //创建时间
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
    private Integer isDefault; //是否默认(0普通地址 1默认使用地址)
    @Column
    private String longitude;
    @Column
    private String latitude;


}
