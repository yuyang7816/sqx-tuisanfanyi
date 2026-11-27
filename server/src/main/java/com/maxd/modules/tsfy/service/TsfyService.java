package com.maxd.modules.tsfy.service;

import com.maxd.error.Result;
import com.maxd.model.Orders;
import com.maxd.modules.tsfy.model.TsfyConfig;

public interface TsfyService {
    TsfyConfig getConfig();
    Result saveConfig(TsfyConfig config);

    Result summary(Long userId);
    Result campaignList(Long userId);
    Result byOrder(Long orderId, Long userId);
    Result createCampaign(Long orderId, Long userId);

    Result adminCampaignPage(Integer page, Integer size, String keyword, String goodsTitle, Integer status);
    Result adminInvitePage(Integer page, Integer size, Long campaignId, String keyword, Integer status);
    Result adminRewardPage(Integer page, Integer size, Long campaignId, String keyword, Integer type);
    /** 管理端数据中心：推三返一汇总 */
    Result adminDashboard(String timePrefix);

    /** 支付成功：扫码订单绑定 invite */
    void onOrderPaid(Orders orders);
    /** 确认收货：发起人开单 / 被邀请人计数结算 */
    void onOrderConfirmed(Orders orders);
    /** 退款成功：回滚与追回 */
    void onOrderRefunded(Orders orders);

    /** 管理端：活动单对账修复（邀请人已退款但未追回时） */
    Result reconcileCampaign(Long campaignId);

    /** 定时任务：释放延迟到期的待发放返现 */
    void releasePendingRewards();
}
