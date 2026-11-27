package com.maxd.service.selfOrder;

import com.alibaba.fastjson.JSONObject;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.*;
import com.maxd.respository.common.CommonRepository;
import com.maxd.respository.money.MoneyDetailsJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponUserJpaRepository;
import com.maxd.respository.selfGoods.GoodsJpaRepository;
import com.maxd.respository.selfOrder.OrdersJpaRepository;
import com.maxd.respository.selfOrder.OrdersRepository;
import com.maxd.respository.selfOrderRelation.OrdersRelationJpaRepository;
import com.maxd.respository.selfOrderRemind.SelfOrdersRemindJpaRepository;
import com.maxd.respository.userinfo.UserJpaRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.service.message.IMessageService;
import com.maxd.service.selfAliPay.SelfAliPayService;
import com.maxd.service.selfGoods.GoodsService;
import com.maxd.service.selfGoodsSku.SelfGoodsSkuService;
import com.maxd.service.selfGoodsVirtual.SelfGoodsVirtualService;
import com.maxd.service.selfOrderRelation.OrdersRelationService;
import com.maxd.modules.tsfy.service.TsfyService;
import com.maxd.service.selfWXPay.SelfWXService;
import com.maxd.service.userinfo.IUserService;
import com.maxd.service.wx.AccountTokenServiceImpl;
import com.maxd.utils.DateUtil;
import com.maxd.utils.excel.ExcelData;
import com.maxd.utils.fieYun.FeiYunUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.UnknownHostException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
@Slf4j
public class OrdersServiceImpl implements OrdersService {
    @Autowired
    private OrdersRepository ordersRepository;
    @Autowired
    private OrdersJpaRepository jpaRepository;
    @Autowired
    private OrdersRelationService ordersRelationService;
    @Autowired
    private OrdersRelationJpaRepository ordersRelationJpaRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserJpaRepository userJpaRepository;
    @Autowired
    private MoneyDetailsJpaRepository moneyDetailsJpaRepository;
    @Autowired
    private TsfyService tsfyService;
    @Autowired
    private GoodsService goodsService;
    @Autowired
    private SelfAliPayService selfAliPayService;
    @Autowired
    private SelfWXService selfWXService;
    @Autowired
    private CommonRepository commonRepository;
    @Autowired
    private SelfOrdersRemindJpaRepository selfOrdersRemindJpaRepository;
    @Autowired
    private SelfGoodsSkuService skuService;
    @Autowired
    private IUserService userService;
    @Autowired
    private IMessageService iMessageService;
    @Autowired
    private SelfCouponUserJpaRepository couponUserJpaRepository;
    @Autowired
    private SelfGoodsVirtualService selfGoodsVirtualService;
    @Autowired
    private GoodsJpaRepository goodsJpaRepository;
    private ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock(true);


    @Override
    public Orders findById(Long id){
        return jpaRepository.findById(id).orElse(null);
    }


