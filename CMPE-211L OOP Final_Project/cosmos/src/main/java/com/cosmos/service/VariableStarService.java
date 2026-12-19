package com.cosmos.service;

import com.cosmos.dao.VariableStarDao;
import com.cosmos.model.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** Module 3: brightness estimates for variable stars. */
public class VariableStarService {
    private final VariableStarDao dao;
    public VariableStarService(VariableStarDao dao) { this.dao = dao; }

    public List<VariableStar> stars() throws SQLException { return dao.findAll(); }

    public void addEstimate(User u, VariableStar star, LocalDateTime when, double magnitude, String notes) throws SQLException {
        if (star == null) throw new IllegalArgumentException("Pick a star first.");
        if (magnitude < -2 || magnitude > 20) throw new IllegalArgumentException("Magnitude must be between -2 and 20.");
        if (when.isAfter(LocalDateTime.now().plusMinutes(1))) throw new IllegalArgumentException("That date is in the future.");
        dao.addEstimate(u.getId(), star.getId(), when, magnitude, notes);
    }

    public List<Estimate> estimates(User u, VariableStar star) throws SQLException { return dao.findEstimates(u.getId(), star.getId()); }
}
