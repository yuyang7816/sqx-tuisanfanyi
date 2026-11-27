package com.maxd.controller.weixin;
import com.maxd.adapter.IgnoreSecurity;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.service.weixin.WxService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.*;

/**
 * @author fang
 * @date 2020/2/26
 */
@Api(value = "微信支付", tags = {"微信支付"})
@RestController
@RequestMapping("/api/order")
public class ApiWeiXinPayController {

    private final Logger log = LoggerFactory.getLogger(ApiWeiXinPayController.class);

    @Autowired
    private WxService wxService;

    @IgnoreSecurity
    @ApiOperation("充值金额")
    @PostMapping("/wxPayMoney")
    public Result wxPayMoney(Long userId, String money,Integer type,HttpServletRequest request) throws Exception {
        return wxService.wxPayMoney(userId,money,type,request);
    }

    @IgnoreSecurity
    @ApiOperation("开通会员（已下线）")
    @PostMapping("/wxPayMember")
    public Result wxPayMember(Integer member,Long userId,Integer type,HttpServletRequest request) throws Exception {
        return ResultUtil.error(-1, "会员功能已下线");
    }

    @ApiOperation("开通团长（已下线）")
    @PostMapping("/wxPayMemberGrade")
    public Result wxPayMemberGrade(Long memberId,Long userId,Integer type,HttpServletRequest request) throws Exception {
        return ResultUtil.error(-1, "团长功能已下线");
    }

    @PostMapping("/notifyApp")
    @ApiOperation("微信回调")
    @IgnoreSecurity
    public String notifyApp(HttpServletRequest request) {
        return wxNotify(request,1);
    }

    @PostMapping("/notify")
    @ApiOperation("微信回调")
    @IgnoreSecurity
    public String notify(HttpServletRequest request) {
        return wxNotify(request,2);
    }

    @PostMapping("/notifyMp")
    @ApiOperation("微信回调")
    @IgnoreSecurity
    public String notifyMp(HttpServletRequest request) {
        return wxNotify(request,3);
    }

    public String wxNotify(HttpServletRequest request,Integer type){
        String resXml = "";
        try {
            InputStream inputStream = request.getInputStream();
            //将InputStream转换成xmlString
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder sb = new StringBuilder();
            String line = null;
            try {
                while ((line = reader.readLine()) != null) {
                    sb.append(line + "\n");
                }
            } catch (IOException e) {
                log.info(e.getMessage());
            } finally {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            resXml = sb.toString();
            String result = wxService.payBack(resXml,type);
            log.info("成功");
            log.info(result);
            return result;
        } catch (Exception e) {
            log.info("微信手机支付失败:" + e.getMessage());
            String result = "<xml>" + "<return_code><![CDATA[FAIL]]></return_code>" + "<return_msg><![CDATA[报文为空]]></return_msg>" + "</xml> ";
            log.info("失败");
            log.info(result);
            return result;
        }
    }

}
