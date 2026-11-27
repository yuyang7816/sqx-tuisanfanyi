package com.maxd.model;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户信息表
 */
@Entity
@Data
public class UserInfo implements Serializable {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column
    private String createAt;
    @Column
    private String image_url;
    @Column
    private String phone;
    @Column
    private String openId;
    @Column
    private String jifen;
    @Column
    private String address;
    @Column
    private String gender;
    @Column
    private String state;
    @Column
    private String pwd;
    @Column
    private String name;
    @Column
    private String zhifubao;
    @Column
    private String zhifubaoName;
    @Column
    private String nickName;
    @Column
    private String open_uid;
    @Column
    private String grade;
    @Column
    private String orderJifen;
    @Column
    private String invitation;
    @Column(insertable = false, columnDefinition = "int default 0")
    private int balance;
    @Column
    private String relationId;
    @Column
    private int isInvitation;
    @Column
    private String platform;
    @Column
    private String pdd;
    @Column
    private String jd;
    @Column
    private String gradeDes;
    @Column
    private String gradeIndex;
    @Column
    private String gradeNumber;
    @Column
    private String tb_openid;
    @Column
    private String unionid;
    @Column
    private String clientid;
    @Column
    private String invitationCode;//六位邀请码
    @Column
    private String mpId;//小程序的id
    @Column(insertable = false, columnDefinition = "int default 0")
    private int isRelation;//是否会员 用于做数据统计
    @Column(insertable = false, columnDefinition = "int default 0")
    private int isTuan;//是否团长 用于做数据统计
    @Column
    private Integer member;
    @Column
    private String endTime;
    @Column
    private Integer isNewUser;
    @Column
    private String zhiRate;
    @Column
    private String feiRate;
    @Column
    private Integer isAgency;
    @Column
    private String remark;
    @Column
    private Integer isMysteryBox;//如果为1 则不是新盲盒用户
    @Column
    private Integer isHelpGoods;

    @Column(name = "clawback_debt", columnDefinition = "decimal(18,2)")
    private BigDecimal clawbackDebt;

}
