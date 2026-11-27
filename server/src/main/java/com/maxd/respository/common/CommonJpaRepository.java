package com.maxd.respository.common;



import com.maxd.model.CommonInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommonJpaRepository extends JpaRepository<CommonInfo, Long> {



}
