package com.maxd.controller.alipay;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.maxd.adapter.IgnoreSecurity;
import com.maxd.constants.AliPayConstants;
import com.maxd.constants.AliPayNotifyParamConstants;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.*;
import com.maxd.respository.common.CommonRepository;
import com.maxd.respository.money.MoneyDetailsJpaRepository;
import com.maxd.respository.pay.PayDetailsJpaRepository;
import com.maxd.respository.pay.PayDetailsRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.utils.AliPayOrderUtil;
import com.maxd.utils.Config;
import com.maxd.utils.DateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

/**
 * 支付宝支付处理--暂不做同步处理、回调方式使用异步
 */
@Api(value="支付宝管理",tags={"支付宝管理"})
@Slf4j
@RestController
@RequestMapping("/api/aliPay")
public class AliPayController {

    @Autowired
    private PayDetailsJpaRepository payDetailsJpaRepository;
    @Autowired
    private PayDetailsRepository payDetailsRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MoneyDetailsJpaRepository userMoneyDetailsService;
    @Autowired
    private CommonRepository commonRepository;
    private SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().build();
    private ExecutorService singleThreadPool = new ThreadPoolExecutor(30, 100,
            0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(1024), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());

    @ApiOperation("支付宝回调地址")
    @RequestMapping("/notify")
    @Transactional(rollbackFor = Exception.class)
    @IgnoreSecurity
    public void returnUrl(HttpServletRequest request, HttpServletResponse response) {
        Map<String, String> params = AliPayOrderUtil.convertRequestParamsToMap(request);
        String result = "";
        boolean signVerified = false;
        try {
            signVerified = AlipaySignature.rsaCheckV1(params, commonRepository.findOne(64).getValue(),
                    AliPayConstants.CHARSET, AliPayConstants.SIGNTYPE);
        } catch (AlipayApiException e) {
            log.info("支付宝回调验签异常：" + e.getMessage());
            e.printStackTrace();
        }
        if (signVerified) {
            this.check(params);
            singleThreadPool.execute(() -> {
                AliPayNotifyParamConstants param = AliPayOrderUtil.buildAliPayNotifyParam(params);
            });
            result = "success";
        } else {
            result = "failure";
        }
        try {
            BufferedOutputStream outputStream = new BufferedOutputStream(response.getOutputStream());
            outputStream.write(result.getBytes());
            outputStream.flush();
            outputStream.close();
        } catch (IOException e) {
            log.info("支付宝返回异常，异常信息为：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void check(Map<String, String> params) {
        for (String key : params.keySet()){
            log.info("key="+key+";  value="+params.get(key));
        }
        Assert.isTrue(params.get("app_id").equals(commonRepository.findOne(63).getValue()), "支付的商户信息不正确");
    }

    @ApiOperation("支付宝回调")
    @RequestMapping("/notifyApp")
    @Transactional(rollbackFor = Exception.class)
    @IgnoreSecurity
    public void notifyApp(HttpServletRequest request, HttpServletResponse response) throws Exception{
        Map<String,String> params = new HashMap<String,String>();
        Map requestParams = request.getParameterMap();
        for (Iterator iter = requestParams.keySet().iterator(); iter.hasNext();) {
            String name = (String) iter.next();
            String[] values = (String[]) requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i]
                        : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        try {
            log.info("回调成功！！！");
            boolean flag = AlipaySignature.rsaCheckV1(params, commonRepository.findOne(64).getValue(), AliPayConstants.CHARSET,"RSA2");
            log.info(flag+"回调验证信息");
            if(flag){
                String tradeStatus = params.get("trade_status");
                if("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)){
                    String outTradeNo = params.get("out_trade_no");
                    PayDetails payDetails=payDetailsRepository.selectByOrderId(outTradeNo);
                    if(payDetails.getState()==0){
                        Date date = new Date();
                        payDetailsRepository.updateState(payDetails.getId(),1,date);
                        if(payDetails.getType()==1){
                            userRepository.updateJiFenAdd(payDetails.getMoney().toString(), payDetails.getUserId());
                            MoneyDetails userMoneyDetails=new MoneyDetails();
                            userMoneyDetails.setUserId(payDetails.getUserId());
                            userMoneyDetails.setTitle("充值："+payDetails.getMoney());
                            userMoneyDetails.setContent("支付宝充值金额："+payDetails.getMoney());
                            userMoneyDetails.setType(1);
                            userMoneyDetails.setClassify(1);
                            userMoneyDetails.setMoney(payDetails.getMoney());
                            userMoneyDetails.setCreateTime(sdf.format(new Date()));
                            userMoneyDetailsService.save(userMoneyDetails);
                        }else if(payDetails.getType()==2){
                            log.warn("忽略已下线会员支付回调, orderId={}", payDetails.getOrderId());
                        }else if(payDetails.getType()==3){
                            log.warn("忽略已下线盲盒支付回调, orderId={}", payDetails.getOrderId());
                        }else if(payDetails.getType()==4){
                            log.warn("忽略已下线团长支付回调, orderId={}", payDetails.getOrderId());
                        }
                    }
                }

            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
            log.info("回调验证失败！！！");
        }
    }

    @ApiOperation("app支付")
    @RequestMapping("/payApp")
    @Transactional(rollbackFor = Exception.class)
    public Result payApp(Long userId,String money){
        log.info("开始下单了！！");
        String url=commonRepository.findOne(19).getValue()+"/tao/api/aliPay/notifyApp";
        log.info("回调地址:"+url);
        String outTradeNo=getGeneralOrder();
        AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", commonRepository.findOne(63).getValue(), commonRepository.findOne(65).getValue(), "json", AliPayConstants.CHARSET, commonRepository.findOne(64).getValue(), "RSA2");
        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
        model.setBody(Config.BASE_NAME);
        model.setSubject(Config.BASE_NAME);
        model.setOutTradeNo(outTradeNo);
        model.setTimeoutExpress("30m");
        model.setTotalAmount(money);
        model.setProductCode("QUICK_MSECURITY_PAY");
        request.setBizModel(model);
        request.setNotifyUrl(url);
        try {
            AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
            if(response.isSuccess()){
            PayDetails payDetails=new PayDetails();
            payDetails.setState(0);
            payDetails.setCreateTime(sdf.format(new Date()));
            payDetails.setOrderId(outTradeNo);
            payDetails.setUserId(userId);
            payDetails.setMoney(Double.parseDouble(money));
            payDetails.setClassify(2);
            payDetails.setType(1);
            payDetailsJpaRepository.save(payDetails);
            return ResultUtil.success(response.getBody());
            } else {
                log.info("调用失败");
                ResultUtil.error(-100,"获取订单失败！");
            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        return ResultUtil.error(-100,"获取订单失败！");

    }

    @ApiOperation("h5支付")
    @RequestMapping(value = "/payH5",method = RequestMethod.POST)
    @Transactional(rollbackFor = Exception.class)
    public Result payH5( Long userId,String money) {
        String url=commonRepository.findOne(19).getValue()+"/tao/api/aliPay/notifyApp";
        log.info("回调地址:"+url);
        String outTradeNo=getGeneralOrder();
        try {
            CommonInfo one1 = commonRepository.findOne(12);
            String name=one1==null?"助力任务":one1.getValue();
            AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", commonRepository.findOne(63).getValue(), commonRepository.findOne(65).getValue(), "json", AliPayConstants.CHARSET, commonRepository.findOne(64).getValue(), "RSA2");
            AlipayTradeWapPayRequest alipayRequest = new AlipayTradeWapPayRequest();
            JSONObject order = new JSONObject();
            order.put("out_trade_no",outTradeNo);
            order.put("subject", name);
            order.put("product_code", "QUICK_WAP_WAY");
            order.put("body", name);
            order.put("total_amount", money);
            alipayRequest.setBizContent(order.toString());
            alipayRequest.setNotifyUrl(url);
            CommonInfo one = commonRepository.findOne(19);
            if(one!=null){
                alipayRequest.setReturnUrl(one.getValue()+"/#/pages/task/recharge");
            }else{
                alipayRequest.setReturnUrl("http://renwu.xiansqx.com/#/pages/task/recharge");
            }
            String form = alipayClient.pageExecute(alipayRequest).getBody();
            PayDetails payDetails=new PayDetails();
            payDetails.setState(0);
            payDetails.setCreateTime(sdf.format(new Date()));
            payDetails.setOrderId(outTradeNo);
            payDetails.setUserId(userId);
            payDetails.setMoney(Double.parseDouble(money));
            payDetails.setClassify(2);
            payDetails.setType(1);
            payDetailsJpaRepository.save(payDetails);
            return ResultUtil.success(form);
        } catch (AlipayApiException e) {
            log.error("CreatPayOrderForH5", e);
        }
        return ResultUtil.error(-100,"获取订单信息错误！");
    }

    public String getGeneralOrder(){
        Date date=new Date();
        String newString = String.format("%0"+4+"d", (int)((Math.random()*9+1)*1000));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sdf.format(date);
        return format+newString;
    }

}
