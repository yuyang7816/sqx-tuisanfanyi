package com.maxd.modules.captcha.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
public class SysCaptcha {

    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String uuid;

    /**
     * 验证码
     */
    @Column
    private String code;

    /**
     * 过期时间
     */
    @Column
    private Date expireTime;

}
