package com.cosmos.service;

import com.cosmos.calc.AstroMath;
import com.cosmos.calc.MeteorRate;
import com.cosmos.dao.LogbookDao;
import com.cosmos.dao.MeteorDao;
import com.cosmos.model.*;
import java.sql.SQLException;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

/** Module 7: count meteors during a shower and convert to ZHR. */
public class MeteorService {
    public record Result(int totalMeteors, int totalMinutes, double radiantAltitude, double zhr, int expectedPeakZhr, String shower) {}

    private final MeteorDao dao;
    private final LogbookDao logbook;
    public MeteorService(MeteorDao dao, LogbookDao logbook) { this.dao = dao; this.logbook = logbook; }

    public List<Shower> showers() throws SQLException { return dao.findShowers(); }

    public int start(User u, Shower shower, double limitingMag) throws SQLException {
        if (shower == null) throw new IllegalArgumentException("Pick a shower first.");
        if (limitingMag < 3 || limitingMag > 7.5) throw new IllegalArgumentException("Limiting magnitude must be between 3 and 7.5.");
        return dao.startSession(u.getId(), shower.id(), logbook.defaultLocationId(u.getId()), limitingMag);
    }

    public void addCount(int sessionId, int minutes, int meteors) throws SQLException {
        if (minutes < 1 || minutes > 60) throw new IllegalArgumentException("An interval is 1 to 60 minutes.");
        if (meteors < 0 || meteors > 500) throw new IllegalArgumentException("Meteor count must be 0 to 500.");
        dao.addCount(sessionId, minutes, meteors);
    }

    public Result result(int sessionId) throws SQLException {
        MeteorSession s = dao.loadSession(sessionId);
        List<MeteorCount> counts = dao.findCounts(sessionId);
        int minutes = counts.stream().mapToInt(MeteorCount::minutes).sum();
        int meteors = counts.stream().mapToInt(MeteorCount::meteors).sum();
        // Radiant altitude at the midpoint of the counting window.
        ZonedDateTime mid = s.startedAt().plusMinutes(minutes / 2).atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneOffset.UTC);
        double jd = AstroMath.julianDate(mid.getYear(), mid.getMonthValue(), mid.getDayOfMonth(), mid.getHour() + mid.getMinute() / 60.0);
        double alt = AstroMath.altAz(s.radiantRaHours(), s.radiantDecDeg(), s.latitude(), AstroMath.localSiderealDeg(jd, s.longitude()))[0];
        double zhr = MeteorRate.zhr(meteors, minutes / 60.0, s.limitingMag(), alt, MeteorRate.DEFAULT_POPULATION_INDEX);
        return new Result(meteors, minutes, alt, zhr, s.expectedZhr(), s.showerName());
    }
}
