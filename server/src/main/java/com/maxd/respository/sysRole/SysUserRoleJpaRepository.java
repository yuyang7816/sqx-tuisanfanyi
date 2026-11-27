package com.maxd.respository.sysRole;

import com.maxd.model.SysRole;
import com.maxd.model.SysUserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysUserRoleJpaRepository extends JpaRepository<SysUserRole, Long> {



}
