package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.calc.LightCurve;
import com.cosmos.dao.jdbc.SkyObjectFactory;
import com.cosmos.model.*;
import com.cosmos.service.VariableStarService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class VariableStarTest {
    @Test void lightCurveStats() {
        var s = LightCurve.stats(new double[] { 2.1, 3.4, 2.5 });
        assertEquals(3, s.count());
        assertEquals(2.1, s.brightest(), 1e-9);
        assertEquals(3.4, s.faintest(), 1e-9);
        assertEquals(1.3, s.amplitude(), 1e-9);
        assertEquals(8.0 / 3, s.mean(), 1e-9);
    }
    @Test void bigSwingMakesAStarHarder() {
        var steady = new VariableStar(1, "A", 0, 0, 5, 10, 5, 5);
        var swinging = new VariableStar(2, "B", 0, 0, 5, 332, 3, 9);
        assertTrue(swinging.observingDifficulty() > steady.observingDifficulty());
    }
    @Test void factoryBuildsVariables() { assertEquals("VARIABLE", SkyObjectFactory.create("VARIABLE", 1, "X", 1, 1, 4).getType()); }
    @Test void validationBeforeDatabase() {
        var svc = new VariableStarService(null);
        var u = new Observer(1, "x");
        var star = new VariableStar(1, "A", 0, 0, 5);
        assertThrows(IllegalArgumentException.class, () -> svc.addEstimate(u, null, LocalDateTime.now(), 3, null));
        assertThrows(IllegalArgumentException.class, () -> svc.addEstimate(u, star, LocalDateTime.now(), 40, null));
        assertThrows(IllegalArgumentException.class, () -> svc.addEstimate(u, star, LocalDateTime.now().plusDays(2), 3, null));
    }
}
