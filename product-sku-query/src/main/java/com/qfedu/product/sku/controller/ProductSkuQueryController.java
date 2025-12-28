package com.qfedu.product.sku.controller;

import com.qfedu.fmmall.entity.ProductSku;
import com.qfedu.product.sku.service.ProductSkuQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductSkuQueryController {

    @Autowired
    private ProductSkuQueryService productSkuQueryService;

    @GetMapping("/product/sku/query")
    public ProductSku query(String skuId) {
        System.out.println("\n==============================");
        System.out.println("[PRODUCT-SKU-QUERY][Controller] 收到请求");
        System.out.println("[PRODUCT-SKU-QUERY][Controller] skuId=" + skuId);

        ProductSku sku = productSkuQueryService.queryProductSku(skuId);

        if (sku == null) {
            System.out.println("[PRODUCT-SKU-QUERY][Controller] 未查询到该SKU");
        } else {
            System.out.println("[PRODUCT-SKU-QUERY][Controller] 查询成功 -> stock=" + sku.getStock());
        }
        System.out.println("==============================\n");

        return sku;
    }
}
