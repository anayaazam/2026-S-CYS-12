package com.cosmos.model;

public class Star extends SkyObject {
    public Star(int id, String name, double ra, double dec, double mag) { super(id, name, ra, dec, mag); }
    @Override public String getType() { return "STAR"; }
    @Override public double observingDifficulty() { return clamp(getMagnitude() + 1); }
}
