package com.maxd.respository.selfOrder;


import com.maxd.model.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdersJpaRepository extends JpaRepository<Orders, Long> {

    //条件查询带分页
    Page<Orders> findAll(Specification<Orders> specification, Pageable pageable);

    //条件查询
    List<Orders> findAll(Specification<Orders> specification, Sort sort);

    //根据订单号查询
    Orders findByOrderNum(String orderNum);

    //根据订单号查询
    List<Orders> findByPayNum(String payNum);

    //根据虚拟id查询
    Orders findByVirtualId(Long virtualId);

    @Query(value = "select * from orders where 1=1 " +
            "and if(:userId!='',user_id=:userId,1=1) " +
            "and status in (6,8,11,12) order by create_at desc  ",
            countQuery = "select count(*) from orders where 1=1 " +
                    "and if(:userId!='',user_id=:userId,1=1) " +
                    "and status in (6,8,11,12) ",nativeQuery = true)
    Page<Orders> findMyRefundList(Pageable pageable,String userId);


}
