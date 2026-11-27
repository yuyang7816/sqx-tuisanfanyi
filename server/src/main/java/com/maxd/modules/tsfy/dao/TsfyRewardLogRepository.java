package com.maxd.modules.tsfy.dao;

import com.maxd.modules.tsfy.model.TsfyRewardLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TsfyRewardLogRepository extends JpaRepository<TsfyRewardLog, Long>, JpaSpecificationExecutor<TsfyRewardLog> {
    List<TsfyRewardLog> findByCampaignIdAndTypeOrderByRoundNoDesc(Long campaignId, Integer type);
    Optional<TsfyRewardLog> findFirstByCampaignIdAndRoundNoAndType(Long campaignId, Integer roundNo, Integer type);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.userId=:userId and r.type=1")
    BigDecimal sumGrantByUser(@Param("userId") Long userId);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.userId=:userId and r.type=2")
    BigDecimal sumClawbackByUser(@Param("userId") Long userId);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.userId=:userId and r.type=1 and r.createAt like concat(:timePrefix,'%')")
    BigDecimal sumGrantByUserTime(@Param("userId") Long userId, @Param("timePrefix") String timePrefix);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.userId=:userId and r.type=2 and r.createAt like concat(:timePrefix,'%')")
    BigDecimal sumClawbackByUserTime(@Param("userId") Long userId, @Param("timePrefix") String timePrefix);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.userId=:userId and r.type=1 and r.createAt like concat(:monthPrefix,'%')")
    BigDecimal sumGrantByUserMonth(@Param("userId") Long userId, @Param("monthPrefix") String monthPrefix);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.type=:type")
    BigDecimal sumByType(@Param("type") Integer type);

    @Query("select coalesce(sum(r.amount),0) from TsfyRewardLog r where r.type=:type and r.createAt like concat(:timePrefix,'%')")
    BigDecimal sumByTypeAndTime(@Param("type") Integer type, @Param("timePrefix") String timePrefix);

    long countByType(Integer type);
}
