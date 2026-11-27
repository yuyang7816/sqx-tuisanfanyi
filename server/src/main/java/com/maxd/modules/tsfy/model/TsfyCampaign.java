package com.maxd.modules.tsfy.model;

import lombok.Data;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "tsfy_campaign", indexes = {
        @Index(name = "idx_tsfy_campaign_source_order", columnList = "source_order_id"),
        @Index(name = "idx_tsfy_campaign_promoter", columnList = "promoter_user_id")
})
public class TsfyCampaign implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "promoter_user_id")
    private Long promoterUserId;
    @Column(name = "source_order_id")
    private Long sourceOrderId;
    @Column(name = "goods_id")
    private Long goodsId;
    @Column
    private String title;
    @Column
    private String img;
    @Column(name = "goods_price", columnDefinition = "decimal(18,2)")
    private BigDecimal goodsPrice;
    @Column(name = "progress_count")
    private Integer progressCount;
    @Column(name = "completed_rounds")
    private Integer completedRounds;
    @Column(name = "total_reward_amount", columnDefinition = "decimal(18,2)")
    private BigDecimal totalRewardAmount;
    /** 0进行中 1已关闭 */
    @Column
    private Integer status;
    @Column(name = "create_at")
    private String createAt;
    @Column(name = "close_at")
    private String closeAt;
    /** 达标时间（延迟发放模式下作为计日起点） */
    @Column(name = "reward_pending_at")
    private String rewardPendingAt;
}
