package com.maxd.respository.selfGoodsType;


import com.maxd.model.GoodsType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoodsTypeJpaRepository extends JpaRepository<GoodsType, Long> {

}
