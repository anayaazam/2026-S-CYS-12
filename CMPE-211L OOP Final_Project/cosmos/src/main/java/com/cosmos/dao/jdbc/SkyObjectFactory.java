package com.cosmos.dao.jdbc;

import com.cosmos.model.*;

/** Factory pattern: builds the right subclass from a database row. */
public final class SkyObjectFactory {
    private SkyObjectFactory() {}
    public static SkyObject create(String type, int id, String name, double ra, double dec, double mag) {
        return switch (type) {
            case "STAR" -> new Star(id, name, ra, dec, mag);
            case "GALAXY" -> new Galaxy(id, name, ra, dec, mag);
            case "NEBULA" -> new Nebula(id, name, ra, dec, mag);
            case "VARIABLE" -> new VariableStar(id, name, ra, dec, mag);
            case "CLUSTER" -> new StarCluster(id, name, ra, dec, mag);
            case "PLANET" -> new Planet(id, name, ra, dec, mag);
            default -> throw new IllegalArgumentException("Unknown sky object type: " + type);
        };
    }
}
