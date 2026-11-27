package com.maxd.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 订单工具类
 */
public class OrderUtil {

    /**
     * 生成订单编号
     * @return
     */
    public static String getGeneralOrder() {
        Date date=new Date();
        String newString = String.format("%0"+4+"d", (int)((Math.random()*9+1)*1000));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sdf.format(date);
        return format+newString;
    }
}
