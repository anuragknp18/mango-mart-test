package com.mangomart.models;

public class CartItem {
    public int productId;
    public String name;
    public int price;
    public int qty;

    public CartItem() { }

    public CartItem(Product product, int qty) {
        this.productId = product.id();
        this.name = product.name();
        this.price = product.price();
        this.qty = qty;
    }
}
