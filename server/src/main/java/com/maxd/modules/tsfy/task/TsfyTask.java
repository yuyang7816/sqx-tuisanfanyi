package com.maxd.modules.tsfy.task;

import com.maxd.modules.tsfy.service.TsfyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TsfyTask {

    @Autowired
    private TsfyService tsfyService;

    /** 每分钟扫描：延迟到期的推三返一待发放返现 */
    @Scheduled(cron = "0 */1 * * * ?")
    public void releasePendingRewards() {
        try {
            tsfyService.releasePendingRewards();
        } catch (Exception e) {
            log.error("tsfy scheduled releasePendingRewards failed", e);
        }
    }
}
