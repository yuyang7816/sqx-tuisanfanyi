package com.maxd.respository.userMoney;

import com.maxd.model.UserMoneyDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserMoneyDetailsJpaRepository extends JpaRepository<UserMoneyDetails, Long> {


}
