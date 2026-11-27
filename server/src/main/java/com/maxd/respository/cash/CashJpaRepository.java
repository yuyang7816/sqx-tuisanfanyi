package com.maxd.respository.cash;


import com.maxd.model.CashOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CashJpaRepository extends JpaRepository<CashOut, Long> {



}
