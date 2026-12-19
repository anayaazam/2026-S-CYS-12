package com.cosmos.model;

import com.cosmos.calc.Optics;

public class Eyepiece extends Equipment implements Compatible<Telescope> {
    private final double focalLengthMm, apparentFovDeg;
    public Eyepiece(int id, String name, String brand, double focalLengthMm, double apparentFovDeg) {
        super(id, name, brand); this.focalLengthMm = focalLengthMm; this.apparentFovDeg = apparentFovDeg;
    }
    public double getFocalLengthMm() { return focalLengthMm; }
    public double getApparentFovDeg() { return apparentFovDeg; }

    @Override public CompatibilityResult checkWith(Telescope t) {
        double mag = Optics.magnification(t.getFocalLengthMm(), focalLengthMm);
        double exit = Optics.exitPupilMm(t.getApertureMm(), mag);
        double fov = Optics.trueFovDeg(apparentFovDeg, mag);
        String info = String.format("%.0fx, exit pupil %.1f mm, field %.2f°", mag, exit, fov);
        if (exit > 7.0) return new CompatibilityResult(false, "Too little magnification (" + info + "): exit pupil is wider than the eye's 7 mm.");
        if (mag > 2 * t.getApertureMm()) return new CompatibilityResult(false, "Too much magnification (" + info + "): beyond 2x the aperture in mm.");
        return new CompatibilityResult(true, "OK: " + info);
    }
}
