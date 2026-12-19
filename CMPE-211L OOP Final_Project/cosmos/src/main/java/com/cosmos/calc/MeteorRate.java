package com.cosmos.calc;

public final class MeteorRate {
    private MeteorRate() {}
    public static final double DEFAULT_POPULATION_INDEX = 2.2; // typical range 2.0 to 2.5

    /**
     * Zenithal hourly rate: the rate you would see with the radiant overhead and a perfect 6.5 mag sky.
     * ZHR = (N / T) * r^(6.5 - limitingMag) / sin(radiant altitude)
     */
    public static double zhr(int meteors, double hours, double limitingMag, double radiantAltDeg, double r) {
        if (hours <= 0) throw new IllegalArgumentException("Count for some time first.");
        if (radiantAltDeg < 5) throw new IllegalArgumentException("Radiant is too low (under 5°) for a reliable ZHR.");
        return meteors / hours * Math.pow(r, 6.5 - limitingMag) / Math.sin(Math.toRadians(radiantAltDeg));
    }
}
