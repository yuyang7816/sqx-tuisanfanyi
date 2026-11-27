package com.maxd.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *  user_money_details
 * @author 房 2020-05-14
 */
@Entity
public class UserMoneyDetails implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 钱包详情id
     */
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 用户id
     */
    @Column
    private Long userId;

    /**
     * 标题
     */
    @Column
    private String title;

    /**
     * 类别（1充值2支出）
     */
    @Column
    private Integer type;

    /**
     * 金额
     */
    @Column
    private Double money;

    /**
     * 内容
     */
    @Column
    private String content;

    /**
     * 创建时间
     */
    @Column
    private String createTime;


    public UserMoneyDetails() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
