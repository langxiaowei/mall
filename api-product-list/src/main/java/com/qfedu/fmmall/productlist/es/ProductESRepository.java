package com.qfedu.fmmall.productlist.es;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 操作 ES 的 Repository
 */
@Repository
public interface ProductESRepository extends ElasticsearchRepository<ProductES, String> {
    List<ProductES> findByProductNameLike(String keyword);
}