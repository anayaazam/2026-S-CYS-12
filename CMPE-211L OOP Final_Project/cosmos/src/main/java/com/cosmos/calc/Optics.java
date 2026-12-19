package com.cosmos.calc;

public final class Optics {
    private Optics() {}
    public static double magnification(double telescopeFocalMm, double eyepieceFocalMm) { return telescopeFocalMm / eyepieceFocalMm; }
    public static double exitPupilMm(double apertureMm, double magnification) { return apertureMm / magnification; }
    public static double trueFovDeg(double eyepieceAfovDeg, double magnification) { return eyepieceAfovDeg / magnification; }
    /** Faintest star visible: naked-eye limit for the Bortle class plus aperture gain over a 7 mm pupil. */
    public static double limitingMagnitude(double apertureMm, int bortle) {
        double naked = 7.6 - 0.5 * (bortle - 1);
        return naked + 5 * Math.log10(apertureMm / 7.0);
    }
}
