package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.calc.MeteorRate;
import com.cosmos.model.*;
import com.cosmos.service.MeteorService;
import org.junit.jupiter.api.Test;

class MeteorTest {
    @Test void zhrCorrections() {
        assertEquals(20, MeteorRate.zhr(20, 1, 6.5, 90, 2.0), 1e-9);   // perfect sky, radiant overhead
        assertEquals(40, MeteorRate.zhr(20, 1, 5.5, 90, 2.0), 1e-9);   // one magnitude worse: x r
        assertEquals(40, MeteorRate.zhr(20, 1, 6.5, 30, 2.0), 1e-9);   // radiant at 30 deg: / sin = x2
        assertEquals(40, MeteorRate.zhr(20, 0.5, 6.5, 90, 2.0), 1e-9); // rate scales with time
    }
    @Test void lowRadiantRejected() {
        assertThrows(IllegalArgumentException.class, () -> MeteorRate.zhr(10, 1, 6.5, 2, 2.0));
        assertThrows(IllegalArgumentException.class, () -> MeteorRate.zhr(10, 0, 6.5, 60, 2.0));
    }
    @Test void validationBeforeDatabase() {
        var svc = new MeteorService(null, null);
        var u = new Observer(1, "x");
        var shower = new Shower(1, "Geminids", 12, 14, 150, 7.5, 33);
        assertThrows(IllegalArgumentException.class, () -> svc.start(u, null, 6.0));
        assertThrows(IllegalArgumentException.class, () -> svc.start(u, shower, 9.0));
        assertThrows(IllegalArgumentException.class, () -> svc.addCount(1, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> svc.addCount(1, 10, -1));
    }
}
