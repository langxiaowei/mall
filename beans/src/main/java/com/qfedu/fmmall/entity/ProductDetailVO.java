package com.qfedu.fmmall.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ProductDetailVO {
    private String productId;
    private String productName;
    private String content;
    private Integer categoryId;
    private Integer rootCategoryId;
    private Integer soldNum;
    private Integer productStatus;
    private Date createTime;
    private Date updateTime;

    // 这里用已经存在的 ProductSku 实体也可以，看你习惯
    private List<ProductSku> skuList;

    // getter / setter 省略
}
