package com.maxd.respository.article;

import com.maxd.model.ArticleCollect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ArticleCollectJpaRepository extends JpaRepository<ArticleCollect, Long> {

}
