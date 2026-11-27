package com.maxd.service.userMoney;

import com.maxd.model.UserMoney;


public interface UserMoneyService {

    UserMoney selectByUserId(Long userId);

    Integer save(UserMoney userMoney);

    Integer updateMoney(int type,Long userId,Double money);

}
