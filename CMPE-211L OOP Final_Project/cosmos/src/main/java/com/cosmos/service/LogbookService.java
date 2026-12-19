package com.cosmos.service;

import com.cosmos.dao.LogbookDao;
import com.cosmos.model.*;
import java.sql.SQLException;
import java.util.List;

public class LogbookService {
    private final LogbookDao dao;
    public LogbookService(LogbookDao dao) { this.dao = dao; }

    public int logSession(User user, String notes, List<ObservationEntry> entries) throws SQLException {
        if (entries.isEmpty()) throw new IllegalArgumentException("Add at least one observation first.");
        for (ObservationEntry e : entries)
            if (e.rating() < 1 || e.rating() > 5) throw new IllegalArgumentException("Ratings must be 1 to 5.");
        return dao.saveSession(user.getId(), dao.defaultLocationId(user.getId()), notes, entries);
    }
    public List<SessionSummary> history(User user) throws SQLException { return dao.findSessions(user.getId()); }
}
