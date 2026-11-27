package com.maxd.service.selfGoods;

import com.maxd.controller.selfGoods.SkuUtil;
import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.*;
import com.maxd.respository.selfGoods.GoodsJpaRepository;
import com.maxd.respository.selfGoods.GoodsRepository;
import com.maxd.respository.selfGoodsAttr.SelfGoodsAttrJpaRepository;
import com.maxd.respository.selfGoodsAttrValue.SelfGoodsAttrValueJpaRepository;
import com.maxd.respository.selfGoodsBrand.SelfGoodsBrandJpaRepository;
import com.maxd.respository.selfGoodsSku.SelfGoodsSkuJpaRepository;
import com.maxd.respository.selfGoodsType.GoodsTypeJpaRepository;
import com.maxd.respository.selfGoodsType.GoodsTypeRepository;
import com.maxd.respository.selfGoodsVirtual.SelfGoodsVirtualJpaRepository;
import com.maxd.respository.selfOrder.OrdersRepository;
import com.maxd.service.selfGoodsAttr.SelfGoodsAttrService;
import com.maxd.utils.DateUtil;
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
import java.util.*;

@Service
public class GoodsServiceImpl implements GoodsService {
    @Autowired
    private GoodsJpaRepository jpaRepository;
    @Autowired
    private GoodsRepository goodsRepository;
    @Autowired
    private GoodsTypeJpaRepository goodsJpaTypeRepository;
    @Autowired
    private SelfGoodsAttrValueJpaRepository attrValueJpaRepository;
    @Autowired
    private SelfGoodsAttrJpaRepository attrJpaRepository;
    @Autowired
    private SelfGoodsAttrService goodsAttrService;
    @Autowired
    private SelfGoodsSkuJpaRepository skuJpaRepository;
    @Autowired
    private SelfGoodsBrandJpaRepository brandJpaRepository;
    @Autowired
    private SelfGoodsVirtualJpaRepository goodsVirtualJpaRepository;
    @Autowired
    private OrdersRepository ordersRepository;
    @Autowired
    private GoodsTypeRepository goodsTypeRepository;


    @Override
    public Result selectGoodsMinJiFen(){
        return ResultUtil.success(goodsRepository.selectGoodsMinJiFen());
    }


