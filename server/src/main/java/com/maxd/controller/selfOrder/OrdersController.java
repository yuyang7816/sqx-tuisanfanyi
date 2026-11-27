package com.maxd.controller.selfOrder;

import com.maxd.adapter.IgnoreSecurity;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.Orders;
import com.maxd.model.UserInfo;
import com.maxd.respository.common.CommonRepository;
import com.maxd.respository.selfOrder.OrdersRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.service.selfOrder.OrdersService;
import com.maxd.utils.LonLatUtil;
import com.maxd.utils.excel.ExcelData;
import com.maxd.utils.excel.ExportExcelUtils;
import com.maxd.utils.fieYun.FeiYunUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.gavaghan.geodesy.Ellipsoid;
import org.gavaghan.geodesy.GlobalCoordinates;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Api(value = "自营商城订单", tags = {"自营商城订单管理"})
@RequestMapping(value = "/orders")
public class OrdersController {
    @Autowired
    private OrdersService service;
    @Autowired
    private CommonRepository commonRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrdersRepository ordersRepository;

    @PostMapping(value = "/distance")
    @ApiOperation("根据经纬度计算两点之间距离")
    public Result distance(Double latitude, Double longitude){
        String value = commonRepository.findOne(331).getValue();
        String[] split = value.split(",");
        Double shopLongitude =Double.parseDouble(split[0]);
        Double shopLatitude=Double.parseDouble(split[1]);
        GlobalCoordinates source = new GlobalCoordinates(latitude, longitude);
        GlobalCoordinates target = new GlobalCoordinates(shopLatitude, shopLongitude);
        Integer distances = (int) LonLatUtil.getDistanceMeter(source, target, Ellipsoid.Sphere);

        Integer km = Integer.parseInt(commonRepository.findOne(360).getValue());
        String kmMoney = commonRepository.findOne(361).getValue();
        BigDecimal distanceMoney = BigDecimal.ZERO;
        Integer kms=km*1000;
        int distance=0;
        if(distances>kms){
            distance=distances-kms;
            if(distance%1000==0){
                distance=distance/1000;
            }else{
                distance=distance/1000;
                distance=distance+1;
            }
            //距离价格
            distanceMoney = BigDecimal.valueOf(distance).multiply(new BigDecimal(kmMoney));
        }

        Map<String,Object> result=new HashMap<>();
        result.put("distance",distances);
        result.put("distanceMoney",distanceMoney);
        result.put("km",km);
        result.put("kmMoney",kmMoney);
        result.put("exceedDistance",distance);
        return ResultUtil.success(result);
    }


    @GetMapping("/list")
    @ApiOperation("后台管理列表")
    public Result findAll(Integer page, Integer size,
                          @ApiParam("订单号") @RequestParam(required = false) String orderNum,
                          @ApiParam("订单状态：1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款") @RequestParam String status,
                          @ApiParam("商品名称") @RequestParam(required = false) String title,
                          @ApiParam("手机号") @RequestParam(required = false) String mobile,
                          @ApiParam("店铺Id") @RequestParam(required = false) Long storeId,
                          @ApiParam("3核销商品") @RequestParam(required = false) Integer isExpress,
                          String startTime, String endTime,
                          String sendWay,String details,String expressNumber,
                          @ApiParam("订单类型（0全部 1普通订单 2拼团 3秒杀 4积分订单") @RequestParam Integer orderType) {
        return service.findAll(page, size, orderNum, status, title, mobile, storeId, isExpress, orderType, startTime, endTime,sendWay,details,expressNumber);
    }

    @IgnoreSecurity
    @GetMapping("/listExcel")
    @ApiOperation("后台管理列表")
    public void listExcel(
            @ApiParam("订单号") @RequestParam(required = false) String orderNum,
            @ApiParam("订单状态：1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款") @RequestParam String status,
            @ApiParam("商品名称") @RequestParam(required = false) String title,
            @ApiParam("手机号") @RequestParam(required = false) String mobile,
            @ApiParam("店铺Id") @RequestParam(required = false) Long storeId,
            @ApiParam("3核销商品") @RequestParam(required = false) Integer isExpress,
            String startTime, String endTime,
            String sendWay,String details,String expressNumber,
            @ApiParam("订单类型（0全部 1普通订单 2拼团 3秒杀 4积分订单") @RequestParam Integer orderType,
            HttpServletResponse response) throws Exception {
        ExcelData data = service.listExcel(orderNum, status, title, mobile, storeId, isExpress, orderType,startTime,endTime,sendWay,details,expressNumber);
        ExportExcelUtils.exportExcel(response, "订单列表.xlsx", data);
    }

