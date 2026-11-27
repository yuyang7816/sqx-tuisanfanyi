package com.maxd.respository.selfAdvert;


import com.maxd.model.Adverti;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdvertJpaRepository extends JpaRepository<Adverti, Long> {

}
