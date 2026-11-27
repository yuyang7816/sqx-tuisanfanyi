package com.maxd.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 *  分类
 * @author fang 2020-05-29
 */
@Entity
public class ArticleClassify implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类id
     */
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 分类名称
     */
    @Column
    private String classifyName;

    /**
     * 状态（1正常 2删除）
     */
    @Column
    private Integer state;

    /**
     * 排序
     */
    @Column
    private Integer sort;

    /**
     * 创建时间
     */
    @Column
    private String createTime;

    /**
     * 备注
     */
    @Column
    private String remark;


    public ArticleClassify() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClassifyName() {
        return classifyName;
    }

    public void setClassifyName(String classifyName) {
        this.classifyName = classifyName;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}
