package com.maxd.respository.money;

import com.maxd.model.MoneyDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;


public interface MoneyDetailsRepository extends Repository<MoneyDetails, Long> {


    @Query(value = "select * from money_details where user_id=:userId and if(:classify!='',classify=:classify,1=1) ",
            countQuery = "select count(*) from money_details where user_id=:userId and if(:classify!='',classify=:classify,1=1) ",
            nativeQuery = true)
    Page<MoneyDetails> selectMoneyDetailsByUserId(Pageable pageable,@Param("userId") Long userId,@Param("classify") String classify);

    @Query(value = "select ifnull(sum(money),0.00) from money_details where if(:userId!='',user_id=:userId,1=1) and classify=5",nativeQuery = true)
    Double selectInvitationSumMoney(String userId);

    @Query(value = "select ifnull(sum(money),0.00) from money_details where user_id=:userId and by_user_id=:byUserId and classify=5",nativeQuery = true)
    Double selectInvitationSumMoneyByUserId(Long userId,Long byUserId);

}