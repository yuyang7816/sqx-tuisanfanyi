package com.maxd.service.weixin;

import com.maxd.error.Result;

import javax.servlet.http.HttpServletRequest;

/**
 * @author fang
 * @date 2020/2/26
 */
public interface WxService {

    String payBack(String resXml,Integer type);

    String getGeneralOrder();

    Result wxPayMember(Integer member,Long userId,Integer type,HttpServletRequest request) throws Exception;

    Result wxPayMemberGrade(Long memberId,Long userId,Integer type,HttpServletRequest request) throws Exception;

    Result wxPayMoney(Long userId, String money,Integer type,HttpServletRequest request) throws Exception;

}
