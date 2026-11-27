package com.maxd.modules.tsfy.dao;

import com.maxd.modules.tsfy.model.TsfyCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TsfyCampaignRepository extends JpaRepository<TsfyCampaign, Long>, JpaSpecificationExecutor<TsfyCampaign> {
    Optional<TsfyCampaign> findBySourceOrderId(Long sourceOrderId);
    List<TsfyCampaign> findByPromoterUserIdOrderByIdDesc(Long promoterUserId);
    Page<TsfyCampaign> findByPromoterUserId(Long promoterUserId, Pageable pageable);
    long countByStatus(Integer status);

    List<TsfyCampaign> findByStatusAndCompletedRoundsAndRewardPendingAtIsNotNull(Integer status, Integer completedRounds);

    @Query("select coalesce(sum(c.completedRounds),0) from TsfyCampaign c")
    Long sumCompletedRounds();
}
