package com.cosmos.dao.jdbc;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;

public final class Db {
    private Db() {}
    public static Connection connect() throws SQLException {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("config.properties")) { p.load(in); }
        catch (IOException e) { throw new SQLException("config.properties missing - copy config.example.properties", e); }
        return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }
}
