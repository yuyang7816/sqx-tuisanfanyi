package com.maxd.controller.cash;

import com.alibaba.fastjson.JSON;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.CertAlipayRequest;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayFundTransToaccountTransferRequest;
import com.alipay.api.request.AlipayFundTransUniTransferRequest;
import com.alipay.api.response.AlipayFundTransToaccountTransferResponse;
import com.alipay.api.response.AlipayFundTransUniTransferResponse;
import com.maxd.adapter.IgnoreSecurity;
import com.maxd.constants.AliPayConstants;
import com.maxd.error.ExceptionEnum;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.*;
import com.maxd.respository.cash.CashJpaRepository;
import com.maxd.respository.cash.CashRepository;
import com.maxd.respository.common.CommonRepository;
import com.maxd.respository.userinfo.UserJpaRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.service.cash.ICashService;
import com.maxd.service.message.IMessageService;
import com.maxd.service.money.IMoneyDetailsService;
import com.maxd.service.pay.PayDetailsService;
import com.maxd.service.userinfo.UserServiceImpl;
import com.maxd.service.wx.AccountService;
import com.maxd.service.wx.AccountServiceImpl;
import com.maxd.service.wx.AccountTokenServiceImpl;
import com.maxd.utils.AmountCalUtils;
import com.maxd.utils.Config;
import com.maxd.utils.HttpClient;
import com.maxd.utils.excel.ExcelData;
import com.maxd.utils.excel.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import weixin.popular.bean.message.templatemessage.TemplateMessageItem;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@Api(value = "用户结算管理", tags = {"用户结算管理"})
@RequestMapping(value = "/cash")
public class CashController {
    private Logger logger = LoggerFactory.getLogger(CashController.class);
    @Autowired
    private ICashService iCashService;
    @Autowired
    private UserJpaRepository userJpaRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CashJpaRepository cashJpaRepository;
    @Autowired
    private CashRepository cashRepository;
    @Autowired
    private CommonRepository commonRepository;
    @Autowired
    private AccountService accountService;
    @Autowired
    private UserServiceImpl userService;
    @Autowired
    private IMessageService iMessageService;
    @Autowired
    private IMoneyDetailsService iMoneyDetailsService;
    @Autowired
    private PayDetailsService payDetailsService;



    @RequestMapping(value = "/sendMsg", method = RequestMethod.GET)
    @ApiOperation("管理平台主动推送消息")
    @ResponseBody
    public Result sendMsg(String title,String content,String phone,Integer flag){
        if(flag==1){
            //根据手机号推送
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            if(null==userByPhone){
                return ResultUtil.error(-100,"手机号不存在！");
            }
            send(userByPhone,title,content);
        }else{
            //所有人推送
            List<UserInfo> userInfos = userRepository.selectUserList();
            //用户数量较大  使用多线程推送  根据用户数量进行拆分  同时按照3个线程进行推送
            int count = userInfos.size() / 3;
            new Thread(() -> {
                for(int i=0 ;i<count;i++){
                    send(userInfos.get(i),title,content);
                }
            }).start();
            new Thread(() -> {
                for(int i=count ;i<count*2;i++){
                    send(userInfos.get(i),title,content);
                }
            }).start();
            new Thread(() -> {
                for(int i=count*2 ;i<userInfos.size();i++){
                    send(userInfos.get(i),title,content);
                }
            }).start();
           /* for(UserInfo userByPhone:userInfos){

            }*/
        }
        return ResultUtil.success();
    }


    private void send(UserInfo userByPhone,String title,String content){
        if (userByPhone.getClientid() != null) {
            userService.pushToSingle(title, content, userByPhone.getClientid());
        }
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setContent(content);
        messageInfo.setTitle(title);
        messageInfo.setState(String.valueOf(8));
        messageInfo.setUserName(userByPhone.getNickName());
        messageInfo.setUserId(String.valueOf(userByPhone.getId()));
        iMessageService.saveBody(messageInfo);
    }

