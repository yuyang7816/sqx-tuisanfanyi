package com.maxd.utils;

import lombok.Data;

@Data
public class WxPhone {

    private String decryptData;

    private String key;

    private String iv;

}