    /**
     * 后台管理商品列表、创建时间排序
     * @param page 页数
     * @param size 条数
     * @param title 标题：模糊查询
     * @param type 类型
     * @param status 状态
     * @return
     */
    @Override
    public Result findAll(Integer page, Integer size, String title, String type, String status, String isJiFenGoods,String activityId,String notActivityId) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Goods> all = goodsRepository.findAll(pageable, title, type, status, isJiFenGoods, activityId, notActivityId);
        List<Goods> list = all.getContent();
        for (Goods g : list) {
            if(StringUtils.isNotEmpty(g.getTypeId())){
                g.setType(goodsJpaTypeRepository.findById(Long.parseLong(g.getTypeId())).orElse(null));
            }
        }
        return ResultUtil.success(all);
    }

    @Override
    public Result selectGoodsListGroupType(){
        List<GoodsType> goodsTypeList = goodsTypeRepository.findAllStatus0();
        for (GoodsType goodsType:goodsTypeList){
            goodsType.setGoodsList(goodsRepository.selectGoodsListByTypeId(goodsType.getId()));
        }
        return ResultUtil.success(goodsTypeList);
    }


    //虚拟商品列表
    @Override
    public Result goodsVirtualList(Integer page, Integer size, String title, String type, Integer status, Integer isExpress, Integer isJiFenGoods) {
        //按照时间排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(new Sort.Order(Sort.Direction.DESC, "createAt")));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(title)) {
                    predicateList.add(criteriaBuilder.like(root.get("title"), "%"+title+"%"));
                }
                if (StringUtils.isNotEmpty(type)) {
                    predicateList.add(criteriaBuilder.equal(root.get("typeId"), type));
                }
                if (status != 0) {
                    predicateList.add(criteriaBuilder.equal(root.get("status"), status));
                }
                if (isExpress != 0) {
                    predicateList.add(criteriaBuilder.equal(root.get("isExpress"), isExpress));
                }
                if (isJiFenGoods != null) {
                    if (isJiFenGoods != 0){ //虚拟商品列表包含积分虚拟商品
                        predicateList.add(criteriaBuilder.equal(root.get("isJiFenGoods"), isJiFenGoods));
                    }
                }else {
                    predicateList.add(criteriaBuilder.isNull(root.get("isJiFenGoods")));
                }
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        //处理数据：商品分类
        Page<Goods> all = jpaRepository.findAll(queryCondition, pageable);
        List<SelfGoodsVirtual> virtualList = goodsVirtualJpaRepository.findAll();
        List<Goods> list = all.getContent();
        for (Goods g : list) {
            int sum = 0;
            int count = 0;
            for (SelfGoodsVirtual v : virtualList) {
                if (g.getId().equals(v.getGoodsId())){ //虚拟商品总数库存
                    sum++;
                    if (v.getStatus() == 1){ //未使用的库存
                        count++;
                    }
                }
            }
            g.setVirtualSum(sum);
            g.setVirtualCount(count);
        }
        return ResultUtil.success(all);
    }

    /**
     * 用户端商品列表、销量排序
     * @param page 页数
     * @param size 条数
     * @param title 标题：模糊查询
     * @return
     */
    @Override
    public Result findAllByUser(Integer page, Integer size, String type, String brandId, String title, String sort, Integer isJiFenGoods) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, sort);
        if (sort.equals("price")){
            order = new Sort.Order(Sort.Direction.ASC, sort);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(type)) {
                    predicateList.add(criteriaBuilder.equal(root.get("typeId"), type));
                }
                if (StringUtils.isNotEmpty(brandId)) {
                    predicateList.add(criteriaBuilder.equal(root.get("brandId"), brandId));
                }
                if (StringUtils.isNotEmpty(title)) {
                    predicateList.add(criteriaBuilder.like(root.get("title"), "%"+title+"%"));
                }
                if (isJiFenGoods != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("isJiFenGoods"), isJiFenGoods));
                }else {
                    predicateList.add(criteriaBuilder.isNull(root.get("isJiFenGoods")));
                }
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1));
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        //处理数据：商品分类
        Page<Goods> all = jpaRepository.findAll(queryCondition, pageable);
        List<Goods> list = all.getContent();
        for (Goods g : list) {
            Long id=g.getId();
            /*if (g.getTypeId() != null){
                g.setType(goodsJpaTypeRepository.findById(Long.valueOf(g.getTypeId())).orElse(null));
            }*/
            g.setAttr(goodsAttrService.findByGoodsId(id));
            g.setSku(skuJpaRepository.findAllByGoodsId(id));
            /*if (g.getBrandId() != null){
                g.setBrand(brandJpaRepository.findById(g.getBrandId()).orElse(null));
            }*/
            if (g.getIsExpress() == 2){ //虚拟商品库存
                g.setVirtualCount(goodsVirtualJpaRepository.findByGoodsId(g.getId()).size());
            }
        }
        return ResultUtil.success(all);
    }


    @Override
    public Result updateGoodsActivity(Integer type, Long goodsId, String activityId) {
        Goods goods = jpaRepository.findById(goodsId).orElse(null);
        if (goods != null) {
            if (StringUtils.isNotEmpty(goods.getActivityIds())) {
                String[] split = goods.getActivityIds().split(",");
                List<String> oldStringList = Arrays.asList(split);
                List<String>  stringList=new ArrayList<>(oldStringList);
                if (type == 1) {
                    if(!stringList.contains(activityId)){
                        stringList.add(activityId);
                    }
                }else{
                    if(stringList.contains(activityId)){
                        stringList.removeIf(activityId::equals);
                    }
                }
                String join="";
                if(stringList.size()>0){
                    join = StringUtils.join(stringList, ",");
                }
                goods.setActivityIds(join);
            }else{
                if(type==1){
                    goods.setActivityIds(activityId);
                }
            }
            jpaRepository.save(goods);
        }
        return ResultUtil.success();
    }


    @Override
    public Result searchBrandList(String title) {
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (StringUtils.isNotEmpty(title)) {
                    predicateList.add(criteriaBuilder.like(root.get("title"), "%"+title+"%"));
                }
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1));
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        List<Goods> goodsList = jpaRepository.findAll(queryCondition);
        List<SelfGoodsBrand> brandList = brandJpaRepository.findAll();
        List<SelfGoodsBrand> result = new ArrayList<>();
        //利用list中的元素创建HashSet集合，此时set中进行了去重操作
        HashSet set = new HashSet(result);
        result.clear();
        result.addAll(set);
        return ResultUtil.success(result);
    }

    @Override
    public Result saveBody(Goods entity) {
        entity.setCreateAt(DateUtil.createTime()); //创建时间
        // 新建商品默认参与推三返一
        if (entity.getIsTsfy() == null) {
            entity.setIsTsfy(1);
        }
        Goods g = jpaRepository.save(entity);
        //处理规格
        List<SelfGoodsAttr> attr = entity.getAttr();
        for (SelfGoodsAttr a : attr) {
            a.setGoodsId(g.getId());
            goodsAttrService.saveBody(a);
        }
        List<SelfGoodsSku> sku = entity.getSku();
        for (SelfGoodsSku v : sku) {
            v.setGoodsId(g.getId());
            skuJpaRepository.save(v);
        }
        return ResultUtil.success(g);
    }

    @Override
    public Result updateBody(Goods entity) {
        //1.修改attr
        if (entity.getAttr() != null && entity.getAttr().size()>0){
            SelfGoodsAttr attr = entity.getAttr().get(0);
            attr.setGoodsId(entity.getId());
            goodsAttrService.updateBody(attr);
        }else { //修改为单规格，删除所有attr
            goodsAttrService.deleteAttrAndValue(entity.getId());
        }
        //2.修改所有sku
        List<SelfGoodsSku> allSku = skuJpaRepository.findAllByGoodsId(entity.getId());
        skuJpaRepository.deleteAll(allSku);
        List<SelfGoodsSku> sku = entity.getSku();
        for (SelfGoodsSku v : sku) {
            v.setGoodsId(entity.getId());
            skuJpaRepository.save(v);
        }
        //3.修改商品信息
        return ResultUtil.success(jpaRepository.save(entity));
    }

    @Override
    public Result findOne(Long id) {
        Goods g = jpaRepository.findById(id).orElse(null);
        if (g.getTypeId() != null){
            g.setType(goodsJpaTypeRepository.findById(Long.valueOf(g.getTypeId())).orElse(null));
        }
        if(StringUtils.isNotEmpty(g.getBrandId())){
            List<SelfGoodsBrand> selfGoodsBrandList=new ArrayList<>();
            for(String bId:g.getBrandId().split(",")){
                SelfGoodsBrand selfGoodsBrand = brandJpaRepository.findById(Long.parseLong(bId)).orElse(null);
                selfGoodsBrandList.add(selfGoodsBrand);
            }
            g.setBrand(selfGoodsBrandList);
        }
        g.setAttr(goodsAttrService.findByGoodsId(id));
        g.setSku(skuJpaRepository.findAllByGoodsId(id));
        if (g.getIsExpress() == 2){ //虚拟商品库存
            g.setVirtualCount(goodsVirtualJpaRepository.findByGoodsId(g.getId()).size());
        }
        //复购率
        int sum = ordersRepository.repeatSum(id);
        int count = ordersRepository.repeat(id);
        if (sum != 0){
            g.setRepeat(String.valueOf(count/sum));
        }
        return ResultUtil.success(g);
    }

    @Override
    public Result delete(Long id) {
        jpaRepository.deleteById(id);
        return ResultUtil.success();
    }

    @Override
    public Result selectGoods(Integer page, Integer size, String sort) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, sort);
        if (sort.equals("price")){
            order = new Sort.Order(Sort.Direction.ASC, sort);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("isSelect"), 1));
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //上架
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        return ResultUtil.success(jpaRepository.findAll(queryCondition, pageable));
    }

    @Override
    public Result selling(Integer page, Integer size, String sort) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, sort);
        if ("price".equals(sort)){
            order = new Sort.Order(Sort.Direction.ASC, sort);
        }else if ("createAt".equals(sort)){
            order = new Sort.Order(Sort.Direction.DESC, "sales");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.isNull(root.get("isJiFenGoods")));
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //上架
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        return ResultUtil.success(jpaRepository.findAll(queryCondition, pageable));
    }

    @Override
    public Result news(Integer page, Integer size, String sort) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, sort);
        if (sort.equals("price")){
            order = new Sort.Order(Sort.Direction.ASC, sort);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //上架
                predicateList.add(criteriaBuilder.isNull(root.get("isJiFenGoods"))); //非积分商品
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        return ResultUtil.success(jpaRepository.findAll(queryCondition, pageable));
    }

    @Override
    public Result recommend(Integer page, Integer size, String sort) {
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, sort);
        if (sort.equals("price")){
            order = new Sort.Order(Sort.Direction.ASC, sort);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("isRecommend"), 1)); //每日推荐
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //上架
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        return ResultUtil.success(jpaRepository.findAll(queryCondition, pageable));
    }

    @Override
    public Result homeGoods(Integer page, Integer size) {
        //按照时间排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(new Sort.Order(Sort.Direction.DESC, "sales")));
        //构造自定义查询条件
        Specification<Goods> queryCondition = new Specification<Goods>() {
            @Override
            public Predicate toPredicate(Root<Goods> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(criteriaBuilder.equal(root.get("homeGoods"), 1));
                predicateList.add(criteriaBuilder.equal(root.get("status"), 1)); //上架
                return criteriaBuilder.and(predicateList.toArray(new Predicate[predicateList.size()]));
            }
        };
        Page<Goods> all = jpaRepository.findAll(queryCondition, pageable);
        for(Goods g:all.getContent()){
            g.setAttr(goodsAttrService.findByGoodsId(g.getId()));
            g.setSku(skuJpaRepository.findAllByGoodsId(g.getId()));
        }
        return ResultUtil.success(all);
    }

    @Override
    public Result addSelectGoods(Long id) {
        Goods one = jpaRepository.getOne(id);
        one.setIsSelect(1); //设置为精选好物
        return ResultUtil.success(jpaRepository.save(one));
    }

    @Override
    public Result deleteSelectGoods(String ids) {
        String[] split = ids.split(",");
        for (String id : split) {
            Goods one = jpaRepository.getOne(Long.valueOf(id));
            one.setIsSelect(0); //设置为否
            jpaRepository.save(one);
        }
        return ResultUtil.success();
    }

    @Override
    public Result addRecommend(Long id) {
        Goods one = jpaRepository.getOne(id);
        one.setIsRecommend(1); //设置为每日推荐
        return ResultUtil.success(jpaRepository.save(one));
    }

    @Override
    public Result deleteRecommend(String ids) {
        String[] split = ids.split(",");
        for (String id : split) {
            Goods one = jpaRepository.getOne(Long.valueOf(id));
            one.setIsRecommend(0); //设置为否
            jpaRepository.save(one);
        }
        return ResultUtil.success();
    }

    @Override
    public void salesAdd(Long id, Integer number) {
        Goods one = jpaRepository.findById(id).orElse(null);
        if(one!=null){
            one.setSales(one.getSales()+number);
            jpaRepository.save(one);
        }
    }

    @Override
    public Result isFormatAttr(SelfGoodsAttr goodsAttr, String coverImg, String originalPrice, String price, String memberPrice,String agencyPrice) {
        //1.获取商品规格值
        List<SelfGoodsAttrValue> attr = goodsAttr.getAttrValue();
        int attrSize = attr.size();
        //2.准备返回值
        Map<String, Object> map = new HashMap<>();
        List<String> header = new ArrayList<>(); //表头
        List<Map<String, Object>> value = new ArrayList<>(); //规格排列组合
        //3.sku规格处理集合
        List<List<String>> skuInputList = new ArrayList<>();
        //4.循环规格值
        for (int i = 0; i < attrSize; i++) {
            //5.放入表头数据
            header.add(attr.get(i).getValue());
            //6.sku规格计算
            String detail = attr.get(i).getDetail();
            String[] split = detail.split(",");
            List<String> skuList = new ArrayList<>();
            for (int j = 0; j < split.length; j++) {
                skuList.add(split[j]);
            }
            skuInputList.add(skuList);
        }
        //8.sku规格种类
        List<List<String>> skuList = SkuUtil.skuSort(skuInputList); //计算规格种类
        for (int i = 0; i < skuList.size(); i++) {
            Map<String, Object> sku = new HashMap<>();
            List<String> strings = skuList.get(i);
            String[] arr = strings.toArray(new String[strings.size()]);
            String json = "";
            for (int j = 0; j < attrSize; j++) {
                String arrString = arr[j];
                sku.put("value"+j, arrString);
                json += arrString+",";
            }
            json = json.substring(0, json.length()-1);
            sku.put("json", json);
            sku.put("detailJson", json);
            sku.put("skuImg", coverImg);
            //sku.put("skuOriginalPrice", originalPrice);
            sku.put("skuPrice", price);
            sku.put("memberPrice", normalizeDoubleParam(memberPrice));
            sku.put("agencyPrice", normalizeDoubleParam(agencyPrice));
            sku.put("stock", 999);
            sku.put("sales", 0);
            value.add(sku);
        }
        //表头
        header.add("图片");
        /*if (StringUtils.isNotEmpty(originalPrice)){
            header.add("原价");
        }*/
        header.add("售价");
        header.add("库存");
        header.add("销量");
        header.add("操作");
        //数据放入返回map
        map.put("header", header);
        map.put("value", value);
        return ResultUtil.success(map);
    }

    @Override
    public Result onlyFormatAttr(String coverImg, String originalPrice, String price, String memberPrice,String agencyPrice) {
        Map<String, Object> map = new HashMap<>();
        List<String> header = new ArrayList<>(); //表头
        //表头
        header.add("图片");
        /*if (StringUtils.isNotEmpty(originalPrice)){
            header.add("原价");
        }*/
        header.add("售价");
        header.add("库存");
        header.add("销量");
        List<Map<String, Object>> value = new ArrayList<>(); //规格排列组合
        Map<String, Object> sku = new HashMap<>();
        sku.put("json", null);
        sku.put("detailJson", null);
        sku.put("skuImg", coverImg);
        //sku.put("skuOriginalPrice", originalPrice);
        sku.put("skuPrice", price);
        sku.put("memberPrice", normalizeDoubleParam(memberPrice));
        sku.put("agencyPrice", normalizeDoubleParam(agencyPrice));
        sku.put("stock", 999);
        sku.put("sales", 0);
        value.add(sku);
        //数据放入返回map
        map.put("header", header);
        map.put("value", value);
        return ResultUtil.success(map);
    }

    /**
     * 回显sku
     * @param goodsId
     * @return
     */
    @Override
    public Result formatAttr(Long goodsId) {
        //1.获取商品规格值
        List<SelfGoodsAttrValue> attr = attrValueJpaRepository.findAllByGoodsId(goodsId);
        //sku集合
        List<SelfGoodsSku> goodsSkuList = skuJpaRepository.findAllByGoodsId(goodsId);
        int attrSize = attr.size();
        //2.准备返回值
        Map<String, Object> map = new HashMap<>();
        List<String> header = new ArrayList<>(); //表头
        List<Map<String, Object>> value = new ArrayList<>(); //规格排列组合
        if (attrSize > 0){
            //4.循环规格值
            for (int i = 0; i < attrSize; i++) {
                //5.放入表头数据
                header.add(attr.get(i).getValue());
            }
        }
        Goods goods = jpaRepository.findById(goodsId).orElse(null);
        if (goods.getIsJiFenGoods() == null){ //普通商品回显表头
            //表头（与管理端表格列对齐：不再展示会员价/加盟价）
            header.add("图片");
            //header.add("原价");
            header.add("售价");
            header.add("库存");
            header.add("销量");
            header.add("操作");
        }else { //积分商品回显表头
            //表头
            header.add("图片");
            header.add("售价");
            header.add("库存");
            header.add("销量");
            header.add("操作");
        }
        //5.sku数据放入
        for (SelfGoodsSku s : goodsSkuList) {
            Map<String, Object> sku = new HashMap<>();
            String detailJson = s.getDetailJson();
            if (detailJson != null){
                String[] split = detailJson.split(",");
                for (int i = 0; i < split.length; i++) {
                    sku.put("value"+i, split[i]);
                }
            }
            if (goods.getIsJiFenGoods() == null){
                sku.put("detailJson", detailJson);
                //sku.put("skuOriginalPrice", s.getSkuOriginalPrice());
                sku.put("skuPrice", s.getSkuPrice());
                sku.put("memberPrice", s.getMemberPrice());
                sku.put("agencyPrice", s.getAgencyPrice());
                sku.put("stock", s.getStock());
                sku.put("sales", s.getSales());
                sku.put("skuImg", s.getSkuImg());
            }else {
                sku.put("detailJson", detailJson);
                sku.put("skuPrice", s.getSkuPrice());
                sku.put("stock", s.getStock());
                sku.put("sales", s.getSales());
                sku.put("skuImg", s.getSkuImg());
            }
            value.add(sku);
        }
        //数据放入返回map
        map.put("header", header);
        map.put("value", value);
        return ResultUtil.success(map);
    }

    @Override
    public Result findAttrValue(Long goodsId) {
        List<SelfGoodsAttr> attrList = attrJpaRepository.findAllByGoodsId(goodsId);
        SelfGoodsAttr s = new SelfGoodsAttr();
        if (attrList.size() > 0 && attrList != null){
            s = attrList.get(0);
            s.setAttrValue(attrValueJpaRepository.findAllByGoodsId(goodsId));
        }
        return ResultUtil.success(s);
    }

    @Override
    public Result updateStatus(Long goodsId) {
        Goods g = jpaRepository.findById(goodsId).orElse(null);
        if (g.getStatus() == 1){
            g.setStatus(2);
        }else {
            g.setStatus(1);
        }
        return ResultUtil.success(jpaRepository.save(g));
    }


    @Override
    public Result updateGoodsStatus(String goodsIds,Integer status) {
        for(String goodsId:goodsIds.split(",")){
            Goods g = jpaRepository.findById(Long.parseLong(goodsId)).orElse(null);
            g.setStatus(status);
            jpaRepository.save(g);
        }
        return ResultUtil.success();
    }

    /**
     * 前端可能把 undefined 拼进 URL，变成字符串 "undefined"，需归一化为可反序列化的数值。
     */
    private Object normalizeDoubleParam(String value) {
        if (StringUtils.isEmpty(value) || "undefined".equalsIgnoreCase(value) || "null".equalsIgnoreCase(value)) {
            return 0D;
        }
        try {
            return Double.valueOf(value);
        } catch (NumberFormatException e) {
            return 0D;
        }
    }

}