    /**
     * 查询充值记录
     *
     * @return
     */
    @RequestMapping(value = "/selectPayDetails", method = RequestMethod.POST)
    @ApiOperation("查询充值记录")
    @ResponseBody
    public Result selectPayDetails(int page,int size,String phone,String startTime,String endTime) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, "id");
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        return ResultUtil.success(payDetailsService.selectPayDetails(pageable,phone,startTime,endTime));
    }



    /**
     * 管理平台查询某个用户的提现记录
     *
     * @return
     */
    @RequestMapping(value = "/phone/{phone}", method = RequestMethod.GET)
    @ApiOperation("管理平台查询某个用户的提现记录")
    @ResponseBody
    public Result findByPhone(@PathVariable String phone) {
        return iCashService.findByPhone(phone);
    }

    /**
     * 管理平台查询用户提现列表
     *
     * @param page
     * @param size
     * @return
     */
    @RequestMapping(value = "/page/{page}/{size}", method = RequestMethod.GET)
    @ApiOperation("管理平台查询用户提现列表")
    @ResponseBody
    public Result getList(@PathVariable int page, @PathVariable int size) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, "id");
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        return ResultUtil.success(cashJpaRepository.findAll(pageable));
    }

    @RequestMapping(value = "/selectCashList", method = RequestMethod.GET)
    @ApiOperation("管理平台查询用户提现列表")
    @ResponseBody
    public Result selectCashList(Integer page, Integer size, String zhifubaoName, String relationId, Integer state, String startTime, String endTime) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, "id");
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        return ResultUtil.success(cashRepository.selectCashPage(pageable, zhifubaoName, relationId, state, startTime, endTime));
    }


    @RequestMapping(value = "/cashListExcel", method = RequestMethod.GET)
    @ApiOperation("导出管理平台多条件查询语句")
    @IgnoreSecurity
    public void cashListExcel(String zhifubaoName, String relationId, Integer state, String startTime, String endTime, HttpServletResponse response) throws Exception {
        List<CashOut> all = cashRepository.selectCashList(zhifubaoName, relationId, state, startTime, endTime);
        ExcelData data = new ExcelData();
        data.setName("提现列表");

        List<String> titles = new ArrayList();
        titles.add("编号");
        titles.add("会员编号");
        titles.add("支付宝");
        titles.add("姓名");
        titles.add("提现金额");
        titles.add("状态");
        titles.add("退款原因");
        titles.add("申请时间");
        titles.add("转账/退款时间");
        titles.add("转账订单号");
        data.setTitles(titles);
        List<List<Object>> rows = new ArrayList();
        for (CashOut cashOut : all) {
            List<Object> row = new ArrayList();
            row.add(cashOut.getId());
            row.add(cashOut.getRelationId());
            row.add(cashOut.getZhifubao());
            row.add(cashOut.getZhifubaoName());
            row.add(cashOut.getMoney());
            if (cashOut.getState() == -1) {
                row.add("已拒绝");
            } else if (cashOut.getState() == 0) {
                row.add("待转账");
            } else if (cashOut.getState() == 1) {
                row.add("已转账");
            } else {
                row.add("未知");
            }
            row.add(StringUtils.isNotEmpty(cashOut.getRefund()) ? cashOut.getRefund() : "");
            row.add(StringUtils.isNotEmpty(cashOut.getCreateAt()) ? cashOut.getCreateAt() : "");
            row.add(StringUtils.isNotEmpty(cashOut.getOutAt()) ? cashOut.getOutAt() : "");
            row.add(StringUtils.isNotEmpty(cashOut.getOrderNumber()) ? cashOut.getOrderNumber() : "");
            rows.add(row);
        }
        data.setRows(rows);
        ExportExcelUtils.exportExcel(response, "提现列表.xlsx", data);
    }



    @ApiOperation("财务提现统计")
    @GetMapping("/statisticsCashMoney")
    public Result statisticsMoney(String time){
        BigDecimal sumMoney = cashRepository.selectSumCashOutByState(time,1);
        BigDecimal stayMoney = cashRepository.selectSumCashOutByState(time,0);
        Map<String,Object> map=new HashMap<>();
        map.put("sumMoney",sumMoney==null?0.00:sumMoney);
        map.put("stayMoney",stayMoney==null?0:stayMoney);
        return ResultUtil.success(map);
    }


    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @ApiOperation("管理平台修改用户提现状态")
    @ResponseBody
    public Result updateIsOut(@RequestParam Boolean isOut, @RequestParam Long id) {
        return iCashService.updateIsOut(isOut, id);
    }



    /**
     * 管理平台确认提现
     *
     * @param cashId
     * @return
     */
    @RequestMapping(value = "/update/{cashId}", method = RequestMethod.POST)
    @ApiOperation("管理平台确认提现")
    @ResponseBody
    public Result update(@PathVariable Long cashId) {
        CashOut one1 = cashJpaRepository.findById(cashId).orElse(null);
        CommonInfo url = commonRepository.findOne(19);
        CashOut one = cashJpaRepository.findById(cashId).orElse(null);
        if (one == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        assert one1 != null;
        if (one1.getOut()) {
            return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！原因是用户已转账");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        one.setOut(true);
        one.setOutAt(sdf.format(now));
        CashOut save = cashJpaRepository.save(one);
        String userId = save.getUserId();
        UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(userId));
        if (userInfo != null && userInfo.getOpenId() != null) {
            //推送提现通知消息
            cashOutSuccess(userInfo.getOpenId(), save.getOutAt(), save.getMoney(), save.getZhifubao(), url.getValue());
        }
        return ResultUtil.success(one1.getZhifubaoName() + "转账成功");
    }


    @RequestMapping(value = "/alipay/{cashId}", method = RequestMethod.POST)
    @ApiOperation("管理平台确认提现")
    @ResponseBody
    public Result alipayPay(@PathVariable Long cashId) {
        /**
         * 初始化客户端
         */
       AlipayClient alipayClient = new DefaultAlipayClient(AliPayConstants.REQUEST_URL,
               commonRepository.findOne(63).getValue(), commonRepository.findOne(65).getValue(), AliPayConstants.FORMAT,
                AliPayConstants.CHARSET, commonRepository.findOne(64).getValue(), AliPayConstants.SIGNTYPE);
        CashOut one1 = cashJpaRepository.findById(cashId).orElse(null);
        //获取全局名称
        //是否开启企业支付
        CommonInfo commonInfo = commonRepository.findOne(51);
        CashOut one = cashJpaRepository.findById(cashId).orElse(null);
        if (one == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        assert one1 != null;
        if (one1.getOut()) {
            return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！原因是用户已转账");
        }
        String date = String.valueOf(System.currentTimeMillis());
        if (commonInfo.getValue() != null && commonInfo.getValue().equals("是")) {
            val aliPayWithdrawModel = AliPayWithdrawModel.builder()
                    .out_biz_no(date)
                    .amount(new BigDecimal(one.getMoney()))
                    .payee_account(one.getZhifubao())
                    .payee_real_name(one.getZhifubaoName())
                    .payee_type(AliPayConstants.PAY_TYPE)
                    .remark(commonRepository.findOne(12).getValue() + "佣金结算")
                    .build();
            String json = JSON.toJSONString(aliPayWithdrawModel);
            //实例化连接对象
            AlipayFundTransToaccountTransferRequest withdrawRequest = new AlipayFundTransToaccountTransferRequest();
            withdrawRequest.setBizContent(json);
            try {
                AlipayFundTransToaccountTransferResponse response = alipayClient.execute(withdrawRequest);
                if (AliPayConstants.SUCCESS_CODE.equalsIgnoreCase(response.getCode())) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    one.setOut(true);
                    one.setOrderNumber(date);
                    one.setOutAt(sdf.format(new Date()));
                    CashOut save = cashJpaRepository.save(one);
                    UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(save.getUserId()));
                    if (userInfo != null && userInfo.getOpenId() != null) {
                        //提现通知消息
                        cashOutSuccess(userInfo.getOpenId(), save.getOutAt(), save.getMoney(), save.getZhifubao(), commonRepository.findOne(19).getValue());
                    }
                    return ResultUtil.success(one1.getZhifubaoName() + "转账成功");
                } else {
                    return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！" + response.getSubMsg());
                }
            } catch (AlipayApiException e) {
                logger.error("零钱提现异常原因:" + e.getMessage());
                e.printStackTrace();
                return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！" + e.getMessage());

            }
        } else {
            //人工转账后改变状态的
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            one.setOut(true);
            one.setOrderNumber(date);
            one.setOutAt(sdf.format(now));
            CashOut save = cashJpaRepository.save(one);
            String userId = save.getUserId();
            UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(userId));
            if (userInfo != null && userInfo.getOpenId() != null) {
                //推送提现通知消息
                cashOutSuccess(userInfo.getOpenId(), save.getOutAt(), save.getMoney(), save.getZhifubao(), commonRepository.findOne(19).getValue());
            }
            return ResultUtil.success(one1.getZhifubaoName() + "转账成功");
        }
    }

    @RequestMapping(value = "/v1/alipay/{cashId}", method = RequestMethod.POST)
    @ApiOperation("管理平台确认提现")
    @ResponseBody
    public Result v1alipayPay(@PathVariable Long cashId) {
        /**
         * 初始化客户端
         */

        CashOut one1 = cashJpaRepository.findById(cashId).orElse(null);
        //获取全局名称
        //是否开启企业支付
        CommonInfo commonInfo = commonRepository.findOne(51);
        CashOut one = cashJpaRepository.findById(cashId).orElse(null);
        if (one == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        assert one1 != null;
        if (one1.getState()!=0) {
            return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！原因是用户已转账");
        }
        String date = String.valueOf(System.currentTimeMillis());
        if (commonInfo.getValue() != null && commonInfo.getValue().equals("1")) {
            AlipayClient alipayClient = new DefaultAlipayClient(AliPayConstants.REQUEST_URL,
                    commonRepository.findOne(63).getValue(), commonRepository.findOne(65).getValue(), AliPayConstants.FORMAT,
                    AliPayConstants.CHARSET, commonRepository.findOne(64).getValue(), AliPayConstants.SIGNTYPE);
            val aliPayWithdrawModel = AliPayWithdrawModel.builder()
                    .out_biz_no(date)
                    .amount(new BigDecimal(one.getMoney()))
                    .payee_account(one.getZhifubao())
                    .payee_real_name(one.getZhifubaoName())
                    .payee_type(AliPayConstants.PAY_TYPE)
                    .remark(commonRepository.findOne(12).getValue() + "佣金结算")
                    .build();
            String json = JSON.toJSONString(aliPayWithdrawModel);
            //实例化连接对象
            AlipayFundTransToaccountTransferRequest withdrawRequest = new AlipayFundTransToaccountTransferRequest();
            withdrawRequest.setBizContent(json);
            try {
                AlipayFundTransToaccountTransferResponse response = alipayClient.execute(withdrawRequest);
                if (AliPayConstants.SUCCESS_CODE.equalsIgnoreCase(response.getCode())) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    one.setState(1);
                    one.setOrderNumber(date);
                    one.setOutAt(sdf.format(new Date()));
                    CashOut save = cashJpaRepository.save(one);
                    UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(save.getUserId()));
                    if (userInfo != null && userInfo.getOpenId() != null) {
                        //提现通知消息
                        cashOutSuccess(userInfo.getOpenId(), save.getOutAt(), save.getMoney(), save.getZhifubao(), commonRepository.findOne(19).getValue());
                    }
                    if(StringUtils.isNotEmpty(userInfo.getMpId())){
                        CommonInfo msgs2 = commonRepository.findOne(295);
                        List<String> msgLists2=new ArrayList<>();
                        msgLists2.add(save.getMoney());
                        msgLists2.add(save.getOutAt());
                        msgLists2.add("具体到账时间请已支付宝为主，注意查收");
                        AccountTokenServiceImpl.sendMsg(userInfo.getMpId(),msgs2.getValue(),msgLists2,3);
                    }
                    return ResultUtil.success(one1.getZhifubaoName() + "转账成功");
                } else {
                    return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！" + response.getSubMsg());
                }
            } catch (AlipayApiException e) {
                logger.error("零钱提现异常原因:" + e.getMessage());
                e.printStackTrace();
                return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！" + e.getMessage());

            }
        } else if(commonInfo.getValue() != null && commonInfo.getValue().equals("2")){
            CertAlipayRequest certAlipayRequest = new CertAlipayRequest();
            certAlipayRequest.setServerUrl("https://openapi.alipay.com/gateway.do");  //gateway:支付宝网关（固定）https://openapi.alipay.com/gateway.do
            certAlipayRequest.setAppId(commonRepository.findOne(63).getValue());  //APPID 即创建应用后生成,详情见创建应用并获取 APPID
            certAlipayRequest.setPrivateKey(commonRepository.findOne(65).getValue());  //开发者应用私钥，由开发者自己生成
            certAlipayRequest.setFormat("json");  //参数返回格式，只支持 json 格式
            certAlipayRequest.setCharset(AliPayConstants.CHARSET);  //请求和签名使用的字符编码格式，支持 GBK和 UTF-8
            certAlipayRequest.setSignType(AliPayConstants.SIGNTYPE);  //商户生成签名字符串所使用的签名算法类型，目前支持 RSA2 和 RSA，推荐商家使用 RSA2。
            CommonInfo url = commonRepository.findOne(200);
            certAlipayRequest.setCertPath(url.getValue()+"/appCertPublicKey.crt"); //应用公钥证书路径（app_cert_path 文件绝对路径）
            certAlipayRequest.setAlipayPublicCertPath(url.getValue()+"/alipayCertPublicKey_RSA2.crt"); //支付宝公钥证书文件路径（alipay_cert_path 文件绝对路径）
            certAlipayRequest.setRootCertPath(url.getValue()+"/alipayRootCert.crt");  //支付宝CA根证书文件路径（alipay_root_cert_path 文件绝对路径）
            AlipayClient alipayClient = null;
            try {
                alipayClient = new DefaultAlipayClient(certAlipayRequest);
            } catch (AlipayApiException e) {
                e.printStackTrace();
            }
            String name = commonRepository.findOne(12).getValue();

            AlipayFundTransUniTransferRequest request = new AlipayFundTransUniTransferRequest();
            request.setBizContent("{" +
                    "\"out_biz_no\":\""+one.getOrderNumber()+"\"," +             //订单编号
                    "\"trans_amount\":"+new BigDecimal(one.getMoney())+"," +     //转账金额
                    "\"product_code\":\"TRANS_ACCOUNT_NO_PWD\"," +
                    "\"biz_scene\":\"DIRECT_TRANSFER\"," +
                    "\"order_title\":\""+name + "佣金结算"+"\"," +
                    "\"payee_info\":{" +
                    "\"identity\":\""+one.getZhifubao()+"\"," +                  //支付宝账号
                    "\"identity_type\":\"ALIPAY_LOGON_ID\"," +
                    "\"name\":\""+one.getZhifubaoName()+"\"," +                  //支付宝名称
                    "}," +
                    "\"remark\":\""+name + "佣金结算"+"\"" +
                    "}");
            AlipayFundTransUniTransferResponse response = null;
            try {
                response = alipayClient.certificateExecute(request);
            } catch (AlipayApiException e) {
                e.printStackTrace();
            }
            //如果转账成功
            if (AliPayConstants.SUCCESS_CODE.equalsIgnoreCase(response.getCode())) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                one.setState(1);
                one.setOrderNumber(date);
                one.setOutAt(sdf.format(new Date()));
                CashOut save = cashJpaRepository.save(one);
                UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(save.getUserId()));
                if (userInfo != null && userInfo.getOpenId() != null) {
                    //提现通知消息
                    cashOutSuccess(userInfo.getOpenId(), save.getOutAt(), save.getMoney(), save.getZhifubao(), commonRepository.findOne(19).getValue());
                }
                if(StringUtils.isNotEmpty(userInfo.getMpId())){
                    CommonInfo msgs2 = commonRepository.findOne(295);
                    List<String> msgLists2=new ArrayList<>();
                    msgLists2.add(save.getMoney());
                    msgLists2.add(save.getOutAt());
                    msgLists2.add("具体到账时间请已支付宝为主，注意查收");
                    AccountTokenServiceImpl.sendMsg(userInfo.getMpId(),msgs2.getValue(),msgLists2,3);
                }
                return ResultUtil.success(one1.getZhifubaoName() + "转账成功");
            } else {
                return ResultUtil.error(9999, one1.getZhifubaoName() + "转账失败！" + response.getSubMsg());
            }

        }else {
            //人工转账后改变状态的
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            one.setState(1);
            one.setOrderNumber(date);
            one.setOutAt(sdf.format(now));
            CashOut save = cashJpaRepository.save(one);
            String userId = save.getUserId();
            UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(userId));
            if (userInfo != null && userInfo.getOpenId() != null) {
                //推送提现通知消息
                cashOutSuccess(userInfo.getOpenId(), save.getOutAt(), save.getMoney(), save.getZhifubao(), commonRepository.findOne(19).getValue());
            }
            if(StringUtils.isNotEmpty(userInfo.getMpId())){
                CommonInfo msgs2 = commonRepository.findOne(295);
                List<String> msgLists2=new ArrayList<>();
                msgLists2.add(save.getMoney());
                msgLists2.add(save.getOutAt());
                msgLists2.add("具体到账时间请已支付宝为主，注意查收");
                AccountTokenServiceImpl.sendMsg(userInfo.getMpId(),msgs2.getValue(),msgLists2,3);
            }
            return ResultUtil.success(one1.getZhifubaoName() + "转账成功");
        }
    }

    @RequestMapping(value = "/v1/refund/{cashId}/{content}", method = RequestMethod.POST)
    @ApiOperation("管理平台退款")
    @ResponseBody
    public Result refund(@PathVariable("cashId") Long cashId,@PathVariable("content") String content) {
        CashOut one = cashJpaRepository.findById(cashId).orElse(null);
        if (one == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        if(one.getState()!=0){
            return ResultUtil.error(-100,"已经转账或退款!");
        }
        String date = String.valueOf(System.currentTimeMillis());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        one.setState(-1);
        one.setRefund(content);
        one.setOrderNumber(date);
        one.setOutAt(sdf.format(now));
        CashOut save = cashJpaRepository.save(one);
        String userId = save.getUserId();
        UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(userId));
        if(userInfo!=null){
            //将金额退还
            String money=String.valueOf(new BigDecimal(save.getMoney()).add(BigDecimal.valueOf(save.getRate())));
            userRepository.updateJiFenAdd(money,Long.parseLong(save.getUserId()));
            iMoneyDetailsService.saveBody(userInfo.getId(), 1, 4, sdf.format(now) + "退款提醒", content, Double.parseDouble(money));
            if (userInfo.getOpenId() != null) {
                //推送提现通知消息
                refundSuccess(userInfo.getOpenId(), save.getOutAt(), money,  commonRepository.findOne(19).getValue(),content);
            }
            if(StringUtils.isNotEmpty(userInfo.getMpId())){
                CommonInfo msgs2 = commonRepository.findOne(296);
                List<String> msgLists2=new ArrayList<>();
                msgLists2.add(money);
                msgLists2.add(save.getCreateAt());
                if(content.length()>15){
                    content=content.substring(0,15)+"...";
                }
                msgLists2.add(content);
                AccountTokenServiceImpl.sendMsg(userInfo.getMpId(),msgs2.getValue(),msgLists2,4);
            }
        }
        return ResultUtil.success();
    }


    /**
     * 瞄有券第三方转账
     *
     * @param alipay   支付宝账号
     * @param realname 真实姓名
     * @param money    支付金额
     * @param beizhu   备注
     */
    private void sendMoney(String alipay, String realname, String money, String beizhu) {
        CommonInfo three = commonRepository.findOne(30);
        String apkey = Config.MIAOYOUQUN_Key;
        if (three != null) {
            apkey = three.getValue();
        }
        long l = System.currentTimeMillis();
        String url = Config.MIAOYOUQUN_URL + "/platform/paymentToAlipay?apkey=" + apkey + "&thirdorder=" + l + "&beizhu=" + beizhu + "&realname=" + realname + "&money=" + money + "&alipay=" + alipay;
        String s = HttpClient.doGet(url);
    }

    /**
     * 查询某个用户的提现记录
     *
     * @param relationId
     * @return
     */
    @RequestMapping(value = "/list/{relationId}", method = RequestMethod.GET)
    @ApiOperation("用户端查询某个用户的提现记录")
    @ResponseBody
    public Result findOne(@PathVariable String relationId) {
        return iCashService.findOne(relationId);
    }

    /**
     * 前端获取已经提现了多少钱
     *
     * @param relationId
     * @return
     */
    @RequestMapping(value = "/countByRelationId/{relationId}", method = RequestMethod.GET)
    @ApiOperation("用户端获取已经提现了多少钱")
    @ResponseBody
    public Result countByRelationId(@PathVariable String relationId) {
        return ResultUtil.success(cashRepository.countByRelationId(relationId));
    }

    /**
     * 前端获取用户可以提现的金额
     *
     * @param userId
     * @return
     */
    @RequestMapping(value = "/money/{userId}", method = RequestMethod.GET)
    @ApiOperation("用户端获取用户可以提现的金额")
    @ResponseBody
    public Result cashOutMoney(@PathVariable Long userId) {
        UserInfo one = userJpaRepository.findById(userId).orElse(null);
        if (one != null) {
            return ResultUtil.success(one.getJifen());
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }

    /**
     * 用户的信息查询
     *
     * @param userId
     * @return
     */
    @RequestMapping(value = "/userinfo/{userId}", method = RequestMethod.GET)
    @ApiOperation("用户端用户的信息查询")
    @ResponseBody
    public Result cashUserInfo(@PathVariable Long userId) {
        UserInfo one = userJpaRepository.findById(userId).orElse(null);
        if (one != null) {
            return ResultUtil.success(one);
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }

    /**
     * 前端修改支付宝账号
     *
     * @param userId
     * @param zhifubao
     * @param zhifubaoName
     * @return
     */
    @RequestMapping(value = "/userinfo", method = RequestMethod.POST)
    @ApiOperation("用户端修改支付宝账号")
    @ResponseBody
    public Result updateZhiFuBao(@RequestParam Long userId, @RequestParam String zhifubao, @RequestParam String zhifubaoName) {
        UserInfo one = userJpaRepository.findById(userId).orElse(null);
        if (one != null) {
            one.setZhifubao(zhifubao);
            one.setZhifubaoName(zhifubaoName);
            UserInfo save = userJpaRepository.save(one);
            return ResultUtil.success(save);
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }

    /**
     * 用户发起提现
     *
     * @param userId
     * @return
     */
    /*@RequestMapping(value = "/out/{userId}/{money}", method = RequestMethod.GET)
    @ApiOperation("用户端用户发起提现")
    @ResponseBody
    public Result cashOut(@PathVariable Long userId, @PathVariable BigDecimal money) {
        UserInfo one = userJpaRepository.findById(userId).orElse(null);
        CommonInfo url = commonRepository.findOne(19);
        if (one != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            if (one.getJifen() != null) {
                //计算零钱
                BigDecimal userMoney = new BigDecimal(one.getJifen()); //用户零钱
                BigDecimal userJiFen = userMoney.subtract(money); //用户剩余零钱
                if (userJiFen.doubleValue() < 0){
                    return ResultUtil.error(-1,"零钱不足");
                }
                CashOut cashOut = new CashOut();
                cashOut.setOut(false);
                cashOut.setZhifubao(one.getZhifubao());
                cashOut.setZhifubaoName(one.getZhifubaoName());
                cashOut.setRelationId(one.getRelationId());
                cashOut.setMoney(money.toString());
                cashOut.setCreateAt(sdf.format(now));
                cashOut.setUserId(String.valueOf(one.getId()));
                cashOut.setState(0);
                CashOut save = cashJpaRepository.save(cashOut);
                one.setJifen(userJiFen.toString());
                //推送提现发起消息
                if (one.getOpenId() != null) {
                    cashOut(one.getOpenId(), one.getNickName(), save.getCreateAt(), save.getMoney(), save.getZhifubao(), url.getValue());
                }
                userJpaRepository.save(one);
                iMoneyDetailsService.saveBody(one.getId(),2,4,"用户提现","发起提现，提现金额：-"+save.getMoney(),Double.parseDouble(save.getMoney()));
                return ResultUtil.success(save);
            }
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }*/

    /**
     * 用户发起提现
     *
     * @param userId
     * @return
     */
    @RequestMapping(value = "/out/{userId}/{money}", method = RequestMethod.GET)
    @ApiOperation("用户端用户发起提现")
    @ResponseBody
    public Result cashOutV2(@PathVariable Long userId, @PathVariable Double money) {
        UserInfo one = userJpaRepository.findById(userId).orElse(null);
        CommonInfo url = commonRepository.findOne(19);
        if (one != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            //最低提现标准
            CommonInfo one1 = commonRepository.findOne(85);
            double zuiDi = Double.parseDouble(one1.getValue());
            if(money<zuiDi){
                return ResultUtil.error(-1,"金额不满足最低提现要求，请重新输入！");
            }
            if (one.getClawbackDebt() != null && one.getClawbackDebt().compareTo(java.math.BigDecimal.ZERO) > 0) {
                return ResultUtil.error(-1, "存在推三返一待追回金额，暂不可提现");
            }
            double myMoney = Double.parseDouble(one.getJifen());

            //提现手续费
            CommonInfo one2 = commonRepository.findOne(111);
            double rate = Double.parseDouble(one2.getValue());
            //手续费
            Double aDouble = AmountCalUtils.moneyMul(money, rate);
            if(myMoney<money){
                return ResultUtil.error(-1,"钱包金额不足，请重新输入！");
            }
            double add = AmountCalUtils.add(aDouble, money);
            DecimalFormat df= new DecimalFormat("#.00");
            String moneys=String.valueOf(money);
            //发起提现  这里要做判断  如果用户钱包金额足够  手续费从钱包中扣除 如果钱包金额不足  则从提现金额中扣除
            if(myMoney>=add){
                //从钱包中扣除
                //判断jifen字段钱是否足够扣除
                userRepository.updateJiFenDelete(String.valueOf(add),one.getId());
                iMoneyDetailsService.saveBody(one.getId(),2,4,"用户提现","发起提现，提现金额：-"+moneys+",扣除手续费："+aDouble,add);
            }else{
                //提现金额扣除手续费 为真实提现金额
                Double m = AmountCalUtils.sub(money,aDouble);
                userRepository.updateJiFenDelete(String.valueOf(money),one.getId());
                moneys = String.valueOf(m);
                iMoneyDetailsService.saveBody(one.getId(),2,4,"用户提现","发起提现，提现金额：-"+moneys+",扣除手续费："+aDouble,money);
            }
            CashOut cashOut = new CashOut();
            cashOut.setOut(false);
            cashOut.setZhifubao(one.getZhifubao());
            cashOut.setZhifubaoName(one.getZhifubaoName());
            cashOut.setRelationId(one.getRelationId());
            cashOut.setMoney(moneys);
            cashOut.setCreateAt(sdf.format(now));
            cashOut.setUserId(String.valueOf(one.getId()));
            cashOut.setState(0);
            cashOut.setRate(aDouble);
            String date = String.valueOf(System.currentTimeMillis());
            cashOut.setOrderNumber(date);
            CashOut save = cashJpaRepository.save(cashOut);
            //推送提现发起消息
            if (one.getOpenId() != null) {
                cashOut(one.getOpenId(), one.getNickName(), save.getCreateAt(), save.getMoney(), save.getZhifubao(), url.getValue());
            }
            return ResultUtil.success(save);
        }

        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }


    /**
     * 申请提现成功通知
     *
     * @param openId
     * @param name
     * @param date
     * @param money
     * @param payWay
     * @param url
     */
    private void cashOut(String openId, String name, String date, String money, String payWay, String url) {
        UserInfo userByWxId = userRepository.getUserByWxId(openId);
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(5));
        messageInfo.setContent("您好，您的提现申请成功，预计三个工作日到账！提现金额" + money + " 元！支付宝收款账号 " + payWay);
        messageInfo.setTitle("提现通知");
        messageInfo.setUserName(userByWxId.getNickName());
        messageInfo.setUserId(String.valueOf(userByWxId.getId()));
        iMessageService.saveBody(messageInfo);

        //提现通知管理员openid
        CommonInfo one = commonRepository.findOne(18);
        //后台管理平台域名配置
        CommonInfo two = commonRepository.findOne(20);

        CommonInfo three = commonRepository.findOne(38);
        String apkey = Config.CashNotification;
        if (three != null) {
            apkey = three.getValue();
        }
        if (userByWxId.getClientid() != null) {
            userService.pushToSingle("提现通知", "您好，您的提现申请成功，预计三个工作日到账！提现金额" + money + " 元！支付宝收款账号 " + payWay, userByWxId.getClientid());
        }
        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        data.put("first", new TemplateMessageItem("您好，您的提现申请成功，预计三个工作日到账", "#d71345"));
        data.put("keyword1", new TemplateMessageItem(name, "#d71345"));
        data.put("keyword2", new TemplateMessageItem(date, "#d71345"));
        data.put("keyword3", new TemplateMessageItem(money + " 元", "#d71345"));
        data.put("keyword4", new TemplateMessageItem("支付宝收款账号 " + payWay, "#d71345"));
        data.put("remark", new TemplateMessageItem("感谢您的使用！如有疑问请在公众号中发送您的问题联系客服", null));
        accountService.sendWxMessage(apkey, data, openId, url);

        LinkedHashMap<String, TemplateMessageItem> data1 = new LinkedHashMap<>();
        data1.put("first", new TemplateMessageItem("收到一个提现申请！ 请尽快处理！", "#d71345"));
        data1.put("keyword1", new TemplateMessageItem(name, "#d71345"));
        data1.put("keyword2", new TemplateMessageItem(date, "#d71345"));
        data1.put("keyword3", new TemplateMessageItem(money + " 元", "#d71345"));
        data1.put("keyword4", new TemplateMessageItem("支付宝收款账号 " + payWay, "#d71345"));
        data1.put("remark", new TemplateMessageItem("感谢您的使用！如有疑问请在公众号中发送您的问题联系客服", null));
        accountService.sendWxMessage(apkey, data1, one.getValue() != null ? one.getValue() : Config.CashOpenId, two.getValue() != null ? two.getValue() : Config.CashAdmin);

    }

    /**
     * 退款成功通知
     *
     * @param openId
     * @param date
     * @param money
     * @param url
     */
    private void refundSuccess(String openId, String date, String money, String url,String content) {
        UserInfo userByWxId = userRepository.getUserByWxId(openId);
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(5));
        messageInfo.setContent(content);
        messageInfo.setTitle("提现失败提醒");
        messageInfo.setUserName(userByWxId.getNickName());
        messageInfo.setUserId(String.valueOf(userByWxId.getId()));
        iMessageService.saveBody(messageInfo);
        if (userByWxId.getClientid() != null) {
            userService.pushToSingle("提现失败提醒", content, userByWxId.getClientid());
        }
        CommonInfo three = commonRepository.findOne(77);
        String apkey = Config.TiXianSuccessNotification;
        if (three != null) {
            apkey = three.getValue();
        }
        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        data.put("first", new TemplateMessageItem("您好，您发起的提现失败了", "#d71345"));
        data.put("keyword1", new TemplateMessageItem(money + " 元", "#d71345"));
        data.put("keyword2", new TemplateMessageItem(date, "#d71345"));
        data.put("keyword3", new TemplateMessageItem(content, "#d71345"));
        data.put("remark", new TemplateMessageItem("请您按照失败原因修改相关信息后，重新提现！", null));
        accountService.sendWxMessage(apkey, data, openId, url);
    }


    /**
     * 提现成功通知
     *
     * @param openId
     * @param date
     * @param money
     * @param payWay
     * @param url
     */
    private void cashOutSuccess(String openId, String date, String money, String payWay, String url) {
        UserInfo userByWxId = userRepository.getUserByWxId(openId);
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(5));
        messageInfo.setContent("您好，您的提现转账成功，请注意查收！提现金额【" + money + "元】！支付宝收款账号 " + payWay + "感谢您的使用！如有疑问请在公众号中发送您的问题联系客服");
        messageInfo.setTitle("提现成功通知");
        messageInfo.setUserName(userByWxId.getNickName());
        messageInfo.setUserId(String.valueOf(userByWxId.getId()));
        iMessageService.saveBody(messageInfo);
        if (userByWxId.getClientid() != null) {
            userService.pushToSingle("提现成功通知", "您好，您的提现转账成功，请注意查收！提现金额【" + money + "元】！支付宝收款账号 " + payWay + "感谢您的使用！如有疑问请在公众号中发送您的问题联系客服", userByWxId.getClientid());
        }
        CommonInfo three = commonRepository.findOne(39);
        String apkey = Config.TiXianSuccessNotification;
        if (three != null) {
            apkey = three.getValue();
        }
        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        data.put("first", new TemplateMessageItem("您好，您的提现转账成功，请注意查收", "#d71345"));
        data.put("keyword1", new TemplateMessageItem(money + " 元", "#d71345"));
        data.put("keyword2", new TemplateMessageItem(date, "#d71345"));
        data.put("remark", new TemplateMessageItem("支付宝收款账号 " + payWay + "感谢您的使用！如有疑问请在公众号中发送您的问题联系客服", null));
        accountService.sendWxMessage(apkey, data, openId, url);
    }
}
