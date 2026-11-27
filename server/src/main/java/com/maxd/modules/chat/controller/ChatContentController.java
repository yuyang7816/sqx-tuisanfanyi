package com.maxd.modules.chat.controller;

import com.maxd.adapter.IgnoreSecurity;
import com.maxd.error.Result;
import com.maxd.modules.chat.entity.ChatContent;
import com.maxd.modules.chat.service.ChatContentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(value="聊天会话内容",tags={"聊天会话内容"})
@RequestMapping(value = "/chatContent")
public class ChatContentController {
    @Autowired
    private ChatContentService service;


    @IgnoreSecurity
    @GetMapping("/list")
    @ApiOperation("用户端聊天内容列表")
    public Result findAll(Long chatId) {
        return service.findAll(chatId);
    }

    @IgnoreSecurity
    @GetMapping("/storeList")
    @ApiOperation("商户端聊天内容列表")
    public Result storeList(Long chatId) {
        return service.storeList(chatId);
    }

    @IgnoreSecurity
    @GetMapping("/find")
    @ApiOperation("查询")
    public Result findOne(Long id) {
        return service.findOne(id);
    }

    @IgnoreSecurity
    @PostMapping("/save")
    @ApiOperation("发送消息")
    public Result saveBody(@RequestBody ChatContent entity) {
        return service.saveBody(entity);
    }

    @IgnoreSecurity
    @PostMapping("/update")
    @ApiOperation("修改")
    public Result updateBody(@RequestBody ChatContent entity) {
        return service.updateBody(entity);
    }

    @GetMapping("/delete")
    @ApiOperation("删除聊天会话内容")
    public Result delete(String ids) {
        return service.delete(ids);
    }

}
