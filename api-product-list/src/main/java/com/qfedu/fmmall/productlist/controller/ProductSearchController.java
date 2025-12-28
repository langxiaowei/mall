package com.qfedu.fmmall.productlist.controller;
import com.qfedu.fmmall.productlist.es.ProductESRepository;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.fmmall.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.qfedu.fmmall.productlist.es.ProductES;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductSearchController {

    @Autowired
    private ProductESRepository productESRepository;

    /**
     * 搜索商品（title / name）
     */
    @GetMapping("/search")
    public ResultVO search(@RequestParam("keyword") String keyword) {

        List<ProductES> list = productESRepository
                .findByProductNameLike(keyword);

        return new ResultVO(ResStatus.OK, "搜索成功", list);
    }
}