package com.mangomart.utils;

import java.util.List;

import com.mangomart.models.Product;

/** The shop's product list. Keep in sync with common.js of the website. */
public final class ProductCatalog {

    public static final List<Product> ALL = List.of(
        new Product(1, "Alphonso Mango Box", "Fruits", 599),
        new Product(2, "Sourdough Loaf", "Bakery", 149),
        new Product(3, "Masala Chai Blend", "Pantry", 249),
        new Product(4, "Fresh Strawberries", "Fruits", 199),
        new Product(5, "Butter Croissants (4)", "Bakery", 179),
        new Product(6, "Cold Brew Coffee", "Drinks", 229),
        new Product(7, "Orange Juice 1L", "Drinks", 129),
        new Product(8, "Wildflower Honey", "Pantry", 349),
        new Product(9, "Avocados (3)", "Fruits", 259),
        new Product(10, "Chocolate Cake Slice", "Bakery", 119),
        new Product(11, "Roasted Cashews", "Pantry", 399),
        new Product(12, "Coconut Water", "Drinks", 79)
    );

    private ProductCatalog() { }

    public static Product byId(int id) {
        return ALL.stream().filter(p -> p.id() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No product with id " + id));
    }

    public static List<Product> inCategory(String category) {
        return ALL.stream().filter(p -> p.category().equals(category)).toList();
    }
}
