package com.maxd.respository.sysRole;

import com.maxd.model.SysMenu;
import com.maxd.model.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysMenuJpaRepository extends JpaRepository<SysMenu, Long> {



}
