package com.maxd.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: LiBin
 * @Description
 */
public class PhoneUtil {

    /**
     * 中国手机号码
     */
    private static Pattern CHINESE_PHONE_PATTERN = Pattern.compile("((13|14|15|16|17|18|19)\\d{9})|(14[57]\\d{8})");


    /**
     * 是否是有效的中国手机号码
     * @param phone
     * @return
     */
    public static boolean isValidChinesePhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return false;
        }

        Matcher matcher = CHINESE_PHONE_PATTERN.matcher(phone);
        return matcher.matches();
    }

    /**
     * 手机中间添加星号
     * @param phone
     * @param beginIndex
     * @param endIndex
     * @return empty string if phone length is illegal
     */
    public static String setAsterisk(String phone, int beginIndex, int endIndex) {
        if (StringUtils.isBlank(phone)) {
            return StringUtils.EMPTY;
        }
        if (beginIndex < 0 || endIndex < 0 || beginIndex > phone.length() || endIndex > phone.length()) {
            throw new IllegalArgumentException("illegal index " + beginIndex + "," + endIndex);
        }
        StringBuilder phoneWithAsterisk = new StringBuilder(phone.substring(0, beginIndex));
        for (int i = beginIndex; i < endIndex; i++) {
            phoneWithAsterisk.append("*");
        }
        phoneWithAsterisk.append(phone.substring(endIndex, phone.length()));
        return phoneWithAsterisk.toString();
    }

    /**
     * 校验手机号、添加星号
     */
    public static String checkUserNameIsPhone(String userName) {
        //判断是否是手机号
        if (isValidChinesePhone(userName)){
            //处理手机号加星号
            return setAsterisk(userName, 3, 7);
        }
        return userName;
    }

}
