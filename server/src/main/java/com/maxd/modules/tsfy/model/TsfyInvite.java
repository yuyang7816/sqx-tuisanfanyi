package com.maxd.modules.tsfy.model;

import lombok.Data;
import javax.persistence.*;
import java.io.Serializable;

@Data
@Entity
@Table(name = "tsfy_invite", indexes = {
        @Index(name = "idx_tsfy_invite_campaign", columnList = "campaign_id"),
        @Index(name = "idx_tsfy_invite_order", columnList = "order_id")
})
public class TsfyInvite implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "campaign_id")
    private Long campaignId;
    @Column(name = "invitee_user_id")
    private Long inviteeUserId;
    @Column(name = "order_id")
    private Long orderId;
    /** 1待收货 2已收货 3已退款作废 */
    @Column
    private Integer status;
    @Column
    private Integer counted;
    @Column(name = "bind_from")
    private String bindFrom;
    @Column(name = "create_at")
    private String createAt;
    @Column(name = "receive_at")
    private String receiveAt;
}
