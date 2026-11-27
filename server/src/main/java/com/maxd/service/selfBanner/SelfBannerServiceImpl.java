package com.maxd.service.selfBanner;

import com.maxd.error.Result;
import com.maxd.error.ResultUtil;
import com.maxd.model.SelfBanner;
import com.maxd.respository.selfBanner.SelfBannerJpaRepository;
import com.maxd.respository.selfBanner.SelfBannerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class SelfBannerServiceImpl implements SlefBannerService {
    @Autowired
    private SelfBannerJpaRepository jpaRepository;
    @Autowired
    private SelfBannerRepository selfBannerRepository;


    @Override
    public Result findAll(Integer type) {
        if(type==null){
            return ResultUtil.success(selfBannerRepository.selectSelfBanner());
        }else{
            return ResultUtil.success(selfBannerRepository.selectSelfBanner(type));
        }

    }

    @Override
    public Result saveBody(SelfBanner entity) {
        entity.setCreateAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        return ResultUtil.success(jpaRepository.save(entity));
    }

    @Override
    public Result updateBody(SelfBanner entity) {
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

}
