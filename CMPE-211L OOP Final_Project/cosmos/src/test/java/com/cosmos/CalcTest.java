package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.calc.*;
import org.junit.jupiter.api.Test;

class CalcTest {
    @Test void julianDateJ2000() { assertEquals(2451545.0, AstroMath.julianDate(2000, 1, 1, 12), 1e-6); }
    @Test void siderealAtJ2000() { assertEquals(280.46061837, AstroMath.localSiderealDeg(2451545.0, 0), 1e-6); }
    @Test void zenithObject() {
        double lst = 100;
        assertEquals(90, AstroMath.altAz(lst / 15, 30, 30, lst)[0], 1e-6);
    }
    @Test void moonPhases() {
        assertEquals(0, AstroMath.moonIllumination(2451550.1), 1e-6);
        assertEquals(1, AstroMath.moonIllumination(2451550.1 + 14.7653), 1e-3);
    }
    @Test void optics() {
        double m = Optics.magnification(1000, 25);
        assertEquals(40, m, 1e-9);
        assertEquals(5, Optics.exitPupilMm(200, m), 1e-9);
        assertEquals(1.5, Optics.trueFovDeg(60, m), 1e-9);
    }
}
