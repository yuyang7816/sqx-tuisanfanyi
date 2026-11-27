package com.maxd.respository.article;

import com.maxd.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ArticleJpaRepository extends JpaRepository<Article, Long> {

}
