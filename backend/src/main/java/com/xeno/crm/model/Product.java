package com.xeno.crm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(name = "product_id")
    private Integer productId;

    private String gender;

    @Column(name = "master_category")
    private String masterCategory;

    @Column(name = "sub_category")
    private String subCategory;

    @Column(name = "article_type")
    private String articleType;

    @Column(name = "base_colour")
    private String baseColour;

    private String season;
    private Integer year;
    private String usage;

    @Column(name = "product_display_name")
    private String productDisplayName;

    public Product() {}

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getMasterCategory() { return masterCategory; }
    public void setMasterCategory(String masterCategory) { this.masterCategory = masterCategory; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public String getArticleType() { return articleType; }
    public void setArticleType(String articleType) { this.articleType = articleType; }

    public String getBaseColour() { return baseColour; }
    public void setBaseColour(String baseColour) { this.baseColour = baseColour; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getUsage() { return usage; }
    public void setUsage(String usage) { this.usage = usage; }

    public String getProductDisplayName() { return productDisplayName; }
    public void setProductDisplayName(String productDisplayName) { this.productDisplayName = productDisplayName; }
}
