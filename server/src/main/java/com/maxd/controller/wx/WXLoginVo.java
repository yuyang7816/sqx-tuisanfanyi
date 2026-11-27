package com.maxd.controller.wx;

import lombok.Data;

/**
 * 小程序登录参数封装
 */
@Data
public class WXLoginVo {
    private String code;
    private String encryptedData;
    private String iv;
}
