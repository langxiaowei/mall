package com.qfedu.fmmall.productlist.controller;

import com.qfedu.fmmall.entity.ProductDetailVO;
import com.qfedu.fmmall.productlist.service.ProductService;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.fmmall.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 商品列表查询接口
     * 示例：GET /product/list?categoryId=1&pageNum=1&pageSize=10
     */
    @GetMapping("/list")
    public ResultVO list(@RequestParam("categoryId") Integer categoryId,
                         @RequestParam(value = "pageNum", required = false) Integer pageNum,
                         @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        return productService.listProducts(categoryId, pageNum, pageSize);
    }

    @GetMapping("/detail")
    public ResultVO detail(@RequestParam("productId") String productId) {
        ProductDetailVO vo = productService.getProductDetail(productId);
        if (vo == null) {
            return new ResultVO(ResStatus.NO, "商品不存在", null);
        }
        return new ResultVO(ResStatus.OK, "查询成功", vo);
    }
}
