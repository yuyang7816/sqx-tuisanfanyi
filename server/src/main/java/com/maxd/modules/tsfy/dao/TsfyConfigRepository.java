package com.maxd.modules.tsfy.dao;

import com.maxd.modules.tsfy.model.TsfyConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TsfyConfigRepository extends JpaRepository<TsfyConfig, Long> {
}
