package com.maxd.controller.common;

import com.maxd.adapter.IgnoreSecurity;
import com.maxd.error.Result;
import com.maxd.model.CommonInfo;
import com.maxd.service.common.ICommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(value = "通用配置管理", tags = {"通用配置管理"})
@RequestMapping(value = "/common")
public class CommonController {
    @Autowired
    private ICommonService iCommonService;

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    @ApiOperation("管理平台通用配置详情")
    @ResponseBody
    public Result getCommon(@PathVariable Integer id) {
        return iCommonService.findOne(Long.valueOf(id));
    }

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ApiOperation("管理平台添加通用配置")
    @ResponseBody
    public Result addCommon(@RequestBody CommonInfo app) {

        return iCommonService.saveBody(app);
    }

    @RequestMapping(value = "/delete/{id}", method = RequestMethod.GET)
    @ApiOperation("管理平台删除通用配置")
    public Result deleteCommon(@PathVariable int id) {
        return iCommonService.delete(id);
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    @ApiOperation("管理平台通用配置列表")
    @ResponseBody
    public Result getCommonList() {
        return iCommonService.findAll();
    }

    @RequestMapping(value = "/type/{type}", method = RequestMethod.GET)
    @ApiOperation("用户端根据type获取对象")
    @IgnoreSecurity
    @ResponseBody
    public Result getCommonList(@PathVariable Integer type) {
        return iCommonService.findByType(type);
    }


    @RequestMapping(value = "/type/condition/{condition}", method = RequestMethod.GET)
    @ApiOperation("用户端根据type获取对象")
    @ResponseBody
    public Result findByTypeAndCondition(@PathVariable String condition) {
        return iCommonService.findByTypeAndCondition(condition);
    }


}
