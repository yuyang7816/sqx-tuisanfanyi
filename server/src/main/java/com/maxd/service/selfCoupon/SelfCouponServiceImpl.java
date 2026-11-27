package com.maxd.service.selfCoupon;

import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.SelfCoupon;
import com.maxd.model.SelfCouponUser;
import com.maxd.model.UserInfo;
import com.maxd.respository.selfCoupon.SelfCouponIssueJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponUserJpaRepository;
import com.maxd.respository.userinfo.UserRepository;
import com.maxd.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SelfCouponServiceImpl implements SelfCouponService {
    @Autowired
    private SelfCouponJpaRepository jpaRepository;
    @Autowired
    private SelfCouponIssueJpaRepository selfCouponIssueJpaRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SelfCouponUserJpaRepository selfCouponUserJpaRepository;

    @Override
    public Result findAll(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(new Sort.Order(Sort.Direction.DESC, "sort")));
        return ResultUtil.success(jpaRepository.findAll(pageable));
    }


    @Override
    public Result saveBody(SelfCoupon entity) {
        entity.setCreateTime(DateUtil.createTime());
        return ResultUtil.success(jpaRepository.save(entity));
    }

    @Override
    public Result updateBody(SelfCoupon entity) {
        return ResultUtil.success(jpaRepository.save(entity));
    }

    @Override
    public Result findOne(Long id) {
        return ResultUtil.success(jpaRepository.findById(id).orElse(null));
    }

    @Override
    public Result delete(Long id) {
        jpaRepository.deleteById(id);
        return ResultUtil.success();
    }

    @Override
    public Result sendUserCoupon(String userIds,String couponIds,Integer type) {
        if(type==1){
            for(String sCouponId:couponIds.split(",")){
                Long couponId=Long.parseLong(sCouponId);
                SelfCoupon selfCoupon = jpaRepository.findById(couponId).orElse(null);
                for(String sUserId:userIds.split(",")){
                    Long userId=Long.parseLong(sUserId);
                    SelfCouponUser selfCouponUser=new SelfCouponUser();
                    selfCouponUser.setStatus(1);
                    String time = DateUtil.createTime();
                    selfCouponUser.setCreateTime(time);
                    Integer days = selfCoupon.getValidDay();
                    selfCouponUser.setFailureTime(DateUtil.addDays(time, days));
                    selfCouponUser.setCouponId(selfCoupon.getCouponId());
                    selfCouponUser.setCouponName(selfCoupon.getCouponName());
                    selfCouponUser.setLessMoney(selfCoupon.getLessMoney());
                    selfCouponUser.setMinMoney(selfCoupon.getMinMoney());
                    UserInfo userEntity = userRepository.getUserById(userId);
                    selfCouponUser.setNickName(userEntity.getNickName());
                    selfCouponUser.setType(selfCoupon.getType());
                    selfCouponUser.setUserId(userId);
                    selfCouponUserJpaRepository.save(selfCouponUser);
                }
            }
        }else{
            send(couponIds);
        }
        return ResultUtil.success();
    }

    @Async
    public void send(String couponIds){
        List<UserInfo> list = userRepository.selectUserList();
        for(UserInfo user:list){
            Long userId=user.getId();
            for(String sCouponId:couponIds.split(",")){
                Long couponId=Long.parseLong(sCouponId);
                SelfCoupon selfCoupon = jpaRepository.findById(couponId).orElse(null);
                SelfCouponUser selfCouponUser=new SelfCouponUser();
                selfCouponUser.setStatus(1);
                String time = DateUtil.createTime();
                selfCouponUser.setCreateTime(time);
                Integer days = selfCoupon.getValidDay();
                selfCouponUser.setFailureTime(DateUtil.addDays(time, days));
                selfCouponUser.setCouponId(selfCoupon.getCouponId());
                selfCouponUser.setCouponName(selfCoupon.getCouponName());
                selfCouponUser.setLessMoney(selfCoupon.getLessMoney());
                selfCouponUser.setMinMoney(selfCoupon.getMinMoney());
                UserInfo userEntity = userRepository.getUserById(userId);
                selfCouponUser.setNickName(userEntity.getNickName());
                selfCouponUser.setType(selfCoupon.getType());
                selfCouponUser.setUserId(userId);
                selfCouponUserJpaRepository.save(selfCouponUser);
            }
        }
    }




}
