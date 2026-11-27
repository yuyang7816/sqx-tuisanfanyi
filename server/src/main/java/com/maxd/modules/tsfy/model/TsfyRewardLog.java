package com.maxd.modules.tsfy.model;

import lombok.Data;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "tsfy_reward_log")
public class TsfyRewardLog implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "campaign_id")
    private Long campaignId;
    @Column(name = "round_no")
    private Integer roundNo;
    @Column(name = "user_id")
    private Long userId;
    @Column(columnDefinition = "decimal(18,2)")
    private BigDecimal amount;
    /** 1发放 2追回 */
    @Column
    private Integer type;
    @Column(name = "wallet_detail_id")
    private Long walletDetailId;
    @Column(name = "related_invite_ids")
    private String relatedInviteIds;
    @Column(name = "create_at")
    private String createAt;
}
