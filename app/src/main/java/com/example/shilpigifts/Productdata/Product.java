package com.example.shilpigifts.Productdata;

import java.io.Serializable;

public class Product implements Serializable {
    public String id, name, model, price, stock, category_name, image_url, category_image;

    public Product(String id, String name, String model, String price, String stock,
                   String category_name, String image_url, String category_image) {
        this.id = id;
        this.name = name;
        this.model = model;
        this.price = price;
        this.stock = stock;
        this.category_name = category_name;
        this.image_url = image_url;
        this.category_image = category_image;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getStock() {
        return stock;
    }

    public void setStock(String stock) {
        this.stock = stock;
    }

    public String getCategory_name() {
        return category_name;
    }

    public void setCategory_name(String category_name) {
        this.category_name = category_name;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }


}

