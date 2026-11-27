package com.maxd.service.selfCart;

import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.Goods;
import com.maxd.model.SelfCart;
import com.maxd.model.SelfGoodsBrand;
import com.maxd.model.SelfGoodsSku;
import com.maxd.respository.selfCart.SelfCartJpaRepository;
import com.maxd.respository.selfGoods.GoodsJpaRepository;
import com.maxd.respository.selfGoodsBrand.SelfGoodsBrandJpaRepository;
import com.maxd.respository.selfGoodsSku.SelfGoodsSkuJpaRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SelfCartServiceImpl implements SlefCartService {
    @Autowired
    private SelfCartJpaRepository jpaRepository;
    @Autowired
    private GoodsJpaRepository goodsJpaRepository;
    @Autowired
    private SelfGoodsSkuJpaRepository skuJpaRepository;
    @Autowired
    private SelfGoodsBrandJpaRepository brandJpaRepository;

    @Override
    public Result findAll(Integer page, Integer size, Long userId) {
        //按照时间排序
        Pageable pageable = PageRequest.of(page, size);
        //构造自定义查询条件
        Specification<SelfCart> queryCondition = new Specification<SelfCart>() {
            @Override
            public Predicate toPredicate(Root<SelfCart> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (userId != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("userId"), userId));
                }
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        Page<SelfCart> all = jpaRepository.findAll(queryCondition, pageable);
        List<SelfCart> content = all.getContent();
        if (content.isEmpty()) {
            return ResultUtil.success(all);
        }
        Set<Long> goodsIds = new HashSet<>();
        Set<Long> skuIds = new HashSet<>();
        for (SelfCart cart : content) {
            if (cart.getGoodsId() != null) {
                goodsIds.add(cart.getGoodsId());
            }
            if (cart.getSkuId() != null) {
                skuIds.add(cart.getSkuId());
            }
        }
        Map<Long, Goods> goodsMap = new HashMap<>();
        if (!goodsIds.isEmpty()) {
            for (Goods goods : goodsJpaRepository.findAllById(goodsIds)) {
                goodsMap.put(goods.getId(), goods);
            }
        }
        Map<Long, SelfGoodsSku> skuMap = new HashMap<>();
        if (!skuIds.isEmpty()) {
            for (SelfGoodsSku sku : skuJpaRepository.findAllById(skuIds)) {
                skuMap.put(sku.getId(), sku);
            }
        }
        for (SelfCart s : content) {
            if (s.getGoodsId() != null) {
                s.setGoods(goodsMap.get(s.getGoodsId()));
            }
            if (s.getSkuId() != null) {
                s.setSku(skuMap.get(s.getSkuId()));
            }
            // 无 sku 时，sku 发生变化，商品状态为 3
            if (s.getSku() == null && s.getGoods() != null) {
                s.getGoods().setStatus(3); // sku 不存在
            }
        }
        return ResultUtil.success(all);
    }

    @Override
    public Result saveBody(SelfCart entity) {
        SelfCart cart = jpaRepository.findByUserIdAndGoodsIdAndSkuId(entity.getUserId(), entity.getGoodsId(), entity.getSkuId());
        if (cart != null && cart.getId() != null){
            entity.setId(cart.getId());
            entity.setNumber(cart.getNumber()+1); //购物车该商品数量+1
        }
        SelfCart save = jpaRepository.save(entity);
        return ResultUtil.success(save);
    }

    @Override
    public Result updateBody(SelfCart entity) {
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
    public Result deleteAll(String ids) {
        String[] split = ids.split(",");
        for (String id : split) {
            jpaRepository.deleteById(Long.valueOf(id));
        }
        return ResultUtil.success();
    }

    @Override
    public Result changeNumber(Long id, Integer number) {
        SelfCart s = jpaRepository.getOne(id);
        s.setNumber(number);
        return ResultUtil.success(jpaRepository.save(s));
    }
}
