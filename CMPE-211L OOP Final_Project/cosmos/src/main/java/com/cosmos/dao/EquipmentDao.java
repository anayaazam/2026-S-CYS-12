package com.cosmos.dao;

import com.cosmos.model.*;
import java.sql.SQLException;
import java.util.List;

public interface EquipmentDao {
    List<Telescope> findTelescopes() throws SQLException;
    List<Eyepiece> findEyepieces() throws SQLException;
    List<Mount> findMounts() throws SQLException;
}
