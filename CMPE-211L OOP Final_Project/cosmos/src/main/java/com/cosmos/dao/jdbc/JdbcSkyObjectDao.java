package com.cosmos.dao.jdbc;

import com.cosmos.dao.SkyObjectDao;
import com.cosmos.model.SkyObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcSkyObjectDao implements SkyObjectDao {
    @Override public List<SkyObject> findAll() throws SQLException {
        List<SkyObject> out = new ArrayList<>();
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("SELECT id,name,type,ra_hours,dec_deg,magnitude FROM sky_objects");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                out.add(SkyObjectFactory.create(rs.getString("type"), rs.getInt("id"), rs.getString("name"),
                        rs.getDouble("ra_hours"), rs.getDouble("dec_deg"), rs.getDouble("magnitude")));
        }
        return out;
    }
}
