package com.maxd.modules.tsfy.service;

import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.Goods;
import com.maxd.model.MoneyDetails;
import com.maxd.model.Orders;
import com.maxd.model.UserInfo;
import com.maxd.modules.tsfy.dao.TsfyCampaignRepository;
import com.maxd.modules.tsfy.dao.TsfyConfigRepository;
import com.maxd.modules.tsfy.dao.TsfyInviteRepository;
import com.maxd.modules.tsfy.dao.TsfyRewardLogRepository;
import com.maxd.modules.tsfy.model.TsfyCampaign;
import com.maxd.modules.tsfy.model.TsfyConfig;
import com.maxd.modules.tsfy.model.TsfyInvite;
import com.maxd.modules.tsfy.model.TsfyRewardLog;
import com.maxd.respository.money.MoneyDetailsJpaRepository;
import com.maxd.respository.selfGoods.GoodsJpaRepository;
import com.maxd.respository.selfOrder.OrdersJpaRepository;
import com.maxd.respository.userinfo.UserJpaRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class TsfyServiceImpl implements TsfyService {

    @Autowired private TsfyConfigRepository configRepository;
    @Autowired private TsfyCampaignRepository campaignRepository;
    @Autowired private TsfyInviteRepository inviteRepository;
    @Autowired private TsfyRewardLogRepository rewardLogRepository;
    @Autowired private OrdersJpaRepository ordersJpaRepository;
    @Autowired private GoodsJpaRepository goodsJpaRepository;
    @Autowired private UserJpaRepository userJpaRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private MoneyDetailsJpaRepository moneyDetailsJpaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /** 推三返一配置极少变更，内存缓存避免每次请求重复查库 */
    private volatile TsfyConfig cachedConfig;

    @Override
    public TsfyConfig getConfig() {
        TsfyConfig local = cachedConfig;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            if (cachedConfig != null) {
                return cachedConfig;
            }
            cachedConfig = configRepository.findById(1L).orElseGet(() -> {
                TsfyConfig c = new TsfyConfig();
                c.setId(1L);
                c.setEnable(1);
                c.setNeedCount(3);
                c.setRewardPriceSource("goods_price");
                c.setSettleOn("receive");
                c.setClawbackEnable(1);
                c.setRewardDelayDays(0);
                c.setUpdateAt(DateUtil.createTime());
                return configRepository.save(c);
            });
            return cachedConfig;
        }
    }

    @Override
    public Result saveConfig(TsfyConfig config) {
        TsfyConfig db = getConfig();
        if (config.getEnable() != null) db.setEnable(config.getEnable());
        if (config.getNeedCount() != null && config.getNeedCount() > 0) db.setNeedCount(config.getNeedCount());
        if (config.getClawbackEnable() != null) db.setClawbackEnable(config.getClawbackEnable());
        if (config.getRewardDelayDays() != null) db.setRewardDelayDays(Math.max(0, config.getRewardDelayDays()));
        db.setRewardPriceSource("goods_price");
        db.setSettleOn("receive");
        db.setUpdateAt(DateUtil.createTime());
        cachedConfig = configRepository.save(db);
        return ResultUtil.success(cachedConfig);
    }

    private boolean enabled() {
        TsfyConfig c = getConfig();
        return c.getEnable() != null && c.getEnable() == 1;
    }

    private int needCount() {
        Integer n = getConfig().getNeedCount();
        return n == null || n <= 0 ? 3 : n;
    }

    /** 0=达标后立即到账，>0=达标后 N 天到账 */
    private int rewardDelayDays() {
        Integer days = getConfig().getRewardDelayDays();
        return days == null || days < 0 ? 0 : days;
    }

    @Override
    public Result summary(Long userId) {
        if (userId == null) return ResultUtil.error(-1, "userId不能为空");
        BigDecimal grant = rewardLogRepository.sumGrantByUser(userId);
        BigDecimal claw = rewardLogRepository.sumClawbackByUser(userId);
        BigDecimal total = nz(grant).subtract(nz(claw)).setScale(2, RoundingMode.HALF_UP);
        String year = new SimpleDateFormat("yyyy").format(new Date());
        String month = new SimpleDateFormat("yyyy-MM").format(new Date());
        String day = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        BigDecimal yearMoney = nz(rewardLogRepository.sumGrantByUserTime(userId, year))
                .subtract(nz(rewardLogRepository.sumClawbackByUserTime(userId, year)))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthMoney = nz(rewardLogRepository.sumGrantByUserTime(userId, month))
                .subtract(nz(rewardLogRepository.sumClawbackByUserTime(userId, month)))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal dayMoney = nz(rewardLogRepository.sumGrantByUserTime(userId, day))
                .subtract(nz(rewardLogRepository.sumClawbackByUserTime(userId, day)))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthGrant = rewardLogRepository.sumGrantByUserMonth(userId, month);
        List<TsfyCampaign> campaigns = campaignRepository.findByPromoterUserIdOrderByIdDesc(userId);
        long inviteCount = 0;
        BigDecimal monthEstimate = nz(monthGrant);
        for (TsfyCampaign c : campaigns) {
            inviteCount += inviteRepository.countByCampaignId(c.getId());
            // 未返现且进行中：按进度估  progress/need * 单件价（每个活动最多返一次）
            if (c.getStatus() != null && c.getStatus() == 0
                    && nzInt(c.getCompletedRounds()) < 1
                    && c.getProgressCount() != null && c.getProgressCount() > 0
                    && c.getGoodsPrice() != null) {
                BigDecimal part = c.getGoodsPrice()
                        .multiply(BigDecimal.valueOf(c.getProgressCount()))
                        .divide(BigDecimal.valueOf(needCount()), 2, RoundingMode.HALF_UP);
                monthEstimate = monthEstimate.add(part);
            } else if (c.getStatus() != null && c.getStatus() == 0
                    && nzInt(c.getCompletedRounds()) < 1
                    && StringUtils.isNotEmpty(c.getRewardPendingAt())
                    && c.getGoodsPrice() != null) {
                // 已达标待发放：计入预估（尚未到账）
                monthEstimate = monthEstimate.add(c.getGoodsPrice());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("totalIncome", total.toPlainString());
        map.put("money", total.doubleValue());
        map.put("yearMoney", yearMoney.doubleValue());
        map.put("monthMoney", monthMoney.doubleValue());
        map.put("dayMoney", dayMoney.doubleValue());
        map.put("monthIncome", monthEstimate.setScale(2, RoundingMode.HALF_UP).toPlainString());
        map.put("inviteCount", inviteCount);
        return ResultUtil.success(map);
    }

    @Override
    public Result campaignList(Long userId) {
        if (userId == null) return ResultUtil.error(-1, "userId不能为空");
        List<TsfyCampaign> list = campaignRepository.findByPromoterUserIdOrderByIdDesc(userId);
        List<Map<String, Object>> cards = new ArrayList<>();
        for (TsfyCampaign c : list) {
            Map<String, Object> card = new HashMap<>();
            card.put("campaignId", c.getId());
            card.put("productTitle", c.getTitle());
            card.put("productPrice", c.getGoodsPrice());
            card.put("productImage", c.getImg());
            card.put("progressCount", c.getProgressCount());
            card.put("completedRounds", c.getCompletedRounds());
            card.put("needCount", needCount());
            card.put("status", c.getStatus());
            card.put("totalRewardAmount", c.getTotalRewardAmount());
            card.put("rewardPendingAt", c.getRewardPendingAt());
            card.put("rewardReleaseAt", buildRewardReleaseAt(c));
            card.put("rewardStatusText", buildRewardStatusText(c));
            List<TsfyInvite> invites = inviteRepository.findByCampaignIdOrderByIdAsc(c.getId());
            List<Map<String, Object>> records = new ArrayList<>();
            for (TsfyInvite inv : invites) {
                Map<String, Object> r = new HashMap<>();
                UserInfo u = userJpaRepository.findById(inv.getInviteeUserId()).orElse(null);
                r.put("name", u != null && StringUtils.isNotEmpty(u.getNickName()) ? u.getNickName() : ("用户" + inv.getInviteeUserId()));
                r.put("avatar", u != null ? u.getImage_url() : "");
                r.put("time", inv.getReceiveAt() != null ? inv.getReceiveAt() : inv.getCreateAt());
                r.put("status", inviteStatusText(inv));
                r.put("subStatus", inv.getCounted() != null && inv.getCounted() == 1 ? "已计入进度" : "");
                records.add(r);
            }
            card.put("records", records);
            cards.add(card);
        }
        return ResultUtil.success(cards);
    }

    private String inviteStatusText(TsfyInvite inv) {
        if (inv.getStatus() == null) return "未知";
        if (inv.getStatus() == 1) return "待收货";
        if (inv.getStatus() == 2) return "已收货";
        if (inv.getStatus() == 3) return "已退款";
        return "未知";
    }

    @Override
    public Result byOrder(Long orderId, Long userId) {
        if (orderId == null) return ResultUtil.error(-1, "orderId不能为空");
        Orders order = ordersJpaRepository.findById(orderId).orElse(null);
        if (order == null) return ResultUtil.error(-1, "订单不存在");
        if (userId != null && !order.getUserId().equals(userId)) {
            return ResultUtil.error(-1, "无权查看");
        }
        TsfyConfig config = getConfig();
        boolean enable = config.getEnable() != null && config.getEnable() == 1;
        int need = config.getNeedCount() == null || config.getNeedCount() <= 0 ? 3 : config.getNeedCount();

        Map<String, Object> map = new HashMap<>();
        Goods goods = goodsJpaRepository.findById(order.getGoodsId()).orElse(null);
        boolean goodsOk = goods != null && goods.getIsTsfy() != null && goods.getIsTsfy() == 1;
        boolean received = order.getStatus() != null && (order.getStatus() == 4 || order.getStatus() == 10);
        map.put("enable", enable);
        map.put("goodsJoin", goodsOk);
        map.put("canPromote", enable && goodsOk && received);
        map.put("needCount", need);
        Optional<TsfyCampaign> opt = campaignRepository.findBySourceOrderId(orderId);
        if (opt.isPresent()) {
            TsfyCampaign c = opt.get();
            map.put("campaignId", c.getId());
            map.put("progressCount", c.getProgressCount());
            map.put("completedRounds", c.getCompletedRounds());
            map.put("goodsPrice", c.getGoodsPrice());
            map.put("status", c.getStatus());
            map.put("slots", buildCampaignSlots(c, need));
        } else {
            map.put("campaignId", null);
            map.put("progressCount", 0);
            map.put("completedRounds", 0);
            map.put("slots", Collections.emptyList());
        }
        return ResultUtil.success(map);
    }

    /** 构建唯一一轮槽位（每个活动只返一次，不进入下一轮） */
    private List<Map<String, Object>> buildCampaignSlots(TsfyCampaign c, int need) {
        List<TsfyInvite> active = inviteRepository.findByCampaignIdAndStatusNotOrderByIdAsc(c.getId(), 3);
        int end = Math.min(need, active.size());
        Set<Long> userIds = new HashSet<>();
        for (int i = 0; i < end; i++) {
            userIds.add(active.get(i).getInviteeUserId());
        }
        Map<Long, UserInfo> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            for (UserInfo u : userJpaRepository.findAllById(userIds)) {
                userMap.put(u.getId(), u);
            }
        }
        List<Map<String, Object>> slots = new ArrayList<>();
        for (int i = 0; i < need; i++) {
            Map<String, Object> slot = new HashMap<>();
            if (i < active.size()) {
                TsfyInvite inv = active.get(i);
                UserInfo u = userMap.get(inv.getInviteeUserId());
                boolean inviteReceived = inv.getCounted() != null && inv.getCounted() == 1;
                String name = u != null && StringUtils.isNotEmpty(u.getNickName())
                        ? u.getNickName() : ("用户" + inv.getInviteeUserId());
                slot.put("filled", true);
                slot.put("received", inviteReceived);
                slot.put("name", name);
                slot.put("avatar", u != null ? u.getImage_url() : "");
                slot.put("status", inviteStatusText(inv));
            } else {
                slot.put("filled", false);
                slot.put("received", false);
            }
            slots.add(slot);
        }
        return slots;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createCampaign(Long orderId, Long userId) {
        if (!enabled()) return ResultUtil.error(-1, "推三返一未开启");
        Orders order = ordersJpaRepository.findById(orderId).orElse(null);
        if (order == null) return ResultUtil.error(-1, "订单不存在");
        if (userId != null && !order.getUserId().equals(userId)) {
            return ResultUtil.error(-1, "无权操作");
        }
        TsfyCampaign c = createCampaignInternal(order);
        if (c == null) return ResultUtil.error(-1, "当前订单不可发起推三返一");
        return ResultUtil.success(c);
    }

    private TsfyCampaign createCampaignInternal(Orders order) {
        if (order == null || order.getStatus() == null) return null;
        if (!(order.getStatus() == 4 || order.getStatus() == 10)) return null;
        if (!enabled()) return null;
        Goods goods = goodsJpaRepository.findById(order.getGoodsId()).orElse(null);
        if (goods == null || goods.getIsTsfy() == null || goods.getIsTsfy() != 1) return null;
        Optional<TsfyCampaign> exist = campaignRepository.findBySourceOrderId(order.getId());
        if (exist.isPresent()) return exist.get();
        TsfyCampaign c = new TsfyCampaign();
        c.setPromoterUserId(order.getUserId());
        c.setSourceOrderId(order.getId());
        c.setGoodsId(order.getGoodsId());
        c.setTitle(order.getTitle());
        c.setImg(order.getImg());
        // 返现锁定商品基础价（非 SKU/订单价），与购买件数无关
        BigDecimal goodsPrice = goods.getPrice() == null ? BigDecimal.ZERO : goods.getPrice();
        c.setGoodsPrice(goodsPrice);
        c.setProgressCount(0);
        c.setCompletedRounds(0);
        c.setTotalRewardAmount(BigDecimal.ZERO);
        c.setStatus(0);
        c.setCreateAt(DateUtil.createTime());
        return campaignRepository.save(c);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderPaid(Orders orders) {
        try {
            if (orders == null || orders.getTsfyCampaignId() == null) return;
            if (!enabled()) return;
            // 发起人自己不能绑自己的活动单
            Optional<TsfyCampaign> opt = campaignRepository.findById(orders.getTsfyCampaignId());
            if (!opt.isPresent()) return;
            TsfyCampaign campaign = opt.get();
            if (campaign.getStatus() != null && campaign.getStatus() == 1) return;
            // 已返过一次则不再计入新邀请
            if (nzInt(campaign.getCompletedRounds()) >= 1) return;
            if (!Objects.equals(campaign.getGoodsId(), orders.getGoodsId())) {
                log.warn("tsfy goods mismatch campaign={} order={}", campaign.getId(), orders.getId());
                return;
            }
            if (Objects.equals(campaign.getPromoterUserId(), orders.getUserId())) return;
            Optional<TsfyInvite> exist = inviteRepository.findByCampaignIdAndInviteeUserId(campaign.getId(), orders.getUserId());
            if (exist.isPresent()) {
                // 同一活动同一人只计一次：保留首笔
                return;
            }
            TsfyInvite invite = new TsfyInvite();
            invite.setCampaignId(campaign.getId());
            invite.setInviteeUserId(orders.getUserId());
            invite.setOrderId(orders.getId());
            invite.setStatus(1);
            invite.setCounted(0);
            invite.setBindFrom("scan");
            invite.setCreateAt(DateUtil.createTime());
            inviteRepository.save(invite);
        } catch (Exception e) {
            log.error("tsfy onOrderPaid error orderId=" + (orders == null ? null : orders.getId()), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderConfirmed(Orders orders) {
        try {
            if (orders == null) return;
            if (!enabled()) return;
            // 1) 发起人源单：允许开活动单
            Goods goods = goodsJpaRepository.findById(orders.getGoodsId()).orElse(null);
            if (goods != null && goods.getIsTsfy() != null && goods.getIsTsfy() == 1) {
                createCampaignInternal(orders);
            }
            // 2) 被邀请人订单确认收货
            TsfyInvite invite = resolveInviteByOrder(orders);
            if (invite == null) return;
            if (invite.getStatus() != null && invite.getStatus() == 3) return;
            if (invite.getCounted() != null && invite.getCounted() == 1) return;
            invite.setStatus(2);
            invite.setCounted(1);
            invite.setReceiveAt(DateUtil.createTime());
            inviteRepository.saveAndFlush(invite);
            syncCampaignProgress(invite.getCampaignId());
        } catch (Exception e) {
            log.error("tsfy onOrderConfirmed error orderId=" + (orders == null ? null : orders.getId()), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderRefunded(Orders orders) {
        if (orders == null || orders.getId() == null) return;
        try {
            TsfyConfig config = getConfig();
            // 源单退款：关闭该用户自己的活动并追回
            // 注意：被邀请人确认收货后也会为自己开活动单，同一订单可能同时是
            // 「别人活动的邀请单」+「自己活动的源单」，两处都必须处理，不能提前 return
            Optional<TsfyCampaign> bySource = campaignRepository.findBySourceOrderId(orders.getId());
            if (bySource.isPresent()) {
                closeAndClawbackAll(bySource.get(), config);
            }
            // 邀请单退款：作废邀请并按进度追回（发起人侧返现）
            TsfyInvite invite = resolveInviteByOrder(orders);
            if (invite == null) {
                log.warn("tsfy onOrderRefunded: invite not found, orderId={}, userId={}, campaignId={}",
                        orders.getId(), orders.getUserId(), orders.getTsfyCampaignId());
                reconcileByRefundedOrder(orders);
                return;
            }
            invalidateInviteAndSync(invite);
        } catch (Exception e) {
            // 不向上抛：避免阻断商家退款主流程；依赖日志排查，可再次触发退款回调修复
            log.error("tsfy onOrderRefunded error orderId=" + orders.getId(), e);
        }
    }

    /** 作废邀请并重算进度/追回（幂等，可重复调用） */
    private void invalidateInviteAndSync(TsfyInvite invite) {
        if (invite == null || invite.getCampaignId() == null) return;
        boolean changed = false;
        if (invite.getStatus() == null || invite.getStatus() != 3) {
            invite.setStatus(3);
            changed = true;
        }
        if (invite.getCounted() == null || invite.getCounted() != 0) {
            invite.setCounted(0);
            changed = true;
        }
        if (changed) {
            inviteRepository.saveAndFlush(invite);
        } else {
            inviteRepository.flush();
        }
        syncCampaignProgress(invite.getCampaignId());
    }

    /** 邀请记录缺失时，按已退款订单反查活动并做对账修复 */
    private void reconcileByRefundedOrder(Orders orders) {
        Set<Long> campaignIds = new LinkedHashSet<>();
        List<TsfyInvite> byOrder = inviteRepository.findByOrderId(orders.getId());
        if (byOrder != null) {
            for (TsfyInvite inv : byOrder) {
                if (inv.getCampaignId() != null) campaignIds.add(inv.getCampaignId());
            }
        }
        if (orders.getUserId() != null) {
            List<TsfyInvite> byUser = inviteRepository.findByInviteeUserId(orders.getUserId());
            for (TsfyInvite inv : byUser) {
                if (inv.getOrderId() != null && inv.getOrderId().equals(orders.getId())) {
                    if (inv.getCampaignId() != null) campaignIds.add(inv.getCampaignId());
                    continue;
                }
                if (inv.getOrderId() == null && orders.getGoodsId() != null && inv.getCampaignId() != null) {
                    TsfyCampaign camp = campaignRepository.findById(inv.getCampaignId()).orElse(null);
                    if (camp != null && orders.getGoodsId().equals(camp.getGoodsId())) {
                        campaignIds.add(inv.getCampaignId());
                    }
                }
            }
        }
        if (orders.getTsfyCampaignId() != null) {
            campaignIds.add(orders.getTsfyCampaignId());
        }
        for (Long campaignId : campaignIds) {
            reconcileCampaignInternal(campaignId);
        }
    }

    /** 按订单定位邀请记录：orderId → 活动单+用户 → 被邀请人+同商品活动 */
    private TsfyInvite resolveInviteByOrder(Orders orders) {
        if (orders == null || orders.getId() == null) return null;
        List<TsfyInvite> byOrder = inviteRepository.findByOrderId(orders.getId());
        if (byOrder != null && !byOrder.isEmpty()) {
            return byOrder.get(0);
        }
        if (orders.getTsfyCampaignId() != null && orders.getUserId() != null) {
            Optional<TsfyInvite> byCampaign = inviteRepository.findByCampaignIdAndInviteeUserId(
                    orders.getTsfyCampaignId(), orders.getUserId());
            if (byCampaign.isPresent()) return byCampaign.get();
        }
        if (orders.getUserId() == null) return null;
        List<TsfyInvite> byUser = inviteRepository.findByInviteeUserId(orders.getUserId());
        for (TsfyInvite inv : byUser) {
            if (orders.getId().equals(inv.getOrderId())) return inv;
        }
        if (orders.getGoodsId() != null) {
            for (TsfyInvite inv : byUser) {
                if (inv.getCampaignId() == null) continue;
                TsfyCampaign camp = campaignRepository.findById(inv.getCampaignId()).orElse(null);
                if (camp != null && orders.getGoodsId().equals(camp.getGoodsId())
                        && (inv.getStatus() == null || inv.getStatus() != 3)) {
                    return inv;
                }
            }
        }
        return null;
    }

    /** 每个活动单最多返现 1 次（满 need 人返单件价，多邀不多返） */
    private static final int MAX_REWARD_ROUNDS = 1;

    private void syncCampaignProgress(Long campaignId) {
        TsfyCampaign campaign = campaignRepository.findById(campaignId).orElse(null);
        if (campaign == null) return;
        if (campaign.getStatus() != null && campaign.getStatus() == 1
                && nzInt(campaign.getCompletedRounds()) <= 0
                && StringUtils.isEmpty(campaign.getRewardPendingAt())) {
            return;
        }
        int need = needCount();
        long counted = inviteRepository.countByCampaignIdAndCounted(campaignId, 1);
        int current = nzInt(campaign.getCompletedRounds());
        int delayDays = rewardDelayDays();
        int expectedRounds;
        if (counted < need) {
            // 未达标：取消待发放，若已到账则追回
            expectedRounds = 0;
            campaign.setRewardPendingAt(null);
        } else if (current >= MAX_REWARD_ROUNDS) {
            expectedRounds = current;
            campaign.setRewardPendingAt(null);
        } else if (delayDays <= 0) {
            // 立即发放
            expectedRounds = MAX_REWARD_ROUNDS;
            campaign.setRewardPendingAt(null);
        } else {
            // 延迟发放：达标后先进入待发放，到期再入账
            expectedRounds = 0;
            if (StringUtils.isEmpty(campaign.getRewardPendingAt())) {
                campaign.setRewardPendingAt(resolveRewardPendingAt(campaignId, need));
            }
        }
        int progress = counted >= need ? need : (int) counted;
        while (nzInt(campaign.getCompletedRounds()) < expectedRounds) {
            grantRound(campaign, need);
            campaign = campaignRepository.findById(campaignId).orElse(campaign);
            if (nzInt(campaign.getCompletedRounds()) < expectedRounds
                    && nzInt(campaign.getCompletedRounds()) >= MAX_REWARD_ROUNDS) {
                expectedRounds = nzInt(campaign.getCompletedRounds());
                break;
            }
        }
        TsfyConfig config = getConfig();
        boolean clawbackOn = config.getClawbackEnable() == null || config.getClawbackEnable() == 1;
        while (nzInt(campaign.getCompletedRounds()) > expectedRounds) {
            if (clawbackOn) {
                clawbackLastRound(campaign);
                campaign = campaignRepository.findById(campaignId).orElse(campaign);
            } else {
                log.warn("tsfy clawback disabled, skip wallet clawback campaignId={} completedRounds={} expected={}",
                        campaignId, campaign.getCompletedRounds(), expectedRounds);
                break;
            }
        }
        if (counted >= need && delayDays > 0 && nzInt(campaign.getCompletedRounds()) < MAX_REWARD_ROUNDS) {
            campaignRepository.save(campaign);
            tryReleasePendingReward(campaignRepository.findById(campaignId).orElse(campaign));
            campaign = campaignRepository.findById(campaignId).orElse(campaign);
        }
        campaign.setProgressCount(progress);
        campaignRepository.save(campaign);
    }

    /** 达标时刻：第 need 位被邀请人确认收货时间 */
    private String resolveRewardPendingAt(Long campaignId, int need) {
        List<TsfyInvite> counted = inviteRepository.findByCampaignIdAndCountedOrderByReceiveAtAsc(campaignId, 1);
        if (counted.size() < need) return DateUtil.createTime();
        TsfyInvite last = counted.get(need - 1);
        if (StringUtils.isNotEmpty(last.getReceiveAt())) return last.getReceiveAt();
        if (StringUtils.isNotEmpty(last.getCreateAt())) return last.getCreateAt();
        return DateUtil.createTime();
    }

    private String buildRewardReleaseAt(TsfyCampaign campaign) {
        if (campaign == null || StringUtils.isEmpty(campaign.getRewardPendingAt())) return null;
        int delayDays = rewardDelayDays();
        if (delayDays <= 0) return campaign.getRewardPendingAt();
        return DateUtil.addDays(campaign.getRewardPendingAt(), delayDays);
    }

    private String buildRewardStatusText(TsfyCampaign campaign) {
        if (campaign == null) return "";
        if (nzInt(campaign.getCompletedRounds()) >= MAX_REWARD_ROUNDS) {
            return "已返现";
        }
        if (StringUtils.isNotEmpty(campaign.getRewardPendingAt())) {
            String releaseAt = buildRewardReleaseAt(campaign);
            if (releaseAt != null && !isTimeReached(releaseAt)) {
                return "待发放（" + releaseAt + " 到账）";
            }
            return "待发放";
        }
        if (campaign.getProgressCount() != null && campaign.getProgressCount() >= needCount()) {
            return rewardDelayDays() > 0 ? "达标待发放" : "达标待返现";
        }
        return "进行中";
    }

    private boolean isTimeReached(String timeStr) {
        if (StringUtils.isBlank(timeStr)) return false;
        try {
            SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return !sf.parse(timeStr.trim()).after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /** 延迟到期且仍达标则发放到余额 */
    private void tryReleasePendingReward(TsfyCampaign campaign) {
        if (campaign == null || campaign.getId() == null) return;
        if (StringUtils.isEmpty(campaign.getRewardPendingAt())) return;
        if (nzInt(campaign.getCompletedRounds()) >= MAX_REWARD_ROUNDS) {
            campaign.setRewardPendingAt(null);
            campaignRepository.save(campaign);
            return;
        }
        int delayDays = rewardDelayDays();
        if (delayDays <= 0) return;
        String releaseAt = DateUtil.addDays(campaign.getRewardPendingAt(), delayDays);
        if (releaseAt == null || !isTimeReached(releaseAt)) return;

        int need = needCount();
        long counted = inviteRepository.countByCampaignIdAndCounted(campaign.getId(), 1);
        if (counted < need) {
            campaign.setRewardPendingAt(null);
            campaignRepository.save(campaign);
            return;
        }
        grantRound(campaign, need);
        campaign = campaignRepository.findById(campaign.getId()).orElse(campaign);
        campaign.setRewardPendingAt(null);
        campaignRepository.save(campaign);
        log.info("tsfy delayed reward released campaignId={} userId={}", campaign.getId(), campaign.getPromoterUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releasePendingRewards() {
        if (!enabled()) return;
        if (rewardDelayDays() <= 0) return;
        List<TsfyCampaign> pending = campaignRepository
                .findByStatusAndCompletedRoundsAndRewardPendingAtIsNotNull(0, 0);
        for (TsfyCampaign campaign : pending) {
            try {
                tryReleasePendingReward(campaign);
            } catch (Exception e) {
                log.error("tsfy releasePendingRewards failed campaignId=" + campaign.getId(), e);
            }
        }
    }

    private void grantRound(TsfyCampaign campaign, int need) {
        if (nzInt(campaign.getCompletedRounds()) >= MAX_REWARD_ROUNDS) {
            return;
        }
        int nextRound = nzInt(campaign.getCompletedRounds()) + 1;
        List<TsfyInvite> counted = inviteRepository.findByCampaignIdAndCountedOrderByReceiveAtAsc(campaign.getId(), 1);
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < need && i < counted.size(); i++) {
            ids.add(String.valueOf(counted.get(i).getId()));
        }
        // 固定返单件单价，不按购买件数累加
        BigDecimal amount = campaign.getGoodsPrice() == null ? BigDecimal.ZERO : campaign.getGoodsPrice();
        Long walletId = creditWallet(campaign.getPromoterUserId(), amount, "推三返一返现",
                "活动单" + campaign.getId() + "返现（仅一次）");
        TsfyRewardLog logEntity = new TsfyRewardLog();
        logEntity.setCampaignId(campaign.getId());
        logEntity.setRoundNo(nextRound);
        logEntity.setUserId(campaign.getPromoterUserId());
        logEntity.setAmount(amount);
        logEntity.setType(1);
        logEntity.setWalletDetailId(walletId);
        logEntity.setRelatedInviteIds(String.join(",", ids));
        logEntity.setCreateAt(DateUtil.createTime());
        rewardLogRepository.save(logEntity);
        campaign.setCompletedRounds(nextRound);
        campaign.setTotalRewardAmount(nz(campaign.getTotalRewardAmount()).add(amount));
        campaign.setRewardPendingAt(null);
        campaignRepository.save(campaign);
    }

    private void clawbackLastRound(TsfyCampaign campaign) {
        int round = nzInt(campaign.getCompletedRounds());
        if (round <= 0) return;
        TsfyRewardLog grant = findGrantLog(campaign.getId(), round);
        if (grant == null) {
            grant = findAnyUnclawedGrant(campaign.getId());
        }
        if (grant == null) {
            log.warn("tsfy clawback: grant log missing campaignId={} round={}", campaign.getId(), round);
            campaign.setCompletedRounds(round - 1);
            campaignRepository.save(campaign);
            return;
        }
        int grantRound = grant.getRoundNo() != null ? grant.getRoundNo() : round;
        TsfyRewardLog alreadyClawed = findClawbackLog(campaign.getId(), grantRound);
        if (alreadyClawed == null) {
            debitWallet(campaign.getPromoterUserId(), grant.getAmount(), "推三返一返现追回",
                    "活动单" + campaign.getId() + "邀请人退款追回");
            TsfyRewardLog claw = new TsfyRewardLog();
            claw.setCampaignId(campaign.getId());
            claw.setRoundNo(grantRound);
            claw.setUserId(campaign.getPromoterUserId());
            claw.setAmount(grant.getAmount());
            claw.setType(2);
            claw.setRelatedInviteIds(grant.getRelatedInviteIds());
            claw.setCreateAt(DateUtil.createTime());
            rewardLogRepository.save(claw);
            campaign.setTotalRewardAmount(nz(campaign.getTotalRewardAmount()).subtract(grant.getAmount()).max(BigDecimal.ZERO));
            log.info("tsfy clawback ok campaignId={} round={} amount={} userId={}",
                    campaign.getId(), grantRound, grant.getAmount(), campaign.getPromoterUserId());
        }
        campaign.setCompletedRounds(round - 1);
        campaignRepository.save(campaign);
    }

    private TsfyRewardLog findGrantLog(Long campaignId, int roundNo) {
        Optional<TsfyRewardLog> opt = rewardLogRepository.findFirstByCampaignIdAndRoundNoAndType(campaignId, roundNo, 1);
        if (opt.isPresent()) return opt.get();
        // 兜底：按活动发放流水匹配轮次
        List<TsfyRewardLog> grants = rewardLogRepository.findByCampaignIdAndTypeOrderByRoundNoDesc(campaignId, 1);
        for (TsfyRewardLog g : grants) {
            if (g.getRoundNo() != null && g.getRoundNo() == roundNo) return g;
        }
        return null;
    }

    /** 查找尚未追回的最近一笔发放流水（兼容历史轮次号不一致） */
    private TsfyRewardLog findAnyUnclawedGrant(Long campaignId) {
        List<TsfyRewardLog> grants = rewardLogRepository.findByCampaignIdAndTypeOrderByRoundNoDesc(campaignId, 1);
        for (TsfyRewardLog g : grants) {
            int roundNo = g.getRoundNo() != null ? g.getRoundNo() : 0;
            if (findClawbackLog(campaignId, roundNo) == null) {
                return g;
            }
        }
        return null;
    }

    private TsfyRewardLog findClawbackLog(Long campaignId, int roundNo) {
        Optional<TsfyRewardLog> opt = rewardLogRepository.findFirstByCampaignIdAndRoundNoAndType(campaignId, roundNo, 2);
        return opt.orElse(null);
    }

    private void closeAndClawbackAll(TsfyCampaign campaign, TsfyConfig config) {
        if (campaign.getStatus() != null && campaign.getStatus() == 1) return;
        boolean clawbackOn = config.getClawbackEnable() == null || config.getClawbackEnable() == 1;
        if (clawbackOn) {
            while (nzInt(campaign.getCompletedRounds()) > 0) {
                clawbackLastRound(campaign);
                campaign = campaignRepository.findById(campaign.getId()).orElse(campaign);
            }
        }
        // 作废未完成 invite 计数
        List<TsfyInvite> invites = inviteRepository.findByCampaignIdOrderByIdAsc(campaign.getId());
        for (TsfyInvite inv : invites) {
            if (inv.getCounted() != null && inv.getCounted() == 1) {
                inv.setCounted(0);
                inviteRepository.save(inv);
            }
        }
        campaign.setProgressCount(0);
        campaign.setRewardPendingAt(null);
        campaign.setStatus(1);
        campaign.setCloseAt(DateUtil.createTime());
        campaignRepository.save(campaign);
    }

    private Long creditWallet(Long userId, BigDecimal amount, String title, String content) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return null;
        userRepository.updateJiFenAdd(amount.toPlainString(), userId);
        // 若有欠款先冲抵展示字段（余额已加全额；欠款减少）
        UserInfo user = userJpaRepository.findById(userId).orElse(null);
        if (user != null && user.getClawbackDebt() != null && user.getClawbackDebt().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal debt = user.getClawbackDebt();
            BigDecimal pay = amount.min(debt);
            user.setClawbackDebt(debt.subtract(pay));
            userJpaRepository.save(user);
        }
        MoneyDetails md = new MoneyDetails();
        md.setUserId(userId);
        md.setType(1);
        md.setClassify(5); // 与收益明细 classify=5 对齐（原分销佣金分类）
        md.setTitle(title);
        md.setContent(content);
        md.setMoney(amount.doubleValue());
        md.setCreateTime(DateUtil.createTime());
        moneyDetailsJpaRepository.save(md);
        return md.getId();
    }

    private void debitWallet(Long userId, BigDecimal amount, String title, String content) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return;
        UserInfo user = userJpaRepository.findById(userId).orElse(null);
        if (user != null) {
            try {
                entityManager.refresh(user);
            } catch (Exception ignore) {}
        }
        BigDecimal balance = BigDecimal.ZERO;
        if (user != null && StringUtils.isNotEmpty(user.getJifen())) {
            try {
                balance = new BigDecimal(user.getJifen().trim());
            } catch (Exception ignore) {
                balance = BigDecimal.ZERO;
            }
        }
        BigDecimal deduct = amount.min(balance.max(BigDecimal.ZERO));
        BigDecimal remain = amount.subtract(deduct);
        if (deduct.compareTo(BigDecimal.ZERO) > 0) {
            userRepository.updateJiFenDelete(deduct.toPlainString(), userId);
            MoneyDetails md = new MoneyDetails();
            md.setUserId(userId);
            md.setType(2);
            md.setClassify(5);
            md.setTitle(title);
            md.setContent(content);
            md.setMoney(deduct.doubleValue());
            md.setCreateTime(DateUtil.createTime());
            moneyDetailsJpaRepository.save(md);
        }
        if (remain.compareTo(BigDecimal.ZERO) > 0) {
            if (user == null) {
                user = userJpaRepository.findById(userId).orElse(null);
            }
            if (user != null) {
                BigDecimal debt = user.getClawbackDebt() == null ? BigDecimal.ZERO : user.getClawbackDebt();
                user.setClawbackDebt(debt.add(remain));
                userJpaRepository.save(user);
                log.warn("tsfy clawback debt userId={} remain={} totalDebt={}",
                        userId, remain, user.getClawbackDebt());
            }
        }
    }

    /**
     * 对账修复：把已退款订单对应的邀请作废，并按当前有效人数追回/补发。
     * 用于历史「邀请人已退款但返现未追回」的数据修复。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result reconcileCampaign(Long campaignId) {
        if (campaignId == null) return ResultUtil.error(-1, "campaignId不能为空");
        TsfyCampaign campaign = campaignRepository.findById(campaignId).orElse(null);
        if (campaign == null) return ResultUtil.error(-1, "活动单不存在");
        int beforeRounds = nzInt(campaign.getCompletedRounds());
        BigDecimal beforeAmount = nz(campaign.getTotalRewardAmount());
        int invalidated = reconcileCampaignInternal(campaignId);
        campaign = campaignRepository.findById(campaignId).orElse(campaign);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("campaignId", campaignId);
        map.put("invalidatedInvites", invalidated);
        map.put("completedRoundsBefore", beforeRounds);
        map.put("completedRoundsAfter", campaign.getCompletedRounds());
        map.put("totalRewardBefore", beforeAmount);
        map.put("totalRewardAfter", campaign.getTotalRewardAmount());
        map.put("progressCount", campaign.getProgressCount());
        return ResultUtil.success(map);
    }

    /** 扫描活动内已退款订单，作废邀请并重算进度/追回 */
    private int reconcileCampaignInternal(Long campaignId) {
        List<TsfyInvite> invites = inviteRepository.findByCampaignIdOrderByIdAsc(campaignId);
        int invalidated = 0;
        for (TsfyInvite inv : invites) {
            if (inv.getOrderId() == null) continue;
            Orders order = ordersJpaRepository.findById(inv.getOrderId()).orElse(null);
            if (order == null) continue;
            // 7已退款
            if (order.getStatus() != null && order.getStatus() == 7) {
                boolean changed = false;
                if (inv.getStatus() == null || inv.getStatus() != 3) {
                    inv.setStatus(3);
                    changed = true;
                }
                if (inv.getCounted() == null || inv.getCounted() != 0) {
                    inv.setCounted(0);
                    changed = true;
                }
                if (changed) {
                    inviteRepository.save(inv);
                    invalidated++;
                }
            }
        }
        inviteRepository.flush();
        syncCampaignProgress(campaignId);
        return invalidated;
    }

    @Override
    public Result adminCampaignPage(Integer page, Integer size, String keyword, String goodsTitle, Integer status) {
        int p = page == null ? 0 : page;
        int s = size == null ? 10 : size;
        List<Long> userIds = resolveUserIdsByKeyword(keyword);
        if (userIds != null && userIds.isEmpty()) {
            return ResultUtil.success(emptyPage(p, s));
        }
        String goodsKw = StringUtils.isBlank(goodsTitle) ? null : goodsTitle.trim();
        Specification<TsfyCampaign> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (userIds != null) list.add(root.get("promoterUserId").in(userIds));
            if (goodsKw != null) list.add(cb.like(root.get("title"), "%" + goodsKw + "%"));
            if (status != null) list.add(cb.equal(root.get("status"), status));
            return cb.and(list.toArray(new Predicate[0]));
        };
        Page<TsfyCampaign> data = campaignRepository.findAll(spec, PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id")));
        List<Map<String, Object>> content = new ArrayList<>();
        for (TsfyCampaign c : data.getContent()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("promoterUserId", c.getPromoterUserId());
            fillUserFields(m, c.getPromoterUserId(), "promoter");
            m.put("sourceOrderId", c.getSourceOrderId());
            m.put("goodsId", c.getGoodsId());
            m.put("title", c.getTitle());
            m.put("img", c.getImg());
            m.put("goodsPrice", c.getGoodsPrice());
            m.put("progressCount", c.getProgressCount());
            m.put("completedRounds", c.getCompletedRounds());
            m.put("totalRewardAmount", c.getTotalRewardAmount());
            m.put("status", c.getStatus());
            m.put("createAt", c.getCreateAt());
            m.put("closeAt", c.getCloseAt());
            m.put("rewardPendingAt", c.getRewardPendingAt());
            m.put("rewardReleaseAt", buildRewardReleaseAt(c));
            m.put("rewardStatusText", buildRewardStatusText(c));
            content.add(m);
        }
        return ResultUtil.success(toPageMap(data, content));
    }

    @Override
    public Result adminInvitePage(Integer page, Integer size, Long campaignId, String keyword, Integer status) {
        int p = page == null ? 0 : page;
        int s = size == null ? 10 : size;
        List<Long> userIds = resolveUserIdsByKeyword(keyword);
        if (userIds != null && userIds.isEmpty()) {
            return ResultUtil.success(emptyPage(p, s));
        }
        Specification<TsfyInvite> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (campaignId != null) list.add(cb.equal(root.get("campaignId"), campaignId));
            if (userIds != null) list.add(root.get("inviteeUserId").in(userIds));
            if (status != null) list.add(cb.equal(root.get("status"), status));
            return cb.and(list.toArray(new Predicate[0]));
        };
        Page<TsfyInvite> data = inviteRepository.findAll(spec, PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id")));
        List<Map<String, Object>> content = new ArrayList<>();
        for (TsfyInvite inv : data.getContent()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", inv.getId());
            m.put("campaignId", inv.getCampaignId());
            m.put("inviteeUserId", inv.getInviteeUserId());
            fillUserFields(m, inv.getInviteeUserId(), "invitee");
            m.put("orderId", inv.getOrderId());
            m.put("status", inv.getStatus());
            m.put("counted", inv.getCounted());
            m.put("bindFrom", inv.getBindFrom());
            m.put("createAt", inv.getCreateAt());
            m.put("receiveAt", inv.getReceiveAt());
            content.add(m);
        }
        return ResultUtil.success(toPageMap(data, content));
    }

    @Override
    public Result adminRewardPage(Integer page, Integer size, Long campaignId, String keyword, Integer type) {
        int p = page == null ? 0 : page;
        int s = size == null ? 10 : size;
        List<Long> userIds = resolveUserIdsByKeyword(keyword);
        if (userIds != null && userIds.isEmpty()) {
            return ResultUtil.success(emptyPage(p, s));
        }
        Specification<TsfyRewardLog> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (campaignId != null) list.add(cb.equal(root.get("campaignId"), campaignId));
            if (userIds != null) list.add(root.get("userId").in(userIds));
            if (type != null) list.add(cb.equal(root.get("type"), type));
            return cb.and(list.toArray(new Predicate[0]));
        };
        Page<TsfyRewardLog> data = rewardLogRepository.findAll(spec, PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id")));
        List<Map<String, Object>> content = new ArrayList<>();
        for (TsfyRewardLog logEntity : data.getContent()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", logEntity.getId());
            m.put("campaignId", logEntity.getCampaignId());
            m.put("roundNo", logEntity.getRoundNo());
            m.put("userId", logEntity.getUserId());
            fillUserFields(m, logEntity.getUserId(), "user");
            m.put("amount", logEntity.getAmount());
            m.put("type", logEntity.getType());
            m.put("walletDetailId", logEntity.getWalletDetailId());
            m.put("relatedInviteIds", logEntity.getRelatedInviteIds());
            m.put("createAt", logEntity.getCreateAt());
            content.add(m);
        }
        return ResultUtil.success(toPageMap(data, content));
    }

    @Override
    public Result adminDashboard(String timePrefix) {
        String tp = StringUtils.isBlank(timePrefix) ? null : timePrefix.trim();
        long campaignTotal = campaignRepository.count();
        long campaignActive = campaignRepository.countByStatus(0);
        long campaignClosed = campaignRepository.countByStatus(1);
        long inviteTotal = inviteRepository.count();
        long invitePending = inviteRepository.countByStatus(1);
        long inviteReceived = inviteRepository.countByStatus(2);
        long inviteRefunded = inviteRepository.countByStatus(3);
        BigDecimal grantAll = nz(rewardLogRepository.sumByType(1));
        BigDecimal clawAll = nz(rewardLogRepository.sumByType(2));
        BigDecimal grantPeriod = tp == null ? grantAll : nz(rewardLogRepository.sumByTypeAndTime(1, tp));
        BigDecimal clawPeriod = tp == null ? clawAll : nz(rewardLogRepository.sumByTypeAndTime(2, tp));
        long goodsTsfy = goodsJpaRepository.countByIsTsfy(1);
        Long rounds = campaignRepository.sumCompletedRounds();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("campaignTotal", campaignTotal);
        map.put("campaignActive", campaignActive);
        map.put("campaignClosed", campaignClosed);
        map.put("inviteTotal", inviteTotal);
        map.put("invitePending", invitePending);
        map.put("inviteReceived", inviteReceived);
        map.put("inviteRefunded", inviteRefunded);
        map.put("grantTotal", grantAll.setScale(2, RoundingMode.HALF_UP));
        map.put("clawbackTotal", clawAll.setScale(2, RoundingMode.HALF_UP));
        map.put("netTotal", grantAll.subtract(clawAll).setScale(2, RoundingMode.HALF_UP));
        map.put("grantPeriod", grantPeriod.setScale(2, RoundingMode.HALF_UP));
        map.put("clawbackPeriod", clawPeriod.setScale(2, RoundingMode.HALF_UP));
        map.put("netPeriod", grantPeriod.subtract(clawPeriod).setScale(2, RoundingMode.HALF_UP));
        map.put("goodsTsfyCount", goodsTsfy);
        map.put("completedRoundsTotal", rounds == null ? 0 : rounds);
        map.put("grantCount", rewardLogRepository.countByType(1));
        map.put("clawbackCount", rewardLogRepository.countByType(2));
        return ResultUtil.success(map);
    }

    /** keyword 为空返回 null（不筛选）；有值则查昵称/手机号/姓名/精确ID */
    private List<Long> resolveUserIdsByKeyword(String keyword) {
        if (StringUtils.isBlank(keyword)) return null;
        String kw = keyword.trim();
        Specification<UserInfo> spec = (root, query, cb) -> {
            List<Predicate> ors = new ArrayList<>();
            String like = "%" + kw + "%";
            ors.add(cb.like(root.get("nickName"), like));
            ors.add(cb.like(root.get("phone"), like));
            ors.add(cb.like(root.get("name"), like));
            if (kw.matches("^\\d+$")) {
                try {
                    ors.add(cb.equal(root.get("id"), Long.parseLong(kw)));
                } catch (Exception ignore) {}
            }
            return cb.or(ors.toArray(new Predicate[0]));
        };
        List<UserInfo> users = userJpaRepository.findAll(spec);
        List<Long> ids = new ArrayList<>();
        for (UserInfo u : users) {
            ids.add(u.getId());
        }
        return ids;
    }

    private void fillUserFields(Map<String, Object> m, Long userId, String prefix) {
        UserInfo u = userId == null ? null : userJpaRepository.findById(userId).orElse(null);
        String nick = displayUserName(u, userId);
        m.put(prefix + "NickName", nick);
        m.put(prefix + "Phone", u != null ? u.getPhone() : "");
        m.put("nickName", nick); // 通用字段，前端可直接用
    }

    private String displayUserName(UserInfo u, Long userId) {
        if (u == null) return userId == null ? "-" : ("用户" + userId);
        if (StringUtils.isNotEmpty(u.getNickName())) return u.getNickName();
        if (StringUtils.isNotEmpty(u.getName())) return u.getName();
        if (StringUtils.isNotEmpty(u.getPhone())) return u.getPhone();
        return "用户" + u.getId();
    }

    private Map<String, Object> emptyPage(int page, int size) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("content", Collections.emptyList());
        map.put("totalElements", 0);
        map.put("totalPages", 0);
        map.put("number", page);
        map.put("size", size);
        return map;
    }

    private Map<String, Object> toPageMap(Page<?> data, List<Map<String, Object>> content) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("content", content);
        map.put("totalElements", data.getTotalElements());
        map.put("totalPages", data.getTotalPages());
        map.put("number", data.getNumber());
        map.put("size", data.getSize());
        return map;
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
    private int nzInt(Integer v) { return v == null ? 0 : v; }
}
