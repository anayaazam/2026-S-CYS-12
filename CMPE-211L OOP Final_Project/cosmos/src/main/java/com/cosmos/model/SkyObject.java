package com.cosmos.model;

/** Abstraction: every catalog object shares data but rates its own difficulty (polymorphism). */
public abstract class SkyObject {
    private final int id;
    private final String name;
    private final double raHours, decDeg, magnitude;

    protected SkyObject(int id, String name, double raHours, double decDeg, double magnitude) {
        this.id = id; this.name = name; this.raHours = raHours; this.decDeg = decDeg; this.magnitude = magnitude;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public double getRaHours() { return raHours; }
    public double getDecDeg() { return decDeg; }
    public double getMagnitude() { return magnitude; }

    public abstract String getType();
    /** 0 = easy, 10 = very hard. */
    public abstract double observingDifficulty();

    protected static double clamp(double v) { return Math.max(0, Math.min(10, v)); }
}
