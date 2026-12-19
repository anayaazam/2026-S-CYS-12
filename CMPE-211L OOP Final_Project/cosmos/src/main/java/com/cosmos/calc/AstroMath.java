package com.cosmos.calc;

/** Pure astronomy maths, written by hand so it can be explained. No DB or UI here. */
public final class AstroMath {
    private AstroMath() {}

    public static double julianDate(int y, int m, int d, double hourUT) {
        if (m <= 2) { y--; m += 12; }
        int a = y / 100, b = 2 - a + a / 4;
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + b - 1524.5 + hourUT / 24.0;
    }

    /** Local sidereal time in degrees (east longitude positive). */
    public static double localSiderealDeg(double jd, double lonDeg) {
        double gmst = 280.46061837 + 360.98564736629 * (jd - 2451545.0);
        return mod(gmst + lonDeg, 360);
    }

    /** Returns {altitude, azimuth-from-north} in degrees. */
    public static double[] altAz(double raHours, double decDeg, double latDeg, double lstDeg) {
        double ha = Math.toRadians(lstDeg - raHours * 15), dec = Math.toRadians(decDeg), lat = Math.toRadians(latDeg);
        double alt = Math.asin(Math.sin(dec) * Math.sin(lat) + Math.cos(dec) * Math.cos(lat) * Math.cos(ha));
        double az = Math.atan2(Math.sin(ha), Math.cos(ha) * Math.sin(lat) - Math.tan(dec) * Math.cos(lat)) + Math.PI;
        return new double[] { Math.toDegrees(alt), mod(Math.toDegrees(az), 360) };
    }

    /** Fraction of the Moon lit, 0..1 (mean-phase approximation). */
    public static double moonIllumination(double jd) {
        double age = mod(jd - 2451550.1, 29.530588853);
        return (1 - Math.cos(2 * Math.PI * age / 29.530588853)) / 2;
    }

    static double mod(double v, double m) { double r = v % m; return r < 0 ? r + m : r; }
}
