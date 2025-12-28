package com.qfedu.fmmall.productlist.dao;

import com.qfedu.fmmall.entity.ProductSku;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface ProductSkuMapper {

    // 对应 ProductSkuMapper.xml 中的 <select id="selectByProductId" ...>
    List<ProductSku> selectByProductId(@Param("productId") String productId);
}
