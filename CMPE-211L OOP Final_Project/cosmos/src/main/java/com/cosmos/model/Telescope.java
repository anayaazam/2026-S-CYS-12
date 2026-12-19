package com.cosmos.model;

public class Telescope extends Equipment {
    private final double apertureMm, focalLengthMm, weightKg;
    public Telescope(int id, String name, String brand, double apertureMm, double focalLengthMm, double weightKg) {
        super(id, name, brand); this.apertureMm = apertureMm; this.focalLengthMm = focalLengthMm; this.weightKg = weightKg;
    }
    public double getApertureMm() { return apertureMm; }
    public double getFocalLengthMm() { return focalLengthMm; }
    public double getWeightKg() { return weightKg; }
}
