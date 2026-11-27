package com.maxd.service.article;


import com.maxd.model.ArticleCollect;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ArticleCollectService {

    ArticleCollect save(ArticleCollect articleCollect);

    void deleteById(Long articleCollectId);

    void deleteByIds(String articleCollectIds);

    Long selectCount(Long articleId, Long userId);

    Page<ArticleCollect> selectArticleCollectList(Long userId, Pageable pageable);

    public void updateArticleCollect(Long userId, Long articleCollectId);

}
