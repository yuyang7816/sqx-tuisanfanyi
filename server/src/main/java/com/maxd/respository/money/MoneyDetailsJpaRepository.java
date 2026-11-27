package com.maxd.respository.money;


import com.maxd.model.MessageInfo;
import com.maxd.model.MoneyDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MoneyDetailsJpaRepository extends JpaRepository<MoneyDetails, Long> {



}
