package com.cosmos.service;

import com.cosmos.calc.Optics;
import com.cosmos.dao.SkyQualityDao;
import com.cosmos.model.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Module 2: locations, light-pollution readings and the dark-site ranking. */
public class SkyQualityService {
    private final SkyQualityDao dao;
    public SkyQualityService(SkyQualityDao dao) { this.dao = dao; }

    public void addLocation(User u, String name, double lat, double lon) throws SQLException {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Give the location a name.");
        if (lat < -90 || lat > 90) throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        if (lon < -180 || lon > 180) throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        dao.addLocation(u.getId(), name.trim(), lat, lon);
    }

    public void addReading(Location loc, int bortle, Double sqm, String notes) throws SQLException {
        if (loc == null) throw new IllegalArgumentException("Pick a location first.");
        if (bortle < 1 || bortle > 9) throw new IllegalArgumentException("Bortle class must be 1 to 9.");
        if (sqm != null && (sqm < 15 || sqm > 23)) throw new IllegalArgumentException("SQM readings are between 15 and 23.");
        dao.addReading(loc.id(), bortle, sqm, notes);
    }

    public List<Location> locations(User u) throws SQLException { return dao.findLocations(u.getId()); }

    public List<DarkSite> ranking(User u) throws SQLException {
        List<DarkSite> out = new ArrayList<>();
        for (Object[] row : dao.rankSites(u.getId())) {
            double avg = (Double) row[1];
            out.add(new DarkSite((String) row[0], avg, (Integer) row[2], Optics.limitingMagnitude(7.0, (int) Math.round(avg))));
        }
        return out;
    }
}
