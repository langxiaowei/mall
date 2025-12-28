package com.qfedu.stock.controller;

import com.qfedu.fmmall.beans.ProductSku;
import com.qfedu.stock.service.StockUpdateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.qfedu.stock.dao.ProductSkuMapper;
import java.util.ArrayList;
import java.util.List;

@RestController
public class StockUpdateController {

    @Autowired
    private StockUpdateService stockUpdateService;
    @Autowired
    private ProductSkuMapper productSkuMapper;

    @PutMapping("/stock/update")
    public int update(@RequestBody List<ProductSku> skus){
        return stockUpdateService.updateStock(skus);
    }

    @PostMapping("/stock/add")
    public int add(@RequestBody List<ProductSku> skus){
        return stockUpdateService.addStock(skus);
    }

    @PostMapping("/stock/testReduce")
    public String testReduce(@RequestParam String skuId,@RequestParam int count) {
        try {
            int result = stockUpdateService.reduce(skuId,count);
            return "OK, result=" + result;
        } catch (Exception e) {
            return "FAILED: " + e.getMessage();
        }
    }



}
