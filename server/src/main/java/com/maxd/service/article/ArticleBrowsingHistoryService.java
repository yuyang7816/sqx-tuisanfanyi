package com.maxd.service.article;


import com.maxd.model.ArticleBrowsingHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

public interface ArticleBrowsingHistoryService {


    ArticleBrowsingHistory save(ArticleBrowsingHistory articleBrowsingHistory);

    Long selectCount(Long articleId, Long userId);

    Page<ArticleBrowsingHistory> selectArticleBrowsingHistoryList(Long userId, Pageable pageable);

    int updateCreateTimeById(Long Id, Date createTime);


}
