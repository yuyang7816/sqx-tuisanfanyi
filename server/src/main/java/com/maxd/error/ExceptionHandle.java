package com.maxd.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ControllerAdvice
public class ExceptionHandle {

    private final static Logger LOGGER = LoggerFactory.getLogger(ExceptionHandle.class);
    private static Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
    /**
     * 判断错误是否是已定义的已知错误，不是则由未知错误代替，同时记录在log中
     *
     * @param e
     * @return
     */
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public Result exceptionGet(Exception e) {
        if (e instanceof DescribeException) {
            DescribeException MyException = (DescribeException) e;
            return ResultUtil.error(MyException.getCode(), MyException.getMessage());
        }
        if ("用户信息失效,请重新登录".equals(e.getMessage())) {
            return ResultUtil.error(ExceptionEnum.WRONT_TOKEN);
        }
        //判断异常类型是否包含中文 如果包含 则代表是代码中定义的错误 直接返回
        String s = e.getMessage();
        Matcher m = p.matcher(s);
        if(m.find()) {
            return ResultUtil.error(-200,e.getMessage());
        }
        LOGGER.error("【系统异常】", e);
        return ResultUtil.error(ExceptionEnum.UNKNOW_ERROR);
    }
}
