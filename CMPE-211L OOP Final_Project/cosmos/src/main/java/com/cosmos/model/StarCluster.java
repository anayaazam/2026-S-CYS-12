package com.cosmos.model;

public class StarCluster extends SkyObject {
    public StarCluster(int id, String name, double ra, double dec, double mag) { super(id, name, ra, dec, mag); }
    @Override public String getType() { return "CLUSTER"; }
    @Override public double observingDifficulty() { return clamp(getMagnitude() + 1.5); }
}