    /**
     * 订单列表
     * @param page
     * @param size
     * @param orderNum
     * @param status
     * @return
     */
    @Override
    public Result findAll(Integer page, Integer size, String orderNum, String status, String title,String mobile,Long storeId, Integer isExpress,Integer orderType,String startTime,String endTime,String sendWay,String details,String expressNumber) {
        //根据时间排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(new Sort.Order(Sort.Direction.DESC, "createAt")));
        // 构造自定义查询条件
        Specification<Orders> queryCondition = new Specification<Orders>() {
            @Override
            public Predicate toPredicate(Root<Orders> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(orderNum)) {
                    predicateList.add(criteriaBuilder.equal(root.get("orderNum"), orderNum));
                }
                if (!"0".equals(status)) {
                    if("6".equals(status)){
                        Path<Object> path = root.get("status");
                        CriteriaBuilder.In<Object> in = criteriaBuilder.in(path);
                        in.value(6);
                        in.value(11);
                        in.value(12);
                        predicateList.add(criteriaBuilder.and(in));
                    }else{
                        predicateList.add(criteriaBuilder.equal(root.get("status"), status));
                    }

                }
                if (StringUtils.isNotEmpty(title)) {
                    predicateList.add(criteriaBuilder.like(root.get("title"), "%"+title+"%"));
                }
                if (StringUtils.isNotEmpty(mobile)) {
                    predicateList.add(criteriaBuilder.equal(root.get("mobile"), mobile));
                }
                if (storeId != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("storeId"), storeId));
                }else {
                    predicateList.add(criteriaBuilder.isNull(root.get("storeId")));
                }
                if (isExpress != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("isExpress"), isExpress));
                }
                if (orderType != 0){
                    predicateList.add(criteriaBuilder.equal(root.get("orderType"), orderType));
                }
                if (StringUtils.isNotEmpty(startTime)){
                    predicateList.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), startTime));
                }
                if (StringUtils.isNotEmpty(endTime)){
                    predicateList.add(criteriaBuilder.lessThanOrEqualTo(root.get("createAt"), endTime));
                }
                if (StringUtils.isNotEmpty(sendWay)){
                    predicateList.add(criteriaBuilder.equal(root.get("sendWay"), sendWay));
                }
                if(StringUtils.isNotEmpty(details)){
                    predicateList.add(criteriaBuilder.like(root.get("details"), "%"+details+"%"));
                }
                if(StringUtils.isNotEmpty(expressNumber)){
                    predicateList.add(criteriaBuilder.like(root.get("expressNumber"), expressNumber));
                }

                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        return ResultUtil.success(jpaRepository.findAll(queryCondition, pageable));
    }



    @Override
    public ExcelData listExcel( String orderNum, String status, String title, String mobile, Long storeId, Integer isExpress, Integer orderType,String startTime,String endTime,String sendWay,String details,String expressNumber) {
        // 构造自定义查询条件
        Specification<Orders> queryCondition = new Specification<Orders>() {
            @Override
            public Predicate toPredicate(Root<Orders> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(orderNum)) {
                    predicateList.add(criteriaBuilder.equal(root.get("orderNum"), orderNum));
                }
                if (!"0".equals(status)) {
                    predicateList.add(criteriaBuilder.equal(root.get("status"), status));
                }
                if (StringUtils.isNotEmpty(title)) {
                    predicateList.add(criteriaBuilder.like(root.get("title"), "%"+title+"%"));
                }
                if (StringUtils.isNotEmpty(mobile)) {
                    predicateList.add(criteriaBuilder.equal(root.get("mobile"), mobile));
                }
                if (storeId != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("storeId"), storeId));
                }else {
                    predicateList.add(criteriaBuilder.isNull(root.get("storeId")));
                }
                if (isExpress != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("isExpress"), isExpress));
                }
                if (orderType != 0){
                    predicateList.add(criteriaBuilder.equal(root.get("orderType"), orderType));
                }
                if (StringUtils.isNotEmpty(startTime)){
                    predicateList.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), startTime));
                }
                if (StringUtils.isNotEmpty(endTime)){
                    predicateList.add(criteriaBuilder.lessThanOrEqualTo(root.get("createAt"), endTime));
                }
                if (StringUtils.isNotEmpty(sendWay)){
                    predicateList.add(criteriaBuilder.equal(root.get("sendWay"), sendWay));
                }
                if(StringUtils.isNotEmpty(details)){
                    predicateList.add(criteriaBuilder.like(root.get("details"), "%"+details+"%"));
                }
                if(StringUtils.isNotEmpty(expressNumber)){
                    predicateList.add(criteriaBuilder.like(root.get("expressNumber"), expressNumber));
                }

                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        List<Orders> all = jpaRepository.findAll(queryCondition,Sort.by(Sort.Direction.DESC,"createAt"));
        ExcelData data = new ExcelData();
        data.setName("订单列表");
        List<String> titles = new ArrayList();
        titles.add("商品图片");titles.add("商品标题");titles.add("商品规格");titles.add("商品个数");
        titles.add("订单类型");titles.add("订单号");titles.add("收货人姓名");
        titles.add("收货人手机号");titles.add("收货人地址");titles.add("商品价格");titles.add("支付金额");
        titles.add("订单备注");titles.add("退款原因");titles.add("退款图片");titles.add("退款金额");titles.add("退款联系方式");
        titles.add("退货退款订单号");titles.add("退款货物状态");titles.add("退款申请原因");
        titles.add("驳回原因");titles.add("支付方式");titles.add("创建时间");
        titles.add("付款时间");titles.add("订单状态");
        data.setTitles(titles);
        List<List<Object>> rows = new ArrayList();
        for(Orders orders:all){
            List<Object> row = new ArrayList();
            row.add(orders.getImg());row.add(orders.getTitle());row.add(StringUtils.isEmpty(orders.getDetailJson())?"无":orders.getDetailJson());row.add(orders.getNumber());
            //1普通订单 2拼团订单 3秒杀订单 4积分订单 6助力订单 7盲盒订单
            if(orders.getOrderType()!=null && orders.getOrderType()==1){
                row.add("普通订单");
            }else if(orders.getOrderType()!=null && orders.getOrderType()==2){
                row.add("拼团订单");
            }else if(orders.getOrderType()!=null && orders.getOrderType()==3){
                row.add("秒杀订单");
            }else if(orders.getOrderType()!=null && orders.getOrderType()==4){
                row.add("积分订单");
            }else if(orders.getOrderType()!=null && orders.getOrderType()==6){
                row.add("助力订单");
            }else if(orders.getOrderType()!=null && orders.getOrderType()==7){
                row.add("盲盒订单");
            }else{
                row.add("订单");
            }
            row.add(orders.getOrderNum());

            row.add(StringUtils.isEmpty(orders.getConsignee())?"":orders.getConsignee());
            row.add(StringUtils.isEmpty(orders.getMobile())?"":orders.getMobile());row.add(StringUtils.isEmpty(orders.getDetail())?"":orders.getDetail());

            row.add(orders.getPrice());row.add(orders.getPayMoney());
            row.add(StringUtils.isEmpty(orders.getDescrition())?"":orders.getDescrition());
            row.add(StringUtils.isEmpty(orders.getRefund())?"":orders.getRefund());row.add(StringUtils.isEmpty(orders.getRefundImg())?"":orders.getRefundImg());
            row.add(orders.getRefundMoney()==null?"":orders.getRefundMoney());row.add(StringUtils.isEmpty(orders.getRefundPhone())?"":orders.getRefundPhone());
            row.add(StringUtils.isEmpty(orders.getRefundOrderNum())?"":orders.getRefundOrderNum());
            //refundGoodsStatus 1收到货 2未收到货
            if(StringUtils.isEmpty(orders.getRefundGoodsStatus())){
                row.add("");
            }else if("1".equals(orders.getRefundGoodsStatus())){
                row.add("收到货");
            }else{
                row.add("未收到货");
            }
            row.add(StringUtils.isEmpty(orders.getRefundReason())?"":orders.getRefundReason());
            row.add(StringUtils.isEmpty(orders.getRefusedRefund())?"":orders.getRefusedRefund());
            //1app微信 2微信公众号 3微信小程序 4app支付宝 5H5支付宝 6零钱 7积分
            if(orders.getPayWay()==null) {
                row.add("未支付");
            }else if(orders.getPayWay()==1){
                row.add("app微信");
            }else if(orders.getPayWay()==2){
                row.add("微信公众号");
            }else if(orders.getPayWay()==3){
                row.add("微信小程序");
            }else if(orders.getPayWay()==4){
                row.add("app支付宝");
            }else if(orders.getPayWay()==5){
                row.add("H5支付宝");
            }else if(orders.getPayWay()==6){
                row.add("零钱");
            }else if(orders.getPayWay()==7){
                row.add("积分");
            }else{
                row.add("未知");
            }
            row.add(orders.getCreateAt());
            row.add(StringUtils.isEmpty(orders.getPayTime())?"":orders.getPayTime());
            //1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中 10已评价
            if(orders.getStatus()==1){
                row.add("待付款");
            }else if(orders.getStatus()==2){
                row.add("已付款");
            }else if(orders.getStatus()==3){
                row.add("已发货");
            }else if(orders.getStatus()==4){
                row.add("已收货");
            }else if(orders.getStatus()==5){
                row.add("已取消");
            }else if(orders.getStatus()==6){
                row.add("退款中");
            }else if(orders.getStatus()==7){
                row.add("已退款");
            }else if(orders.getStatus()==8){
                row.add("拒绝退款");
            }else if(orders.getStatus()==9){
                row.add("拼团中");
            }else if(orders.getStatus()==10){
                row.add("已评价");
            }else{
                row.add("未知");
            }
            rows.add(row);
        }
        data.setRows(rows);
        return data;
    }



    /**
     * 用户端订单列表
     * @param page
     * @param size
     * @param userId
     * @param status
     * @return
     */
    @Override
    public Result findMyList(Integer page, Integer size,Integer orderType, String userId, String status) {
        //根据时间排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(new Sort.Order(Sort.Direction.DESC, "createAt")));
        // 构造自定义查询条件
        Specification<Orders> queryCondition = new Specification<Orders>() {
            @Override
            public Predicate toPredicate(Root<Orders> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(userId)) {
                    predicateList.add(criteriaBuilder.equal(root.get("userId"), userId));
                }
                if (orderType!=null && orderType!=0) {
                    predicateList.add(criteriaBuilder.equal(root.get("orderType"), orderType));
                }
                if (StringUtils.isNotEmpty(status) && !"0".equals(status)) {
                    predicateList.add(criteriaBuilder.equal(root.get("status"), status));
                }
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        Page<Orders> all = jpaRepository.findAll(queryCondition, pageable);
        //处理订单分销
        List<SelfOrderRelation> all1 = ordersRelationJpaRepository.findAll();
        //处理购物车订单bug
        List<Orders> cartList = new ArrayList<>();
        for (Orders o : all.getContent()) {
            List<SelfOrderRelation> relationList = new ArrayList<>();
            for (SelfOrderRelation r : all1) {
                if (o.getId().toString().equals(r.getOrderId().toString())){
                    relationList.add(r);
                }
            }
            o.setRelationList(relationList);
            //处理购物车订单bug
            if (o.getIsCart() != null && o.getStatus()==1){ //购物车的待付款订单
                cartList.add(o);
            }
        }
        this.cancel(cartList); //处理购物车订单bug
        return ResultUtil.success(all);
    }

    /**
     * 我的售后订单
     * @param page
     * @param size
     * @param userId
     * @return
     */
    @Override
    public Result findMyRefundList(Integer page, Integer size, String userId) {
        //根据时间排序
        Pageable pageable = PageRequest.of(page, size);
        return ResultUtil.success(jpaRepository.findMyRefundList(pageable, userId));
    }

    /**
     * 生成订单编号
     * @return
     */
    private String getGeneralOrder() {
        Date date=new Date();
        String newString = String.format("%0"+4+"d", (int)((Math.random()*9+1)*1000));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sdf.format(date);
        return format+newString;
    }

    /**
     * 保存订单：普通下单
     * @param entity
     * @return
     */
    @Override
    public Result saveBody(Orders entity) {
        reentrantReadWriteLock.writeLock().lock();
        try{
            if (entity.getOrderType() == null) {
                entity.setOrderType(1);
            }
            if (entity.getOrderType() != 1) {
                return ResultUtil.error(-1, "仅支持普通订单");
            }
            Result check = this.checkOrderMoney(entity);
            if (check.getStatus() != 0){
                return check;
            }
            entity.setCreateAt(DateUtil.createTime());
            entity.setOrderNum(this.getGeneralOrder());
            entity.setPayNum(this.getGeneralOrder());
            entity.setStatus(1);
            if(StringUtils.isNotEmpty(entity.getProvinces()) && StringUtils.isNotEmpty(entity.getDetail())){
                entity.setDetails(entity.getProvinces()+entity.getDetail());
            }
            if (!skuService.checkStock(entity.getSkuId(), entity.getNumber())){
                return ResultUtil.error(-1,entity.getTitle()+"库存不足");
            }
            skuService.lessStock(entity.getSkuId(), entity.getNumber());
            if (entity.getUserCouponsId() != null){
                couponUserJpaRepository.usedCoupon(entity.getUserCouponsId());
            }
            entity.setIsRepeat(0);
            int count = ordersRepository.checkIsRepeat(entity.getUserId(), entity.getGoodsId());
            if (count > 0){
                entity.setIsRepeat(1);
            }
            Orders save = jpaRepository.save(entity);
            return ResultUtil.success(save);
        }catch (Exception e){
            e.printStackTrace();
            log.error("保存订单异常："+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        return ResultUtil.error(-200,"系统繁忙，请稍后再试！");
    }

    /**
     * 校验下单金额
     */
    public Result checkOrderMoney(Orders entity){
        Goods g = goodsJpaRepository.findById(entity.getGoodsId()).orElse(null);
        if(g==null || g.getStatus()!=1){
            return ResultUtil.error(-1,"商品已被下架或移除，请选择其他商品！");
        }
        //校验优惠券
        if (entity.getUserCouponsId() != null){
            SelfCouponUser couponUser = couponUserJpaRepository.findById(entity.getUserCouponsId()).orElse(null);
            if (couponUser == null){
                return ResultUtil.error(-1, "优惠券不存在");
            }
            if (Double.parseDouble(couponUser.getLessMoney()) != entity.getCouponMoney().doubleValue()){
                return ResultUtil.error(-1, "优惠券金额有误");
            }
        }
        //校验支付金额：商品金额：商品价格*个数+邮费=总价；支付金额：总价-优惠金额
        BigDecimal sumMoney = entity.getPrice().multiply(new BigDecimal(entity.getNumber()));
        if (entity.getPostagePrice() != null){ //邮费不为空
            sumMoney = sumMoney.add(entity.getPostagePrice());
        }
        BigDecimal payMoney = sumMoney;
        if (entity.getCouponMoney() != null){ //优惠券金额不为空
            payMoney = payMoney.subtract(entity.getCouponMoney());
        }
        if (payMoney.doubleValue() != entity.getPayMoney().doubleValue()){
            return ResultUtil.error(-1, "订单金额有误");
        }
        return ResultUtil.success();
    }

    /**
     * 购物车下单
     * @param list
     * @return
     */
    @Override
    public Result saveAll(List<Orders> list) {
        //多订单时支付单号一致
        String payNum = this.getGeneralOrder();
        for (int i = 0; i < list.size(); i++) {
            Orders entity = list.get(i);
            //校验下单金额
            Result check = this.checkOrderMoney(entity);
            if (check.getStatus() != 0){
                return check;
            }
            //判断库存
            Integer orderType = entity.getOrderType(); //订单类型
            if (!skuService.checkStock(entity.getSkuId(), entity.getNumber())){
                return ResultUtil.error(-1,entity.getTitle()+"库存不足");
            }
            entity.setCreateAt(DateUtil.createTime()); //创建时间
            entity.setOrderNum(this.getGeneralOrder()); //订单号
            entity.setPayNum(payNum);
            entity.setStatus(1); //订单状态（1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中）
            entity.setIsCart(1); //购物车订单标志
            Orders save = jpaRepository.saveAndFlush(entity);
            list.set(i, save);
            //sku库存减少对应数量
            skuService.lessStock(entity.getSkuId(), entity.getNumber());
            //优惠券
            if (entity.getUserCouponsId() != null){
                couponUserJpaRepository.usedCoupon(entity.getUserCouponsId());
            }
        }
        return ResultUtil.success(list);
    }

    @Override
    public Result updateBody(Orders entity) {
        return ResultUtil.success(jpaRepository.save(entity));
    }

    @Override
    public Result updateOrdersBody(Long id,String descrition,String startTime) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        orders.setDescrition(descrition);
        orders.setStartTime(startTime);
        return ResultUtil.success(jpaRepository.save(orders));
    }

    @Override
    public Result findOne(Long id) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        if (orders == null){
            return ResultUtil.error(-1, "订单已删除");
        }
        return ResultUtil.success(orders);
    }

    @Override
    public Result findOrderNum(String orderNum) {
        Orders orders = jpaRepository.findByOrderNum(orderNum);
        if (orders == null){
            return ResultUtil.error(-1, "未查到订单");
        }
        return ResultUtil.success(orders);
    }

    @Override
    public Result delete(Long id) {
        jpaRepository.deleteById(id);
        return ResultUtil.success();
    }

    /**
     * 收入统计
     * @param data
     * @param way
     * @return
     */
    @Override
    public Result income(String data, int way, Long storeId) {
        List<Orders> list =  ordersRepository.findByStatus();
        switch (way){
            case 1: data = data.substring(0,4); break; //年，截取前四个
            case 2: data = data.substring(0,7); break; //月，前6
            default: break; //日，或者其他不做处理
        }
        BigDecimal sum0 = new BigDecimal("0.00"); //总收入
        BigDecimal sum1 = new BigDecimal("0.00"); //收入
        BigDecimal pay1 = new BigDecimal("0.00"); //微信
        BigDecimal pay2 = new BigDecimal("0.00"); //支付宝
        BigDecimal pay3 = new BigDecimal("0.00"); //余额
        int refundNum=0;
        BigDecimal refundMoney = new BigDecimal("0.00"); //退款金额
        for (Orders o : list) {
            BigDecimal money = o.getPayMoney()== null?new BigDecimal("0.00"):o.getPayMoney(); //订单金额
            sum0 = sum0.add(money);
            if (StringUtils.isNotEmpty(o.getPayTime()) && o.getPayTime().contains(data)){
                sum1 = sum1.add(money);
                switch (o.getPayWay()){ //根据支付方式细分：支付方式（1app微信 2微信公众号 3微信小程序 4app支付宝 5H5支付宝 6零钱）
                    case 1 : pay1 = pay1.add(money); break;
                    case 2 : pay1 = pay1.add(money); break;
                    case 3 : pay1 = pay1.add(money); break;
                    case 4 : pay2 = pay2.add(money); break;
                    case 5 : pay2 = pay2.add(money); break;
                    case 6 : pay3 = pay3.add(money); break;
                    default: break;
                }
            }
            if(o.getStatus().equals(7)){
                refundNum++;
                refundMoney=refundMoney.add(money);
            }

        }
        BigDecimal refundIncome = sum1.subtract(refundMoney);
        Map<String, Object> map = new HashMap<>();
        map.put("sum0", sum0);
        map.put("sum1", sum1);
        map.put("pay1", pay1);
        map.put("pay2", pay2);
        map.put("pay3", pay3);
        map.put("refundMoney", refundMoney);
        map.put("refundIncome", refundIncome);
        map.put("refundNum", refundNum);
        return ResultUtil.success(map);
    }

    /**
     * 订单成交量统计
     * @param data
     * @return
     */
    @Override
    public Result statistical(String data, Long storeId) {
        List<Orders> list =  ordersRepository.findByStatus();
        int sum0 = 0; //年
        int sum1 = 0; //月
        int sum2 = 0; //日
        for (Orders o : list) {
            if (StringUtils.isNotEmpty(o.getPayTime()) && o.getPayTime().contains(data.substring(0, 4))){
                String orderTime = o.getPayTime();
                if (orderTime.contains(data.substring(0, 4))){
                    sum0 ++;
                }
                if (orderTime.contains(data.substring(0, 7))){
                    sum1 ++;
                }
                if (orderTime.contains(data)){
                    sum2 ++;
                }
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("sum0", sum0);
        map.put("sum1", sum1);
        map.put("sum2", sum2);
        return ResultUtil.success(map);
    }

    /**
     * 取消订单
     * @param id
     * @return
     */
    @Override
    public Result orderCancel(Long id) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        orders.setStatus(5); //设置为已取消
        orders = jpaRepository.save(orders);
        //公众号消息：取消订单
        userService.orderCancel(orders.getUserId(),orders.getOrderNum(),DateUtil.createTime());
        //sku库存+1
        if(orders.getOrderType()==null || orders.getOrderType()==1){
            skuService.addStock(orders.getSkuId(), orders.getNumber());
        }
        //优惠券
        if (orders.getUserCouponsId() != null){
            couponUserJpaRepository.backCoupon(orders.getUserCouponsId());
        }
        return ResultUtil.success(orders);
    }


    @Override
    public Result updateExpress(Long id, String expressName, String expressNumber) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        orders.setExpressName(expressName);
        orders.setExpressNumber(expressNumber);
        return ResultUtil.success(jpaRepository.save(orders));
    }


    /**
     * 发货
     * @param id
     * @param expressName
     * @param expressNumber
     * @return
     */
    @Override
    public Result express(Long id, String expressName, String expressNumber) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        orders.setExpressName(expressName);
        orders.setExpressNumber(expressNumber);
        orders.setStatus(3); //设置为已发货
        orders.setExpressTime(DateUtil.createTime());
        //公众号消息：发货提醒
        String address = orders.getConsignee()+"——"+orders.getMobile()+"——"+orders.getProvinces()+ orders.getDetail(); //收货信息
        userService.orderExpress(orders.getUserId(),orders.getOrderNum(),DateUtil.createTime(),expressName,expressNumber,address);
        UserInfo userInfo = userRepository.getUserById(orders.getUserId());
        if(userInfo!=null && StringUtils.isNotEmpty(userInfo.getMpId())){
            CommonInfo msgs2 = commonRepository.findOne(294);
            List<String> msgLists2=new ArrayList<>();
            msgLists2.add(orders.getOrderNum());
            String title=orders.getTitle();
            if(title.length()>15){
                title=title.substring(0,15)+"...";
            }
            msgLists2.add(title);
            String detail=orders.getDetail();
            if(detail.length()>15){
                detail=detail.substring(0,15)+"...";
            }
            msgLists2.add(detail);
            AccountTokenServiceImpl.sendMsg(userInfo.getMpId(),msgs2.getValue(),msgLists2,2);
        }
        return ResultUtil.success(jpaRepository.save(orders));
    }

    /**
     * 虚拟商品发货
     * @param id
     * @return
     */
    @Override
    public Result expressVirtual(Long id) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        if (orders.getIsExpress() != 2){ //是否需要发货(1需要发货 2无需发货)
            return ResultUtil.error(-1, "非虚拟商品,发货失败");
        }
        //虚拟商品发货，发货成功为确认收货，否则不做变化
        SelfGoodsVirtual v = this.sendExpress(orders);
        if (v != null){
            orders.setVirtualId(v.getId()); //虚拟商品id
            orders.setExpressTime(DateUtil.createTime()); //发货时间
            //orders.setFinishTime(DateUtil.createTime()); //收货时间
            orders.setStatus(4); //确认收货
            Orders save = jpaRepository.save(orders);
            //商品销量增加
            goodsService.salesAdd(orders.getGoodsId(), orders.getNumber());
            //sku销量增加
            skuService.addSales(orders.getSkuId(), orders.getNumber());
            return ResultUtil.success(save);
        }else {
            return ResultUtil.error(-1, "虚拟商品库存不足："+orders.getTitle());
        }
    }


    /**
     * 确认收货
     * @param id
     * @return
     */
    @Override
    public Result orderConfirm(Long id) {
        //1.订单设置已收货
        Orders orders = jpaRepository.findById(id).orElse(null);
        //1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中 10已评价
        if(!orders.getStatus().equals(2) && !orders.getStatus().equals(3) && !orders.getStatus().equals(9)){
            return ResultUtil.error(-200,"订单状态异常，请刷新页面后重试！");
        }
        orders.setStatus(4); //4已收货
        //商品销量增加
        goodsService.salesAdd(orders.getGoodsId(), orders.getNumber());
        //sku销量增加
        skuService.addSales(orders.getSkuId(), orders.getNumber());
        orders.setFinishTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        Orders save = jpaRepository.save(orders);
        tsfyService.onOrderConfirmed(save);
        return ResultUtil.success(save);
    }

    /**
     * 检测支付
     * @param id
     * @return
     */
    @Override
    public Result checkPay(Long id) {
        Orders one = jpaRepository.findById(id).orElse(null);
        if (one.getStatus() == 2){
            return ResultUtil.success(one);
        }
        return ResultUtil.error(-1, "未支付");
    }

    @Override
    public Orders findByOrderNum(String orderNum) {
        return jpaRepository.findByOrderNum(orderNum);
    }

    @Override
    public List<Orders> findByPayNum(String payNum) {
        return jpaRepository.findByPayNum(payNum);
    }

    /**
     * 零钱支付
     * @param id 订单id
     * @return
     */
    @Override
    public Result changePay(String id) {

        reentrantReadWriteLock.writeLock().lock();
        try {
            String[] ids = id.split(",");
            for (String s : ids) {
                //1.获取订单、用户信息
                Orders orders = jpaRepository.findById(Long.valueOf(s)).orElse(null);
                if(orders.getStatus()!=1){
                    return ResultUtil.error(-200,"订单已经支付过了！");
                }
                Goods g = goodsJpaRepository.findById(orders.getGoodsId()).orElse(null);
                if(g==null || g.getStatus()!=1){
                    return ResultUtil.error(-1,"商品已被下架或移除，请选择其他商品！");
                }
                UserInfo user = userJpaRepository.findById(orders.getUserId()).orElse(null);
                double payMoney = orders.getPayMoney().doubleValue();
                double money = Double.parseDouble(user.getJifen().toString());
                if (payMoney > money){
                    return ResultUtil.error(-1, "零钱余额不足");
                }
                //2.用户零钱减少
                userRepository.updateJiFenDelete(orders.getPayMoney().toString(), user.getId());
                //3.零钱减少明细
                MoneyDetails moneyDetails = new MoneyDetails();
                moneyDetails.setClassify(1);
                moneyDetails.setUserId(user.getId());
                moneyDetails.setType(2); //减少
                moneyDetails.setTitle("自营商城付款，订单号："+orders.getOrderNum());
                moneyDetails.setContent(orders.getTitle());
                moneyDetails.setMoney(orders.getPayMoney().doubleValue());
                moneyDetails.setCreateTime(DateUtil.createTime());
                moneyDetailsJpaRepository.save(moneyDetails);



                SelfOrderRemind r = new SelfOrderRemind();
                r.setOrdersId(orders.getId());
                r.setCreateTime(DateUtil.createTime());
                r.setStatus(1);
                selfOrdersRemindJpaRepository.save(r);



                //4.支付成功处理订单
                orders.setPayWay(6); //支付方式（1app微信 2微信公众号 3微信小程序 4app支付宝 5H5支付宝 6零钱）
                orders.setPayTime(DateUtil.createTime()); //设置支付时间
                orders.setStatus(2);
                if (orders.getIsExpress() == 2){
                    SelfGoodsVirtual v = this.sendExpress(orders);
                    if (v != null){
                        orders.setVirtualId(v.getId());
                        orders.setExpressTime(DateUtil.createTime());
                        orders.setStatus(4);
                        goodsService.salesAdd(orders.getGoodsId(), orders.getNumber());
                        skuService.addSales(orders.getSkuId(), orders.getNumber());
                    }
                }else if (orders.getIsExpress() == 3){
                    orders.setStatus(3);
                }
                this.updateBody(orders);
                FeiYunUtils.print(orders);
                tsfyAfterPaid(orders);
                //公众号消息通知
                userService.orderPay(orders.getUserId(), orders.getOrderNum(),orders.getPayMoney().toString(),orders.getCreateAt());
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("零钱支付异常：" + e.getMessage(), e);
        } finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        return ResultUtil.success();
    }


    //处理虚拟商品
    @Override
    public SelfGoodsVirtual sendExpress(Orders orders){
        //发送虚拟商品
        SelfGoodsVirtual v = selfGoodsVirtualService.sendGoods(orders.getGoodsId());
        if (v != null) { //有商品
            //订单消息
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setState("4");
            messageInfo.setTitle("订单支付成功");
            messageInfo.setContent("您购买的商品【"+orders.getTitle()+"】。请前往： "+v.getLinkUrl()+"中领取兑换，兑换码如下：" +v.getContent());
            messageInfo.setUserId(orders.getUserId().toString());
            iMessageService.saveBody(messageInfo);
            return v;
        }else { //无商品时,后台管理发送发货提醒
            SelfOrderRemind r = new SelfOrderRemind();
            r.setOrdersId(orders.getId());
            r.setCreateTime(DateUtil.createTime());
            r.setStatus(1);
            selfOrdersRemindJpaRepository.save(r);
            return null;
        }
    }

    /**
     * 发起退款
     * @param id
     * @param refund
     * @return
     */
    @Override
    public Result refund(Long id, String refund,Integer refundType,
                         BigDecimal refundMoney,String refundImg,String refundPhone,
                         String refundOrderNum,String refundGoodsStatus,String refundReason) {
        Orders orders = jpaRepository.findById(id).orElse(null);
        orders.setOldStatus(orders.getStatus());
        orders.setRefund(refund);
        orders.setStatus(6); //6退款中
        orders.setRefundType(refundType);
        orders.setRefundMoney(refundMoney);
        orders.setRefundImg(refundImg);
        orders.setRefundPhone(refundPhone);
        orders.setRefundOrderNum(refundOrderNum);
        orders.setRefundGoodsStatus(refundGoodsStatus);
        orders.setRefundReason(refundReason);
        return ResultUtil.success(jpaRepository.save(orders));
    }

    /**
     * 确认退款
     * @param id
     * @return
     */
    @Override
    public Result refundMoney(Long id,Integer isAdmin) {
        boolean refund = true;
        //1.获取订单
        Orders orders = jpaRepository.findById(id).orElse(null);
        //判断是退货退款还是仅退款
        if(isAdmin==null && (orders.getOrderType()!=7 && orders.getOrderType()!=4 && orders.getRefundType()==1 && orders.getStatus()!=12)){
            //退货退款
            orders.setStatus(11);
            jpaRepository.save(orders);
            return ResultUtil.success();
        }else{
            //仅退款
            Integer payWay = orders.getPayWay();
            UserInfo user = userJpaRepository.findById(orders.getUserId()).orElse(null);
            //2.零钱支付退款
            if (payWay == 6){ //支付方式（1app微信 2微信公众号 3微信小程序 4app支付宝 5H5支付宝 6零钱）
                //2.1用户信息
                //2.2用户零钱增加
                userRepository.updateJiFenAdd(orders.getPayMoney().toString(),orders.getUserId());
                //2.3零钱增加明细
                MoneyDetails moneyDetails = new MoneyDetails();
                moneyDetails.setClassify(1);
                moneyDetails.setUserId(orders.getUserId());
                moneyDetails.setType(1); //增加
                moneyDetails.setTitle("自营商城退款，订单号："+orders.getOrderNum());
                moneyDetails.setContent(orders.getTitle());
                moneyDetails.setMoney(orders.getPayMoney().doubleValue());
                moneyDetails.setCreateTime(DateUtil.createTime());
                moneyDetailsJpaRepository.save(moneyDetails);
            }else if (payWay == 4 || payWay == 5){
                //3.支付宝退款
                refund = selfAliPayService.refund(id);
            }else if (payWay == 1 || payWay == 2 || payWay == 3){
                refund = selfWXService.refund(id);
            }else if(payWay==7){
                userRepository.addOrderJifen(orders.getPayMoney().toString(),orders.getUserId());
                refund = true;
            }
            //5.旧分销记录清理（兼容历史）
            List<SelfOrderRelation> list = ordersRelationService.findByOrdersId(id);
            for (SelfOrderRelation s : list) {
                ordersRelationService.delete(s.getId());
            }
            //6.处理订单已退款
            if (refund){
                orders.setStatus(7); //已退款
                jpaRepository.save(orders);
                try {
                    Orders refundedOrder = jpaRepository.findById(id).orElse(orders);
                    tsfyService.onOrderRefunded(refundedOrder);
                } catch (Exception e) {
                    // 追回失败不影响退款成功，避免卡死售后
                    log.error("tsfy onOrderRefunded after refundMoney failed, orderId=" + orders.getId(), e);
                }
                //公众号消息：退款
                userService.orderRefund(orders.getUserId(),orders.getPayMoney().toString());
                if (orders.getUserCouponsId() != null){
                    couponUserJpaRepository.backCoupon(orders.getUserCouponsId());
                }
                if(orders.getOrderType()==null || orders.getOrderType()==1){
                    skuService.addStock(orders.getSkuId(), orders.getNumber());
                }

                if(user!=null && StringUtils.isNotEmpty(user.getMpId())){
                    CommonInfo msgs2 = commonRepository.findOne(294);
                    List<String> msgLists2=new ArrayList<>();
                    msgLists2.add(orders.getOrderNum());
                    String title=orders.getTitle();
                    if(title.length()>15){
                        title=title.substring(0,15)+"...";
                    }
                    msgLists2.add(title);
                    msgLists2.add(String.valueOf(orders.getPayMoney()));
                    AccountTokenServiceImpl.sendMsg(user.getMpId(),msgs2.getValue(),msgLists2,1);
                }
                return ResultUtil.success();
            }else {
                return ResultUtil.error(-1,"退款失败");
            }
        }

    }

    @Override
    public Result addRefundOrderNum(Long ordersId,String refundOrderNum){
        Orders orders = jpaRepository.findById(ordersId).orElse(null);
        orders.setRefundOrderNum(refundOrderNum);
        orders.setStatus(12);
        jpaRepository.save(orders);
        return ResultUtil.success();
    }


    /**
     * 拒绝退款
     * @param ordersId
     * @param refusedRefund
     * @return
     */
    @Override
    public Result refusedRefund(Long ordersId, String refusedRefund,Integer user) {
        Orders order = jpaRepository.findById(ordersId).orElse(null);
        //拒绝退款回到待发货状态
        order.setStatus(order.getOldStatus()); //订单状态（1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中 10已评价）
        if(user==null){
            order.setRefusedRefund(refusedRefund);
            //订单消息
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setState("4");
            messageInfo.setTitle("退款失败通知");
            messageInfo.setContent("您发起的退款申请退款失败，订单编号："+order.getOrderNum()+"退款失败原因："+refusedRefund);
            messageInfo.setUserId(order.getUserId().toString());
            iMessageService.saveBody(messageInfo);
        }
        order = jpaRepository.save(order);
        return ResultUtil.success(order);
    }

    @Override
    public Result pendingOrder() {
        return ResultUtil.success(ordersRepository.pendingOrder());
    }

    @Override
    public Result remind(Long ordersId) {
        SelfOrderRemind remind = selfOrdersRemindJpaRepository.findByOrdersId(ordersId);
        Orders orders = jpaRepository.findById(ordersId).orElse(null);
        if (remind != null){
            if (remind.getStatus() == 1){
                return ResultUtil.error(0, "已经提醒发货");
            }else {
                remind.setStatus(1);
                selfOrdersRemindJpaRepository.save(remind);
            }
        }else{
            SelfOrderRemind r = new SelfOrderRemind();
            r.setOrdersId(ordersId);
            r.setCreateTime(DateUtil.createTime());
            r.setStatus(1);
            selfOrdersRemindJpaRepository.save(r);
        }
        return ResultUtil.success();
    }

    @Override
    public Result remindOrder() {
        // 构造自定义查询条件
        Specification<SelfOrderRemind> queryCondition = new Specification<SelfOrderRemind>() {
            @Override
            public Predicate toPredicate(Root<SelfOrderRemind> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1));
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        List<SelfOrderRemind> all = selfOrdersRemindJpaRepository.findAll(queryCondition);
        for (SelfOrderRemind r : all) {
            r.setStatus(2);
            selfOrdersRemindJpaRepository.save(r);
        }
        return ResultUtil.success(all.size());
    }

    @Override
    public Result payCount(Long userId) {
        Map<String, Object> map = new HashMap<>();
        //今日付款数量
        String date = DateUtil.createDate(); //今日
        int count1 = ordersRepository.todayPayCount(userId, date);
        //本月付款数量
        String month = date.substring(0, 6); //本月
        int count2 = ordersRepository.monthPayCount(userId, month);
        //本月付款金额
        Double count3 = ordersRepository.monthPayNumber(userId, month);
        //上月付款金额
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.MONTH, -1); //获取上个月的日期（上个月的今天）
        Date date3 = cal.getTime();
        String lastMonth = sdf.format(date3);
        Double count4 = ordersRepository.lastMonthPayNumber(userId, lastMonth);
        map.put("count1", count1);
        map.put("count2", count2);
        map.put("count3", count3 == null? 0 : count3);
        map.put("count4", count4 == null? 0 : count4);
        return ResultUtil.success(map);
    }

    /**
     * 订单数量统计
     * @param userId
     * @return
     */
    @Override
    public Result count(Long userId) {
        Map<String, Object> map = new HashMap<>();
        int count1 = 0;
        int count2 = 0;
        int count3 = 0;
        int count4 = 0;
        int count5 = 0;
        //订单状态（1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款 9拼团中 10已评价）
        List<Orders> list = ordersRepository.findByUserId(userId);
        for (Orders o : list) {
            switch (o.getStatus()){
                case 1: count1++; break;
                case 2: count2++; break;
                case 3: count3++; break;
                case 4: count4++; break;
                case 6: count5++; break;
            }
        }
        map.put("count1", count1); //待付款
        map.put("count2", count2); //代发货
        map.put("count3", count3); //待收货
        map.put("count4", count4); //待评价
        map.put("count5", count5); //退款
        return ResultUtil.success(map);
    }

    @Override
    public Result findExpress(String expressNumber) {
        String appCode = commonRepository.findOne(94).getValue();
        String host = "https://wuliu.market.alicloudapi.com";// 【1】请求地址 支持http 和 https 及 WEBSOCKET
        String path = "/kdi";  // 【2】后缀
        String appcode = appCode; // 【3】开通服务后 买家中心-查看AppCode
        String no = expressNumber.trim();// 【4】请求参数，详见文档描述
        String type = ""; //  【4】请求参数，不知道可不填 95%能自动识别
        String urlSend = host + path + "?no=" + no +"&type="+type;  // 【5】拼接请求链接
        try {
            URL url = new URL(urlSend);
            HttpURLConnection httpURLCon = (HttpURLConnection) url.openConnection();
            httpURLCon .setRequestProperty("Authorization", "APPCODE " + appcode);// 格式Authorization:APPCODE (中间是英文空格)
            int httpCode = httpURLCon.getResponseCode();
            if (httpCode == 200) {
                String json = read(httpURLCon.getInputStream());
                return ResultUtil.success(JSONObject.parseObject(json));
            } else {
                Map<String, List<String>> map = httpURLCon.getHeaderFields();
                String error = map.get("X-Ca-Error-Message").get(0);
                if (httpCode == 400 && error.equals("Invalid AppCode `not exists`")) {
                    System.out.println("AppCode错误 ");
                } else if (httpCode == 400 && error.equals("Invalid Url")) {
                    System.out.println("请求的 Method、Path 或者环境错误");
                } else if (httpCode == 400 && error.equals("Invalid Param Location")) {
                    System.out.println("参数错误");
                } else if (httpCode == 403 && error.equals("Unauthorized")) {
                    System.out.println("服务未被授权（或URL和Path不正确）");
                } else if (httpCode == 403 && error.equals("Quota Exhausted")) {
                    System.out.println("套餐包次数用完 ");
                } else {
                    System.out.println("参数名错误 或 其他错误");
                    System.out.println(error);
                }
            }
        } catch (MalformedURLException e) {
            System.out.println("URL格式错误");
        } catch (UnknownHostException e) {
            System.out.println("URL地址错误");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResultUtil.error(-1, "查询失败");
    }

    /*
     * 读取返回结果
     */
    private static String read(InputStream is) throws IOException {
        StringBuffer sb = new StringBuffer();
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line = null;
        while ((line = br.readLine()) != null) {
            line = new String(line.getBytes(), "utf-8");
            sb.append(line);
        }
        br.close();
        return sb.toString();
    }

    /**
     * 核销订单
     * @return
     */
    @Override
    public Result isExpress(String ids) {
        String[] list = ids.split(",");
        for (int i = 0; i < list.length; i++) {
            Long id = Long.valueOf(list[i]);
            this.orderConfirm(id);
        }
        return ResultUtil.success();
    }

    /**
     * 购物车订单BUG:取消订单、返还优惠券
     * @param list
     * @return
     */
    @Override
    public void cancel(List<Orders> list) {
        for (Orders orders : list) {
            if (orders.getStatus() == 1){
                orders.setStatus(5);
                jpaRepository.save(orders);
                //sku库存+1
                skuService.addStock(orders.getSkuId(), orders.getNumber());
                //优惠券
                if (orders.getUserCouponsId() != null){
                    couponUserJpaRepository.backCoupon(orders.getUserCouponsId());
                }
            }
        }
    }


    @Override
    public Result selectOrdersAnnouncement(){
        List<Orders> orders = ordersRepository.selectOrdersAnnouncement();
        for(Orders orders1:orders){
            orders1.setUserInfo(userRepository.getUserById(orders1.getUserId()));
        }
        return ResultUtil.success(orders);
    }

    private void tsfyAfterPaid(Orders orders) {
        try {
            tsfyService.onOrderPaid(orders);
            if (orders.getStatus() != null && (orders.getStatus() == 4 || orders.getStatus() == 10)) {
                tsfyService.onOrderConfirmed(orders);
            }
        } catch (Exception e) {
            log.error("tsfyAfterPaid error", e);
        }
    }

}
