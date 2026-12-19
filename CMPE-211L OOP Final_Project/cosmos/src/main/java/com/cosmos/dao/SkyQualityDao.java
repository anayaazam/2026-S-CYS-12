package com.cosmos.dao;

import com.cosmos.model.Location;
import java.sql.SQLException;
import java.util.List;

public interface SkyQualityDao {
    void addLocation(int userId, String name, double lat, double lon) throws SQLException;
    List<Location> findLocations(int userId) throws SQLException;
    void addReading(int locationId, int bortle, Double sqm, String notes) throws SQLException;
    /** Each row: {locationName, averageBortle, readingCount}, darkest first. */
    List<Object[]> rankSites(int userId) throws SQLException;
}
