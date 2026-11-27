package com.maxd.modules.apply.service;

import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.*;
import com.maxd.modules.apply.dao.ApplyRepository;
import com.maxd.modules.apply.entity.Apply;
import com.maxd.respository.userinfo.UserJpaRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.ReentrantReadWriteLock;


@Service
@Slf4j
public class ApplyServiceImpl implements ApplyService {

    @Autowired
    private ApplyRepository applyRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserJpaRepository userJpaRepository;

    @Override
    public Result selectApplyList(Integer page,Integer size,String applyName,String applyPhone,Integer status){
        //根据时间排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(new Sort.Order(Sort.Direction.DESC, "createTime")));
        // 构造自定义查询条件
        Specification<Apply> queryCondition = new Specification<Apply>() {
            @Override
            public Predicate toPredicate(Root<Apply> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(applyName)) {
                    predicateList.add(criteriaBuilder.like(root.get("applyName"), "%"+applyName+"%"));
                }
                if (StringUtils.isNotEmpty(applyPhone)) {
                    predicateList.add(criteriaBuilder.like(root.get("applyPhone"), "%"+applyPhone+"%"));
                }
                if(status!=null && status!=0){
                    predicateList.add(criteriaBuilder.equal(root.get("status"), status));
                }
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        return ResultUtil.success(applyRepository.findAll(queryCondition, pageable));
    }

    @Override
    public Result saveApply(Apply apply){
        apply.setStatus(1);
        apply.setCreateTime(DateUtil.createTime());
        applyRepository.save(apply);
        return ResultUtil.success();
    }

    @Override
    public Result deleteApply(Long applyId){
        applyRepository.deleteById(applyId);
        return ResultUtil.success();
    }

    @Override
    public Result auditApply(Long applyId,Integer status){
        Apply apply = applyRepository.findById(applyId).orElse(null);
        apply.setStatus(status);
        if(status==1){
            UserInfo userById = userRepository.getUserById(apply.getUserId());
            userById.setIsAgency(1);
            userJpaRepository.save(userById);
        }
        applyRepository.save(apply);
        return ResultUtil.success();
    }



}
