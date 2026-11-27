package com.maxd.modules.apply.service;


import com.maxd.error.Result;
import com.maxd.modules.apply.entity.Apply;

public interface ApplyService {

    Result selectApplyList(Integer page,Integer size,String applyName,String applyPhone,Integer status);

    Result saveApply(Apply apply);

    Result deleteApply(Long applyId);

    Result auditApply(Long applyId,Integer status);

}
