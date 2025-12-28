package com.qfedu.fmmall.productlist.service.impl;

import com.qfedu.fmmall.entity.Product;
import com.qfedu.fmmall.entity.ProductDetailVO;
import com.qfedu.fmmall.entity.ProductSku;
import com.qfedu.fmmall.productlist.dao.ProductMapper;
import com.qfedu.fmmall.productlist.dao.ProductSkuMapper;
import com.qfedu.fmmall.productlist.service.ProductService;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.fmmall.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Override
    public ResultVO listProducts(Integer categoryId, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }
        int start = (pageNum - 1) * pageSize;

        // 查询数据
        List<Product> list = productMapper.listByCategoryId(categoryId, start, pageSize);
        int total = productMapper.countByCategoryId(categoryId);

        // 组装分页结果（简单版）
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("list", list);

        return new ResultVO(ResStatus.OK, "查询成功", data);
    }

    @Override
    public ProductDetailVO getProductDetail(String productId) {
        Product product = productMapper.selectByPrimaryKey(productId);
        if (product == null) {
            return null;
        }

        ProductDetailVO vo = new ProductDetailVO();
        // 这里用 BeanUtils.copyProperties 也行，手动赋值也行
        vo.setProductId(product.getProductId());
        vo.setProductName(product.getProductName());
        vo.setContent(product.getContent());
        vo.setCategoryId(product.getCategoryId());
        vo.setRootCategoryId(product.getRootCategoryId());
        vo.setSoldNum(product.getSoldNum());
        vo.setProductStatus(product.getProductStatus());
        vo.setCreateTime(product.getCreateTime());
        vo.setUpdateTime(product.getUpdateTime());

        // 查询该商品的所有 sku
        List<ProductSku> skuList = productSkuMapper.selectByProductId(productId);
        vo.setSkuList(skuList);

        return vo;
    }
}


/*
{
  "code": 10000,
  "msg": "查询成功",
  "data": {
    "total": 57,
    "pageNum": 1,
    "pageSize": 10,
    "list": [
      {
        "productId": "10001",
        "productName": "锋迷智能手表",
        "sellingPrice": 199,
        "productImg": "http://img.fm.com/1.jpg",
        "categoryId": 1
      },
      {
        "productId": "10002",
        "productName": "锋迷蓝牙耳机",
        "sellingPrice": 129,
        "productImg": "http://img.fm.com/2.jpg",
        "categoryId": 1
      },
      {
        "productId": "10003",
        "productName": "锋迷鼠标",
        "sellingPrice": 89,
        "productImg": "http://img.fm.com/3.jpg",
        "categoryId": 1
      }
      // ...最多 10 条，因为 pageSize = 10
    ]
  }
}
 */