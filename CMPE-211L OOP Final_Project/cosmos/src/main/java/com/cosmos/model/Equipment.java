package com.cosmos.model;

public abstract class Equipment {
    private final int id;
    private final String name, brand;
    protected Equipment(int id, String name, String brand) { this.id = id; this.name = name; this.brand = brand; }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
}
