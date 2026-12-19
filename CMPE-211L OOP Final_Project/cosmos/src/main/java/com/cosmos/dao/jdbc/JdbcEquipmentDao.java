package com.cosmos.dao.jdbc;

import com.cosmos.dao.EquipmentDao;
import com.cosmos.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcEquipmentDao implements EquipmentDao {
    @Override public List<Telescope> findTelescopes() throws SQLException {
        List<Telescope> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT e.id,e.name,e.brand,t.aperture_mm,t.focal_length_mm,t.weight_kg FROM equipment e JOIN telescopes t ON t.equipment_id=e.id ORDER BY e.name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Telescope(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4), rs.getDouble(5), rs.getDouble(6)));
        }
        return out;
    }
    @Override public List<Eyepiece> findEyepieces() throws SQLException {
        List<Eyepiece> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT e.id,e.name,e.brand,p.focal_length_mm,p.apparent_fov_deg FROM equipment e JOIN eyepieces p ON p.equipment_id=e.id ORDER BY p.focal_length_mm DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Eyepiece(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4), rs.getDouble(5)));
        }
        return out;
    }
    @Override public List<Mount> findMounts() throws SQLException {
        List<Mount> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT e.id,e.name,e.brand,m.payload_kg FROM equipment e JOIN mounts m ON m.equipment_id=e.id ORDER BY e.name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Mount(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4)));
        }
        return out;
    }
}
