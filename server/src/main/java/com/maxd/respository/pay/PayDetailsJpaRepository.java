package com.maxd.respository.pay;

import com.maxd.model.PayDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PayDetailsJpaRepository extends JpaRepository<PayDetails, Long> {


}
