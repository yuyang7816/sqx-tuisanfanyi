package com.maxd.service.selfAliPay;

public interface SelfAliPayService {

    //退款
    boolean refund(Long ordersId);
}
