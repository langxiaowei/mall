package com.qfedu.stock.service;

import com.qfedu.fmmall.beans.ProductSku;

import java.util.List;

public interface StockUpdateService {

    public int updateStock(List<ProductSku> skus);
    public int reduce(String skuId, int count);
    int addStock(List<ProductSku> skus);
}
