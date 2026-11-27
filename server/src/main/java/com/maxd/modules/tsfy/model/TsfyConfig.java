package com.maxd.modules.tsfy.model;

import lombok.Data;
import javax.persistence.*;
import java.io.Serializable;

@Data
@Entity
@Table(name = "tsfy_config")
public class TsfyConfig implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "enable")
    private Integer enable;
    @Column(name = "need_count")
    private Integer needCount;
    @Column(name = "reward_price_source")
    private String rewardPriceSource;
    @Column(name = "settle_on")
    private String settleOn;
    @Column(name = "clawback_enable")
    private Integer clawbackEnable;
    /** 达标后延迟发放天数，0=立即到账 */
    @Column(name = "reward_delay_days")
    private Integer rewardDelayDays;
    @Column(name = "update_at")
    private String updateAt;
}
