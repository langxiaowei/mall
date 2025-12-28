package com.qfedu.fmmall.productlist.service;

import com.qfedu.fmmall.entity.ProductDetailVO;
import com.qfedu.fmmall.vo.ResultVO;
import org.apache.ibatis.annotations.Mapper;

public interface ProductService {

    /**
     * 商品列表查询
     * @param categoryId 分类ID
     * @param pageNum 第几页（从1开始）
     * @param pageSize 每页数量
     */
    ResultVO listProducts(Integer categoryId, Integer pageNum, Integer pageSize);
    ProductDetailVO getProductDetail(String productId);

}
