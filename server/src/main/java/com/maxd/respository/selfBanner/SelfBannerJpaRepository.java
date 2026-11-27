package com.maxd.respository.selfBanner;


import com.maxd.model.SelfBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SelfBannerJpaRepository extends JpaRepository<SelfBanner, Long> {

}
