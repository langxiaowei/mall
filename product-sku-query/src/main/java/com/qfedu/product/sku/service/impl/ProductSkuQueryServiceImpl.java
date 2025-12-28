package com.qfedu.product.sku.service.impl;

import com.qfedu.fmmall.entity.ProductSku;
import com.qfedu.product.sku.dao.ProductSkuMapper;
import com.qfedu.product.sku.service.ProductSkuQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductSkuQueryServiceImpl implements ProductSkuQueryService {

    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Override
    public ProductSku queryProductSku(String skuId) {
        System.out.println("[PRODUCT-SKU-QUERY][Service] 开始查询数据库");
        System.out.println("[PRODUCT-SKU-QUERY][Service] skuId=" + skuId);

        ProductSku sku = productSkuMapper.selectByPrimaryKey(skuId);

        if (sku == null) {
            System.out.println("[PRODUCT-SKU-QUERY][Service] 数据库未找到该SKU");
        } else {
            System.out.println("[PRODUCT-SKU-QUERY][Service] 数据库查询成功 -> stock=" + sku.getStock());
        }

        return sku;
    }
}
