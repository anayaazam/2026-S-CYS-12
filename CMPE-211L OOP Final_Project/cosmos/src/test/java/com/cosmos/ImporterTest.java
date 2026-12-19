package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.dao.jdbc.SkyObjectFactory;
import com.cosmos.tools.CatalogImporter;
import org.junit.jupiter.api.Test;

class ImporterTest {
    @Test void parsesCoordinates() {
        assertEquals(0.7123, CatalogImporter.parseRaHours("00:42:44.3"), 1e-3);
        assertEquals(41.269, CatalogImporter.parseDecDegrees("+41:16:09"), 1e-3);
        assertEquals(-5.391, CatalogImporter.parseDecDegrees("-05:23:28"), 1e-3);
    }
    @Test void mapsTypes() {
        assertEquals("GALAXY", CatalogImporter.mapType("GPair"));
        assertEquals("CLUSTER", CatalogImporter.mapType("OCl"));
        assertEquals("NEBULA", CatalogImporter.mapType("PN"));
        assertEquals("STAR", CatalogImporter.mapType("**"));
        assertNull(CatalogImporter.mapType("Dup"));
    }
    @Test void factoryBuildsClusters() {
        var o = SkyObjectFactory.create("CLUSTER", 1, "M45", 3.79, 24.1, 1.6);
        assertEquals("CLUSTER", o.getType());
        assertEquals(3.1, o.observingDifficulty(), 1e-9);
    }
}
