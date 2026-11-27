package com.maxd.modules.apply.entity;

import lombok.Data;

import javax.persistence.*;

@Data
@Entity
public class Apply {

    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long applyId; //申请id
    @Column
    private String applyName; //联系人名称
    @Column
    private String applyPhone; //联系人手机号
    @Column
    private String address;//地址
    @Column
    private Integer status;
    @Column
    private Long userId;
    @Column
    private String createTime;



}
