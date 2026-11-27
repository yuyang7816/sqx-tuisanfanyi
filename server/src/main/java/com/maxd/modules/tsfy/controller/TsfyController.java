package com.maxd.modules.tsfy.controller;

import com.maxd.error.Result;
import com.maxd.modules.tsfy.service.TsfyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "推三返一-用户端")
@RequestMapping("/tsfy")
public class TsfyController {

    @Autowired
    private TsfyService tsfyService;

    @GetMapping("/summary")
    @ApiOperation("收益汇总")
    public Result summary(@RequestParam Long userId) {
        return tsfyService.summary(userId);
    }

    @GetMapping("/campaign/list")
    @ApiOperation("我的活动单列表")
    public Result campaignList(@RequestParam Long userId) {
        return tsfyService.campaignList(userId);
    }

    @GetMapping("/campaign/byOrder")
    @ApiOperation("订单详情推广信息")
    public Result byOrder(@RequestParam Long orderId, @RequestParam(required = false) Long userId) {
        return tsfyService.byOrder(orderId, userId);
    }

    @PostMapping("/campaign/create")
    @ApiOperation("创建活动单（幂等）")
    public Result create(@RequestParam Long orderId, @RequestParam Long userId) {
        return tsfyService.createCampaign(orderId, userId);
    }
}
