package com.maxd.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 *  浏览记录
 * @author fang 2020-05-29
 */
@Entity
public class ArticleBrowsingHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 浏览记录id
     */
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 文章id
     */
    @Column
    private Long articleId;

    /**
     * 用户id
     */
    @Column
    private Long userId;

    /**
     * 创建时间
     */
    @Column
    private Date createTime;


    public ArticleBrowsingHistory() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}
