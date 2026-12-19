package com.cosmos.calc;

public final class SkyQuality {
    private SkyQuality() {}
    /** Approximate Bortle class from a Sky Quality Meter reading (mag/arcsec^2); higher SQM = darker. */
    public static int bortleFromSqm(double sqm) {
        if (sqm >= 21.99) return 1;
        if (sqm >= 21.89) return 2;
        if (sqm >= 21.69) return 3;
        if (sqm >= 20.49) return 4;
        if (sqm >= 19.50) return 5;
        if (sqm >= 18.94) return 6;
        if (sqm >= 18.38) return 7;
        if (sqm >= 17.80) return 8;
        return 9;
    }
}