    @GetMapping("/printOrders")
    @ApiOperation("打印订单")
    public Result printOrders(Long id){
        Orders orders = service.findById(id);
        FeiYunUtils.print(orders);
        return ResultUtil.success();
    }

    @PostMapping("/updateOrdersAddress")
    @ApiOperation("修改订单收货地址")
    public Result updateOrdersAddress(Long id,String consignee,String mobile,String provinces,String detail,String details){
        Orders orders = service.findById(id);
        orders.setConsignee(consignee);
        orders.setMobile(mobile);
        orders.setProvinces(provinces);
        orders.setDetail(detail);
        service.updateBody(orders);
        return ResultUtil.success();
    }

    @GetMapping("/findMyList")
    @ApiOperation("我的订单列表")
    public Result findMyList(Integer page, Integer size,Integer orderType,
                             @ApiParam("用户id") @RequestParam String userId,
                             @ApiParam("订单状态：1待付款 2已付款 3已发货 4已收货 5已取消 6退款中 7已退款 8拒绝退款") String status) {
        return service.findMyList(page, size,orderType, userId, status);
    }

    @GetMapping("/findMyRefundList")
    @ApiOperation("我的售后订单列表")
    public Result findMyRefundList(Integer page, Integer size,
                                   @ApiParam("用户id") @RequestParam String userId) {
        return service.findMyRefundList(page, size, userId);
    }

    @GetMapping("/find")
    @ApiOperation("查询")
    public Result findOne(Long id) {
        return service.findOne(id);
    }

    @GetMapping("/findOrderNum")
    @ApiOperation("查询订单根据订单号")
    public Result findOrderNum(String orderNum) {
        return service.findOrderNum(orderNum);
    }

    @PostMapping("/save")
    @ApiOperation("保存订单")
    public Result saveBody(@RequestBody Orders entity) {
        return service.saveBody(entity);
    }

    @PostMapping("/saveAll")
    @ApiOperation("购物车结算多个订单")
    public Result saveBody(@RequestBody List<Orders> list) {
        return service.saveAll(list);
    }

    @PostMapping("/update")
    @ApiOperation("修改")
    public Result updateBody(@RequestBody Orders entity) {
        return service.updateBody(entity);
    }

    @PostMapping("/updateOrdersBody")
    @ApiOperation("修改")
    public Result updateOrdersBody(Long id,String descrition,String startTime) {
        return service.updateOrdersBody(id,descrition,startTime);
    }

    @GetMapping("/delete")
    @ApiOperation("删除")
    public Result delete(Long id) {
        return service.delete(id);
    }

    @ApiOperation(value = "取消订单，orderStatus=1时可取消")
    @GetMapping("/cancel")
    public Result orderCancel(@ApiParam("id") @RequestParam Long id) {
        return service.orderCancel(id);
    }

    @ApiOperation("后台管理去发货")
    @GetMapping("/express")
    public Result express(Long id, String expressName, String expressNumber) {
        return service.express(id, expressName, expressNumber);
    }

    @ApiOperation("后台管理去发货")
    @GetMapping("/updateExpress")
    public Result updateExpress(Long id, String expressName, String expressNumber) {
        return service.updateExpress(id, expressName, expressNumber);
    }


    @ApiOperation("后台管理虚拟去发货")
    @GetMapping("/expressVirtual")
    public Result expressVirtual(Long id) {
        return service.expressVirtual(id);
    }

    @ApiOperation(value = "确认收货，orderStatus=3时收货")
    @GetMapping("/confirm")
    public Result orderConfirm(@ApiParam("id") @RequestParam Long id) {
        return service.orderConfirm(id);
    }

