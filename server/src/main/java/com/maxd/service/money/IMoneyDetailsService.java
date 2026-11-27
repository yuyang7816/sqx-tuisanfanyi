package com.maxd.service.money;

import com.maxd.error.Result;
import com.maxd.model.MessageInfo;
import com.maxd.model.MoneyDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IMoneyDetailsService {

    MoneyDetails saveBody(Long userId, Integer type, Integer classify, String title, String content, Double money);

    Page<MoneyDetails> selectMoneyDetailsByUserId(Pageable pageable, Long userId,String classify);

}
