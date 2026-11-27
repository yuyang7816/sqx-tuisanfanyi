package com.maxd.service.selfCoupon;

import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.SelfCoupon;
import com.maxd.model.SelfCouponIssue;
import com.maxd.model.SelfCouponUser;
import com.maxd.respository.selfCoupon.SelfCouponIssueJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponJpaRepository;
import com.maxd.respository.selfCoupon.SelfCouponUserJpaRepository;
import com.maxd.utils.DateUtil;
import com.maxd.utils.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

@Service
public class SelfCouponUserServiceImpl implements SelfCouponUserService {
    @Autowired
    private SelfCouponUserJpaRepository jpaRepository;
    @Autowired
    private SelfCouponIssueJpaRepository couponIssueJpaRepository;
    @Autowired
    private SelfCouponJpaRepository couponJpaRepository;

    @Override
    public Result findAll(Integer page, Integer size, String couponName) {
        Pageable pageable = PageRequest.of(page, size);
        Specification<SelfCouponUser> queryCondition = new Specification<SelfCouponUser>() {
            @Override
            public Predicate toPredicate(Root<SelfCouponUser> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(couponName)) {
                    predicateList.add(criteriaBuilder.equal(root.get("couponName"), couponName));
                }
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        Page<SelfCouponUser> all = jpaRepository.findAll(queryCondition, pageable);
        List<SelfCouponUser> list = all.getContent();
        for (SelfCouponUser s : list) {
            String failureTime = s.getFailureTime();
            if (DateUtils.checkTime(failureTime)){
                s.setStatus(3); //设置为已过期
            }
        }
        jpaRepository.saveAll(list);
        return ResultUtil.success(all);
    }

    /**
     * 用户优惠券列表
     */
    @Override
    public Result userList(Integer page, Integer size, Long userId, String goodsId, Integer type) {
        Pageable pageable = PageRequest.of(page, size,Sort.by(new Sort.Order(Sort.Direction.DESC, "createTime")));
        Specification<SelfCouponUser> queryCondition = new Specification<SelfCouponUser>() {
            @Override
            public Predicate toPredicate(Root<SelfCouponUser> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("userId"), userId));
                if (StringUtils.isNotEmpty(goodsId)) {
                    predicateList.add(criteriaBuilder.like(root.get("goodsIds"), "%"+goodsId+"%"));
                }
                if (type != 0) {
                    predicateList.add(criteriaBuilder.equal(root.get("type"), type));
                }
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //未使用
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        Page<SelfCouponUser> all = jpaRepository.findAll(queryCondition, pageable);
        List<SelfCouponUser> list = all.getContent();
        //用户优惠券可用性
        if (list.size() > 0){
            List<SelfCouponUser> updateList = new ArrayList<>();
            for (SelfCouponUser s : list) {
                String failureTime = s.getFailureTime();
                if (DateUtils.checkTime(failureTime)){
                    s.setStatus(3); //设置为已过期
                    updateList.add(s); //添加到要修改的列表
                }
                SelfCoupon coupon=new SelfCoupon();
                coupon.setCouponName(s.getCouponName());
                coupon.setGoodsImages(s.getGoodsImages());
                coupon.setLessMoney(s.getLessMoney());
                coupon.setMinMoney(s.getMinMoney());
                s.setCoupon(coupon);

            }
            jpaRepository.saveAll(updateList);
        }
        return ResultUtil.success(all);
    }

    /**
     * 用户优惠券使用列表
     */
    @Override
    public Result useList(Long userId, String goodsId) {
        Specification<SelfCouponUser> queryCondition = new Specification<SelfCouponUser>() {
            @Override
            public Predicate toPredicate(Root<SelfCouponUser> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("userId"), userId));
                if (StringUtils.isNotEmpty(goodsId)) {
                    predicateList.add(criteriaBuilder.like(root.get("goodsIds"), "%"+goodsId+"%"));
                }
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //未使用
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        List<SelfCouponUser> list = jpaRepository.findAll(queryCondition);
        List<SelfCouponUser> type1List = jpaRepository.findAllByUSerIdAndType1(userId); //通用券列表
        list.addAll(type1List);
        //用户优惠券可用性
        if (list.size() > 0){
            List<SelfCouponUser> updateList = new ArrayList<>();
            for (SelfCouponUser s : list) {
                String failureTime = s.getFailureTime();
                if (DateUtils.checkTime(failureTime)){
                    s.setStatus(3); //设置为已过期
                    updateList.add(s); //添加到要修改的列表
                    list.remove(s); //移除本条数据
                }
                /*for (SelfCoupon c : couponList) {
                    if (c.getCouponId().equals(s.getCouponId())){
                        s.setCoupon(c);
                    }
                }*/
                SelfCoupon coupon=new SelfCoupon();
                coupon.setCouponName(s.getCouponName());
                coupon.setGoodsImages(s.getGoodsImages());
                coupon.setLessMoney(s.getLessMoney());
                coupon.setMinMoney(s.getMinMoney());
                s.setCoupon(coupon);
            }
            jpaRepository.saveAll(updateList);
        }
        return ResultUtil.success(list);
    }

    /**
     * 领取优惠券
     * @param entity
     * @return
     */
    @Override
    public Result saveBody(SelfCouponUser entity) {
        SelfCouponIssue couponIssue = couponIssueJpaRepository.findById(entity.getCouponIssueId()).orElse(null);
        if (couponIssue.getRemainNumber() < 1){
            return ResultUtil.error(-1, "优惠券领取完了");
        }
        String time = DateUtil.createTime();
        entity.setCreateTime(time); //创建时间
        entity.setStatus(1); //状态（1未使用 2已使用 3已过期）
        //失效时间
        SelfCoupon coupon = couponJpaRepository.findById(entity.getCouponId()).orElse(null);
        Integer days = coupon.getValidDay();
        entity.setFailureTime(DateUtil.addDays(time, days));
        entity.setGoodsIds(coupon.getGoodsIds()); //商品id
        entity.setGoodsImages(coupon.getGoodsImages());
        entity.setCouponName(coupon.getCouponName());
        entity.setLessMoney(coupon.getLessMoney());
        entity.setMinMoney(coupon.getMinMoney());
        //优惠券剩余数量-1
        couponIssue.setRemainNumber(couponIssue.getRemainNumber()-1);
        return ResultUtil.success(jpaRepository.save(entity));
    }


    @Override
    public Result updateBody(SelfCouponUser entity) {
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

    @Scheduled(cron = "0 */1 * * * ?")
    public void updateEndCoupon(){
        jpaRepository.updateEndCoupon();
    }


}
