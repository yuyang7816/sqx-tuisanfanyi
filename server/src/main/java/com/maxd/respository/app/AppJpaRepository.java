package com.maxd.respository.app;


import com.maxd.model.App;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppJpaRepository extends JpaRepository<App, Long> {



}
