package com.maxd.service.userinfo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.gexin.rp.sdk.base.IPushResult;
import com.gexin.rp.sdk.base.impl.SingleMessage;
import com.gexin.rp.sdk.base.impl.Target;
import com.gexin.rp.sdk.exceptions.RequestException;
import com.gexin.rp.sdk.http.IGtPush;
import com.gexin.rp.sdk.template.NotificationTemplate;
import com.gexin.rp.sdk.template.style.Style0;
import com.github.qcloudsms.SmsSingleSender;
import com.github.qcloudsms.SmsSingleSenderResult;
import com.github.qcloudsms.httpclient.HTTPException;
import com.google.common.collect.Maps;
import com.maxd.error.ExceptionEnum;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.*;
import com.maxd.respository.common.CommonRepository;
import com.maxd.respository.msg.MsgJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponUserJpaRepository;
import com.maxd.respository.selfOrder.OrdersRepository;
import com.maxd.respository.token.TokenJpaRepository;
import com.maxd.respository.token.TokenRepository;
import com.maxd.service.token.TokenCacheService;
import com.maxd.respository.userinfo.UserJpaRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.service.message.IMessageService;
import com.maxd.service.wx.AccountService;
import com.maxd.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import weixin.popular.bean.message.templatemessage.TemplateMessageItem;
import weixin.popular.bean.user.User;
import weixin.popular.util.JsonUtil;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLConnection;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 用户的service实现类
 */
@Service
@Slf4j
public class UserServiceImpl implements IUserService {
    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private UserJpaRepository userJpaRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenJpaRepository tokenJpaRepository;
    @Autowired
    private TokenRepository tokenRepository;
    @Autowired
    private TokenCacheService tokenCacheService;
    @Autowired
    private MsgJpaRepository msgJpaRepository;
    @Autowired
    private AccountService accountService;
    @Autowired
    private CommonRepository commonRepository;
    @Autowired
    private IMessageService iMessageService;
    private int number = 1;
    @Autowired
    private SelfCouponJpaRepository selfCouponJpaRepository;
    @Autowired
    private SelfCouponUserJpaRepository selfCouponUserJpaRepository;
    @Autowired
    private OrdersRepository ordersRepository;



    @Override
    public void sendUserCouponList(Long userId,String time){
        UserInfo userById = userRepository.getUserById(userId);
        String value = commonRepository.findOne(302).getValue();
        if(StringUtils.isNotEmpty(value)){
            List<SelfCoupon> selfCouponList=new ArrayList<>();
            for(String id:value.split(",")){
                SelfCoupon selfCoupon = selfCouponJpaRepository.findById(Long.parseLong(id)).orElse(null);
                if(selfCoupon!=null){
                    SelfCouponUser selfCouponUser=new SelfCouponUser();
                    selfCouponUser.setCreateTime(time); //创建时间
                    selfCouponUser.setStatus(1); //状态（1未使用 2已使用 3已过期）
                    Integer days = selfCoupon.getValidDay();
                    selfCouponUser.setFailureTime(DateUtil.addDays(time, days));
                    selfCouponUser.setGoodsIds(selfCoupon.getGoodsIds()); //商品id
                    selfCouponUser.setCouponId(selfCouponUser.getCouponId());
                    selfCouponUser.setCouponName(selfCoupon.getCouponName());
                    selfCouponUser.setLessMoney(selfCoupon.getLessMoney());
                    selfCouponUser.setMinMoney(selfCoupon.getMinMoney());
                    selfCouponUser.setUserId(userId);
                    selfCouponUser.setNickName(userById.getNickName());
                    selfCouponUser.setCouponId(selfCoupon.getCouponId());
                    selfCouponUser.setType(selfCoupon.getType());
                    selfCouponUserJpaRepository.save(selfCouponUser);
                }
            }
        }
    }


    @Override
    public void sendNewUserCouponList(Long userId,String time){
        UserInfo userById = userRepository.getUserById(userId);
        String value = commonRepository.findOne(333).getValue();
        if(StringUtils.isNotEmpty(value)){
            for(String id:value.split(",")){
                SelfCoupon selfCoupon = selfCouponJpaRepository.findById(Long.parseLong(id)).orElse(null);
                if(selfCoupon!=null){
                    SelfCouponUser selfCouponUser=new SelfCouponUser();
                    selfCouponUser.setCreateTime(time); //创建时间
                    selfCouponUser.setStatus(1); //状态（1未使用 2已使用 3已过期）
                    Integer days = selfCoupon.getValidDay();
                    selfCouponUser.setFailureTime(DateUtil.addDays(time, days));
                    selfCouponUser.setGoodsIds(selfCoupon.getGoodsIds()); //商品id
                    selfCouponUser.setCouponId(selfCouponUser.getCouponId());
                    selfCouponUser.setCouponName(selfCoupon.getCouponName());
                    selfCouponUser.setLessMoney(selfCoupon.getLessMoney());
                    selfCouponUser.setMinMoney(selfCoupon.getMinMoney());
                    selfCouponUser.setUserId(userId);
                    selfCouponUser.setNickName(userById.getNickName());
                    selfCouponUser.setCouponId(selfCoupon.getCouponId());
                    selfCouponUser.setType(selfCoupon.getType());
                    selfCouponUserJpaRepository.save(selfCouponUser);
                }
            }
        }
    }

    @Override
    public void sendCommentCouponList(Long userId,String time){
        UserInfo userById = userRepository.getUserById(userId);
        String value = commonRepository.findOne(372).getValue();
        if(StringUtils.isNotEmpty(value)){
            for(String id:value.split(",")){
                SelfCoupon selfCoupon = selfCouponJpaRepository.findById(Long.parseLong(id)).orElse(null);
                if(selfCoupon!=null){
                    SelfCouponUser selfCouponUser=new SelfCouponUser();
                    selfCouponUser.setCreateTime(time); //创建时间
                    selfCouponUser.setStatus(1); //状态（1未使用 2已使用 3已过期）
                    Integer days = selfCoupon.getValidDay();
                    selfCouponUser.setFailureTime(DateUtil.addDays(time, days));
                    selfCouponUser.setGoodsIds(selfCoupon.getGoodsIds()); //商品id
                    selfCouponUser.setCouponId(selfCouponUser.getCouponId());
                    selfCouponUser.setCouponName(selfCoupon.getCouponName());
                    selfCouponUser.setLessMoney(selfCoupon.getLessMoney());
                    selfCouponUser.setMinMoney(selfCoupon.getMinMoney());
                    selfCouponUser.setUserId(userId);
                    selfCouponUser.setNickName(userById.getNickName());
                    selfCouponUser.setCouponId(selfCoupon.getCouponId());
                    selfCouponUser.setType(selfCoupon.getType());
                    selfCouponUserJpaRepository.save(selfCouponUser);
                }
            }
        }
    }


    @Override
    public Result findAll() {
        return ResultUtil.success(userJpaRepository.findAll());
    }

    @Override
    public Result saveBody(UserInfo userInfo) {
        userJpaRepository.save(userInfo);
        return ResultUtil.success();
    }

