package com.maxd.model;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 会员图标配置
 */
@Data
@Entity
public class Member implements Serializable {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long memberId;
    @Column
    private String memberImg;
    @Column
    private String memberName;
    @Column
    private String sort;

}
