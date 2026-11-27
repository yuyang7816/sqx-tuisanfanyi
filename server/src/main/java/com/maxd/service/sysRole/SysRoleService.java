package com.maxd.service.sysRole;

import com.maxd.model.SysRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;


/**
 * 角色
 *
 */
public interface SysRoleService {

	Page<SysRole> queryPage(Pageable pageable, String roleName);

	void saveRole(SysRole role);

	void update(SysRole role);

	void deleteBatch(Long[] roleIds);

	
	/**
	 * 查询用户创建的角色ID列表
	 */
	List<Long> queryRoleIdList(Long createUserId);
}
