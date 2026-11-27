package com.maxd.respository.userMoney;

import com.maxd.model.UserMoney;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserMoneyJpaRepository extends JpaRepository<UserMoney, Long> {


}
