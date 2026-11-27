package com.maxd.service.article;


import com.maxd.model.ArticleClassify;

import java.util.List;

public interface ArticleClassifyService {


    ArticleClassify save(ArticleClassify articleClassify);

    List<ArticleClassify> selectArticleClassifyList();

    int updateStateByArticleClassifyId(Long articleClassifyId, Integer state);

    void updateStateByArticleClassifyIds(String articleClassifyIds);

    int updateClassifyNameByArticleClassifyId(Long articleClassifyId, String articleClassifyName);

    int updateSortByArticleClassifyId(Long articleClassifyId, Integer sort);


}
