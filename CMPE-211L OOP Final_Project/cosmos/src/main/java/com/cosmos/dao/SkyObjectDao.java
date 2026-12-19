package com.cosmos.dao;

import com.cosmos.model.SkyObject;
import java.sql.SQLException;
import java.util.List;

/** DAO pattern: services depend on this interface only, so the schema can change later. */
public interface SkyObjectDao { List<SkyObject> findAll() throws SQLException; }
