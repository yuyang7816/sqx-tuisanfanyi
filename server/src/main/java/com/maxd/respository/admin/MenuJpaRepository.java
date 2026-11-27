package com.maxd.respository.admin;
import com.maxd.model.MenuInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MenuJpaRepository extends JpaRepository<MenuInfo, Long> {



}
