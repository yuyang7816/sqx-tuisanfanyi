package com.maxd.service.userMoney;

import com.maxd.model.UserMoneyDetails;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface UserMoneyDetailsService {

    List<UserMoneyDetails> selectUserMoneyDetailsList(Long userId, Pageable pageable);

    Integer save(UserMoneyDetails userMoneyDetails);


}
