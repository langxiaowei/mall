package com.qfedu.fmmall.productlist.es;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

/**
 * ES 里的商品文档
 */
@Document(indexName = "fmmall_product")   // 索引名随便起一个，后面都用这个
public class ProductES {

    @Id
    private String productId;

    @Field(type = FieldType.Text)   // 商品名，用 Text 就行，先不折腾中文分词插件
    private String productName;

    @Field(type = FieldType.Integer)
    private Integer categoryId;

    @Field(type = FieldType.Integer)
    private Integer rootCategoryId;

    @Field(type = FieldType.Integer)
    private Integer soldNum;

    @Field(type = FieldType.Integer)
    private Integer productStatus;

    @Field(type = FieldType.Date,
            format = DateFormat.date_time,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Field(type = FieldType.Date,
            format = DateFormat.date_time,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // ====== getter / setter 下面一大串直接让 IDEA 自动生成 ======

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getRootCategoryId() {
        return rootCategoryId;
    }

    public void setRootCategoryId(Integer rootCategoryId) {
        this.rootCategoryId = rootCategoryId;
    }

    public Integer getSoldNum() {
        return soldNum;
    }

    public void setSoldNum(Integer soldNum) {
        this.soldNum = soldNum;
    }

    public Integer getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(Integer productStatus) {
        this.productStatus = productStatus;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}