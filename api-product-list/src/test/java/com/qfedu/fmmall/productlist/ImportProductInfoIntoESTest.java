package com.qfedu.fmmall.productlist;

import com.qfedu.fmmall.entity.Product;
import com.qfedu.fmmall.productlist.dao.ProductMapper;
import com.qfedu.fmmall.productlist.es.ProductES;
import com.qfedu.fmmall.productlist.es.ProductESRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
public class ImportProductInfoIntoESTest {

    @Autowired
    private ProductMapper productMapper;          // MyBatis 的 mapper

    @Autowired
    private ProductESRepository productESRepository;  // ES 仓库

    /**
     * 把 MySQL 里的所有商品导入到 ES
     */
    @Test
    public void importAllProducts() {
        // 1. 查出所有商品（ProductMapper 里一般有这个方法）
        List<Product> productList = productMapper.selectAll();

        // 2. 转成 ES 文档对象
        List<ProductES> esList = productList.stream().map(p -> {
            ProductES es = new ProductES();
            es.setProductId(p.getProductId());
            es.setProductName(p.getProductName());
            es.setCategoryId(p.getCategoryId());
            es.setRootCategoryId(p.getRootCategoryId());
            es.setSoldNum(p.getSoldNum());
            es.setProductStatus(p.getProductStatus());
            es.setCreateTime(p.getCreateTime());
            es.setUpdateTime(p.getUpdateTime());
            return es;
        }).collect(Collectors.toList());

        // 3. 一次性保存到 ES
        productESRepository.saveAll(esList);

        System.out.println("导入完成，共导入：" + esList.size() + " 条商品数据");
    }
}