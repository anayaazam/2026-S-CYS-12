package com.cosmos.dao;

import com.cosmos.model.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public interface VariableStarDao {
    List<VariableStar> findAll() throws SQLException;
    void addEstimate(int userId, int objectId, LocalDateTime when, double magnitude, String notes) throws SQLException;
    /** A user's estimates for one star, oldest first. */
    List<Estimate> findEstimates(int userId, int objectId) throws SQLException;
}
