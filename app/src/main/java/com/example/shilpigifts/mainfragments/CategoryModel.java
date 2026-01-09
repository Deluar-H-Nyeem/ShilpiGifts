package com.example.shilpigifts.mainfragments;

import com.example.shilpigifts.Productdata.Product;
import java.util.List;


import com.example.shilpigifts.Productdata.Product;
import java.util.List;

public class CategoryModel {
    private String name;
    private String imageUrl;
    private List<Product> products;

    public CategoryModel(String name, String imageUrl, List<Product> products) {
        this.name = name;
        this.imageUrl = imageUrl;
        this.products = products;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
