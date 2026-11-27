package com.maxd.controller.selfAddress;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.maxd.adapter.IgnoreSecurity;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.Address;
import com.maxd.model.CommonInfo;
import com.maxd.respository.common.CommonRepository;
import com.maxd.service.selfAddress.AddressService;
import com.maxd.utils.HttpClientUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@Api(value="自营商城我的地址",tags={"自营商城我的地址管理"})
@RequestMapping(value = "/address")
public class AddressController {
    @Autowired
    private AddressService service;
    @Autowired
    private CommonRepository commonRepository;

    @GetMapping("/list")
    @ApiOperation("列表")
    public Result findAll(Integer page, Integer size) {
        return service.findAll(page, size);
    }

    @GetMapping("/find")
    @ApiOperation("查询")
    public Result findOne(Long id) {
        return service.findOne(id);
    }

    @PostMapping("/save")
    @ApiOperation("添加")
    public Result saveBody(@RequestBody Address entity) {
        return service.saveBody(entity);
    }

    @PostMapping("/update")
    @ApiOperation("修改")
    public Result updateBody(@RequestBody Address entity) {
        return service.updateBody(entity);
    }


    @GetMapping("/delete")
    @ApiOperation("删除")
    public Result delete(Long id) {
        return service.delete(id);
    }

    @GetMapping("/findByUserId")
    @ApiOperation("用户端我的收货列表")
    public Result findByUserId(Long userId) {
        return service.findByUserId(userId);
    }

    @GetMapping("/findDefaultByUserId")
    @ApiOperation("用户端获取用户默认地址")
    public Result findDefaultByUserId(Long userId) {
        return service.findDefaultByUserId(userId);
    }

    @GetMapping("/selectCity")
    @ApiOperation("根据经纬度获取城市")
    public Result selectCity(String lat, String lng) {
        CommonInfo one = commonRepository.findOne(217);
        String url = "https://apis.map.qq.com/ws/geocoder/v1/";
        Map<String, String> maps = new HashMap<>();
        maps.put("location", lat + "," + lng);
        maps.put("key", one.getValue());
        String data = HttpClientUtil.doGet(url, maps);
        JSONObject jsonObject = JSON.parseObject(data);
        String status = jsonObject.getString("status");
        if ("0".equals(status)) {
            JSONObject result = jsonObject.getJSONObject("result");
            return ResultUtil.success(result);
        } else {
            log.error("转换失败！！！原因:" + jsonObject.getString("message"));
        }
        return ResultUtil.error(-200,"获取定位失败！");
    }


}
