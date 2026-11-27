package com.maxd.service.selfOrder;

import com.maxd.error.Result;
import com.maxd.model.Orders;
import com.maxd.model.SelfGoodsVirtual;
import com.maxd.utils.excel.ExcelData;

import java.math.BigDecimal;
import java.util.List;

public interface OrdersService {

    Orders findById(Long id);

    Result findAll(Integer page, Integer size, String orderNum, String status, String title,String mobile,Long storeIdm, Integer isExpress,Integer orderType,String startTime,String endTime,String sendWay,String details,String expressNumber);

    ExcelData listExcel(String orderNum, String status, String title, String mobile, Long storeId, Integer isExpress, Integer orderType,String startTime,String endTime,String sendWay,String details,String expressNumber);

    Result findMyList(Integer page, Integer size,Integer orderType, String userId, String status);

    Result findMyRefundList(Integer page, Integer size, String userId);

    Result findOne(Long id);

    Result findOrderNum(String orderNum);

    Result delete(Long id);

    Result saveBody(Orders entity);

    Result saveAll(List<Orders> list);

    Result updateBody(Orders entity);

    Result updateOrdersBody(Long id,String descrition,String startTime);

    Result income(String data, int way, Long storeId);

    Result statistical(String data, Long storeId);

    Result orderCancel(Long id);

    Result express(Long id, String expressName, String expressNumber);

    Result updateExpress(Long id, String expressName, String expressNumber);

    Result expressVirtual(Long id);

    Result orderConfirm(Long id);

    Result checkPay(Long id);

    Orders findByOrderNum(String orderNum);

    List<Orders> findByPayNum(String payNum);

    Result changePay(String id);

    Result refund(Long id, String refund,Integer refundType,
                  BigDecimal refundMoney,String refundImg,String refundPhone,
                  String refundOrderNum,String refundGoodsStatus,String refundReason);

    Result refundMoney(Long id,Integer isAdmin);

    Result addRefundOrderNum(Long ordersId,String refundOrderNum);

    Result refusedRefund(Long ordersId, String refusedRefund,Integer user);

    Result pendingOrder();

    Result remind(Long ordersId);

    Result remindOrder();

    Result payCount(Long userId);

    SelfGoodsVirtual sendExpress(Orders orders);

    Result count(Long userId);

    Result findExpress(String expressNumber);

    Result isExpress(String orderNum);

    void cancel(List<Orders> list);

    Result selectOrdersAnnouncement();

}
