package com.maxd.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *  用户钱包
 * @author 房 2020-05-14
 */
@Entity
public class UserMoney implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 钱包id（本钱包只能充值，不可提现）
     */
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 钱包金额
     */
    @Column
    private Double money;

    /**
     * 用户id
     */
    @Column
    private Long userId;


    public UserMoney() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
