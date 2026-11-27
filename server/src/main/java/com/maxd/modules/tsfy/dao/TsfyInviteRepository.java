package com.maxd.modules.tsfy.dao;

import com.maxd.modules.tsfy.model.TsfyInvite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TsfyInviteRepository extends JpaRepository<TsfyInvite, Long>, JpaSpecificationExecutor<TsfyInvite> {
    Optional<TsfyInvite> findByCampaignIdAndInviteeUserId(Long campaignId, Long inviteeUserId);
    List<TsfyInvite> findByOrderId(Long orderId);
    List<TsfyInvite> findByCampaignIdOrderByIdAsc(Long campaignId);
    List<TsfyInvite> findByCampaignIdAndStatusNotOrderByIdAsc(Long campaignId, Integer status);
    List<TsfyInvite> findByCampaignIdAndCountedOrderByReceiveAtAsc(Long campaignId, Integer counted);
    long countByCampaignIdAndCounted(Long campaignId, Integer counted);
    long countByCampaignId(Long campaignId);
    long countByStatus(Integer status);
    List<TsfyInvite> findByInviteeUserId(Long inviteeUserId);
}
