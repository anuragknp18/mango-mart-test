package com.mangomart.models;

/** One product of the shop catalog (same list as in the website). */
public record Product(int id, String name, String category, int price) { }
