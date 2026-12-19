package com.cosmos.calc;

public final class LightCurve {
    private LightCurve() {}
    public record Stats(int count, double brightest, double faintest, double mean, double amplitude) {}

    /** Magnitudes: a smaller number is brighter. */
    public static Stats stats(double[] mags) {
        if (mags.length == 0) throw new IllegalArgumentException("No estimates.");
        double min = mags[0], max = mags[0], sum = 0;
        for (double m : mags) { min = Math.min(min, m); max = Math.max(max, m); sum += m; }
        return new Stats(mags.length, min, max, sum / mags.length, max - min);
    }
}
