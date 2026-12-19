package com.cosmos.model;

public class Nebula extends SkyObject {
    public Nebula(int id, String name, double ra, double dec, double mag) { super(id, name, ra, dec, mag); }
    @Override public String getType() { return "NEBULA"; }
    @Override public double observingDifficulty() { return clamp(getMagnitude() + 2); }
}
