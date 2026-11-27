package com.maxd.respository.selfActivity;


import com.maxd.model.SelfActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SelfActivityJpaRepository extends JpaRepository<SelfActivity, Long> {



}
