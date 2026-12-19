package com.cosmos.model;

public class Planet extends SkyObject {
    public Planet(int id, String name, double ra, double dec, double mag) { super(id, name, ra, dec, mag); }
    @Override public String getType() { return "PLANET"; }
    @Override public double observingDifficulty() { return 1.0; }
}
