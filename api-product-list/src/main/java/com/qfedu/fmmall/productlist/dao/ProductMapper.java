package com.qfedu.fmmall.productlist.dao;

import com.qfedu.fmmall.entity.Product;  // 用你公共模块里已有的实体
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface ProductMapper{

    /**
     * 按分类查询商品列表（带分页）
     */
    List<Product> listByCategoryId(@Param("categoryId") Integer categoryId,
                                   @Param("start") Integer start,
                                   @Param("limit") Integer limit);

    /**
     * 统计某分类下总数量，用于分页
     */
    int countByCategoryId(@Param("categoryId") Integer categoryId);
    Product selectByPrimaryKey(@Param("productId") String productId);
    List<Product> selectAll();
}
