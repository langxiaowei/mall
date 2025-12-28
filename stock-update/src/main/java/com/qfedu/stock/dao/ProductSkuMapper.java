package com.qfedu.stock.dao;

import com.qfedu.fmmall.beans.ProductSku;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

@Repository
public interface ProductSkuMapper extends Mapper<ProductSku>, MySqlMapper<ProductSku> {

    int decrStockByCount(@Param("skuId") String skuId,
                          @Param("count") int count);

    int incrStockByCount(@Param("skuId") String skuId,
                         @Param("count") Integer count);
}
