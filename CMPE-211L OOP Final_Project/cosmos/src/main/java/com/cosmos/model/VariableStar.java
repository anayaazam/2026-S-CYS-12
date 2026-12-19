package com.cosmos.model;

/** A Star whose brightness changes; adds period and range, and rates difficulty by amplitude too. */
public class VariableStar extends Star {
    private final double periodDays, maxMag, minMag;

    public VariableStar(int id, String name, double ra, double dec, double mag) { this(id, name, ra, dec, mag, 0, mag, mag); }
    public VariableStar(int id, String name, double ra, double dec, double mag, double periodDays, double maxMag, double minMag) {
        super(id, name, ra, dec, mag);
        this.periodDays = periodDays; this.maxMag = maxMag; this.minMag = minMag;
    }
    public double getPeriodDays() { return periodDays; }
    public double getMaxMag() { return maxMag; }
    public double getMinMag() { return minMag; }
    public double getAmplitude() { return minMag - maxMag; }

    @Override public String getType() { return "VARIABLE"; }
    @Override public double observingDifficulty() { return clamp(getMagnitude() + 1 + 0.25 * getAmplitude()); }
}
