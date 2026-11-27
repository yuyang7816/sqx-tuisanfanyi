package com.maxd.modules.tsfy.controller;

import com.maxd.error.Result;
import com.maxd.modules.tsfy.model.TsfyConfig;
import com.maxd.modules.tsfy.service.TsfyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "推三返一-管理端")
@RequestMapping("/admin/tsfy")
public class AdminTsfyController {

    @Autowired
    private TsfyService tsfyService;

    @GetMapping("/config")
    @ApiOperation("获取配置")
    public Result getConfig() {
        return com.maxd.error.ResultUtil.success(tsfyService.getConfig());
    }

    @PostMapping("/config")
    @ApiOperation("保存配置")
    public Result saveConfig(@RequestBody TsfyConfig config) {
        return tsfyService.saveConfig(config);
    }

    @GetMapping("/campaign/page")
    @ApiOperation("活动单分页")
    public Result campaignPage(Integer page, Integer size, String keyword, String goodsTitle, Integer status) {
        return tsfyService.adminCampaignPage(page, size, keyword, goodsTitle, status);
    }

    @GetMapping("/invite/page")
    @ApiOperation("邀请明细分页")
    public Result invitePage(Integer page, Integer size, Long campaignId, String keyword, Integer status) {
        return tsfyService.adminInvitePage(page, size, campaignId, keyword, status);
    }

    @GetMapping("/reward/page")
    @ApiOperation("返现流水分页")
    public Result rewardPage(Integer page, Integer size, Long campaignId, String keyword, Integer type) {
        return tsfyService.adminRewardPage(page, size, campaignId, keyword, type);
    }

    @GetMapping("/dashboard")
    @ApiOperation("数据中心-推三返一汇总")
    public Result dashboard(String timePrefix) {
        return tsfyService.adminDashboard(timePrefix);
    }

    @PostMapping("/campaign/{id}/reconcile")
    @ApiOperation("活动单对账修复（邀请已退款但返现未追回时执行）")
    public Result reconcile(@PathVariable("id") Long id) {
        return tsfyService.reconcileCampaign(id);
    }
}
