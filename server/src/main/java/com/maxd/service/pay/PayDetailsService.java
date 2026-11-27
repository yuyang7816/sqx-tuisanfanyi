package com.maxd.service.pay;

import com.maxd.model.PayDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Map;

public interface PayDetailsService {


    PayDetails saveBody(PayDetails payDetails);

    PayDetails selectByOrderId(String orderId);

    PayDetails selectById(Long id);

    int updateState(Long id, Integer state, Date time);

    Page<Map<String,Object>> selectPayDetails(Pageable pageable, String phone, String startTime, String endTime);

}