    @ApiOperation(value = "收入金额统计")
    @GetMapping("/income")
    public Result income(@ApiParam("data") @RequestParam String data, @ApiParam("way： 1年 2月 3日") @RequestParam int way,
                         @ApiParam("店铺Id") @RequestParam(required = false) Long storeId) {
        return service.income(data, way, storeId);
    }

    @ApiOperation(value = "订单成交量统计")
    @GetMapping("/statistical")
    public Result statistical(@ApiParam("data") @RequestParam String data,
                              @ApiParam("店铺Id") @RequestParam(required = false) Long storeId) {
        return service.statistical(data, storeId);
    }

    @ApiOperation("检测是否完成支付")
    @GetMapping("/wxPay")
    public Result wxPayWeb(Long ordersId) {
        return service.checkPay(ordersId);
    }

    @ApiOperation("零钱支付")
    @GetMapping("/changePay")
    public Result changePay(String ordersId) {
        return service.changePay(ordersId);
    }

    @ApiOperation("积分支付（已下线）")
    @GetMapping("/jiFenPay")
    public Result jiFenPay(String ordersId) {
        return ResultUtil.error(-1, "积分支付功能已下线");
    }

    @ApiOperation("申请退款")
    @GetMapping("/refund")
    public Result refund(Long ordersId, String refund,Integer refundType,
                         BigDecimal refundMoney,String refundImg,String refundPhone,
                         String refundOrderNum,String refundGoodsStatus,String refundReason) {
        return service.refund(ordersId, refund,refundType,refundMoney,refundImg,refundPhone,refundOrderNum,refundGoodsStatus,refundReason);
    }

    @ApiOperation("后台管理确认退款")
    @GetMapping("/refundMoney")
    public Result refundMoney(Long ordersId,Integer isAdmin) {
        return service.refundMoney(ordersId,isAdmin);
    }

    @ApiOperation("上传单号")
    @PostMapping("/addRefundOrderNum")
    public Result addRefundOrderNum(Long ordersId,String refundOrderNum){
        return service.addRefundOrderNum(ordersId,refundOrderNum);
    }

    @ApiOperation("后台管理拒绝退款")
    @GetMapping("/refusedRefund")
    public Result refusedRefund(Long ordersId, String refusedRefund,Integer user) {
        return service.refusedRefund(ordersId, refusedRefund,user);
    }

    @ApiOperation("后台管理待处理订单")
    @GetMapping("/pendingOrder")
    public Result pendingOrder() {
        return service.pendingOrder();
    }

    @ApiOperation("用户端提醒发货")
    @GetMapping("/remind")
    public Result remind(Long ordersId) {
        return service.remind(ordersId);
    }

    @ApiOperation("后台管理被提醒发货")
    @GetMapping("/remindOrder")
    public Result remindOrder(Long userId) {
        return service.remindOrder();
    }

    @ApiOperation("后台管理 用户付款统计")
    @GetMapping("/payCount")
    public Result payCount(Long userId) {
        return service.payCount(userId);
    }

    @ApiOperation("用户端 订单统计")
    @GetMapping("/count")
    public Result count(Long userId) {
        return service.count(userId);
    }

    @ApiOperation("查快递")
    @GetMapping("/findExpress")
    public Result findExpress(String expressNumber) {
        return service.findExpress(expressNumber);
    }

    @ApiOperation("批量核销订单")
    @GetMapping("/isExpress")
    public Result isExpress(String ids) {
        return service.isExpress(ids);
    }

    @IgnoreSecurity
    @GetMapping("/selectOrdersAnnouncement")
    @ApiOperation("订单公告")
    public Result selectOrdersAnnouncement(){
        return service.selectOrdersAnnouncement();
    }

    @GetMapping("/selectUserStatistics")
    @ApiOperation("用户数据统计")
    public Result selectUserStatistics(Long userId){
        UserInfo userById = userRepository.getUserById(userId);
        int myUserCount = userRepository.selectUserCountByInvitation(userById.getRelationId());
        BigDecimal zhiMoney = ordersRepository.selectZhiMoneyByUserId(userId);
        Map<String,Object> result=new HashMap<>();
        result.put("count",myUserCount);
        result.put("money",zhiMoney);
        return ResultUtil.success(result);
    }



}
