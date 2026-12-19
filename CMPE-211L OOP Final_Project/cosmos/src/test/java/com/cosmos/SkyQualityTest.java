package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.calc.SkyQuality;
import com.cosmos.model.*;
import com.cosmos.service.SkyQualityService;
import org.junit.jupiter.api.Test;

class SkyQualityTest {
    @Test void sqmToBortle() {
        assertEquals(1, SkyQuality.bortleFromSqm(22.0));
        assertEquals(4, SkyQuality.bortleFromSqm(21.0));
        assertEquals(6, SkyQuality.bortleFromSqm(19.0));
        assertEquals(9, SkyQuality.bortleFromSqm(17.0));
    }
    @Test void validationRunsBeforeDatabase() { // null DAO is fine: bad input is rejected first
        SkyQualityService s = new SkyQualityService(null);
        User u = new Observer(1, "x");
        assertThrows(IllegalArgumentException.class, () -> s.addLocation(u, "", 10, 10));
        assertThrows(IllegalArgumentException.class, () -> s.addLocation(u, "Hill", 95, 10));
        assertThrows(IllegalArgumentException.class, () -> s.addReading(new Location(1, "Hill", 1, 1), 10, null, null));
        assertThrows(IllegalArgumentException.class, () -> s.addReading(new Location(1, "Hill", 1, 1), 3, 30.0, null));
    }
}