    @Override
    public Result bindOpenId(String userId, String openId) {
        UserInfo one = userJpaRepository.findById(Long.valueOf(userId)).orElse(null);
        if (one != null) {
            UserInfo save = getWx(openId, one);
            return ResultUtil.success(save);
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }

    @Override
    public Result loginTb(LoginInfo loginInfo) {
        UserInfo one = userRepository.getUserByTbOpenid(loginInfo.getOpenid());
        if (one != null) {
            one.setImage_url(loginInfo.getImageUrl());
            one.setNickName(loginInfo.getNickName());
            return getResult(userJpaRepository.save(one));
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }

    @Override
    public Result loginApp(LoginInfo loginInfo) {
        if (StringUtils.isNotBlank(loginInfo.getUnionid())) {
            UserInfo one = userRepository.getUserByUnionid(loginInfo.getUnionid());
            if (one != null) {
                String s = HttpClient.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + loginInfo.getToken() + "&openid=" + loginInfo.getOpenid());
                AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
                if (user != null && user.getNickname() != null) {
                    if (user.getHeadimgurl() != null) {
                        one.setImage_url(user.getHeadimgurl());
                    }
                    if (user.getCity() != null) {
                        one.setAddress(user.getCity());
                    }
                    one.setGender(String.valueOf(user.getSex()));
                    if (user.getNickname() != null) {
                        one.setNickName(user.getNickname());
                    }
                }
                return getResult(userJpaRepository.save(one));
            } else {
                return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
            }
        } else if (StringUtils.isNotBlank(loginInfo.getOpenid())) {
            UserInfo one = userRepository.getUserByOpen_uid(loginInfo.getOpenid());
            if (one != null) {
                String s = HttpClient.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + loginInfo.getToken() + "&openid=" + loginInfo.getOpenid());
                AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
                if (user != null && user.getNickname() != null) {
                    if (user.getHeadimgurl() != null) {
                        one.setImage_url(user.getHeadimgurl());
                    }
                    if (user.getCity() != null) {
                        one.setAddress(user.getCity());
                    }
                    one.setGender(String.valueOf(user.getSex()));
                    if (user.getNickname() != null) {
                        one.setNickName(user.getNickname());
                    }
                }
                return getResult(userJpaRepository.save(one));
            } else {
                return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
            }
        } else {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
    }

    @Override
    public Result bindTaoBao(LoginInfo loginInfo) {
        UserInfo userInfo = userJpaRepository.getOne(Long.valueOf(loginInfo.getUserId()));
        UserInfo one = userRepository.getUserByTbOpenid(loginInfo.getOpenid());
        if (userInfo == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        if (userInfo.getTb_openid() != null) {
            return ResultUtil.error(ExceptionEnum.IS_BIND_RELATION);
        }
        if (one != null) {
            return ResultUtil.error(ExceptionEnum.IS_BIND);
        }
        userInfo.setTb_openid(loginInfo.getOpenid());
        userInfo.setImage_url(loginInfo.getImageUrl());
        userInfo.setNickName(loginInfo.getNickName());
        return getResult(userJpaRepository.save(userInfo));
    }

    @Override
    public Result sendMsg(String phone, String state) {
        int code = (int) ((Math.random() * 9 + 1) * 100000);
        System.out.println("sendMsg code is " + code);
        if (state.equals("forget")) {
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            if (userByPhone == null) {
                return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
            }
        }
        if (state.equals("bind")) {
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            if (userByPhone != null) {
                return ResultUtil.error(ExceptionEnum.USER_IS_EXITS);
            }
        }
        if (state.equals("register")) {
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            if (userByPhone != null) {
                return ResultUtil.error(ExceptionEnum.USER_IS_REGISTER);
            }
        }
        if (state.equals("bindWx")) {
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            if (userByPhone != null && StringUtils.isNotEmpty(userByPhone.getOpen_uid())) {
                return ResultUtil.error(ExceptionEnum.USER_IS_BIND_FOR_ANTHER_OPENID);
            }
        }
        CommonInfo three = commonRepository.findOne(79);
        //默认使用腾讯云
        if(three==null || "1".equals(three.getValue())){
            //腾讯云短信发送
            return sendMsgTencent(phone,state,code);
        }else if("2".equals(three.getValue())){
            //阿里云短信发送
            return sendMsgAlibaba(phone,state,code);
        }else{
            return sendMsgDXB(phone,state,code);
        }
    }

    private Result sendMsgAlibaba(String phone, String state,int code){

        CommonInfo three = commonRepository.findOne(83);
        String accessKeyId = three.getValue();
        CommonInfo four = commonRepository.findOne(84);
        String accessSecret = four.getValue();
        DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou", accessKeyId, accessSecret);
        IAcsClient client = new DefaultAcsClient(profile);
        CommonInfo one = commonRepository.findOne(95);
        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain("dysmsapi.aliyuncs.com");
        request.setSysVersion("2017-05-25");
        request.setSysAction("SendSms");
        request.putQueryParameter("RegionId", "cn-hangzhou");
        request.putQueryParameter("PhoneNumbers", phone);
        request.putQueryParameter("SignName", one.getValue() );
        String value;
        switch (state) {
            case "register":
                value=commonRepository.findOne(80).getValue();
                break;
            case "forget":
                value=commonRepository.findOne(81).getValue();
                break;
            case "bind":
                value=commonRepository.findOne(82).getValue();
                break;
            default:
                value=commonRepository.findOne(80).getValue();
                break;
        }
        request.putQueryParameter("TemplateCode", value);
        request.putQueryParameter("TemplateParam", "{\"code\":\""+code+"\"}");
        try {
            CommonResponse response = client.getCommonResponse(request);
            System.out.println(response.getData());
            String data = response.getData();
            JSONObject jsonObject = JSON.parseObject(data);
            if("OK".equals(jsonObject.get("Code"))){
                upsertMsgCode(phone, String.valueOf(code));
                UserInfo userByPhone = userRepository.getUserByPhone(phone);
                if (userByPhone != null) {
                    return ResultUtil.success("login");
                } else {
                    return ResultUtil.success("register");
                }
            }else {
                return ResultUtil.error(6, jsonObject.get("Message").toString());
            }
        } catch (ClientException e) {
            e.printStackTrace();
        }
        return ResultUtil.error(ExceptionEnum.SEND_ERROR);
    }



    private Result sendMsgTencent(String phone, String state,int code){
        CommonInfo one = commonRepository.findOne(95);
        SmsSingleSenderResult result = null;
        try {
            CommonInfo three = commonRepository.findOne(31);
            String clientId = Config.DXAppId;
            if (three != null) {
                clientId = three.getValue();
            }
            CommonInfo four = commonRepository.findOne(32);
            String clientSecret = Config.DXAppKey;
            if (four != null) {
                clientSecret = four.getValue();
            }
            /**
             * 发送短信验证码的状态、
             *
             * 在h5登录环境中 传的状态不是以下三种状态
             */
            SmsSingleSender ssender = new SmsSingleSender(Integer.valueOf(clientId), clientSecret);
            switch (state) {
                case "register":
                    result = ssender.send(0, "86", phone, "【" + one.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    break;
                case "forget":
                    result = ssender.send(0, "86", phone, "【" + one.getValue() + "】验证码: " + code + "，您正在执行找回密码操作，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    break;
                case "bind":
                    result = ssender.send(0, "86", phone, "【" + one.getValue() + "】验证码: " + code + "，您正在执行绑定手机号操作，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    break;
                default:
                    result = ssender.send(0, "86", phone, "【" + one.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    break;
            }


            System.out.println(result);
            if (result.result == 0) {
                upsertMsgCode(phone, String.valueOf(code));
                UserInfo userByPhone = userRepository.getUserByPhone(phone);
                if (userByPhone != null) {
                    return ResultUtil.success("login");
                } else {
                    return ResultUtil.success("register");
                }
            } else {
                return ResultUtil.error(6, result.errMsg);
            }
        } catch (HTTPException | JSONException | IOException e) {
            // HTTP 响应码错误
            e.printStackTrace();
        }
        return ResultUtil.error(ExceptionEnum.SEND_ERROR);
    }


    private Result sendMsgDXB(String phone, String state, int code) {
        CommonInfo three = commonRepository.findOne(164);
        CommonInfo four = commonRepository.findOne(165);
        CommonInfo name = commonRepository.findOne(95);
        String testUsername = three.getValue(); //在短信宝注册的用户名
        String testPassword = four.getValue(); //在短信宝注册的密码
        String value="";
        switch (state) {
            case "register":
                value = "【" + name.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
            case "forget":
                value = "【" + name.getValue() + "】验证码: " + code + "，您正在执行找回密码操作，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
            case "bind":
                value = "【" + name.getValue() + "】验证码: " + code + "，您正在执行绑定手机号操作，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
            default:
                value = "【" + name.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
        }
        StringBuilder httpArg = new StringBuilder();
        httpArg.append("u=").append(testUsername).append("&");
        httpArg.append("p=").append(Md5Utils.md5s(testPassword)).append("&");
        httpArg.append("m=").append(phone).append("&");
        httpArg.append("c=").append(Md5Utils.encodeUrlString(value, "UTF-8"));
        String result = Md5Utils.request("https://api.smsbao.com/sms", httpArg.toString());
        log.error("短信包返回值："+result);
        if ("0".equals(result)) {
            upsertMsgCode(phone, String.valueOf(code));
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            if (userByPhone != null) {
                return ResultUtil.success("login");
            } else {
                return ResultUtil.success("register");
            }
        } else {
//            return ResultUtil.error(6, result.errMsg);
            if("30".equals(result)){
                return ResultUtil.error( 6, "错误密码");
            }else if("40".equals(result)){
                return ResultUtil.error( 6, "账号不存在");
            }else if("41".equals(result)){
                return ResultUtil.error( 6, "余额不足");
            }else if("43".equals(result)){
                return ResultUtil.error( 6, "IP地址限制");
            }else if("50".equals(result)){
                return ResultUtil.error(6,  "内容含有敏感词");
            }else if("51".equals(result)){
                return ResultUtil.error( 6, "手机号码不正确");
            }
        }

        return ResultUtil.error(6, "验证码发送失败");
    }





    @Override
    public Result getUsersByInvitation(String invitation, Pageable pageable) {
        return ResultUtil.success(userRepository.getUsersByInvitation(invitation, pageable));
    }

    @Override
    public Result getInvitation(String invitation) {
        return ResultUtil.success(userRepository.getInvitation(invitation));
    }

    @Override
    public Result getCount(String invitation) {
        return ResultUtil.success(userRepository.getCount(invitation));
    }

    @Override
    public Result getCash(String invitation) {
        List<UserInfo> invitation1 = userRepository.getInvitation(invitation);
        for (UserInfo userInfo : invitation1) {
            synchronized (SingleByUserId.getById(userInfo.getRelationId())) {
                userInfo.setBalance(1);
                userJpaRepository.save(userInfo);
            }
        }
        UserInfo userByRelationId = userRepository.getUserByRelationId(invitation);
        String value = String.valueOf(invitation1.size());
        BigDecimal a = new BigDecimal(value).multiply(new BigDecimal(userByRelationId.getJifen()));
        userByRelationId.setJifen(a.toString());
        return ResultUtil.success(userJpaRepository.save(userByRelationId));
    }

    //非线程安全实现，需要修改
    static class SingleByUserId {
        static Map<String, Object> map = new HashMap<>();

        static Object getById(String userId) {
            if (map.get(userId) != null) {
                return map.get(userId);
            } else {
                Object object = new Object();
                map.put(userId, object);
                return object;
            }
        }
    }

    @Override
    public Result bindOpenid(LoginInfo loginInfo) {
        CommonInfo one = commonRepository.findOne(4);
        Msg byPhoneAndCode = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(loginInfo.getPhone(), loginInfo.getMsg());
        if (byPhoneAndCode == null) {
            return ResultUtil.error(ExceptionEnum.CODE_ERROR);
        }
        //如果openid可以获取到用户信息 检查输入的手机号和openid绑定的手机号是不是一样
        UserInfo userByWxId = userRepository.getUserByWxId(loginInfo.getOpenid());
        if (userByWxId != null) {
            UserInfo userByPhone1 = userRepository.getUserByPhone(loginInfo.getPhone());
            if (userByPhone1 != null) {
                return ResultUtil.error(8, "当前手机号已注册，如需更换请联系客服");
            }
            //如果俩手机号一样 执行登录操作
            if (userByWxId.getPhone() != null && userByWxId.getPhone().equals(loginInfo.getPhone())) {
                msgJpaRepository.deleteById(byPhoneAndCode.getId());
                return getResult(userByWxId);
            } else {
                //没有绑定手机号 执行绑定手机号的操作
                if (userByWxId.getPhone() != null) {
                    //俩手机号不一样执行 提示操作
                    return ResultUtil.error(8, "当前微信已经被【" + userByWxId.getPhone() + "】账号绑定，如有疑问请联系客服");
                }
                userByWxId.setPhone(loginInfo.getPhone());
                if (StringUtils.isNotBlank(loginInfo.getInvitation())) {
                    if(loginInfo.getInvitation().length()==6){
                        UserInfo userByInvitationCode = userRepository.getUserByRelationId(loginInfo.getInvitation());
                        userByWxId.setInvitation(userByInvitationCode.getRelationId());
                    }else{
                        userByWxId.setInvitation(loginInfo.getInvitation());
                    }
                } else {
                    if(one.getValue().length()==6){
                        UserInfo userByInvitationCode = userRepository.getUserByRelationId(one.getValue());
                        userByWxId.setInvitation(userByInvitationCode.getRelationId());
                    }else{
                        userByWxId.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                    }
                }
                userByWxId.setZhifubao(loginInfo.getPhone());
                msgJpaRepository.deleteById(byPhoneAndCode.getId());
                return getResult(userJpaRepository.save(userByWxId));
            }
        } else {
            //校验手机号是否注册
            UserInfo userByPhone = userRepository.getUserByPhone(loginInfo.getPhone());
            if (userByPhone == null) {
                loginInfo = isInvitaionCode(one, loginInfo);
                if(loginInfo==null){
                    return ResultUtil.error(ExceptionEnum.CODE_NOT_FOUND);
                }
                return saveInfo(loginInfo.getPhone(), loginInfo.getOpenid(), byPhoneAndCode, loginInfo.getInvitation(), loginInfo.getPwd(), loginInfo.getPlatform());
            } else {
                return getResult(userByPhone);
            }
        }
    }

    private LoginInfo isInvitaionCode(CommonInfo one,LoginInfo loginInfo){
        if (!one.getValue().equals("0")) {
            UserInfo userByRelationId;
            userByRelationId = userRepository.getUserByRelationId(loginInfo.getInvitation());
            if(userByRelationId==null){
                userByRelationId = userRepository.getUserByInvitationCode(loginInfo.getInvitation());
            }
            if (userByRelationId == null) {
                loginInfo.setInvitation(commonRepository.findOne(4).getValue());
            }else{
                loginInfo.setInvitation(userByRelationId.getRelationId());
            }

        }
        return loginInfo;
    }



    //保存用户信息
    private Result saveInfo(String phone, String openid, Msg byPhoneAndCode, String invitation, String pwd, String platform) {
        CommonInfo one = commonRepository.findOne(4);
        String strDateFormat = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(strDateFormat);
        String time = simpleDateFormat.format(new Date());
        UserInfo userInfo1 = new UserInfo();
        userInfo1.setPhone(phone);
        userInfo1.setNickName(phone);
        userInfo1.setGrade(commonRepository.findOne(40).getValue());
        UserInfo save;
        if (StringUtils.isNotBlank(invitation)) {
            if(invitation.length()==6){
                UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(invitation);
                userInfo1.setInvitation(userByInvitationCode.getRelationId());
            }else{
                userInfo1.setInvitation(invitation);
            }
            userInfo1.setIsInvitation(1);
            userInfo1.setJifen("0.00");
            userInfo1.setOrderJifen("0.00");
            userInfo1.setPwd(MD5Util.encoderByMd5(pwd));
            userInfo1.setPlatform(platform);
            userInfo1.setZhifubao(phone);
            userInfo1.setCreateAt(time);
            userInfo1.setState("true");
            //注册给定随机邀请码
            int relationId = (int) ((Math.random() * 6 + 1) * 100000);
            userInfo1.setRelationId(String.valueOf(relationId));
            save = getWx(openid, userInfo1);
            checkRelationInvitation(invitation,save.getNickName());
        } else {
            if(one.getValue().length()==6){
                UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                userInfo1.setInvitation(userByInvitationCode.getRelationId());
            }else{
                userInfo1.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
            }
            userInfo1.setIsInvitation(1);
            userInfo1.setJifen("0.00");
            userInfo1.setOrderJifen("0.00");
            userInfo1.setPwd(MD5Util.encoderByMd5(pwd));
            userInfo1.setPlatform(platform);
            userInfo1.setZhifubao(phone);
            userInfo1.setCreateAt(time);
            userInfo1.setState("true");
            //注册给定随机邀请码
            int relationId = (int) ((Math.random() * 6 + 1) * 100000);
            userInfo1.setRelationId(String.valueOf(relationId));
            save = getWx(openid, userInfo1);
        }
        msgJpaRepository.deleteById(byPhoneAndCode.getId());
        return getResult(save);
    }

    /**
     * 获取微信详情
     *
     * @param openid
     * @param userInfo
     * @return
     */
    private UserInfo getWx(String openid, UserInfo userInfo) {
        User wx = accountService.getUserInfo(openid);
        if (wx.getHeadimgurl() != null) {
            userInfo.setImage_url(wx.getHeadimgurl());
        }
        if (wx.getSex() != null) {
            userInfo.setGender(String.valueOf(wx.getSex()));
        }
        if (wx.getCity() != null) {
            userInfo.setAddress(wx.getCity());
        }
        if (wx.getNickname() != null) {
            userInfo.setNickName(wx.getNickname());
        }
        if (wx.getNickname() != null) {
            userInfo.setNickName(wx.getNickname());
        }
        userInfo.setOpenId(openid);
        return userJpaRepository.saveAndFlush(userInfo);
    }

    @Override
    public Result loginTaoBao(LoginInfo loginInfo) {
        CommonInfo one = commonRepository.findOne(4);
        Msg msg1 = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(loginInfo.getPhone(), loginInfo.getMsg());
        //校验短信验证码
        if (msg1 == null) {
            return ResultUtil.error(ExceptionEnum.CODE_ERROR);
        }
        //校验手机号是否存在
        UserInfo userInfo = userRepository.getUserByPhone(loginInfo.getPhone());
        if (userInfo != null) {
            if (userInfo.getTb_openid() != null) {
                return ResultUtil.error(ExceptionEnum.BIND_ERROR);
            } else {
                userInfo.setTb_openid(loginInfo.getOpenid());
                userInfo.setImage_url(loginInfo.getImageUrl());
                userInfo.setNickName(loginInfo.getNickName());
                UserInfo save = userJpaRepository.save(userInfo);
                msgJpaRepository.deleteById(msg1.getId());
                return getResult(save);
            }
        } else {
            loginInfo = isInvitaionCode(one, loginInfo);
            if(loginInfo==null){
                return ResultUtil.error(ExceptionEnum.CODE_NOT_FOUND);
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            UserInfo userInfo1 = new UserInfo();
            userInfo1.setPhone(loginInfo.getPhone());
            userInfo1.setNickName(loginInfo.getPhone());
            UserInfo save;
            if (loginInfo.getInvitation() != null) {
                if(loginInfo.getInvitation().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(loginInfo.getInvitation());
                    userInfo1.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo1.setInvitation(loginInfo.getInvitation());
                }
                userInfo1.setPwd(MD5Util.encoderByMd5(loginInfo.getPwd()));
                userInfo1.setIsInvitation(1);
                userInfo1.setJifen("0.00");
                userInfo1.setPlatform(loginInfo.getPlatform());
                userInfo1.setOrderJifen("0.00");
                userInfo1.setTb_openid(loginInfo.getOpenid());
                userInfo1.setGrade(commonRepository.findOne(40).getValue());
                userInfo1.setZhifubao(loginInfo.getPhone());
                userInfo1.setCreateAt(time);
                userInfo1.setImage_url(loginInfo.getImageUrl());
                userInfo1.setNickName(loginInfo.getNickName());
                userInfo1.setState("true");
                save = userJpaRepository.saveAndFlush(userInfo1);
                checkRelationInvitation(loginInfo.getInvitation(),save.getNickName() );
            } else {
                if(one.getValue().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                    userInfo1.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo1.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                }
                userInfo1.setPwd(MD5Util.encoderByMd5(loginInfo.getPwd()));
                userInfo1.setIsInvitation(1);
                userInfo1.setJifen("0.00");
                userInfo1.setPlatform(loginInfo.getPlatform());
                userInfo1.setOrderJifen("0.00");
                userInfo1.setTb_openid(loginInfo.getOpenid());
                userInfo1.setGrade(commonRepository.findOne(40).getValue());
                userInfo1.setZhifubao(loginInfo.getPhone());
                userInfo1.setCreateAt(time);
                userInfo1.setImage_url(loginInfo.getImageUrl());
                userInfo1.setNickName(loginInfo.getNickName());
                userInfo1.setState("true");
                save=userJpaRepository.saveAndFlush(userInfo1);
            }
            msgJpaRepository.deleteById(msg1.getId());
            return getResult(save);
        }
    }

    @Override
    public Result loginWeiXinApp(LoginInfo loginInfo) {
        CommonInfo one = commonRepository.findOne(4);
        Msg msg1 = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(loginInfo.getPhone(), loginInfo.getMsg());
        //校验短信验证码
        if (msg1 == null) {
            return ResultUtil.error(ExceptionEnum.CODE_ERROR);
        }
        //校验手机号是否存在
        UserInfo userInfo = userRepository.getUserByPhone(loginInfo.getPhone());
        if (userInfo != null) {
            if (StringUtils.isNotBlank(userInfo.getOpen_uid())) {
                return ResultUtil.error(ExceptionEnum.BIND_ERROR);
            } else {
                String s = HttpClient.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + loginInfo.getToken() + "&openid=" + loginInfo.getOpenid());
                AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
                if (user != null && user.getNickname() != null) {
                    if (user.getHeadimgurl() != null) {
                        userInfo.setImage_url(user.getHeadimgurl());
                    }
                    if (user.getCity() != null) {
                        userInfo.setAddress(user.getCity());
                    }
                    userInfo.setGender(String.valueOf(user.getSex()));
                    if (user.getNickname() != null) {
                        userInfo.setNickName(user.getNickname());
                    }
                }
                userInfo.setOpen_uid(loginInfo.getOpenid());
                userInfo.setUnionid(loginInfo.getUnionid());
                UserInfo save = userJpaRepository.save(userInfo);
                msgJpaRepository.deleteById(msg1.getId());
                return getResult(save);
            }
        } else {
            loginInfo = isInvitaionCode(one, loginInfo);
            if(loginInfo==null){
                return ResultUtil.error(ExceptionEnum.CODE_NOT_FOUND);
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            UserInfo userInfo1 = new UserInfo();
            userInfo1.setPhone(loginInfo.getPhone());
            userInfo1.setNickName(loginInfo.getPhone());
            if (loginInfo.getInvitation() != null) {
                if(loginInfo.getInvitation().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByRelationId(loginInfo.getInvitation());
                    userInfo1.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo1.setInvitation(loginInfo.getInvitation());
                }
            } else {
                if(one.getValue().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByRelationId(one.getValue());
                    userInfo1.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo1.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                }
            }
            userInfo1.setPwd(MD5Util.encoderByMd5(loginInfo.getPwd()));
            userInfo1.setIsInvitation(1);
            userInfo1.setJifen("0.00");
            userInfo1.setPlatform(loginInfo.getPlatform());
            userInfo1.setOrderJifen("0.00");
            userInfo1.setUnionid(loginInfo.getUnionid());
            userInfo1.setOpen_uid(loginInfo.getOpenid());
            userInfo1.setGrade(commonRepository.findOne(40).getValue());
            userInfo1.setZhifubao(loginInfo.getPhone());
            userInfo1.setCreateAt(time);
            //注册给定随机邀请码
            int relationId = (int) ((Math.random() * 6 + 1) * 100000);
            userInfo1.setRelationId(String.valueOf(relationId));
            String s = HttpClient.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + loginInfo.getToken() + "&openid=" + loginInfo.getOpenid());
            AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
            if (user != null && user.getNickname() != null) {
                if (user.getHeadimgurl() != null) {
                    userInfo1.setImage_url(user.getHeadimgurl());
                }
                if (user.getCity() != null) {
                    userInfo1.setAddress(user.getCity());
                }
                userInfo1.setGender(String.valueOf(user.getSex()));
                if (user.getNickname() != null) {
                    userInfo1.setNickName(user.getNickname());
                }
            }
            userInfo1.setState("true");
            UserInfo save = userJpaRepository.save(userInfo1);
            if (loginInfo.getInvitation() != null) {
                checkRelationInvitation(loginInfo.getInvitation(),save.getNickName());
            }
            msgJpaRepository.deleteById(msg1.getId());
            return getResult(save);
        }
    }


    @Override
    public Result loginCode(LoginInfo loginInfo) {
        CommonInfo one = commonRepository.findOne(4);
        Msg msg1 = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(loginInfo.getPhone(), loginInfo.getMsg());
        //校验短信验证码
        if (msg1 == null) {
            return ResultUtil.error(ExceptionEnum.CODE_ERROR);
        }
        //校验手机号是否存在
        UserInfo userInfo = userRepository.getUserByPhone(loginInfo.getPhone());
        if (userInfo != null) {
            if (!userInfo.getState().equals("true")) {
                return ResultUtil.error(ExceptionEnum.LIMIT_USER);
            }
            msgJpaRepository.deleteById(msg1.getId());
            return getResult(userInfo);
        } else {
            loginInfo = isInvitaionCode(one, loginInfo);
            if(loginInfo==null){
                return ResultUtil.error(ExceptionEnum.CODE_NOT_FOUND);
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            UserInfo userInfo1 = new UserInfo();
            userInfo1.setPhone(loginInfo.getPhone());
            userInfo1.setNickName(loginInfo.getPhone());
            if (!StringUtils.isEmpty(loginInfo.getInvitation())) {
                if(loginInfo.getInvitation().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByRelationId(loginInfo.getInvitation());
                    userInfo1.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo1.setInvitation(loginInfo.getInvitation());
                }
            } else {
                if(one.getValue().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                    userInfo1.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo1.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                }
            }
            userInfo1.setPwd(MD5Util.encoderByMd5(loginInfo.getPwd()));
            userInfo1.setIsInvitation(1);
            userInfo1.setJifen("0.00");
            userInfo1.setPlatform(loginInfo.getPlatform());
            userInfo1.setOrderJifen("0.00");
            userInfo1.setGrade(commonRepository.findOne(40).getValue());
            userInfo1.setZhifubao(loginInfo.getPhone());
            userInfo1.setCreateAt(time);
            userInfo1.setState("true");
            //邀请码
            int relationId = (int)((Math.random()*6+1)*100000);
            userInfo1.setRelationId(String.valueOf(relationId));
            UserInfo save = userJpaRepository.saveAndFlush(userInfo1);
            if (!StringUtils.isEmpty(loginInfo.getInvitation())) {
                checkRelationInvitation(loginInfo.getInvitation(), save.getNickName());
            }
            msgJpaRepository.deleteById(msg1.getId());
            return getResult(save);
        }
    }


    @Override
    public Result bindPhone(String userId, String phone, String code) {
        UserInfo one = userJpaRepository.getOne(Long.valueOf(userId));
        if (one == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        UserInfo userInfo = userRepository.getUserByPhone(phone);
        if (userInfo != null && userInfo.getOpenId() != null) {
            return ResultUtil.error(ExceptionEnum.USER_IS_BIND_FOR_ANTHER_OPENID);
        }
        Msg byPhoneAndCode = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(phone, code);
        if (byPhoneAndCode == null) {
            return ResultUtil.error(ExceptionEnum.CODE_ERROR);
        }
        //小程序注册，生成随机邀请码成为会员
        if (StringUtils.isEmpty(one.getRelationId())){
            int relationId = (int)((Math.random()*9+1)*100000);
            one.setRelationId(String.valueOf(relationId));
        }
        one.setPhone(phone);
        one.setZhifubao(phone);
        return ResultUtil.success(userJpaRepository.save(one));
    }


    @Override
    public Result updatePhone(String phone, String msg, String userId) {
        Msg msg1 = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(phone, msg);
        //校验短信验证码
        if (msg1 != null) {
            UserInfo userInfo = userRepository.getUserByPhone(phone);
            if (userInfo != null) {
                return ResultUtil.error(ExceptionEnum.BIND_ERROR);
            } else {
                UserInfo one = userJpaRepository.getOne(Long.valueOf(userId));
                one.setPhone(phone);
                return ResultUtil.success(userJpaRepository.save(one));
            }
        }
        return ResultUtil.error(ExceptionEnum.CODE_ERROR);
    }


    @Override
    public Result bindRelationId(String userId, String relationId) {
        try {
            UserInfo userByRelationId ;
            if(relationId.length()==6){
                userByRelationId = userRepository.getUserByInvitationCode(relationId);
            }else{
                userByRelationId = userRepository.getUserByRelationId(relationId);
            }
            if (userByRelationId != null) {
                return ResultUtil.error(ExceptionEnum.RELATIONID_IS_REGISTER);
            }
            UserInfo one = userJpaRepository.findById(Long.valueOf(userId)).orElse(null);
            if (one != null) {
                one.setIsRelation(1);
                one.setRelationId(relationId);
                UserInfo save = userJpaRepository.save(one);
                if (one.getOpenId() != null) {
                    bindRelationSucces(one.getOpenId(), one.getNickName(), relationId);
                }
                return ResultUtil.success(save);
            }
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }

    /**
     * 加入会员通知
     */
    private void bindRelationSucces(String openId, String name, String number) {
        UserInfo userByWxId = userRepository.getUserByWxId(openId);
        //后台服务域名配置
        CommonInfo url = commonRepository.findOne(19);
        //获取全局名称
        CommonInfo four = commonRepository.findOne(12);
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(5));
        messageInfo.setContent(name + " 恭喜你！成为" + four.getValue() + "会员！会员号【" + number + "】!您已拥有会员多项特权，点击查看详情进入会员中心，生成专属链接邀请好友可提升佣金哦");
        messageInfo.setTitle("成为会员提醒");
        messageInfo.setUserName(userByWxId.getNickName());
        messageInfo.setUserId(String.valueOf(userByWxId.getId()));
        iMessageService.saveBody(messageInfo);
        if (userByWxId.getClientid() != null) {
            pushToSingle("成为会员提醒", name + " 恭喜你！成为" + four.getValue() + "会员！会员号【" + number + "】!您已拥有会员多项特权，点击查看详情进入会员中心，生成专属链接邀请好友可提升佣金哦", userByWxId.getClientid());
        }
        CommonInfo three = commonRepository.findOne(36);
        String apkey = Config.RelationNotification;
        if (three != null) {
            apkey = three.getValue();
        }

        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        data.put("first", new TemplateMessageItem(name + " 恭喜你！成为" + four.getValue() + "会员", "#d71345"));
        data.put("keyword1", new TemplateMessageItem(number, "#d71345"));
        data.put("keyword2", new TemplateMessageItem(sdf1.format(new Date()), "#d71345"));
        data.put("remark", new TemplateMessageItem("您已拥有会员多项特权，点击查看详情进入会员中心，生成海报邀请好友可提升佣金哦", null));
        accountService.sendWxMessage(apkey, data, openId, url.getValue() + "/pages/member/user");
    }

    @Override
    public Result bindRelationIdCode(String userId, String relationId, String code) {
        UserInfo one = userJpaRepository.findById(Long.valueOf(userId)).orElse(null);
        if (one != null) {
            one.setRelationId(relationId);
            one.setInvitation(code);
            UserInfo save = userJpaRepository.save(one);
            return ResultUtil.success(save);
        }
        return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
    }


    @Override
    public Result findOne(long id) {
        UserInfo userInfo = userJpaRepository.findById(id).orElse(null);
        if (userInfo != null) {
            if (userInfo.getInvitation() == null) {
                CommonInfo one = commonRepository.findOne(4);
                if(one.getValue().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                    userInfo.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                }
                userJpaRepository.save(userInfo);
            }
            //生成邀请码 六位
            if(StringUtils.isEmpty(userInfo.getInvitationCode())){
                userInfo.setInvitationCode(InvitationCodeUtil.toSerialCode(userInfo.getId()));
                userJpaRepository.save(userInfo);
            }
            //用户名为手机号,添加星号处理
            if (PhoneUtil.isValidChinesePhone(userInfo.getNickName())){
                userInfo.setNickName(PhoneUtil.checkUserNameIsPhone(userInfo.getNickName()));
                userJpaRepository.save(userInfo);
            }
            if(userInfo.getGradeIndex()==null){
                userInfo.setGrade("0");
                userInfo.setGradeIndex("0");
                userJpaRepository.save(userInfo);
            }
        }

        return ResultUtil.success(userInfo);
    }

    @Override
    public void setRelation(UserInfo userInfo) {
        int t = (int) ((Math.random() * 9 + 1) * 100000);
        UserInfo relationId = userRepository.getUserByRelationId(String.valueOf(t));
        if (relationId == null) {
            userInfo.setRelationId(String.valueOf(t));
            userJpaRepository.save(userInfo);
        } else {
            setRelation(userInfo);
        }
    }

    @Override
    public Result delete(long id) {
        userJpaRepository.deleteById(id);
        return ResultUtil.success();
    }


    @Override
    public Result find(String phone, Pageable pageable) {
        return ResultUtil.success(userRepository.find(phone, pageable));
    }

    @Override
    public Result findList(Pageable pageable) {
        return ResultUtil.success(userJpaRepository.findAll(pageable));
    }

    @Override
    @Transactional
    public Result updateBody(UserInfo userInfo) {
        UserInfo foodBanner1 = userJpaRepository.findById(userInfo.getId()).orElse(null);
        assert foodBanner1 != null;
        BeanUtils.copyProperties(userInfo, foodBanner1);
        return ResultUtil.success();
    }

    @Override
    public Result loginByOpenId(String openid, String relation) {
        if (!StringUtils.isEmpty(openid)) {
            CommonInfo one = commonRepository.findOne(4);
            User wx = accountService.getUserInfo(openid);
            if (wx != null && wx.getUnionid() != null) {
                UserInfo userByUnionid = userRepository.getUserByUnionid(wx.getUnionid());
                if (userByUnionid != null) {
                    if (wx.getHeadimgurl() != null) {
                        userByUnionid.setImage_url(wx.getHeadimgurl());
                    }
                    if (wx.getSex() != null) {
                        userByUnionid.setGender(String.valueOf(wx.getSex()));
                    }
                    if (wx.getCity() != null) {
                        userByUnionid.setAddress(wx.getCity());
                    }
                    if (wx.getNickname() != null) {
                        userByUnionid.setNickName(wx.getNickname());
                    }
                    userByUnionid.setOpenId(openid);
                    UserInfo save = userJpaRepository.save(userByUnionid);
                    return getResult(save);
                } else {
                    return wxLoginByOpenid(openid, relation, one);
                }
            } else {
                return wxLoginByOpenid(openid, relation, one);
            }

        } else {
            return ResultUtil.error(ExceptionEnum.LIMIT_USER);
        }

    }

    private Result wxLoginByOpenid(String openid, String relation, CommonInfo one) {
        UserInfo userByWxId = userRepository.getUserByWxId(openid);
        User wx = accountService.getUserInfo(openid);
        if (userByWxId == null) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            UserInfo userInfo = new UserInfo();
            userInfo.setPwd(MD5Util.encoderByMd5("123456"));
            userInfo.setJifen("0.00");
            userInfo.setGrade(commonRepository.findOne(40).getValue());
            userInfo.setOrderJifen("0.00");
            if (relation != null) {
                if(relation.length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(relation);
                    userInfo.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo.setInvitation(relation);
                }
            } else {
                if(one.getValue().length()==6){
                    UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                    userInfo.setInvitation(userByInvitationCode.getRelationId());
                }else{
                    userInfo.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                }
            }
            userInfo.setIsInvitation(1);
            userInfo.setCreateAt(time);
            userInfo.setPlatform("weixin");
            userInfo.setState("true");
            if (wx.getHeadimgurl() != null) {
                userInfo.setImage_url(wx.getHeadimgurl());
            }
            if (wx.getSex() != null) {
                userInfo.setGender(String.valueOf(wx.getSex()));
            }
            if (wx.getCity() != null) {
                userInfo.setAddress(wx.getCity());
            }
            if (wx.getNickname() != null) {
                userInfo.setNickName(wx.getNickname());
            }
            if (wx.getUnionid() != null) {
                userInfo.setUnionid(wx.getUnionid());
            }
            userInfo.setOpenId(openid);
            UserInfo save = userJpaRepository.saveAndFlush(userInfo);
            if (relation != null) {
                checkRelationInvitation(relation, save.getNickName());
            }
            return getResult(save);
        }
        if (!userByWxId.getState().equals("true")) {
            return ResultUtil.error(ExceptionEnum.LIMIT_USER);
        }
        UserInfo save = getWx(openid, userByWxId);
        return getResult(save);
    }

    @Override
    public Result loginByMpId(String openids) {
        CommonInfo one = commonRepository.findOne(4);
        UserInfo userByMpId = userRepository.getUserByMpId(openids);
        if (userByMpId == null) {
            User wx = accountService.getUserInfo(openids);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            UserInfo userInfo = new UserInfo();
            userInfo.setPwd(MD5Util.encoderByMd5("123456"));
            userInfo.setJifen("0.00");
            userInfo.setGrade(commonRepository.findOne(40).getValue());
            userInfo.setOrderJifen("0.00");
            if(one.getValue().length()==6){
                UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                userInfo.setInvitation(userByInvitationCode.getRelationId());
            }else{
                userInfo.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
            }
            userInfo.setIsInvitation(1);
            userInfo.setCreateAt(time);
            userInfo.setPlatform("mp");
            userInfo.setState("true");
            userInfo.setMpId(openids);
            UserInfo save = userJpaRepository.save(userInfo);
            return getResult(save);
        }
        if (!userByMpId.getState().equals("true")) {
            return ResultUtil.error(ExceptionEnum.LIMIT_USER);
        }
        return getResult(userByMpId);
    }


    /**
     * 微信公众号注册/更新用户
     * @param openid
     * @param relation
     * @return
     */
    @Override
    public Result loginByOpenIdWithRelation(String openid, String relation,String unionid) {
        logger.error("loginByOpenIdWithRelation----" + openid);
        if ("-".equals(unionid) || "null".equalsIgnoreCase(unionid) || "undefined".equalsIgnoreCase(unionid)) {
            unionid = null;
        }
        if ("-".equals(relation) || "null".equalsIgnoreCase(relation) || "undefined".equalsIgnoreCase(relation)) {
            relation = null;
        }
        CommonInfo one = commonRepository.findOne(4);
        UserInfo userByWxId = null;
        if (StringUtils.isNotEmpty(unionid)){
            userByWxId = userRepository.getUserByUnionid(unionid);
        }
        if (userByWxId == null && StringUtils.isNotEmpty(openid)) {
            userByWxId = userRepository.getUserByWxId(openid);
        }
        if (userByWxId == null) {
            logger.error("userByWxId is null----" + relation);
            User wx = accountService.getUserInfo(openid);
            if (wx != null && wx.getNickname() != null) {
                logger.error("getUserInfo ----" + wx.getNickname());
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String time = simpleDateFormat.format(new Date());
                UserInfo userInfo = new UserInfo();
                userInfo.setGrade(commonRepository.findOne(40).getValue());
                if (relation == null) {
                    if(one.getValue().length()==6){
                        UserInfo userByInvitationCode = userRepository.getUserByInvitationCode(one.getValue());
                        userInfo.setInvitation(userByInvitationCode.getRelationId());
                    }else{
                        userInfo.setInvitation(one.getValue() != null ? one.getValue() : Config.publicRelation);
                    }

                } else {
                    if(relation.length()==6){
                        UserInfo userByInvitationCode = userRepository.getUserByRelationId(relation);
                        if (userByInvitationCode != null) {
                            userInfo.setInvitation(userByInvitationCode.getRelationId());
                        } else {
                            userInfo.setInvitation(relation);
                        }
                    }else{
                        userInfo.setInvitation(relation);
                    }
                }
                if (wx.getHeadimgurl() != null) {
                    userInfo.setImage_url(wx.getHeadimgurl());
                }
                if (wx.getSex() != null) {
                    userInfo.setGender(String.valueOf(wx.getSex()));
                }
                if (wx.getCity() != null) {
                    userInfo.setAddress(wx.getCity());
                }
                if (wx.getNickname() != null) {
                    userInfo.setNickName(wx.getNickname());
                }
                if (StringUtils.isNotEmpty(unionid)) {
                    userInfo.setUnionid(unionid);
                } else if (StringUtils.isNotEmpty(wx.getUnionid())) {
                    userInfo.setUnionid(wx.getUnionid());
                }
                userInfo.setPwd(MD5Util.encoderByMd5("123456"));
                userInfo.setJifen("0.00");
                userInfo.setOrderJifen("0.00");
                userInfo.setIsInvitation(1);
                userInfo.setPlatform("weixin");
                userInfo.setCreateAt(time);
                userInfo.setState("true");
                userInfo.setOpenId(openid);
                int relationId = (int) ((Math.random() * 6 + 1) * 100000);
                userInfo.setRelationId(String.valueOf(relationId));
                UserInfo save = userJpaRepository.saveAndFlush(userInfo);
                if (relation != null) {
                    checkRelationInvitation(relation, save.getNickName());
                }
                return getResult(save);
            } else {
                return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
            }
        }
        if (!userByWxId.getState().equals("true")) {
            return ResultUtil.error(ExceptionEnum.LIMIT_USER);
        }
        if (StringUtils.isNotEmpty(unionid) && StringUtils.isEmpty(userByWxId.getUnionid())) {
            userByWxId.setUnionid(unionid);
        }
        UserInfo save = getWx(openid, userByWxId);
        return getResult(save);
    }


    private Result getResult(UserInfo userInfo) {
        Token byUserIds = tokenRepository.findByUserId(String.valueOf(userInfo.getId()));
        if (byUserIds == null) {
            String uuid = UUID.randomUUID().toString();
            Token token = new Token();
            token.setUserId(String.valueOf(userInfo.getId()));
            token.setUuid(uuid);
            Token save = tokenJpaRepository.save(token);
            tokenCacheService.put(save);
            return ResultUtil.success(save);
        }
        tokenCacheService.put(byUserIds);
        return ResultUtil.success(byUserIds);
    }

    @Override
    public Result Login(LoginInfo loginInfo) {
        try {
            UserInfo userByPhone = userRepository.getUserByPhone(loginInfo.getPhone());
            if (userByPhone == null) {
                return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
            }
            UserInfo login = userRepository.login(loginInfo.getPhone());
            if (login == null) {
                return ResultUtil.error(ExceptionEnum.USER_PWD_ERROR);
            }
            if (!login.getState().equals("true")) {
                return ResultUtil.error(ExceptionEnum.LIMIT_USER);
            }
            if (login.getPwd() == null) {
                return ResultUtil.error(ExceptionEnum.USER_PWD_ERROR);
            }
            if (!MD5Util.checkMD5(loginInfo.getPwd(), login.getPwd())) {
                return ResultUtil.error(ExceptionEnum.USER_PWD_ERROR);
            }
            return getResult(login);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultUtil.error(ExceptionEnum.ERROR);
        }
    }

    /**
     * 小程序注册/更新
     * @param loginInfo
     * @return
     */
    @Override
    public Result mpUpdateUser(LoginInfo loginInfo) {
        CommonInfo one = commonRepository.findOne(4);
        if (loginInfo.getOpenid() != null) {
            UserInfo userByPhone=null;
            if(StringUtils.isNotEmpty(loginInfo.getUnionid()) && !"-1".equals(loginInfo.getUnionid())){
                userByPhone = userRepository.getUserByUnionid(loginInfo.getUnionid());
            }else if(StringUtils.isNotEmpty(loginInfo.getPhone())){
                userByPhone = userRepository.getUserByPhone(loginInfo.getPhone());
            }
            if(userByPhone!=null){
                if(StringUtils.isNotEmpty(loginInfo.getUnionid())){
                    userByPhone.setUnionid(loginInfo.getUnionid());
                }
                if(StringUtils.isNotEmpty(loginInfo.getPhone())){
                    userByPhone.setPhone(loginInfo.getPhone());
                }
                if("微信用户".equals(userByPhone.getNickName()) || StringUtils.isEmpty(userByPhone.getNickName()) || "公众号用户".equals(userByPhone.getNickName())){
                    if(StringUtils.isNotEmpty(userByPhone.getPhone())){
                        userByPhone.setNickName(userByPhone.getPhone().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})","$1****$2"));
                    }

                }
                userByPhone.setMpId(loginInfo.getOpenid());
                UserInfo save = userJpaRepository.save(userByPhone);
                return getResult(save);
            }else{
                UserInfo userInfo = userRepository.getUserByMpId(loginInfo.getOpenid());
                if(userInfo!=null){
                    if(StringUtils.isNotEmpty(loginInfo.getUnionid())){
                        userInfo.setUnionid(loginInfo.getUnionid());
                    }
                    if("微信用户".equals(userInfo.getNickName())){
                        if(StringUtils.isNotEmpty(userInfo.getPhone())){
                            userInfo.setNickName(userInfo.getPhone().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})","$1****$2"));

                        }
                    }
                    UserInfo save = userJpaRepository.save(userInfo);
                    return getResult(save);
                }
                loginInfo = isInvitaionCode(one, loginInfo);
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String time = simpleDateFormat.format(new Date());
                UserInfo userInfo1 = new UserInfo();
                if(StringUtils.isNotEmpty(loginInfo.getUnionid())){
                    userInfo1.setUnionid(loginInfo.getUnionid());
                }
                userInfo1.setNickName(loginInfo.getNickName());
                userInfo1.setInvitation(loginInfo.getInvitation());
                userInfo1.setPhone(loginInfo.getPhone());
                if("微信用户".equals(userInfo1.getNickName())){
                    userInfo1.setNickName(userInfo1.getPhone().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})","$1****$2"));
                }
                userInfo1.setPwd(MD5Util.encoderByMd5("123456"));
                userInfo1.setIsInvitation(1);
                userInfo1.setJifen("0.00");
                userInfo1.setImage_url(loginInfo.getImageUrl());
                userInfo1.setPlatform("mp");
                userInfo1.setOrderJifen("0.00");
                userInfo1.setMpId(loginInfo.getOpenid());
                userInfo1.setGrade(commonRepository.findOne(40).getValue());
                userInfo1.setCreateAt(time);
                userInfo1.setState("true");
                userInfo1.setMember(0);
                UserInfo save = userJpaRepository.save(userInfo1);
                setRelation(save);
                if (loginInfo.getInvitation() != null) {
                    checkRelationInvitation(loginInfo.getInvitation(), save.getNickName());
                }
                return getResult(save);
            }
        }
        return ResultUtil.error(-1, "登录失败！");
    }

    @Override
    public UserInfo getUserByPhone(String userName) {
        return userRepository.getUserByPhone(userName);
    }

    @Override
    public Result getUserByWxId(String wxId) {
        return ResultUtil.success(userRepository.getUserByWxId(wxId));
    }

    @Override
    public Result getUserByRelationId(String relationId) {
        return ResultUtil.success(userRepository.getUserByRelationId(relationId));
    }

    @Override
    @Transactional
    public Result updateState(String state, String id) {
        Integer adminInfo = userRepository.updateState(state, Long.parseLong(id));
        if (adminInfo == 1) {
            return ResultUtil.success();
        } else {
            return ResultUtil.error(ExceptionEnum.STATE_PWD_ERROR);
        }
    }

    @Override
    @Transactional
    public Result updatePwd(String old, String pwd, String userId) {
        UserInfo one = userJpaRepository.findById(Long.valueOf(userId)).orElse(null);
        if (one == null) {
            return ResultUtil.error(ExceptionEnum.USER_NOT_FIND);
        }
        if (!one.getPwd().equals(old)) {
            return ResultUtil.error(ExceptionEnum.OLD_PWD_ERROR);
        }
        if (one.getPwd().equals(pwd)) {
            return ResultUtil.error(ExceptionEnum.OLD_NOT_SAME_NEW_PWD_ERROR);
        }
        return ResultUtil.success(userRepository.updatePwd(pwd, userId));
    }


    @Override
    public Result forgetPwd(String pwd, String phone, String msg) {
        try {
            Msg byPhoneAndCode = msgJpaRepository.findFirstByPhoneAndCodeOrderByIdDesc(phone, msg);
            //校验短信验证码
            if (byPhoneAndCode == null) {
                return ResultUtil.error(ExceptionEnum.CODE_ERROR);
            }
            UserInfo userByPhone = userRepository.getUserByPhone(phone);
            userByPhone.setPwd(MD5Util.encoderByMd5(pwd));
            msgJpaRepository.deleteById(byPhoneAndCode.getId());
            userJpaRepository.save(userByPhone);
            return ResultUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            return ResultUtil.error(ExceptionEnum.ERROR);
        }
    }

    @Override
    public Result LoginAndRegister(LoginInfo loginInfo) {
        return null;
    }

    @Override
    public Result loginAndCode(LoginInfo loginInfo) {
        return null;
    }

    @Override
    public Result checkRelationInvitations(String invitation, String userOpenid, String phone) {
        checkRelationInvitation(invitation, userOpenid);
        return ResultUtil.success();
    }

    private void checkRelationInvitation(String invitation, String nickName) {
        UserInfo userByRelationId = userRepository.getUserByRelationId(invitation);
        if(userByRelationId!=null){
            // 团长等级已废弃
            // memberGradeService.checkUserGrade(userByRelationId.getId());
            /*MessageInfo messageInfo=new MessageInfo();
            messageInfo.setContent("邀请好友成功："+nickName);
            messageInfo.setTitle("邀请通知");
            messageInfo.setState(String.valueOf(5));
            messageInfo.setUserName(userByRelationId.getNickName());
            messageInfo.setUserId(String.valueOf(userByRelationId.getId()));
            iMessageService.saveBody(messageInfo);*/
            invitationSuccess(userByRelationId, nickName);
        }
    }

    /**
     * 好友邀请成功提醒
     */
    private void invitationSuccess(UserInfo shangjiUser, String name) {
        if (shangjiUser != null) {
            //消息中心
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setState(String.valueOf(5));
            messageInfo.setContent("你的团队有新成员加入啦！！" + name);
            messageInfo.setTitle("团队成员加入提醒");
            messageInfo.setUserName(shangjiUser.getNickName());
            messageInfo.setUserId(String.valueOf(shangjiUser.getId()));
            iMessageService.saveBody(messageInfo);
            //app推送消息
            CommonInfo three = commonRepository.findOne(33);
            if (shangjiUser.getClientid() != null) {
                pushToSingle("团队成员加入提醒", "你的团队有新成员加入啦！！" + name, shangjiUser.getClientid());
            }
            String apkey = Config.InvitaionNotification;
            if (three != null) {
                apkey = three.getValue();
            }
            //微信消息
            SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            CommonInfo urls = commonRepository.findOne(19);
            LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
            data.put("first", new TemplateMessageItem("你的团队有新成员加入啦！！", "#d71345"));
            data.put("keyword1", new TemplateMessageItem(name, "#d71345"));
            data.put("keyword2", new TemplateMessageItem(name, "#d71345"));
            data.put("keyword3", new TemplateMessageItem(sdf1.format(new Date()), "#d71345"));
            data.put("remark", new TemplateMessageItem("点击查看详情进入【我的】-【团队成员】-查看", null));
            accountService.sendWxMessage(apkey, data, shangjiUser.getOpenId()==null?shangjiUser.getOpen_uid():shangjiUser.getOpenId(), urls.getValue() + "/pages/member/user");
            //添加积分
            /*String jifen = commonRepository.findOne(105).getValue();
            userRepository.addOrderJifen(jifen, shangjiUser.getId());
            //积分明细
            JiFen jiFen = new JiFen();
            jiFen.setCreateAt(DateUtil.createTime());
            jiFen.setNumber(jifen);
            jiFen.setUserId(String.valueOf(shangjiUser.getId()));
            jiFen.setContent("邀请成员");
            jiFen.setDes("邀请成员获得积分:+"+jifen);
            jiFenService.saveBody(jiFen);*/
        }
    }

    /**
     * 会员升级提醒
     */
    private void totalSuccess(String openId, Integer dengji, Integer number) {
        UserInfo userByWxId = userRepository.getUserByWxId(openId);
        User userInfo = accountService.getUserInfo(openId);
        if (userByWxId != null && userInfo != null && userInfo.getNickname() != null) {
            MessageInfo messageInfo = new MessageInfo();
            CommonInfo urls = commonRepository.findOne(19);
            CommonInfo three = commonRepository.findOne(34);
            String apkey = Config.ShengjiNotification;
            if (three != null) {
                apkey = three.getValue();
            }
            LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
            if (number<=0) {
                messageInfo.setContent("恭喜你已经成为超级VIP啦！！已享有超级VIP的福利，拥有最高返佣特权哦");
                messageInfo.setTitle("会员等级提升");
                if (userByWxId.getClientid() != null) {
                    pushToSingle("会员等级提升", "恭喜你已经成为超级VIP啦！！已享有超级VIP的福利，拥有最高返佣特权哦", userByWxId.getClientid());
                }
                data.put("first", new TemplateMessageItem("恭喜你已经成为超级VIP啦！！", "#d71345"));
                data.put("keyword1", new TemplateMessageItem("超级VIP", "#d71345"));
                data.put("keyword2", new TemplateMessageItem("已享有超级VIP的福利，拥有最高返佣特权哦", "#d71345"));
            } else {
                messageInfo.setContent("恭喜你，你的会员等级提升啊！！再邀请【" + number + "人】到达最高等级享受最高佣金");
                messageInfo.setTitle("会员等级提升");
                if (userByWxId.getClientid() != null) {
                    pushToSingle("会员等级提升", "恭喜你，你的会员等级提升啊！！！！再邀请【" + number + "人】到达最高等级享受最高佣金", userByWxId.getClientid());
                }
                data.put("first", new TemplateMessageItem("恭喜你，你的会员等级提升啊！！", "#d71345"));
                data.put("keyword1", new TemplateMessageItem("VIP" + dengji, "#d71345"));
                data.put("keyword2", new TemplateMessageItem("再邀请【" + number + "人】到达最高等级享受最高佣金", "#d71345"));
            }
            messageInfo.setState(String.valueOf(5));
            messageInfo.setUserName(userByWxId.getNickName());
            messageInfo.setUserId(String.valueOf(userByWxId.getId()));
            iMessageService.saveBody(messageInfo);
            data.put("remark", new TemplateMessageItem("点击【查看详情】进入查看等级，如有疑问请在公众号中发送您的问题联系客服", null));
            accountService.sendWxMessage(apkey, data, openId, urls.getValue() + "/pages/member/user");

        }
    }


    /**
     * 对单个用户推送消息
     * <p>
     * 场景1：某用户发生了一笔交易，银行及时下发一条推送消息给该用户。
     * <p>
     * 场景2：用户定制了某本书的预订更新，当本书有更新时，需要向该用户及时下发一条更新提醒信息。
     * 这些需要向指定某个用户推送消息的场景，即需要使用对单个用户推送消息的接口。
     */
    @Override
    public void pushToSingle(String title, String content, String clientId) {

        IGtPush push = new IGtPush(commonRepository.findOne(60).getValue(), commonRepository.findOne(62).getValue());

        NotificationTemplate template = new NotificationTemplate();

        // 设置APPID与APPKEY
        template.setAppId(commonRepository.findOne(61).getValue());
        template.setAppkey(commonRepository.findOne(60).getValue());

        //设置展示样式
        Style0 style = new Style0();
        // 设置通知栏标题与内容

        style.setTitle(title);
        style.setText(content);
        // 配置通知栏图标
        style.setLogo("icon.png"); //配置通知栏图标，需要在客户端开发时嵌入，默认为push.png
        // 配置通知栏网络图标
        style.setLogoUrl(commonRepository.findOne(19).getValue() + "/logo.png");
        // 设置通知是否响铃，震动，或者可清除
        style.setRing(true);
        style.setVibrate(true);
        style.setClearable(true);
        style.setChannel(String.valueOf(number));
        style.setChannelName(Config.BASE_NAME);
        style.setChannelLevel(4); //设置通知渠道重要性
        template.setStyle(style);
        template.setTransmissionType(1);  // 透传消息设置，收到消息是否立即启动应用： 1为立即启动，2则广播等待客户端自启动
        template.setTransmissionContent(content);
        template.setNotifyid(number); // 在消息推送的时候设置notifyid。如果需要覆盖此条消息，则下次使用相同的notifyid发一条新的消息。客户端sdk会根据notifyid进行覆盖。
        number = number + 1;
        // 单推消息类型
        SingleMessage message = new SingleMessage();

        message.setData(template);
        // 设置消息离线，并设置离线时间
        message.setOffline(true);
        // 离线有效时间，单位为毫秒，可选
        message.setOfflineExpireTime(72 * 3600 * 1000);
        message.setPushNetWorkType(0); // 判断客户端是否wifi环境下推送。1为仅在wifi环境下推送，0为不限制网络环境，默认不限
        // APNs下发策略；1: 个推通道优先，在线经个推通道下发，离线经APNs下发(默认);2: 在离线只经APNs下发;3: 在离线只经个推通道下发;4: 优先经APNs下发，失败后经个推通道下发;
        message.setStrategyJson("{\"ios\":4}");
        Target target = new Target();

        target.setAppId(commonRepository.findOne(61).getValue());
        target.setClientId(clientId);
        IPushResult ret = null;
        try {

            ret = push.pushMessageToSingle(message, target);
        } catch (RequestException e) {
            e.printStackTrace();
            ret = push.pushMessageToSingle(message, target, e.getRequestId());
        }
        if (ret != null) {
            System.out.println(ret.getResponse().toString());
            logger.info("app消息推送"+ret.getResponse().toString());
        } else {
            System.out.println("服务器响应异常");
        }

    }

    /**
     * 自营商城订单通知
     * @param userId 用户id
     * @param orderNum 订单号
     * @param payMoney 支付金额
     * @param createTime 下单时间
     */
    @Override
    public void orderPay(Long userId, String orderNum, String payMoney, String createTime) {
        UserInfo user = userRepository.getUserById(userId);
        String openId = user.getOpenId()==null?user.getOpen_uid():user.getOpenId()==null?user.getOpen_uid():user.getOpenId();
        if (user != null && user.getOpenId() != null) {
            CommonInfo urls = commonRepository.findOne(19); //域名
            String templateId = commonRepository.findOne(35).getValue(); //消息模板
            LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
            data.put("first", new TemplateMessageItem("自营商城订单通知", "#d71345"));
            data.put("keyword1", new TemplateMessageItem(orderNum, "#d71345"));
            data.put("keyword2", new TemplateMessageItem(payMoney, "#d71345"));
            data.put("keyword3", new TemplateMessageItem(createTime, "#d71345"));
            data.put("remark", new TemplateMessageItem("点击查看详情进入【我的】-【我的订单】-查看", null));
            accountService.sendWxMessage(templateId, data, openId, urls.getValue() + "/pages/zysc/my/myList#/pages/zysc/my/myList");
        }
        //订单消息
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState("4");
        messageInfo.setTitle("订单支付成功");
        messageInfo.setContent("订单编号："+orderNum+"，支付金额："+payMoney);
        messageInfo.setUserName(user.getNickName());
        messageInfo.setUserId(userId.toString());
        iMessageService.saveBody(messageInfo);
        if (user.getClientid() != null) {
            pushToSingle("订单支付成功", "订单编号："+orderNum+"，支付金额："+payMoney, user.getClientid());
        }
    }

    @Override
    public void orderCancel(Long userId, String orderNum, String time) {
        UserInfo user = userRepository.getUserById(userId);
        String openId = user.getOpenId()==null?user.getOpen_uid():user.getOpenId();
        if (user != null && user.getOpenId() != null) {
            CommonInfo urls = commonRepository.findOne(19); //域名
            String templateId = commonRepository.findOne(86).getValue(); //消息模板
            LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
            data.put("first", new TemplateMessageItem("自营商城订单通知", "#d71345"));
            data.put("keyword1", new TemplateMessageItem(orderNum, "#d71345"));
            data.put("keyword2", new TemplateMessageItem(time, "#d71345"));
            data.put("remark", new TemplateMessageItem("点击查看详情进入【我的】-【我的订单】-查看", null));
            accountService.sendWxMessage(templateId, data, openId, urls.getValue() + "/pages/zysc/my/myList#/pages/zysc/my/myList");
        }
    }

    @Override
    public void orderExpress(Long userId, String orderNum, String time, String expressName, String expressNumber, String address) {
        try{
            UserInfo user = userRepository.getUserById(userId);
            String openId = user.getOpenId()==null?user.getOpen_uid():user.getOpenId();
            if (user != null && user.getOpenId() != null) {
                CommonInfo urls = commonRepository.findOne(19); //域名
                String templateId = commonRepository.findOne(87).getValue(); //消息模板
                LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
                data.put("first", new TemplateMessageItem("自营商城订单通知", "#d71345"));
                data.put("keyword1", new TemplateMessageItem(orderNum, "#d71345"));
                data.put("keyword2", new TemplateMessageItem(time, "#d71345"));
                data.put("keyword3", new TemplateMessageItem(expressName, "#d71345"));
                data.put("keyword4", new TemplateMessageItem(expressNumber, "#d71345"));
                data.put("keyword5", new TemplateMessageItem(address, "#d71345"));
                data.put("remark", new TemplateMessageItem("点击查看详情进入【我的】-【我的订单】-查看", null));
                accountService.sendWxMessage(templateId, data, openId, urls.getValue() + "/pages/zysc/my/myList#/pages/zysc/my/myList");
            }
            //订单消息
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setState("4");
            messageInfo.setTitle("订单发货成功");
            messageInfo.setContent("订单编号："+orderNum+"，发货时间："+time+"，快递公司："+expressName+"，快递单号:"+expressNumber+"，收货地址："+address);
            messageInfo.setUserName(user.getNickName());
            messageInfo.setUserId(userId.toString());
            iMessageService.saveBody(messageInfo);
            if (user.getClientid() != null) {
                pushToSingle("订单发货成功", "订单编号："+orderNum+"，发货时间："+time+"，快递公司："+expressName+"，快递单号:"+expressNumber+"，收货地址："+address, user.getClientid());
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void orderRefund(Long userId, String payMoney) {
        UserInfo user = userRepository.getUserById(userId);
        String openId = user.getOpenId()==null?user.getOpen_uid():user.getOpenId();
        if (user != null && user.getOpenId() != null) {
            CommonInfo urls = commonRepository.findOne(19); //域名
            String templateId = commonRepository.findOne(88).getValue(); //消息模板
            LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
            data.put("first", new TemplateMessageItem("自营商城订单通知", "#d71345"));
            data.put("keyword1", new TemplateMessageItem(payMoney, "#d71345"));
            data.put("keyword2", new TemplateMessageItem("原路退回", "#d71345"));
            data.put("keyword3", new TemplateMessageItem("具体到账时间以收到时间为准", "#d71345"));
            data.put("remark", new TemplateMessageItem("点击查看详情进入【我的】-【我的订单】-查看", null));
            accountService.sendWxMessage(templateId, data, openId, urls.getValue() + "/pages/zysc/my/myList#/pages/zysc/my/myList");
        }
        //订单消息
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState("4");
        messageInfo.setTitle("订单退款成功");
        messageInfo.setContent("退款金额："+payMoney+"退款方式：原路退回，退款时间：具体到账时间以收到时间为准");
        messageInfo.setUserName(user.getNickName());
        messageInfo.setUserId(userId.toString());
        iMessageService.saveBody(messageInfo);
        if (user.getClientid() != null) {
            pushToSingle("订单退款成功", "退款金额："+payMoney+"退款方式：原路退回，退款时间：具体到账时间以收到时间为准", user.getClientid());
        }
    }

    /**
     * 获取小程序带参二维码
     * @param page 主页面
     * @param scene 参数拼接
     * @param width 二维码宽度
     * @param response 返回照片
     * @return
     */
    @Override
    public Result getImg(String page, String scene,String width, HttpServletResponse response){
        //获取access_token
        String appid = commonRepository.findOne(45).getValue();
        String secret = commonRepository.findOne(46).getValue();
        String url1 = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid="+appid+"&secret="+secret;
        String s = HttpClient.doGet(url1);
        JSONObject j = JSONObject.parseObject(s);
        String access_token = j.get("access_token").toString();
        //获取二维码数据
        String url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token="+access_token;
        Map<String,Object> map = Maps.newHashMap();
        map.put("scene",scene);
        map.put("page",page);
        map.put("width", width);
        String jsonString = JSON.toJSONString(map);
        InputStream inputStream = sendPostBackStream(url, jsonString);
        //生成二维码图片
        response.setContentType("image/png");
        try{
            BufferedImage bi = ImageIO.read(inputStream);
            ImageIO.write(bi, "JPG", response.getOutputStream());
        }catch (Exception e){
            e.printStackTrace();
        }
        return ResultUtil.success();
    }


    /**
     * 向指定 URL 发送POST方法的请求
     */
    public static InputStream sendPostBackStream(String url, String param) {
        PrintWriter out = null;
        try {
            URL realUrl = new URL(url);
            // 打开和URL之间的连接
            URLConnection conn = realUrl.openConnection();
            // 设置通用的请求属性
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent",
                    "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            //解决乱码问题
            OutputStreamWriter outWriter =new OutputStreamWriter(conn.getOutputStream(), "utf-8");
            out =new PrintWriter(outWriter);
            // 发送请求参数
            if(StringUtils.isNotBlank(param)) {
                out.print(param);
            }
            // flush输出流的缓冲
            out.flush();
            return conn.getInputStream();
        } catch (Exception e) {
            System.out.println("发送 POST 请求出现异常！"+e);
            e.printStackTrace();
        } finally{
            IOUtils.closeQuietly(out);
        }
        return null;
    }


    //团长等级检测
    /*@Scheduled(cron = "0 0 0 1 * ?")
    public void updateUserGradeIndex(){
        Calendar calendar=Calendar.getInstance();
        calendar.add(Calendar.MONTH,-1);
        String time = DateUtils.formatDate(calendar.getTime(), "yyyy-MM");
        List<UserInfo> userInfos = userRepository.selectUserGradeIndex("1");
        String oneUserRate = commonRepository.findOne(351).getValue();
        String twoUserRate = commonRepository.findOne(352).getValue();
        int twoUserNum = Integer.parseInt(commonRepository.findOne(353).getValue());
        BigDecimal twoMoney = new BigDecimal(commonRepository.findOne(354).getValue());
        String threeUserRate = commonRepository.findOne(355).getValue();
        int threeUserNum = Integer.parseInt(commonRepository.findOne(356).getValue());
        BigDecimal threeMoney = new BigDecimal(commonRepository.findOne(357).getValue());
        for(UserInfo userInfo:userInfos){
            int i = userRepository.selectUserCountByInvitation(userInfo.getRelationId());
            if(i>=twoUserNum){
                BigDecimal money = ordersRepository.selectOrdersSumPayMoneyByInvitation(userInfo.getRelationId(), time);
                if(money.doubleValue()>=twoMoney.doubleValue()){
                    userInfo.setGradeIndex("2");
                    userInfo.setGrade(twoUserRate);
                    userJpaRepository.save(userInfo);
                }
            }
        }
        userInfos = userRepository.selectUserGradeIndex("2");
        for(UserInfo userInfo:userInfos){
            BigDecimal money = ordersRepository.selectOrdersSumPayMoneyByInvitation(userInfo.getRelationId(), time);
            if(money.doubleValue()>=threeMoney.doubleValue()){
                int i = userRepository.selectUserCountByInvitation(userInfo.getRelationId());
                if(i>=threeUserNum){
                    userInfo.setGradeIndex("3");
                    userInfo.setGrade(threeUserRate);
                    userJpaRepository.save(userInfo);
                }
            }else if(money.doubleValue()<twoMoney.doubleValue()){
                userInfo.setGradeIndex("1");
                userInfo.setGrade(oneUserRate);
                userJpaRepository.save(userInfo);
            }
        }
        userInfos = userRepository.selectUserGradeIndex("3");
        for(UserInfo userInfo:userInfos){
            BigDecimal money = ordersRepository.selectOrdersSumPayMoneyByInvitation(userInfo.getRelationId(), time);
            if(money.doubleValue()<threeMoney.doubleValue()){
                userInfo.setGradeIndex("2");
                userInfo.setGrade(threeUserRate);
                userJpaRepository.save(userInfo);
            }
        }


    }*/












    /** 同一手机号只保留一条验证码记录，避免 findByPhone 非唯一结果异常 */
    private void upsertMsgCode(String phone, String code) {
        List<Msg> list = msgJpaRepository.findByPhone(phone);
        Msg keep = null;
        if (list != null && !list.isEmpty()) {
            for (Msg m : list) {
                if (keep == null || m.getId() > keep.getId()) {
                    keep = m;
                }
            }
            for (Msg m : list) {
                if (keep != null && m.getId() != keep.getId()) {
                    msgJpaRepository.deleteById(m.getId());
                }
            }
        }
        if (keep == null) {
            keep = new Msg();
        }
        keep.setPhone(phone);
        keep.setCode(code);
        msgJpaRepository.save(keep);
    }

}
