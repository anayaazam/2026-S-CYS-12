package com.cosmos.service;

import com.cosmos.calc.AstroMath;
import com.cosmos.dao.SkyObjectDao;
import com.cosmos.model.SkyObject;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;

/** Module 1: which catalog objects are above the horizon right now. */
public class PlannerService {
    public record Visible(SkyObject object, double altitude, double azimuth) {}
    private final SkyObjectDao dao;
    public PlannerService(SkyObjectDao dao) { this.dao = dao; }

    public List<Visible> visibleNow(double latDeg, double lonDeg, ZonedDateTime when, double minAltitude, double maxMagnitude) throws SQLException {
        ZonedDateTime u = when.withZoneSameInstant(ZoneOffset.UTC);
        double jd = AstroMath.julianDate(u.getYear(), u.getMonthValue(), u.getDayOfMonth(), u.getHour() + u.getMinute() / 60.0);
        double lst = AstroMath.localSiderealDeg(jd, lonDeg);
        List<Visible> out = new ArrayList<>();
        for (SkyObject o : dao.findAll()) {
            double[] aa = AstroMath.altAz(o.getRaHours(), o.getDecDeg(), latDeg, lst);
            if (aa[0] >= minAltitude && o.getMagnitude() <= maxMagnitude) out.add(new Visible(o, aa[0], aa[1]));
        }
        out.sort(Comparator.comparingDouble(Visible::altitude).reversed());
        return out;
    }
}
