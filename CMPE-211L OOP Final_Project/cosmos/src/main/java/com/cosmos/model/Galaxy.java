package com.cosmos.model;

public class Galaxy extends SkyObject {
    public Galaxy(int id, String name, double ra, double dec, double mag) { super(id, name, ra, dec, mag); }
    @Override public String getType() { return "GALAXY"; }
    @Override public double observingDifficulty() { return clamp(getMagnitude() + 3); }
}
