package com.maxd.respository.msg;


import com.maxd.model.Msg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MsgJpaRepository extends JpaRepository<Msg, Long> {

    /** 同一手机号可能有历史重复记录，取最新一条 */
    Msg findFirstByPhoneOrderByIdDesc(String phone);

    List<Msg> findByPhone(String phone);

    Msg findFirstByPhoneAndCodeOrderByIdDesc(String phone, String code);

    List<Msg> findByPhoneAndCode(String phone, String code);

}
