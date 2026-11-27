package com.maxd.respository.article;

import com.maxd.model.ArticleBrowsingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ArticleBrowsingHistoryJpaRepository extends JpaRepository<ArticleBrowsingHistory, Long> {

}
