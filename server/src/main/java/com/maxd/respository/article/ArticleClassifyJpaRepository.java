package com.maxd.respository.article;

import com.maxd.model.ArticleClassify;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ArticleClassifyJpaRepository extends JpaRepository<ArticleClassify, Long> {

}
